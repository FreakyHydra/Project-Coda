package com.freakyhydra.coda.api;

public record ApiVersion(int major, int minor, int patch) {
    public static final ApiVersion CURRENT = new ApiVersion(0, 1, 0);

    public String toSemver() {
        return major + "." + minor + "." + patch;
    }

    public boolean isCompatibleWith(ApiVersion other) {
        return this.major == other.major;
    }

    @Override
    public String toString() {
        return "v" + toSemver();
    }
}
