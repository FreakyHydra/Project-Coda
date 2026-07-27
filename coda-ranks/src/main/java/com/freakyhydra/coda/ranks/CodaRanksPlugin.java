package com.freakyhydra.coda.ranks;

import com.freakyhydra.coda.api.CodaAPI;
import com.freakyhydra.coda.api.RankService;
import com.freakyhydra.coda.api.ServiceRegistry;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import java.util.logging.Level;

public class CodaRanksPlugin extends JavaPlugin {

    private RankManager rankManager;
    private UserRankManager userRankManager;
    private RankServiceImpl rankService;

    public CodaRanksPlugin(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        getLogger().at(Level.INFO).log("Coda Ranks setting up...");

        this.rankManager = new RankManager(this);
        this.userRankManager = new UserRankManager(this, rankManager);
        this.rankService = new RankServiceImpl(this, rankManager, userRankManager);

        ServiceRegistry registry = CodaAPI.getInstance().getServiceRegistry();
        registry.register(RankService.class, rankService);

        getCommandRegistry().registerCommand(new RankCommand(this));
    }

    @Override
    protected void start() {
        getLogger().at(Level.INFO).log("Coda Ranks v" + getManifest().getVersion().toString() + " started!");
        rankManager.loadRanks();
        userRankManager.loadUsers();
        rankService.removeExpiredRanks();
    }

    @Override
    protected void shutdown() {
        getLogger().at(Level.INFO).log("Coda Ranks shutting down...");
        rankManager.saveRanks();
        userRankManager.saveUsers();
    }

    public RankManager getRankManager() {
        return rankManager;
    }

    public UserRankManager getUserRankManager() {
        return userRankManager;
    }
}