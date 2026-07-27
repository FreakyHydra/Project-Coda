package com.freakyhydra.coda.api;

import java.util.Objects;
import java.util.regex.Pattern;

public record PermissionNode(
    String node,
    boolean isNegated,
    String description
) {
    private static final Pattern NODE_PATTERN = Pattern.compile("^[a-z][a-z0-9]*(\\.[a-z][a-z0-9]*)*(\\.[*])?$");
    private static final Pattern NEGATED_NODE_PATTERN = Pattern.compile("^-[a-z][a-z0-9]*(\\.[a-z][a-z0-9]*)*(\\.[*])?$");

    public PermissionNode {
        Objects.requireNonNull(node, "node must not be null");
        if (!isValid(node)) {
            throw new IllegalArgumentException("Invalid permission node: " + node);
        }
        if (description == null) {
            description = "";
        }
    }

    public static PermissionNode parse(String raw) {
        Objects.requireNonNull(raw, "raw must not be null");
        if (raw.startsWith("-")) {
            return new PermissionNode(raw.substring(1), true, "");
        }
        return new PermissionNode(raw, false, "");
    }

    public static boolean isValid(String raw) {
        if (raw == null) return false;
        return NODE_PATTERN.matcher(raw).matches() || NEGATED_NODE_PATTERN.matcher(raw).matches();
    }

    public String fullNode() {
        return isNegated ? "-" + node : node;
    }

    public boolean matches(String permissionNode) {
        if (this.node.equals(permissionNode)) return true;
        if (this.node.endsWith(".*")) {
            String prefix = this.node.substring(0, this.node.length() - 2);
            return permissionNode.equals(prefix) || permissionNode.startsWith(prefix + ".");
        }
        return false;
    }
}
