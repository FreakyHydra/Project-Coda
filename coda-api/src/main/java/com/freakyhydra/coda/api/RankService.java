package com.freakyhydra.coda.api;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RankService extends CodaService {
    List<RankInfo> getAllRanks();
    Optional<RankInfo> getRank(String rankId);
    RankInfo createRank(String id, String displayName);
    void deleteRank(String rankId);
    List<RankInfo> getPlayerRanks(UUID playerUuid);
    Optional<RankInfo> getPrimaryRank(UUID playerUuid);
    void setRank(UUID playerUuid, String rankId);
    void addRank(UUID playerUuid, String rankId);
    void removeRank(UUID playerUuid, String rankId);
    void addTemporaryRank(UUID playerUuid, String rankId, Instant expiry);
    void removeExpiredRanks();
    List<RankInfo> getInheritedRanks(String rankId);
    boolean wouldCreateCircularInheritance(String rankId, String parentId);
    boolean isValidRankId(String rankId);
}