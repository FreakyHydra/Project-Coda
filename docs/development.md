# Development Guide

## Prerequisites

- **Java 25 JDK** (auto-provisioned by Gradle via Foojay toolchain resolver)
- **Hytale Server** installed (for the `HytaleServer.jar` compile dependency)
- **Windows** with PowerShell 5.1+

## Initial Setup

1. Clone the repository
2. Copy the example local properties:
   ```powershell
   copy local.properties.example local.properties
   ```
3. Edit `local.properties` and set your local paths:
   - `hytaleServerJar` — path to your `HytaleServer.jar`
   - `serverModsPath` — path to your development server's `mods/` directory

4. Open the project in IntelliJ IDEA (open the `coda/` directory)

## Building

```powershell
# Full build with tests
.\gradlew.bat clean build

# Build without tests
.\gradlew.bat clean build -x test

# Run only tests
.\gradlew.bat clean test
```

## Deploying to Local Server

```powershell
.\gradlew.bat deployToServer
```

This copies `coda-core`, `coda-permissions`, and `coda-ranks` JARs to the `serverModsPath` directory configured in `local.properties`.

## Running the Server

1. Configure an IntelliJ run configuration:
   - **Main class**: `com.hypixel.hytale.Main`
   - **Classpath**: point to `HytaleServer.jar`
   - **Working directory**: your server directory (containing `HytaleServer.jar` and `mods/`)
   - **VM options**: `-XX:AOTCache=HytaleServer.aot.config` (optional, for AOT)

2. Run the configuration. The server will create `config.json`, `mods/`, and other directories on first start.

3. Check the console log for plugin loading messages:
   ```
   Enabled plugin com.freakyhydra:CodaCore
   Enabled plugin com.freakyhydra:CodaPermissions
   Enabled plugin com.freakyhydra:CodaRanks
   ```

## Project Structure

```
coda/
├── build.gradle.kts          # Root build config
├── settings.gradle.kts       # Project structure + toolchain resolver
├── gradle.properties         # Tracked properties (no local paths!)
├── local.properties          # Your local paths (git-ignored)
├── local.properties.example  # Template for local.properties
├── AGENTS.md                 # Agent guidelines
├── README.md                 # User documentation
├── LICENSE
├── docs/
│   ├── architecture.md       # Module architecture and classloader design
│   ├── development.md        # This file
│   ├── permissions.md        # Permission system documentation
│   ├── ranks.md              # Rank system documentation
│   └── roadmap.md            # Feature roadmap
├── coda-api/                 # Public API library
├── coda-core/                # Runtime parent plugin
├── coda-permissions/         # Permission management plugin
└── coda-ranks/               # Rank management plugin
```

## Debugging

### Plugin Not Loading

Check the server log for:
- `Failed to load manifest` — invalid `manifest.json` (check dependency format)
- `NoClassDefFoundError` — missing classes (check if coda-api is bundled correctly)
- `MissingPluginDependencyException` — required dependency not loaded

### Classloader Issues

If you see `ClassCastException` or `IllegalStateException: CodaAPI has not been initialized`:
- Verify that only `coda-core` bundles `coda-api` classes
- Check JAR contents: `jar tf coda-core-0.1.0.jar | findstr "coda/api"`
- Ensure other plugin JARs do NOT contain `com/freakyhydra/coda/api/` classes

### Build Issues

- **"Cannot find Java installation"** — Gradle should auto-provision JDK 25. If it fails, install JDK 25 manually.
- **"Missing required property"** — create `local.properties` from the example file.
- **Tests fail with NoClassDefFoundError** — ensure test dependencies include the required modules.

## Adding a New Module

1. Create the module directory: `coda-<name>/`
2. Add `include("coda-<name>")` to `settings.gradle.kts`
3. Create `coda-<name>/build.gradle.kts`:
   ```kotlin
   dependencies {
       compileOnly(files(rootProject.extra["hytaleServerJar"] as String))
       compileOnly(project(":coda-api"))
       compileOnly(project(":coda-core"))
   }
   tasks.named<Jar>("jar") {
       archiveBaseName.set("coda-<name>")
   }
   ```
4. Create `src/main/resources/manifest.json` with dependencies on `com.freakyhydra:CodaCore`
5. Create the plugin class extending `JavaPlugin`
6. Register services in `setup()` via `CodaAPI.getInstance().getServiceRegistry()`

## Code Style

- Follow existing patterns in the codebase
- Use `compileOnly` for Hytale API and Coda module dependencies
- Only `coda-core` uses `implementation` for `coda-api` (it bundles the API)
- Keep modules independent — communicate through `coda-api` interfaces only