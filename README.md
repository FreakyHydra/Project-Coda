# Coda

A modular Hytale server-plugin series. Coda is the friendly identity of the project - a companion-inspired server management ecosystem.

## Structure

```
coda/
├── coda-api/          # Stable public API library (compile-time only)
├── coda-core/         # Required runtime parent plugin
├── coda-permissions/  # Permission management plugin
├── coda-ranks/        # Rank management plugin
└── docs/              # Documentation
```

## Building

Requires Java 25 (matching the Hytale server JDK).

```powershell
.\gradlew.bat build
```

Built JARs appear in each module's `build/libs/` directory:
- `coda-api/build/libs/coda-api-0.1.0.jar`
- `coda-core/build/libs/coda-core-0.1.0.jar`
- `coda-permissions/build/libs/coda-permissions-0.1.0.jar`
- `coda-ranks/build/libs/coda-ranks-0.1.0.jar`

To collect all plugin JARs into one distribution folder:

```powershell
.\gradlew.bat distribute
```

## Installation

1. Build the project (see above)
2. Copy the desired module JARs to your Hytale server's `mods/` directory
3. `coda-core` is required by all other modules
4. Start the server

## Runtime Data

Configuration and data files are stored under `mods/Coda/`:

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

## Module Dependencies

| Module | Requires | Optional |
|--------|----------|----------|
| coda-core | *(none)* | *(none)* |
| coda-permissions | coda-core | *(none)* |
| coda-ranks | coda-core, coda-permissions | *(none)* |

## Documentation

- [Architecture](docs/architecture.md)
- [Permissions](docs/permissions.md)
- [Roadmap](docs/roadmap.md)

## License

See [LICENSE](LICENSE) file.