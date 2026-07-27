package com.freakyhydra.coda.homes;

import com.freakyhydra.coda.api.CodaAPI;
import com.freakyhydra.coda.api.HomeService;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import java.util.logging.Level;

public class CodaHomesPlugin extends JavaPlugin {

    private HomeManager homeManager;
    private HomeServiceImpl homeService;

    public CodaHomesPlugin(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        getLogger().at(Level.INFO).log("Coda Homes setting up...");

        this.homeManager = new HomeManager(this);
        this.homeService = new HomeServiceImpl(this, homeManager);

        CodaAPI.getInstance().getServiceRegistry().register(HomeService.class, homeService);

        getCommandRegistry().registerCommand(new HomeCommand(this));
        getCommandRegistry().registerCommand(new SetHomeCommand(this));
        getCommandRegistry().registerCommand(new DelHomeCommand(this));
    }

    @Override
    protected void start() {
        getLogger().at(Level.INFO).log("Coda Homes v" + getManifest().getVersion().toString() + " started!");
        homeManager.load();
    }

    @Override
    protected void shutdown() {
        getLogger().at(Level.INFO).log("Coda Homes shutting down...");
        homeManager.save();
    }

    public HomeManager getHomeManager() {
        return homeManager;
    }

    public HomeServiceImpl getHomeService() {
        return homeService;
    }
}
