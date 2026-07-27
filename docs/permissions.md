# Permissions

## Overview

Coda Permissions provides a friendly abstraction over Hytale's native permission system. It does not replace the built-in permission engine - it wraps it with additional features like descriptions, discovery, and audit logging.

## Permission Node Format

Permission nodes follow dot-notation: `category.subcategory.action`

### Rules

- Must start with a lowercase letter
- Can contain lowercase letters, digits, dots, dashes, underscores
- Can end with `.*` for wildcard matching
- Can be negated by prefixing with `-`
- No spaces, no consecutive dots, no leading/trailing dots

### Valid Examples

```
coda.command.coda
coda.permissions.view
coda.admin.*
-coda.ranks.delete
```

### Invalid Examples

```
Coda.Command       # uppercase
coda..command      # double dot
coda.command.      # trailing dot
.coda.command      # leading dot
coda command       # space
```

## Node Registry

All known Coda permission nodes with descriptions:

| Node | Description |
|------|-------------|
| `coda.command.coda` | Access to `/coda` command |
| `coda.command.coda.reload` | Access to `/coda reload` |
| `coda.permissions.view` | View permissions |
| `coda.permissions.modify` | Modify permissions |
| `coda.permissions.admin` | Administrative permission control |
| `coda.admin.*` | All Coda administrative permissions |

## API Usage

```java
PermissionService perms = CodaAPI.getInstance()
    .getServiceRegistry()
    .requireService(PermissionService.class);

// Check permission
boolean canKick = perms.hasPermission(playerUuid, "coda.moderation.kick");

// Set permission
perms.setPermission(playerUuid, "coda.chat.color", true);

// Deny permission (explicit deny overrides wildcards)
perms.setPermission(playerUuid, "coda.ranks.delete", false);

// Remove permission
perms.removePermission(playerUuid, "coda.chat.color");
```

## Wildcard Behavior

Wildcards use `*` at the end of a node:

- `coda.admin.*` matches `coda.admin.anything`, `coda.admin`, `coda.admin.sub.action`
- Exact nodes take precedence over wildcards
- Negated nodes (`-node`) take precedence over everything

Evaluation order:
1. Exact match (`node == "coda.admin.modify"`)
2. Negated match (`node == "-coda.admin.modify"` → return false)
3. Negated wildcard (`node == "-coda.admin.*"` → return false)
4. Wildcard match (`node == "coda.admin.*"` → return true)

## Group Permissions

Groups are managed separately from user permissions:

```java
perms.addGroupPermission("moderators", "coda.moderation.kick", true);
perms.removeGroupPermission("moderators", "coda.moderation.kick");
List<String> groupPerms = perms.getGroupPermissions("moderators");
```

Group permissions are resolved when checking `hasPermission()` with inheritance enabled.