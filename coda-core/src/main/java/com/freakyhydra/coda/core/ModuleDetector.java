package com.freakyhydra.coda.core;

import com.freakyhydra.coda.api.ModuleInfo;
import com.freakyhydra.coda.api.ModuleInfo.ModuleState;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class ModuleDetector {

    private final CodaCorePlugin plugin;
    private final Map<String, ModuleInfo> detectedModules = new ConcurrentHashMap<>();

    public ModuleDetector(CodaCorePlugin plugin) {
        this.plugin = plugin;
    }

    public void detectModules() {
        plugin.getLogger().at(Level.INFO).log("Coda is scanning for installed modules...");
    }

    public void registerModule(String id, String name, String version) {
        ModuleInfo info = new ModuleInfo(id, name, version, "", new String[0], ModuleState.ENABLED);
        detectedModules.put(id, info);
        plugin.getLogger().at(Level.INFO).log("Coda detected module: " + name + " " + version);
    }

    public Map<String, ModuleInfo> getDetectedModules() {
        return Map.copyOf(detectedModules);
    }

    public boolean isModulePresent(String id) {
        return detectedModules.containsKey(id);
    }
}