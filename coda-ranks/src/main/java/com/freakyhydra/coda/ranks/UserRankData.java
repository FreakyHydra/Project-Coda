package com.freakyhydra.coda.ranks;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserRankData {
    private UUID playerUuid;
    private String primaryRank;
    private List<String> additionalRanks;

    public UserRankData() {
        this.additionalRanks = new ArrayList<>();
    }

    public UserRankData(UUID playerUuid, String primaryRank) {
        this();
        this.playerUuid = playerUuid;
        this.primaryRank = primaryRank;
    }

    public UUID getPlayerUuid() { return playerUuid; }
    public void setPlayerUuid(UUID playerUuid) { this.playerUuid = playerUuid; }
    public String getPrimaryRank() { return primaryRank; }
    public void setPrimaryRank(String primaryRank) { this.primaryRank = primaryRank; }
    public List<String> getAdditionalRanks() { return additionalRanks; }
    public void setAdditionalRanks(List<String> additionalRanks) { this.additionalRanks = new ArrayList<>(additionalRanks); }

    public List<String> getAllRanks() {
        List<String> all = new ArrayList<>();
        if (primaryRank != null) all.add(primaryRank);
        if (additionalRanks != null) all.addAll(additionalRanks);
        return all;
    }
}