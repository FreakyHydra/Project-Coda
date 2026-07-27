package com.freakyhydra.coda.ranks;

import com.freakyhydra.coda.api.RankInfo;
import com.freakyhydra.coda.api.RankService;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class RankServiceImpl implements RankService {

    private final CodaRanksPlugin plugin;
    private final RankManager rankManager;
    private final UserRankManager userRankManager;

    public RankServiceImpl(CodaRanksPlugin plugin, RankManager rankManager, UserRankManager userRankManager) {
        this.plugin = plugin;
        this.rankManager = rankManager;
        this.userRankManager = userRankManager;
    }

    @Override
    public String getServiceName() {
        return "RankService";
    }

    @Override
    public List<RankInfo> getAllRanks() {
        return rankManager.getAllRanks();
    }

    @Override
    public Optional<RankInfo> getRank(String rankId) {
        return rankManager.getRank(rankId);
    }

    @Override
    public RankInfo createRank(String id, String displayName) {
        return rankManager.createRank(id, displayName);
    }

    @Override
    public void deleteRank(String rankId) {
        rankManager.deleteRank(rankId);
    }

    @Override
    public List<RankInfo> getPlayerRanks(UUID playerUuid) {
        List<RankInfo> result = new ArrayList<>();
        for (String rankId : userRankManager.getPlayerRanks(playerUuid)) {
            rankManager.getRank(rankId).ifPresent(result::add);
        }
        return result;
    }

    @Override
    public Optional<RankInfo> getPrimaryRank(UUID playerUuid) {
        return userRankManager.getPrimaryRank(playerUuid)
            .flatMap(rankManager::getRank);
    }

    @Override
    public void setRank(UUID playerUuid, String rankId) {
        userRankManager.setRank(playerUuid, rankId);
    }

    @Override
    public void addRank(UUID playerUuid, String rankId) {
        userRankManager.addRank(playerUuid, rankId);
    }

    @Override
    public void removeRank(UUID playerUuid, String rankId) {
        userRankManager.removeRank(playerUuid, rankId);
    }

    @Override
    public void addTemporaryRank(UUID playerUuid, String rankId, Instant expiry) {
        userRankManager.addTemporaryRank(playerUuid, rankId, expiry);
    }

    @Override
    public void removeExpiredRanks() {
        userRankManager.removeExpiredRanks();
    }

    @Override
    public List<RankInfo> getInheritedRanks(String rankId) {
        return rankManager.getInheritedRanks(rankId);
    }

    @Override
    public boolean wouldCreateCircularInheritance(String rankId, String parentId) {
        return CircularInheritanceChecker.wouldCreateLoop(rankManager.getRanks(), rankId, parentId);
    }

    @Override
    public boolean isValidRankId(String rankId) {
        return rankManager.isValidRankId(rankId);
    }
}