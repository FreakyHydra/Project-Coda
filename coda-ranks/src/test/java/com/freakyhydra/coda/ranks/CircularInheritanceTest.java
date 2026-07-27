package com.freakyhydra.coda.ranks;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CircularInheritanceTest {

    @Test
    void simpleInheritanceNoLoop() {
        var ranks = new java.util.HashMap<String, RankData>();
        ranks.put("member", new RankData("member", "Member", "", "", "#AAA", 0, java.util.List.of(), java.util.List.of()));
        ranks.put("moderator", new RankData("moderator", "Moderator", "[MOD]", "", "#65D66E", 50, java.util.List.of("member"), java.util.List.of()));

        assertFalse(CircularInheritanceChecker.wouldCreateLoop(ranks, "moderator", "member"));
    }

    @Test
    void circularInheritanceDetected() {
        var ranks = new java.util.HashMap<String, RankData>();
        ranks.put("a", new RankData("a", "A", "", "", "", 0, java.util.List.of("b"), java.util.List.of()));
        ranks.put("b", new RankData("b", "B", "", "", "", 0, java.util.List.of("c"), java.util.List.of()));
        ranks.put("c", new RankData("c", "C", "", "", "", 0, java.util.List.of("a"), java.util.List.of()));

        assertTrue(CircularInheritanceChecker.wouldCreateLoop(ranks, "a", "b"));
    }

    @Test
    void selfInheritanceDetected() {
        var ranks = new java.util.HashMap<String, RankData>();
        ranks.put("a", new RankData("a", "A", "", "", "", 0, java.util.List.of(), java.util.List.of()));

        assertTrue(CircularInheritanceChecker.wouldCreateLoop(ranks, "a", "a"));
    }

    @Test
    void deepInheritanceNoLoop() {
        var ranks = new java.util.HashMap<String, RankData>();
        ranks.put("a", new RankData("a", "A", "", "", "", 0, java.util.List.of("b"), java.util.List.of()));
        ranks.put("b", new RankData("b", "B", "", "", "", 0, java.util.List.of("c"), java.util.List.of()));
        ranks.put("c", new RankData("c", "C", "", "", "", 0, java.util.List.of("d"), java.util.List.of()));
        ranks.put("d", new RankData("d", "D", "", "", "", 0, java.util.List.of(), java.util.List.of()));

        assertFalse(CircularInheritanceChecker.wouldCreateLoop(ranks, "a", "d"));
    }

    @Test
    void loopThroughMultipleLevels() {
        var ranks = new java.util.HashMap<String, RankData>();
        ranks.put("a", new RankData("a", "A", "", "", "", 0, java.util.List.of("b"), java.util.List.of()));
        ranks.put("b", new RankData("b", "B", "", "", "", 0, java.util.List.of("c"), java.util.List.of()));
        ranks.put("c", new RankData("c", "C", "", "", "", 0, java.util.List.of("a"), java.util.List.of()));

        assertTrue(CircularInheritanceChecker.wouldCreateLoop(ranks, "b", "c"));
    }

    @Test
    void addingNewParentNoLoop() {
        var ranks = new java.util.HashMap<String, RankData>();
        ranks.put("a", new RankData("a", "A", "", "", "", 0, java.util.List.of(), java.util.List.of()));
        ranks.put("b", new RankData("b", "B", "", "", "", 0, java.util.List.of(), java.util.List.of()));

        assertFalse(CircularInheritanceChecker.wouldCreateLoop(ranks, "a", "b"));
    }
}