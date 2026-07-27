package com.freakyhydra.coda.permissions;

import com.freakyhydra.coda.api.PermissionService;
import com.freakyhydra.coda.api.CodaAPI;
import com.freakyhydra.coda.api.ServiceRegistry;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import java.util.logging.Level;

public class CodaPermissionsPlugin extends JavaPlugin {

    private PermissionServiceImpl permissionService;

    public CodaPermissionsPlugin(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        getLogger().at(Level.INFO).log("Coda Permissions setting up...");

        this.permissionService = new PermissionServiceImpl(this);

        ServiceRegistry registry = CodaAPI.getInstance().getServiceRegistry();
        registry.register(PermissionService.class, permissionService);

        getCommandRegistry().registerCommand(new PermissionsCommand(this));
    }

    @Override
    protected void start() {
        getLogger().at(Level.INFO).log("Coda Permissions v" + getManifest().getVersion().toString() + " started!");
        getLogger().at(Level.INFO).log("Coda registered permission service. Use /codaperm for management.");
    }

    @Override
    protected void shutdown() {
        getLogger().at(Level.INFO).log("Coda Permissions shutting down...");
    }

    public PermissionServiceImpl getPermissionService() {
        return permissionService;
    }
}