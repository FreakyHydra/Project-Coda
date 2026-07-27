# Architecture

## Overview

Coda is a modular Hytale server-plugin series built as a Gradle multi-project monorepo. Each feature is a separate plugin that builds into its own JAR. All plugins share common build configuration and a unified API.

## Module Structure

```
coda/
├── coda-api/          # Public API library (compile-time only, no Hytale deps)
├── coda-core/         # Required runtime parent plugin (bundles coda-api)
├── coda-permissions/  # Permission management (requires coda-core)
├── coda-ranks/        # Rank management (requires coda-core + coda-permissions)
└── docs/              # Documentation
```

## Dependency Model

```
coda-core (no Coda runtime deps)
└── coda-permissions (requires coda-core)
    └── coda-ranks (requires coda-core + coda-permissions)
```

## Classloader Architecture (Critical Design)

### Hytale PluginClassLoader Delegation Order

For normal plugins loaded from `mods/`:

```
1. Server classpath (HytaleServer.jar + JDK)
2. Own plugin JAR
3. Bridge classloader:
   a. Declared Dependencies (manifest.json)
   b. OptionalDependencies
   c. All other loaded plugins
```

**Key rule:** Own JAR is checked BEFORE the bridge. If a class exists in both your JAR and a dependency's JAR, your copy wins.

### The Problem We Solved

If coda-permissions embeds its own copy of `CodaAPI` in its JAR:

1. coda-core loads, initializes its `CodaAPI` instance
2. coda-permissions loads, its own `CodaAPI` class (different `Class` object)
3. `CodaAPI.getInstance()` in permissions → **different class**, not initialized → crash

### The Solution

**Only coda-core bundles coda-api classes** in its JAR. All other modules use `compileOnly`:

| Module | coda-api in JAR? | How it gets API classes |
|--------|-----------------|----------------------|
| coda-core | **Yes** (bundled) | Own JAR |
| coda-permissions | **No** | Bridge → coda-core |
| coda-ranks | **No** | Bridge → coda-core |

The bridge classloader resolves `CodaAPI` from coda-core's classloader. One `Class` object, one static instance, shared by all plugins.

### Gradle Configuration

```kotlin
// coda-core: bundles API
implementation(project(":coda-api"))
// + zipTree bundling in jar task

// coda-permissions, coda-ranks: compile-time only
compileOnly(project(":coda-api"))
compileOnly(project(":coda-core"))
// NO zipTree bundling
```

## API-First Design

All cross-module communication goes through `coda-api` interfaces:

- `CodaAPI` — singleton access point (initialized by coda-core)
- `ServiceRegistry` — service registration and lookup
- `PermissionService` — permission operations
- `RankService` — rank operations

No module accesses another module's implementation classes directly.

## Service Registration

Services are registered during plugin `setup()`:

```java
// coda-core setup():
CodaAPI.initialize(serviceRegistry);

// coda-permissions setup():
registry.register(PermissionService.class, permissionService);

// coda-ranks setup():
registry.register(RankService.class, rankService);
```

Other plugins access services via:

```java
PermissionService perms = CodaAPI.getInstance()
    .getServiceRegistry()
    .requireService(PermissionService.class);
```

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

### Backups

Backups are created before destructive operations (e.g., rank deletion).

## Plugin Manifests

Each plugin has a `manifest.json` in `src/main/resources/`:

```json
{
  "Group": "com.freakyhydra",
  "Name": "CodaPermissions",
  "Version": "0.1.0",
  "Main": "com.freakyhydra.coda.permissions.CodaPermissionsPlugin",
  "ServerVersion": "0.5.7",
  "Dependencies": {
    "com.freakyhydra:CodaCore": "0.1.0"
  },
  "OptionalDependencies": {}
}
```

**Dependency format:** `"Group:Name"` (with colon). Declaring a dependency ensures:
- Correct load order (dependencies load first)
- Bridge classloader gives dependency classes priority
- Hard failure if required dependency is missing

## Testing

Unit tests focus on logic that does not require a running Hytale server:

- Rank ID validation
- Permission node validation
- Circular inheritance detection
- Temporary rank expiry
- Atomic file operations

Tests use JUnit 5 and run without the Hytale SDK on the classpath.