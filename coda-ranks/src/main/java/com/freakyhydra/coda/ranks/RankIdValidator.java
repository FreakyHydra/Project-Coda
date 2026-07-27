package com.freakyhydra.coda.ranks;

public final class RankIdValidator {

    private static final java.util.regex.Pattern PATTERN = java.util.regex.Pattern.compile("^[a-z][a-z0-9_-]*$");

    private RankIdValidator() {}

    public static boolean isValid(String rankId) {
        return rankId != null && PATTERN.matcher(rankId).matches();
    }

    public static void validate(String rankId) {
        if (!isValid(rankId)) {
            throw new IllegalArgumentException("Invalid rank ID: " + rankId + ". Must be lowercase alphanumeric with dashes/underscores.");
        }
    }
}