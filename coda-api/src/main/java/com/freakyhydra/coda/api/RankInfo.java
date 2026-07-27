package com.freakyhydra.coda.api;

import java.util.List;

public record RankInfo(
    String id,
    String displayName,
    String prefix,
    String suffix,
    String color,
    int weight,
    List<String> parents,
    List<String> permissions
) {
    public RankInfo {
        parents = List.copyOf(parents);
        permissions = List.copyOf(permissions);
    }

    public RankInfo withId(String id) {
        return new RankInfo(id, displayName, prefix, suffix, color, weight, parents, permissions);
    }
}