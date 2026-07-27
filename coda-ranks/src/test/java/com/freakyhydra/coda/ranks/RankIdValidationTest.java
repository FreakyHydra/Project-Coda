package com.freakyhydra.coda.ranks;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RankIdValidationTest {

    @Test
    void validLowercaseId() {
        assertTrue(RankIdValidator.isValid("moderator"));
    }

    @Test
    void validIdWithDashes() {
        assertTrue(RankIdValidator.isValid("super-mod"));
    }

    @Test
    void validIdWithUnderscores() {
        assertTrue(RankIdValidator.isValid("super_mod"));
    }

    @Test
    void validIdWithNumbers() {
        assertTrue(RankIdValidator.isValid("rank123"));
    }

    @Test
    void invalidUppercaseId() {
        assertFalse(RankIdValidator.isValid("Moderator"));
    }

    @Test
    void invalidEmptyId() {
        assertFalse(RankIdValidator.isValid(""));
    }

    @Test
    void invalidNullId() {
        assertFalse(RankIdValidator.isValid(null));
    }

    @Test
    void invalidIdWithSpaces() {
        assertFalse(RankIdValidator.isValid("mod rank"));
    }

    @Test
    void invalidIdWithSpecialChars() {
        assertFalse(RankIdValidator.isValid("mod@rank"));
    }

    @Test
    void validSingleChar() {
        assertTrue(RankIdValidator.isValid("a"));
    }

    @Test
    void validateThrowsOnInvalid() {
        assertThrows(IllegalArgumentException.class, () -> RankIdValidator.validate("Invalid"));
    }

    @Test
    void validatePassesOnValid() {
        assertDoesNotThrow(() -> RankIdValidator.validate("valid-rank_123"));
    }
}