# Building Arcadia Patches

The Gradle wrapper compiles against a local NeoForge installation. Runtime integrations are optional, but **compiling the complete source requires the referenced mod JARs**. Gradle does not download the modpack.

## Prepare the classpath

1. Use a JDK with Java 21 support. The reference build uses JDK 25 and targets Java 21.
2. Launch a Minecraft 1.21.1 profile with NeoForge 21.1.268 once to populate the launcher libraries. The build expects the Modrinth App library layout, including the mapped Minecraft client and NeoForge client and universal JARs.
3. Copy [local.properties.example](../local.properties.example) to `local.properties`. Set `libraries` to the launcher's `meta/libraries` folder and `dragonMods` to the profile's `mods` folder. Use forward slashes and no enclosing quotes. Gradle properties `-Plibraries=...` and `-PdragonMods=...` override the file.
4. Provide one matching JAR for each entry below. Exact names and patterns are in [build.gradle](../build.gradle). Use `-PneoOriginsJar=...` to override the NeoOrigins file.

| Compile-time mods | Reference versions |
| --- | --- |
| NeoOrigins, Dragon Survival, Playable Dragons | 3.0.3, 2.0.78, 3.18.0 |
| Book of Dragons, Fauna Engine | 1.4.2, 1.3 |
| Immersive Portals Revamped, Open Parties and Claims | 2.10.8, 0.34.1 |
| Mental Magic, Modern Foundry (unofficial Tinkers' Construct port) | 1.0.1, 1.6.1 |
| Sophisticated Backpacks, Sophisticated Core | 3.26.28.2310, 1.5.55.2561 |

## Build and verify

Run `./gradlew build` on Linux or macOS and `.\gradlew.bat build` in Windows PowerShell. The first run may download Gradle. Once cached, add `--offline` to use local files only. The output is `build/libs/arcadia-patches-<version>.jar`.

If compilation reports missing packages, compare the local filenames with the include patterns in the build script. Keep launcher libraries and mod files out of Git.

The build runs checks for spawning, ladders, portal geometry, retry behavior, Aether conversion and mounted camera calculations. Run `./gradlew verifyOptionalMods` to check the mixin rules and resolve shared handler signatures without integration JARs. These checks do not start Minecraft or apply mixins to a running game.

## Before updating a mod

- Start a fresh profile with only NeoForge and Arcadia Patches. Verify startup, login and movement.
- Add the relevant integration and its dependencies. Test the behavior in [PATCHES.md](../PATCHES.md), then repeat with the full pack on both sides.
- Update the patch ID, scope and removal criteria alongside the source change. Classify every new mixin in `PatchRequirements`. Keep optional event subscribers behind matching registration checks.
