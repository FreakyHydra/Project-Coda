package com.freakyhydra.coda.permissions;

import com.freakyhydra.coda.api.PermissionNode;
import java.util.ArrayList;
import java.util.List;

public final class PermissionNodeValidator {

    private PermissionNodeValidator() {}

    public static List<String> validate(String... nodes) {
        List<String> errors = new ArrayList<>();
        for (String node : nodes) {
            if (node == null || node.isBlank()) {
                errors.add("Permission node cannot be null or empty");
            } else if (!PermissionNode.isValid(node)) {
                errors.add("Invalid permission node format: " + node);
            } else {
                try {
                    PermissionNode.parse(node);
                } catch (IllegalArgumentException e) {
                    errors.add(e.getMessage());
                }
            }
        }
        return errors;
    }

    public static boolean isValid(String node) {
        return PermissionNode.isValid(node);
    }
}