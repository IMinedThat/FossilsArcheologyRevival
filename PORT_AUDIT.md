# Audit of the unofficial NeoForge 1.21.1 port

Subject: BM-Velvet's unofficial port, preserved as tag `unofficial-port-original` (branch
`unofficial-port-reference`), compared with upstream `b400cf242` (tag `upstream-base-b400cf242`). The status
column gives the state on `restoration/dev`; bug IDs refer to BUG_TRACKER.md.

## 1. Build and packaging

| Finding | Status |
|---|---|
| Builds with JDK 21 / Gradle 8.14 / Architectury Loom 1.10 / NeoForge 21.1.233. NeoForge-only (`enabled_platforms=neoforge`). | OK |
| Ladysnake maven (Fabric-only dependency) returned HTTP 502 for foreign paths and could break dependency resolution | Fixed: repository scoped (45c151690) |
| Baseline compiler and mixin warnings recorded | `docs/baseline/build-warnings.txt` |
| Access widener applies in dev only. The shipped jar uses a hand-written `accesstransformer.cfg` that must mirror it, with nothing enforcing that. A comment in `neoforge/build.gradle` wrongly said loom converts it. | Fixed: build check plus corrected comment (BUG-012) |
| GameTests, the JEI plugin and all `compat/**` excluded from compilation | GameTests and JEI restored; other compat open (LIM-005) |
| MoreHitboxes' own mixin config is not declared by MoreHitboxes for NeoForge | Fixed (BUG-001) |
| Release jar contains no dev-only code | Verified by jar listing |

## 2. The reported combat bug

"Creatures detect and chase players or mobs but cannot attack or deal damage."

Root cause (BUG-001): MoreHitboxes 1.21.1-1.9.4-alpha declares no `[[mixins]]` entry. NeoForge 1.21 loads
mixin configs only from that entry, so none of MoreHitboxes' mixins applied. Its `Entity#setBoundingBox` hook
is what keeps a mob's attack bounds next to the mob. Without it, the bounds stayed where they were created
(around the world origin), so `Util.canReachPrey` (attack bounds intersect target, plus line of sight) was never
true. Target selection and pathing were unaffected, which is why creatures chased but never hit. The only
predator that still did damage was the velociraptor, because its leap attack uses a separate damage path.

The fix declares the config from Fossils' own `neoforge.mods.toml`. It was verified at three levels: a scripted
dev comparison, 20 combat GameTests, and an A/B on a production install (TEST_MATRIX.md).

## 3. Mixins

| Mixin | Finding | Status |
|---|---|---|
| `ChunkStatusMixin` | Targets Fabric intermediary `method_39464` with `require = 0`. Matches nothing on NeoForge 1.21.1, so it was silently inert. | Fixed (BUG-016) |
| `AnimationControllerMixin`, `AnimationProcessorMixin` | GeckoLib 4.7 moved the targets; `require = 0` makes them no-ops. Additive animation blending is off. | Limitation (LIM-003) |
| `TitleScreenMixin` | 1.21 removed the call site; `require = 0`; custom panorama off | Limitation (LIM-004) |
| `WalkNodeEvaluatorMixin` | `isBurningBlock` removed in 1.21; re-done via `getPathTypeFromState` with an unverified TODO | Verified (BUG-018) |
| `ExplosionMixin` | Annotation-processor warning only. The target `ObjectArrayList.addAll` exists in 1.21.1 `Explosion.explode`, and `defaultRequire = 1` would fail loudly otherwise. | OK |
| All other common and NeoForge mixins | `defaultRequire = 1`; they load without errors in DEV and PROD | OK |
| Forge-only `EnergyContainerBlockEntityMixin`, `MachineContainerBlockEntityMixin` | Replaced by `RegisterCapabilitiesEvent` providers | Equivalent; hopper GameTests pass |
| Forge-only `PickupHandlerMixin` (Carry On) | Not ported | LIM-005 |

## 4. Gameplay behaviour lost in the 1.20 → 1.21 API migration

| Area | Finding | Status |
|---|---|---|
| `MobType` → tags | Aquatic creatures missing from `#aquatic`; Meganeura breathing inverted | Fixed (BUG-002) |
| Javelin | Pierce level and Punch dropped | Fixed (BUG-008, BUG-012) |
| Javelin | Stack size 16 → 1 (durability items cannot stack in 1.21) | Limitation (LIM-001) |
| Riding | `getMyRidingOffset` removed; riders 0.35 too high; Quagga seat | Fixed (BUG-009); visual check pending |
| Leash | `canBeLeashed(Player)` lost its player; anyone could leash tamed creatures | Fixed (BUG-010) |
| Sleeping | `getTargetPose` never returns `SLEEPING`, so the sleeping hitbox was never used | Fixed (BUG-011) |
| Taming | `reassessTameGoals` was no longer an override; it was called manually only in `hurt()` | Fixed (BUG-022) |
| Spawn data | `finalizeSpawn` lost its NBT argument; NBT variant condition has no source | Limitation (LIM-002) |
| Villager trades | `isTreasureOnly` removed; TODO left | Fixed (BUG-017) |
| Spawn placements | Sentry piglin unregistered | Fixed (BUG-005) |
| Block entities | 1.21 type validation rejects the comfy bed's vanilla bed block entity | Fixed (BUG-015) |
| Item serialisation | 1.21 `ItemStack.save` throws on empty stacks (culture vat fuel) | Fixed (BUG-014); no other `ItemStack.save` call sites |

## 5. Content compared with upstream

| Check | Result |
|---|---|
| Assets (textures, models, animations, sounds, lang, dinopedia) | No upstream asset missing from the port |
| Recipes | 438 recipe advancements present (paths renamed for 1.21). Culture vat, feeder and bio goo crafting recipes were missing and are restored (BUG-006). |
| Item tags | `c:` tags needed by the restored recipes added (slime balls, eggs, raw/cooked fish) |
| Biome modifiers | Present under `neoforge/biome_modifier` |
| Loot tables | Tables missing from the port were empty upstream (no drop changes). `analyzer/scute` → `turtle_scute` and `fluids/tar` → `fluid/tar` are renames. |
| Structures and template pools | All upstream structures locate and place (PROD). `tar_site/tent_options` is missing upstream too (UP-001). |
| Dimensions | `ModDimensionsImpl` replaced by data; both dimensions generate after BUG-015 and BUG-016 |
| Event handlers | All upstream Forge event handlers mapped to NeoForge or Architectury events |
| Persistent attachments | `first_hatch` attachment copies on death, as the Forge capability did |
| Compat data | Create crushing recipes (7) and Prehistoric Fauna tags not present (LIM-005) |

## 6. Bugs found only by testing on a production install

These were invisible in the development environment, which is why a real NeoForge server install with only the
release jar was added to the test process:

- BUG-012: access widener entries missing from the access transformer, which crashed the server.
- BUG-013: thrown bird egg loaded from disk (upstream bug), which crashed the server.
- BUG-015: comfy bed block entity validation. It crashed chunk generation in the Anu lair and hung shutdown.
- BUG-016: inert `ChunkStatusMixin`.

## 7. Remaining risk

- Client-side behaviour (rendering, animations, GUIs, JEI, rider positions) has not been run. See the manual
  procedures M-01 to M-08 in TEST_MATRIX.md.
- Multiplayer synchronisation has not been tested with real clients (M-07).
- Optional integrations are absent (LIM-005).
