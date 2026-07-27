package com.freakyhydra.coda.api;

public record ModuleInfo(
    String id,
    String name,
    String version,
    String description,
    String[] authors,
    ModuleState state
) {
    public enum ModuleState {
        LOADING,
        ENABLED,
        DISABLED,
        ERROR
    }
}
