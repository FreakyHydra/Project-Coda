package com.freakyhydra.coda.api;

import java.util.UUID;

public record Home(
    String name,
    UUID owner,
    String worldId,
    double x,
    double y,
    double z,
    float yaw,
    float pitch
) {
}
