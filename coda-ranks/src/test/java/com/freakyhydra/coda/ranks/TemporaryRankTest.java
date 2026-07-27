package com.freakyhydra.coda.ranks;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TemporaryRankTest {

    @Test
    void notExpired() {
        TemporaryRankData data = new TemporaryRankData(UUID.randomUUID(), "moderator", Instant.now().plus(Duration.ofHours(1)));
        assertFalse(data.isExpired());
    }

    @Test
    void expired() {
        TemporaryRankData data = new TemporaryRankData(UUID.randomUUID(), "moderator", Instant.now().minus(Duration.ofHours(1)));
        assertTrue(data.isExpired());
    }

    @Test
    void nullExpiryNotExpired() {
        TemporaryRankData data = new TemporaryRankData();
        assertFalse(data.isExpired());
    }

    @Test
    void assignedAtIsSet() {
        TemporaryRankData data = new TemporaryRankData(UUID.randomUUID(), "test", Instant.now().plus(Duration.ofDays(1)));
        assertNotNull(data.getAssignedAt());
    }

    @Test
    void gettersAndSetters() {
        UUID uuid = UUID.randomUUID();
        Instant expiry = Instant.now().plus(Duration.ofHours(2));
        TemporaryRankData data = new TemporaryRankData(uuid, "vip", expiry);
        assertEquals(uuid, data.getPlayerUuid());
        assertEquals("vip", data.getRankId());
        assertEquals(expiry, data.getExpiry());
    }
}