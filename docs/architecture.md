# Architecture

## Overview

Coda is a modular Hytale server-plugin series built as a Gradle multi-project monorepo. Each feature is a separate plugin that builds into its own JAR. All plugins share common build configuration and a unified API.

## Module Structure

```
coda/
├── coda-api/          # Public API library (no Hytale dependencies)
├── coda-core/         # Required runtime parent plugin
├── coda-permissions/  # Permission management
├── coda-ranks/        # Rank management
└── docs/              # Documentation
```

## Dependency Model

```
                    ┌─────────────┐
                    │  coda-api   │  (compile-time library)
                    │  (library)  │
                    └──────┬──────┘
                           │
              ┌────────────┼────────────┐
              │            │            │
              ▼            ▼            ▼
        ┌──────────┐ ┌──────────┐ ┌──────────┐
        │coda-core │ │coda-perm-│ │coda-ranks│
        │ (plugin) │ │issions   │ │ (plugin) │
        │          │ │ (plugin) │ │          │
        └──────────┘ └────┬─────┘ └────┬─────┘
                          │            │
                          └─────┬──────┘
                                │
                     (ranks requires permissions)
```

## Packaging Strategy

- **coda-api**: Builds a plain library JAR. Not installed on the server. Used only at compile time by other modules.
- **coda-core**: Plugin JAR installed in `mods/`. Required by all other modules. Exposes the Coda API implementation.
- **coda-permissions**: Plugin JAR installed in `mods/`. Depends on `coda-core` at runtime.
- **coda-ranks**: Plugin JAR installed in `mods/`. Depends on `coda-core` and `coda-permissions` at runtime.

Each plugin JAR is self-contained and does not include copies of `coda-api` classes. The Hytale plugin loader resolves cross-plugin dependencies at runtime.

## API-First Design

All cross-module communication goes through `coda-api` interfaces:

- `CodaAPI` - singleton access point
- `ServiceRegistry` - service registration and lookup
- `PermissionService` - permission operations
- `RankService` - rank operations

No module accesses another module's implementation classes directly. This keeps modules replaceable and testable.

## Data Storage

Runtime data is stored as human-readable JSON under `mods/Coda/`:

```
mods/
└── Coda/
    ├── core/
    │   └── config.json
    ├── permissions/
    │   └── config.json
    ├── ranks/
    │   ├── ranks.json
    │   ├── users.json
    │   └── temporary-ranks.json
    ├── audit/
    └── backups/
```

### Atomic Writes

All file writes go through `AtomicFileHelper`:
1. Write to a temporary file (`.tmp`)
2. Atomically move the temp file over the target
3. Delete temp file on failure

This prevents data corruption from partial writes.

### Backups

Backups are created before destructive operations (e.g., rank deletion).

## Service Registration

Services are registered during plugin `setup()`:

```java
// In coda-core setup():
CodaAPI.initialize(serviceRegistry);

// In coda-permissions setup():
registry.register(PermissionService.class, permissionService);

// In coda-ranks setup():
registry.register(RankService.class, rankService);
```

Other plugins access services via:

```java
PermissionService perms = CodaAPI.getInstance()
    .getServiceRegistry()
    .requireService(PermissionService.class);
```

## Event System

Custom Coda events implement `CodaEvent` interface for cross-module communication. Events are fired through the service layer.

## Testing

Unit tests focus on logic that does not require a running Hytale server:

- Rank ID validation
- Permission node validation
- Circular inheritance detection
- Temporary rank expiry
- Atomic file operations

Tests use JUnit 5 and run without the Hytale SDK on the classpath.