# Building Fossils and Archeology: Revival for NeoForge 1.21.1

This branch (`restoration/dev`) builds a NeoForge-only jar. The `fabric/` and `forge/` folders are dormant;
`gradle.properties` sets `enabled_platforms=neoforge`.

## Requirements

| Tool | Version | Notes |
|---|---|---|
| JDK | 21 | Tested with Homebrew `openjdk@21` (21.0.13). Gradle must run on Java 21. |
| Gradle | 8.14 | Use the wrapper (`./gradlew`). No global install is needed. |
| Network | First build only | Dependencies come from Maven repositories (NeoForge, Architectury, GeckoLib, Modrinth, Glitchfiend, JEI). Later builds use the Gradle cache. |

On macOS with Homebrew:

```sh
brew install openjdk@21
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
```

## Build

```sh
./gradlew :neoforge:build
```

Output: `neoforge/build/libs/fossil-neoforge-1.21.1-9.3.4.0.jar`. This is the jar to install. Ignore
`fossil-9.3.4.0-dev-shadow.jar`, an intermediate artefact.

`:neoforge:build` also runs `:neoforge:checkAccessTransformer`. It fails the build if an entry in
`common/src/main/resources/fossil.accesswidener` has no counterpart in
`neoforge/src/main/resources/META-INF/accesstransformer.cfg`. The widener only applies in the development
environment, while production NeoForge reads the transformer. A missing entry works in dev and then crashes a
real server (see BUG-012 in BUG_TRACKER.md).

### Known build output that is not an error

- Mixin annotation-processor warnings such as "Unable to locate obfuscation mapping" for the GeckoLib mixins
  and `ExplosionMixin`. They are recorded in `docs/baseline/build-warnings.txt`. NeoForge 1.21.1 runs Mojang
  names at runtime, so no refmap is needed.
- Deprecation warnings (`[removal]`) for Architectury networking, GeckoLib `applyRotations` and JEI
  `getBackground`.

### Repository note

The Ladysnake maven, which serves Cardinal Components for the dormant Fabric build, returns HTTP 502 for paths
it does not host. Its scope is restricted to its own groups in the root `build.gradle` so it cannot break
resolution of other dependencies (commit 45c151690).

## Install (client or server)

Put these jars in the `mods/` folder of a NeoForge 21.1.233 (or newer 21.1.x) instance:

| Mod | Version tested | Required |
|---|---|---|
| Fossils and Archeology: Revival | `fossil-neoforge-1.21.1-9.3.4.0.jar` (this build) | yes |
| Architectury API (NeoForge) | 13.0.8 | yes |
| GeckoLib (NeoForge 1.21.1) | 4.7.7 | yes |
| TerraBlender (NeoForge) | 1.21.1-4.1.0.8 | yes |
| MoreHitboxes (NeoForge) | 1.21.1-1.9.4-alpha | yes |
| JEI | 19.39.0.372 (19.42+ needs NeoForge 21.1.238+) | optional |

A dedicated server was installed with the NeoForge 21.1.233 installer (`--installServer`) and exactly the
required jars above. It was tested as described in TEST_MATRIX.md.

## Running the GameTests

The tests live in `neoforge/src/main/java/.../neoforge/tests` and run on the development server:

```sh
JAVA_TOOL_OPTIONS="-Dneoforge.enabledGameTestNamespaces=fossil" ./gradlew :neoforge:runServer
```

Then, from the server console or RCON:

```
/test runall                 # every test (63 tests in 15 batches)
/test run <name>             # one test, e.g. /test run allblockentitiesaccepttheirblocks
```

Test names are the lowercase method name for `@GameTest` methods (for example `restoredcraftingrecipesload`)
and the given name for generated tests (for example `combattests.attacks_player_tyrannosaurus`,
`leaves_stay_palm_1`). Failures are logged by `LogTestReporter` as `<name> failed at ...`; passes are not
logged. A run with no `failed` line and no `ERROR` line has passed.

NeoForge 21.1 does not register GameTests in a production install (`GameTestHooks.isGametestEnabled()`
returns false when `FMLLoader.isProduction()`). The test classes ship in the jar but stay inert there.
Production installs were tested with RCON-driven scenarios instead (TEST_MATRIX.md).

## Source and licensing

- Code: MIT (see `LICENSE`).
- Assets (textures, models, animations, sounds): All Rights Reserved by the Fossils and Archeology team. This
  build bundles them unchanged from upstream. Do not distribute the jar publicly without the asset owners'
  permission.
- Nothing in this branch has been pushed or published.
