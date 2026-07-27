package com.freakyhydra.coda.ranks;

import java.time.Instant;
import java.util.UUID;

public class TemporaryRankData {
    private UUID playerUuid;
    private String rankId;
    private Instant expiry;
    private Instant assignedAt;

    public TemporaryRankData() {}

    public TemporaryRankData(UUID playerUuid, String rankId, Instant expiry) {
        this.playerUuid = playerUuid;
        this.rankId = rankId;
        this.expiry = expiry;
        this.assignedAt = Instant.now();
    }

    public UUID getPlayerUuid() { return playerUuid; }
    public void setPlayerUuid(UUID playerUuid) { this.playerUuid = playerUuid; }
    public String getRankId() { return rankId; }
    public void setRankId(String rankId) { this.rankId = rankId; }
    public Instant getExpiry() { return expiry; }
    public void setExpiry(Instant expiry) { this.expiry = expiry; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }

    public boolean isExpired() {
        return expiry != null && Instant.now().isAfter(expiry);
    }
}