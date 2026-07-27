package com.freakyhydra.coda.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerProfile {
    UUID getPlayerUuid();
    String getLastKnownName();
    List<String> getPermissions();
    boolean hasPermission(String node);
    List<String> getGroups();
}
