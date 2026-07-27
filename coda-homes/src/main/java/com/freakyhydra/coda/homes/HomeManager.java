package com.freakyhydra.coda.homes;

import com.freakyhydra.coda.api.Home;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;

public class HomeManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type DATA_TYPE = new TypeToken<Map<UUID, Map<String, Home>>>() {}.getType();

    private final CodaHomesPlugin plugin;
    private final Path homesFile;
    private Map<UUID, Map<String, Home>> homes = new HashMap<>();

    public HomeManager(CodaHomesPlugin plugin) {
        this.plugin = plugin;
        this.homesFile = plugin.getDataDirectory().resolve("homes.json");
    }

    public void load() {
        if (!com.freakyhydra.coda.core.AtomicFileHelper.exists(homesFile)) {
            return;
        }

        try {
            String json = com.freakyhydra.coda.core.AtomicFileHelper.readSafely(homesFile);
            Map<UUID, Map<String, Home>> loaded = GSON.fromJson(json, DATA_TYPE);
            if (loaded != null) {
                this.homes = loaded;
            }
        } catch (IOException e) {
            plugin.getLogger().at(Level.SEVERE).log("Failed to load homes: " + e.getMessage());
        }
    }

    public void save() {
        try {
            String json = GSON.toJson(homes, DATA_TYPE);
            com.freakyhydra.coda.core.AtomicFileHelper.writeAtomically(homesFile, json);
        } catch (IOException e) {
            plugin.getLogger().at(Level.SEVERE).log("Failed to save homes: " + e.getMessage());
        }
    }

    public List<Home> getHomes(UUID playerUuid) {
        Map<String, Home> playerHomes = homes.get(playerUuid);
        if (playerHomes == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(playerHomes.values());
    }

    public Optional<Home> getHome(UUID playerUuid, String name) {
        Map<String, Home> playerHomes = homes.get(playerUuid);
        if (playerHomes == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(playerHomes.get(name.toLowerCase()));
    }

    public void setHome(UUID playerUuid, String name, Home home) {
        homes.computeIfAbsent(playerUuid, k -> new HashMap<>()).put(name.toLowerCase(), home);
        save();
    }

    public void deleteHome(UUID playerUuid, String name) {
        Map<String, Home> playerHomes = homes.get(playerUuid);
        if (playerHomes != null) {
            playerHomes.remove(name.toLowerCase());
            save();
        }
    }
}
