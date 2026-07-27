package com.freakyhydra.coda.core;

import com.freakyhydra.coda.api.CodaAPI;
import com.freakyhydra.coda.api.ServiceRegistry;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import java.util.logging.Level;

public class CodaCorePlugin extends JavaPlugin {

    private final ServiceRegistryImpl serviceRegistry = new ServiceRegistryImpl();
    private ModuleDetector moduleDetector;

    public CodaCorePlugin(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        getLogger().at(Level.INFO).log("Coda Core setting up...");

        CodaAPI.initialize(serviceRegistry);
        serviceRegistry.register(ServiceRegistry.class, serviceRegistry);

        this.moduleDetector = new ModuleDetector(this);

        getCommandRegistry().registerCommand(new CodaCommand(this));
    }

    @Override
    protected void start() {
        getLogger().at(Level.INFO).log("Coda Core v" + getManifest().getVersion().toString() + " started!");
        moduleDetector.detectModules();
    }

    @Override
    protected void shutdown() {
        getLogger().at(Level.INFO).log("Coda Core shutting down...");
    }

    public ServiceRegistry getServiceRegistry() {
        return serviceRegistry;
    }

    public ModuleDetector getModuleDetector() {
        return moduleDetector;
    }
}