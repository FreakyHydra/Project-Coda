# AGENTS.md

Guidelines for AI coding agents working on Project Coda.

## Project Identity

Project Coda is a **modular Hytale server-management plugin ecosystem**. Each major feature is a separate plugin that builds into its own JAR. Coda Core is the mandatory parent plugin that all other modules depend on.

## Hard Rules

1. **Never** invent Hytale API class names, events, or methods. Always verify against the actual `HytaleServer.jar` or official documentation first.
2. **Never** commit personal paths, credentials, or machine-specific configuration. Use `local.properties` (git-ignored) for local paths.
3. **Never** mark work complete merely because Gradle reports `BUILD SUCCESSFUL`. The plugins must also be structurally capable of loading together on the Hytale server.
4. **Always** compile and run tests before committing: `.\gradlew.bat clean build`
5. **Always** use Windows-compatible commands in documentation and scripts.
6. **Preserve** existing working code unless a change is justified and explained.

## Module Structure

```
coda/
├── coda-api/          # Public API library (compile-time only, no Hytale deps)
├── coda-core/         # Required runtime parent plugin (bundles coda-api)
├── coda-permissions/  # Permission management (requires coda-core)
├── coda-ranks/        # Rank management (requires coda-core + coda-permissions)
└── docs/              # Documentation
```

### Dependency Chain

```
coda-core (no Coda runtime deps)
└── coda-permissions (requires coda-core)
    └── coda-ranks (requires coda-core + coda-permissions)
```

## Classloader Architecture (Critical)

Hytale's `PluginClassLoader` resolves classes in this order:
1. Server classpath (HytaleServer.jar)
2. Own plugin JAR
3. Bridge (declared Dependencies → OptionalDependencies → all loaded plugins)

**Own JAR wins over the bridge.** This means:

- **Only coda-core bundles coda-api classes** in its JAR.
- **coda-permissions and coda-ranks must NOT embed coda-api** — they use `compileOnly` and get the shared copy from coda-core via the bridge classloader at runtime.
- If you embed API classes in multiple plugin JARs, each plugin gets its own `Class` object. `CodaAPI.getInstance()` in one plugin will NOT see the instance initialized by another plugin. This causes `IllegalStateException: CodaAPI has not been initialized` at runtime.

## Build System

- **Gradle Kotlin DSL** with the Foojay toolchain resolver for auto-provisioning JDK 25.
- **Java 25** required (matches Hytale server JDK).
- **Machine-specific paths** go in `local.properties` (git-ignored). Copy `local.properties.example` to `local.properties` and fill in your paths.
- **Root build** (`build.gradle.kts`) contains shared configuration and the `deployToServer` task.

### Key Gradle Tasks

```powershell
# Build all modules and run tests
.\gradlew.bat clean build

# Collect runtime plugin JARs into build/dist/
.\gradlew.bat distribute

# Deploy JARs to local server mods folder
.\gradlew.bat deployToServer
```

## Code Style

- Follow existing code style in the project.
- Keep modules independent — no direct access to another module's implementation classes.
- All cross-module communication goes through `coda-api` interfaces.
- Use `AtomicFileHelper` for all file writes.
- Validate all user input in commands.
- Log administrative changes via `AuditLogger`.

## Testing

- Unit tests must not require a running Hytale server.
- Use JUnit 5 (`@Test`, `@TempDir`, etc.).
- Run tests with: `.\gradlew.bat clean test`

## Documentation

- Update `README.md` for user-facing changes.
- Update `docs/architecture.md` for structural changes.
- Update `docs/roadmap.md` for feature planning.
- Update `AGENTS.md` (this file) for build or workflow changes.

## Hytale API Verification

Before using any Hytale API:

1. Check `HytaleServer.jar` for the class (extract with `jar tf` or use IntelliJ decompiler).
2. Check official/community documentation at `hytalemodding.dev` or `doctale.dev`.
3. If the API cannot be verified, isolate it behind an adapter and mark it clearly.

## Common Pitfalls

- **Don't** use `jakarta.annotation.Nonnull` — it's not on the Hytale classpath. Remove it or use a local annotation.
- **Don't** call `context.getArgs()` on `CommandContext` — this method may not exist. Use typed arguments via `withRequiredArg()` instead.
- **Don't** forget `.toString()` on `getManifest().getVersion()` — it returns `Semver`, not `String`.
- **Don't** reference `RankService.RankInfo` as a nested type — it's a top-level record in `coda-api`.