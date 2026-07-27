package com.freakyhydra.coda.ranks;

import com.freakyhydra.coda.api.PermissionNode;
import com.freakyhydra.coda.api.RankInfo;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;

public class RankManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type RANK_LIST_TYPE = new TypeToken<Map<String, RankData>>(){}.getType();

    private final CodaRanksPlugin plugin;
    private final Path ranksFile;
    private final Map<String, RankData> ranks = new LinkedHashMap<>();

    public RankManager(CodaRanksPlugin plugin) {
        this.plugin = plugin;
        this.ranksFile = plugin.getDataDirectory().resolve("ranks.json");
    }

    public void loadRanks() {
        ranks.clear();
        if (!com.freakyhydra.coda.core.AtomicFileHelper.exists(ranksFile)) {
            plugin.getLogger().at(Level.INFO).log("No ranks file found. Starting fresh.");
            createDefaultRanks();
            return;
        }

        try {
            String json = com.freakyhydra.coda.core.AtomicFileHelper.readSafely(ranksFile);
            Map<String, RankData> loaded = GSON.fromJson(json, RANK_LIST_TYPE);
            if (loaded != null) {
                for (RankData data : loaded.values()) {
                    if (isValidRankId(data.getId())) {
                        ranks.put(data.getId(), data);
                    } else {
                        plugin.getLogger().at(Level.WARNING).log("Skipping invalid rank: " + data.getId());
                    }
                }
            }
            plugin.getLogger().at(Level.INFO).log("Loaded " + ranks.size() + " ranks.");
        } catch (IOException e) {
            plugin.getLogger().at(Level.SEVERE).log("Failed to load ranks: " + e.getMessage());
            createDefaultRanks();
        }
    }

    public void saveRanks() {
        try {
            String json = GSON.toJson(ranks, RANK_LIST_TYPE);
            com.freakyhydra.coda.core.AtomicFileHelper.writeAtomically(ranksFile, json);
            plugin.getLogger().at(Level.INFO).log("Saved " + ranks.size() + " ranks.");
        } catch (IOException e) {
            plugin.getLogger().at(Level.SEVERE).log("Failed to save ranks: " + e.getMessage());
        }
    }

    private void createDefaultRanks() {
        ranks.put("member", new RankData("member", "Member", "", "", "#AAAAAA", 0, List.of(), List.of()));
        ranks.put("moderator", new RankData("moderator", "Moderator", "[MOD]", "", "#65D66E", 50, List.of("member"), List.of()));
        saveRanks();
    }

    public List<RankInfo> getAllRanks() {
        List<RankInfo> result = new ArrayList<>();
        for (RankData data : ranks.values()) {
            result.add(toRankInfo(data));
        }
        return result;
    }

    public Optional<RankInfo> getRank(String rankId) {
        RankData data = ranks.get(rankId);
        return data == null ? Optional.empty() : Optional.of(toRankInfo(data));
    }

    public RankInfo createRank(String id, String displayName) {
        validateRankId(id);
        if (ranks.containsKey(id)) {
            throw new IllegalArgumentException("Rank already exists: " + id);
        }
        RankData data = new RankData(id, displayName, "", "", "#FFFFFF", 0, List.of(), List.of());
        ranks.put(id, data);
        saveRanks();
        return toRankInfo(data);
    }

    public void deleteRank(String rankId) {
        if (!ranks.containsKey(rankId)) {
            throw new IllegalArgumentException("Rank does not exist: " + rankId);
        }
        ranks.remove(rankId);
        saveRanks();
    }

    public void setPrefix(String rankId, String prefix) {
        RankData data = requireRank(rankId);
        data.setPrefix(prefix);
        saveRanks();
    }

    public void setSuffix(String rankId, String suffix) {
        RankData data = requireRank(rankId);
        data.setSuffix(suffix);
        saveRanks();
    }

    public void setColor(String rankId, String color) {
        RankData data = requireRank(rankId);
        data.setColor(color);
        saveRanks();
    }

    public void setWeight(String rankId, int weight) {
        RankData data = requireRank(rankId);
        data.setWeight(weight);
        saveRanks();
    }

    public void addParent(String rankId, String parentId) {
        RankData rank = requireRank(rankId);
        requireRank(parentId);

        if (CircularInheritanceChecker.wouldCreateLoop(ranks, rankId, parentId)) {
            throw new IllegalArgumentException("Coda found a circular inheritance loop. " + rankId + " cannot inherit from " + parentId);
        }

        if (!rank.getParents().contains(parentId)) {
            rank.getParents().add(parentId);
        }
        saveRanks();
    }

    public void removeParent(String rankId, String parentId) {
        RankData rank = requireRank(rankId);
        rank.getParents().remove(parentId);
        saveRanks();
    }

    public void addPermission(String rankId, String node) {
        RankData rank = requireRank(rankId);
        if (!PermissionNode.isValid(node)) {
            throw new IllegalArgumentException("Invalid permission node: " + node);
        }
        if (!rank.getPermissions().contains(node)) {
            rank.getPermissions().add(node);
        }
        saveRanks();
    }

    public void denyPermission(String rankId, String node) {
        RankData rank = requireRank(rankId);
        if (!PermissionNode.isValid(node)) {
            throw new IllegalArgumentException("Invalid permission node: " + node);
        }
        String negated = node.startsWith("-") ? node : "-" + node;
        rank.getPermissions().remove(node);
        if (!rank.getPermissions().contains(negated)) {
            rank.getPermissions().add(negated);
        }
        saveRanks();
    }

    public void removePermission(String rankId, String node) {
        RankData rank = requireRank(rankId);
        rank.getPermissions().remove(node);
        rank.getPermissions().remove("-" + node);
        saveRanks();
    }

    public List<RankInfo> getInheritedRanks(String rankId) {
        List<RankInfo> result = new ArrayList<>();
        collectInherited(rankId, result, new ArrayList<>());
        return result;
    }

    private void collectInherited(String rankId, List<RankInfo> result, List<String> visited) {
        if (visited.contains(rankId)) {
            throw new IllegalStateException("Circular inheritance detected: " + rankId);
        }
        visited.add(rankId);

        RankData data = ranks.get(rankId);
        if (data == null) return;

        for (String parentId : data.getParents()) {
            RankData parent = ranks.get(parentId);
            if (parent != null && result.stream().noneMatch(r -> r.id().equals(parentId))) {
                result.add(toRankInfo(parent));
                collectInherited(parentId, result, visited);
            }
        }
    }

    public boolean isValidRankId(String rankId) {
        return RankIdValidator.isValid(rankId);
    }

    private void validateRankId(String rankId) {
        RankIdValidator.validate(rankId);
    }

    private RankData requireRank(String rankId) {
        RankData data = ranks.get(rankId);
        if (data == null) {
            throw new IllegalArgumentException("Rank does not exist: " + rankId);
        }
        return data;
    }

    private RankInfo toRankInfo(RankData data) {
        return new RankInfo(
            data.getId(),
            data.getDisplayName(),
            data.getPrefix(),
            data.getSuffix(),
            data.getColor(),
            data.getWeight(),
            data.getParents(),
            data.getPermissions()
        );
    }

    public Map<String, RankData> getRanks() {
        return Map.copyOf(ranks);
    }
}