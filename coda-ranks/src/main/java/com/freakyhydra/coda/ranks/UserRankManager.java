package com.freakyhydra.coda.ranks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class UserRankManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type USER_MAP_TYPE = new TypeToken<Map<String, UserRankData>>(){}.getType();
    private static final Type TEMP_LIST_TYPE = new TypeToken<List<TemporaryRankData>>(){}.getType();

    private final CodaRanksPlugin plugin;
    private final RankManager rankManager;
    private final Path usersFile;
    private final Path tempRanksFile;
    private final Map<UUID, UserRankData> userRanks = new ConcurrentHashMap<>();
    private final List<TemporaryRankData> temporaryRanks = new ArrayList<>();

    public UserRankManager(CodaRanksPlugin plugin, RankManager rankManager) {
        this.plugin = plugin;
        this.rankManager = rankManager;
        this.usersFile = plugin.getDataDirectory().resolve("users.json");
        this.tempRanksFile = plugin.getDataDirectory().resolve("temporary-ranks.json");
    }

    public void loadUsers() {
        userRanks.clear();
        loadUserRanks();
        loadTemporaryRanks();
    }

    private void loadUserRanks() {
        if (!com.freakyhydra.coda.core.AtomicFileHelper.exists(usersFile)) {
            return;
        }
        try {
            String json = com.freakyhydra.coda.core.AtomicFileHelper.readSafely(usersFile);
            Map<String, UserRankData> loaded = GSON.fromJson(json, USER_MAP_TYPE);
            if (loaded != null) {
                for (Map.Entry<String, UserRankData> entry : loaded.entrySet()) {
                    try {
                        UUID uuid = UUID.fromString(entry.getKey());
                        userRanks.put(uuid, entry.getValue());
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().at(Level.WARNING).log("Skipping invalid user UUID: " + entry.getKey());
                    }
                }
            }
        } catch (IOException e) {
            plugin.getLogger().at(Level.SEVERE).log("Failed to load users: " + e.getMessage());
        }
    }

    private void loadTemporaryRanks() {
        temporaryRanks.clear();
        if (!com.freakyhydra.coda.core.AtomicFileHelper.exists(tempRanksFile)) {
            return;
        }
        try {
            String json = com.freakyhydra.coda.core.AtomicFileHelper.readSafely(tempRanksFile);
            List<TemporaryRankData> loaded = GSON.fromJson(json, TEMP_LIST_TYPE);
            if (loaded != null) {
                temporaryRanks.addAll(loaded);
            }
        } catch (IOException e) {
            plugin.getLogger().at(Level.SEVERE).log("Failed to load temporary ranks: " + e.getMessage());
        }
    }

    public void saveUsers() {
        saveUserRanks();
        saveTemporaryRanks();
    }

    private void saveUserRanks() {
        try {
            Map<String, UserRankData> map = new LinkedHashMap<>();
            for (Map.Entry<UUID, UserRankData> entry : userRanks.entrySet()) {
                map.put(entry.getKey().toString(), entry.getValue());
            }
            String json = GSON.toJson(map, USER_MAP_TYPE);
            com.freakyhydra.coda.core.AtomicFileHelper.writeAtomically(usersFile, json);
        } catch (IOException e) {
            plugin.getLogger().at(Level.SEVERE).log("Failed to save users: " + e.getMessage());
        }
    }

    private void saveTemporaryRanks() {
        try {
            String json = GSON.toJson(temporaryRanks, TEMP_LIST_TYPE);
            com.freakyhydra.coda.core.AtomicFileHelper.writeAtomically(tempRanksFile, json);
        } catch (IOException e) {
            plugin.getLogger().at(Level.SEVERE).log("Failed to save temporary ranks: " + e.getMessage());
        }
    }

    public void setRank(UUID playerUuid, String rankId) {
        if (!rankManager.getRank(rankId).isPresent()) {
            throw new IllegalArgumentException("Rank does not exist: " + rankId);
        }
        UserRankData data = userRanks.computeIfAbsent(playerUuid, k -> new UserRankData(playerUuid, null));
        data.setPrimaryRank(rankId);
        saveUserRanks();
    }

    public void addRank(UUID playerUuid, String rankId) {
        if (!rankManager.getRank(rankId).isPresent()) {
            throw new IllegalArgumentException("Rank does not exist: " + rankId);
        }
        UserRankData data = userRanks.computeIfAbsent(playerUuid, k -> new UserRankData(playerUuid, null));
        if (data.getPrimaryRank() == null) {
            data.setPrimaryRank(rankId);
        } else if (!data.getAdditionalRanks().contains(rankId)) {
            data.getAdditionalRanks().add(rankId);
        }
        saveUserRanks();
    }

    public void removeRank(UUID playerUuid, String rankId) {
        UserRankData data = userRanks.get(playerUuid);
        if (data == null) return;

        if (rankId.equals(data.getPrimaryRank())) {
            data.setPrimaryRank(data.getAdditionalRanks().isEmpty() ? null : data.getAdditionalRanks().remove(0));
        } else {
            data.getAdditionalRanks().remove(rankId);
        }
        saveUserRanks();
    }

    public void addTemporaryRank(UUID playerUuid, String rankId, Instant expiry) {
        if (!rankManager.getRank(rankId).isPresent()) {
            throw new IllegalArgumentException("Rank does not exist: " + rankId);
        }
        TemporaryRankData temp = new TemporaryRankData(playerUuid, rankId, expiry);
        temporaryRanks.add(temp);
        saveTemporaryRanks();
    }

    public void removeExpiredRanks() {
        List<TemporaryRankData> expired = new ArrayList<>();
        for (TemporaryRankData temp : temporaryRanks) {
            if (temp.isExpired()) {
                expired.add(temp);
            }
        }
        temporaryRanks.removeAll(expired);
        if (!expired.isEmpty()) {
            saveTemporaryRanks();
            plugin.getLogger().at(Level.INFO).log("Removed " + expired.size() + " expired temporary ranks.");
        }
    }

    public List<String> getPlayerRanks(UUID playerUuid) {
        List<String> ranks = new ArrayList<>();
        UserRankData data = userRanks.get(playerUuid);
        if (data != null) {
            ranks.addAll(data.getAllRanks());
        }
        return ranks;
    }

    public Optional<String> getPrimaryRank(UUID playerUuid) {
        UserRankData data = userRanks.get(playerUuid);
        return data == null ? Optional.empty() : Optional.ofNullable(data.getPrimaryRank());
    }

    public List<TemporaryRankData> getTemporaryRanks(UUID playerUuid) {
        List<TemporaryRankData> result = new ArrayList<>();
        for (TemporaryRankData temp : temporaryRanks) {
            if (temp.getPlayerUuid().equals(playerUuid)) {
                result.add(temp);
            }
        }
        return result;
    }

    public List<TemporaryRankData> getAllTemporaryRanks() {
        return List.copyOf(temporaryRanks);
    }
}