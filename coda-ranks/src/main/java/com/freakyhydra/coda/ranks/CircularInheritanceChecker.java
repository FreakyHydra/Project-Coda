package com.freakyhydra.coda.ranks;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class CircularInheritanceChecker {

    private CircularInheritanceChecker() {}

    public static boolean wouldCreateLoop(Map<String, RankData> allRanks, String rankId, String newParentId) {
        Set<String> visited = new HashSet<>();
        visited.add(rankId);
        return hasLoop(allRanks, newParentId, visited);
    }

    private static boolean hasLoop(Map<String, RankData> allRanks, String currentId, Set<String> visited) {
        if (visited.contains(currentId)) {
            return true;
        }
        visited.add(currentId);

        RankData data = allRanks.get(currentId);
        if (data == null) {
            return false;
        }

        for (String parentId : data.getParents()) {
            if (hasLoop(allRanks, parentId, visited)) {
                return true;
            }
        }
        return false;
    }
}