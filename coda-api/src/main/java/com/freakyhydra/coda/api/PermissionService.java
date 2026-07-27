package com.freakyhydra.coda.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionService extends CodaService {
    boolean hasPermission(UUID playerUuid, String node);
    boolean hasPermission(UUID playerUuid, String node, boolean checkInherited);
    void setPermission(UUID playerUuid, String node, boolean allowed);
    void removePermission(UUID playerUuid, String node);
    List<String> getPermissions(UUID playerUuid);
    List<String> getEffectivePermissions(UUID playerUuid);
    void addGroupPermission(String group, String node, boolean allowed);
    void removeGroupPermission(String group, String node);
    List<String> getGroupPermissions(String group);
    boolean validatePermissionNode(String node);
    String getNodeDescription(String node);
}
