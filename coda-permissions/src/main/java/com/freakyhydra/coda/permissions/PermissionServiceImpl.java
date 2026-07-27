package com.freakyhydra.coda.permissions;

import com.freakyhydra.coda.api.PermissionService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class PermissionServiceImpl implements PermissionService {

    private final CodaPermissionsPlugin plugin;
    private final Map<UUID, List<String>> userPermissions = new ConcurrentHashMap<>();
    private final Map<String, List<String>> groupPermissions = new ConcurrentHashMap<>();
    private final Map<String, String> nodeDescriptions = new ConcurrentHashMap<>();

    public PermissionServiceImpl(CodaPermissionsPlugin plugin) {
        this.plugin = plugin;
        registerDefaultNodes();
    }

    private void registerDefaultNodes() {
        nodeDescriptions.put("coda.command.coda", "Access to /coda command");
        nodeDescriptions.put("coda.command.coda.reload", "Access to /coda reload");
        nodeDescriptions.put("coda.permissions.view", "View permissions");
        nodeDescriptions.put("coda.permissions.modify", "Modify permissions");
        nodeDescriptions.put("coda.permissions.admin", "Administrative permission control");
        nodeDescriptions.put("coda.admin.*", "All Coda administrative permissions");
    }

    @Override
    public String getServiceName() {
        return "PermissionService";
    }

    @Override
    public boolean hasPermission(UUID playerUuid, String node) {
        return hasPermission(playerUuid, node, true);
    }

    @Override
    public boolean hasPermission(UUID playerUuid, String node, boolean checkInherited) {
        List<String> perms = userPermissions.get(playerUuid);
        if (perms == null) return false;
        return checkPermissionList(perms, node);
    }

    private boolean checkPermissionList(List<String> permissions, String node) {
        boolean matched = false;
        for (String perm : permissions) {
            if (perm.equals(node)) {
                matched = true;
            } else if (perm.equals("-" + node)) {
                return false;
            } else if (perm.endsWith(".*")) {
                String prefix = perm.substring(0, perm.length() - 2);
                if (prefix.isEmpty() || node.startsWith(prefix + ".") || node.equals(prefix)) {
                    matched = true;
                }
            } else if (perm.startsWith("-") && perm.endsWith(".*")) {
                String prefix = perm.substring(1, perm.length() - 2);
                if (prefix.isEmpty() || node.startsWith(prefix + ".") || node.equals(prefix)) {
                    return false;
                }
            }
        }
        return matched;
    }

    @Override
    public void setPermission(UUID playerUuid, String node, boolean allowed) {
        List<String> perms = userPermissions.computeIfAbsent(playerUuid, k -> Collections.synchronizedList(new ArrayList<>()));
        String entry = allowed ? node : "-" + node;
        perms.remove(node);
        perms.remove("-" + node);
        perms.add(entry);
        plugin.getLogger().at(Level.INFO).log("Permission " + entry + " set for " + playerUuid);
    }

    @Override
    public void removePermission(UUID playerUuid, String node) {
        List<String> perms = userPermissions.get(playerUuid);
        if (perms != null) {
            perms.remove(node);
            perms.remove("-" + node);
        }
    }

    @Override
    public List<String> getPermissions(UUID playerUuid) {
        List<String> perms = userPermissions.get(playerUuid);
        return perms == null ? List.of() : List.copyOf(perms);
    }

    @Override
    public List<String> getEffectivePermissions(UUID playerUuid) {
        return getPermissions(playerUuid);
    }

    @Override
    public void addGroupPermission(String group, String node, boolean allowed) {
        List<String> perms = groupPermissions.computeIfAbsent(group, k -> Collections.synchronizedList(new ArrayList<>()));
        String entry = allowed ? node : "-" + node;
        perms.remove(node);
        perms.remove("-" + node);
        perms.add(entry);
    }

    @Override
    public void removeGroupPermission(String group, String node) {
        List<String> perms = groupPermissions.get(group);
        if (perms != null) {
            perms.remove(node);
            perms.remove("-" + node);
        }
    }

    @Override
    public List<String> getGroupPermissions(String group) {
        List<String> perms = groupPermissions.get(group);
        return perms == null ? List.of() : List.copyOf(perms);
    }

    @Override
    public boolean validatePermissionNode(String node) {
        return com.freakyhydra.coda.api.PermissionNode.isValid(node);
    }

    @Override
    public String getNodeDescription(String node) {
        return nodeDescriptions.getOrDefault(node, "No description available");
    }
}