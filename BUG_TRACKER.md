# Bug tracker: NeoForge 1.21.1 port

Severity:
- **Critical:** crash, data loss, or a core feature unusable.
- **High:** a major feature broken.
- **Medium:** behaviour differs from upstream.
- **Low:** cosmetic, edge case, or command-only.

Status:
- **Fixed:** verified at runtime; see each entry's evidence.
- **Open:** not fixed.
- **Limitation:** cannot be preserved as-is on 1.21.1, or would need client verification.
- **Upstream:** the same in upstream; left as-is to stay faithful.

"Upstream" means TeamFossilsArcheology/FossilsArcheologyRevival at `b400cf242` (1.20.1), plus the later
fixes on `1.18.2-architectury` listed in UPSTREAM_SYNC.md.

## Fixed

| ID | Sev. | Bug | Root cause | Fix (commit) | Evidence |
|---|---|---|---|---|---|
| BUG-001 | Critical | Creatures detect and chase targets but never attack or deal damage | MoreHitboxes 1.21.1-1.9.4-alpha ships `morehitboxes.mixins.json` but does not declare it in its `neoforge.mods.toml`, so NeoForge never applies it. Attack bounds are never recomputed and stay near the world origin, so `Util.canReachPrey` never succeeds. | Declare the config under `[[mixins]]` in Fossils' `neoforge.mods.toml` (371491948) | Dev: 0/10 → 10/10 predators dealt damage. GameTests: 16/17 combat tests fail without the fix, 17/17 pass with it (4 runs). Production install: 5/6 predators never touch a pig in 40 s without it; 6/6 kill within 15 s with it. |
| BUG-002 | Medium | Aquatic creatures lost the Impaling bonus; adult Meganeura could not drown | 1.21 replaced `MobType` with tags; fossil swimmers were not added to `#minecraft:aquatic`, and Meganeura was put in `#can_breathe_under_water` (upstream: only babies breathe underwater) | Tags fixed; baby nymphs keep air via `decreaseAirSupply` (4ff6b80ca) | Mosasaurus matches `#aquatic`. Submerged 8 s: adult Meganeura 140/300 air, baby 300/300. |
| BUG-003 | High | Upstream GameTests not built; one template broken | Tests were excluded from the build. Upstream `worktable.nbt` contained an analyzer block. | Ported to NeoForge; NBT fixed (05d6d4394) | 63/63 pass (see TEST_MATRIX.md) |
| BUG-004 | Critical | Gallimimus flocks can crash the server (leader cycle) | Upstream bug, fixed upstream after the port's base | Ported upstream fix (94b8f31c3) | Smoke test with 5 gallimimus, no exception |
| BUG-005 | Low | Startup error: `fossil:sentry_piglin` has a spawn entry but no spawn placement | 1.21 requires `RegisterSpawnPlacementsEvent` registration | Registered with vanilla's effective defaults (f6bb4cb8e) | Error gone from startup log |
| BUG-006 | High | Culture vat, feeder and bio goo recipes missing | Upstream kept them in the Forge/Fabric source sets, which the port dropped | Restored with `c:` tags (847ebc15e) | GameTest `restoredcraftingrecipesload`; A/B: "Recipe fossil:culture_vat is not loaded" without it |
| BUG-007 | Medium | JEI integration missing | Excluded from compilation | Ported to JEI 19 (854917a88) | Compiles; server boots with JEI. **UI not verified (no display).** |
| BUG-008 | Medium | Javelins stopped at the first mob; Punch did nothing | 1.21 made `setPierceLevel` private and removed `setKnockback` | Access widener plus `doKnockback` override (6637d2040) | GameTests `javelinpierces` and `javelinpunchknockback`: fail without the fix, pass with it |
| BUG-009 | Medium | Riders sat 0.35 blocks too high on every rideable creature | 1.21 removed `getMyRidingOffset` | `Prehistoric.ridingOffset`, leaping attachment, Quagga seat (bfd2a31bc) | Values derived from 1.21.1 bytecode. **Visual check pending (TEST_MATRIX M-02).** |
| BUG-010 | Medium | Anyone could leash someone else's tamed creature | `canBeLeashed()` lost its player argument in 1.21 | Owner check in the interact event (d8c15a889) | GameTest `non_owner_cannot_leash_triceratops`: fails without the fix, passes with it |
| BUG-011 | Low | Sleeping creatures kept their standing hitbox | 11 species checked `Pose.SLEEPING`, which the creatures never enter, and dimensions were not refreshed on the sleep flag | Use `isSleeping()` and refresh on `SLEEPING` (a14b45148) | GameTest `sleeping_hitbox_triceratops`: 4.1 vs 4.1 without the fix, passes with it |
| BUG-012 | Critical | **Production only:** the first javelin to tick crashed the server (`IllegalAccessError` on `setPierceLevel`) | BUG-008 widened the method only in the access widener, which applies in dev only. Production reads `accesstransformer.cfg`. | AT entry plus `checkAccessTransformer` build check (22473ff8e) | Found on the production install; the world that crashed now loads; the check fails when the entry is removed |
| BUG-013 | Critical | Server crash when a thrown bird egg loaded from disk (saved mid-flight) or created with `/summon` lands | The egg's type is never saved. Upstream has the same bug. | Recover type and cultivated flag from the saved item (a0f44aaf4) | GameTest `loadedbirdegghatches`: NPE without the fix, passes with it. Production: the saved egg that had crashed the server now logs a warning instead. |
| BUG-014 | Critical | Culture vat lost its contents and progress when its chunk saved while no fuel was burning | 1.21 `ItemStack.save` throws on an empty stack, so the block entity failed to save ("will not persist") | Write fuel only when present (7ff1fb3dd) | GameTest `idleculturevatsaves`: fails without the fix, passes with it. Production: vat contents survive a restart. |
| BUG-015 | Critical | Comfy beds could not be placed; the Anu lair failed to generate; the server then hung on shutdown | 1.21 validates block entity types. `ComfyBedBlock` creates a vanilla `BedBlockEntity`, whose type did not list it. The failed chunk task blocked `stopServer` (jstack captured). | Add the comfy bed to `BlockEntityType.BED` via `BlockEntityTypeAddBlocksEvent` (b5a5528fc) | GameTest `allblockentitiesaccepttheirblocks` (comfy bed is the only failure without the fix). Production: the lair generates (6226 blocks in chunk 0,0) and shutdown takes 2–3 s. This explains the earlier "server shutdown hang". Superseded by BUG-023: the comfy bed now has no block entity at all. |
| BUG-016 | High | In worlds created with structures off, the Anu lair and treasure room dimensions were empty floors (no castle, no boss) | Upstream's mixin targets a Fabric intermediary name with `require = 0`. On NeoForge 1.21.1 that name does not exist and the logic moved to `ChunkStatusTasks`. | Re-targeted to `ChunkStatusTasks.generateStructureStarts` with the default `require` (afca4e4a1) | Production, structures off: 4096/256 blocks before, 6226/1566 after (identical to structures on) |
| BUG-017 | Low | Treasure-only enchantment book trades were not price-doubled | `isTreasureOnly()` was removed in 1.21; the port left a TODO | `#minecraft:double_trade_price`, as vanilla 1.21 uses (eb3775a5d) | Bundled enchantments are not tagged, so prices are unchanged (verified 8–17 emeralds) |
| BUG-018 | Low | Tar pathing unverified | 1.21 removed `isBurningBlock` | Existing injection verified; TODO resolved (2b7bfa942) | GameTest `mobspatharoundtar`: tar paths as WATER without the injection, DAMAGE_FIRE with it |
| BUG-019 | Low | Postosuchus run animation has a malformed molang expression | Upstream bug, fixed upstream after the port's base | Ported (0db1a4e42) | JSON validated. **Not visually verified.** |
| BUG-020 | Medium | Vanilla `setBaby(false)` turned adult dinos into babies; baby spawn data ignored | Upstream bug, fixed upstream after the port's base | Ported (35620f6b2) | GameTest `vanillababymethodswork`: fails without the fix, passes with it |
| BUG-021 | Medium | Palm and cordaites leaves that touch the canopy only diagonally decay after any block update | Upstream bug, fixed upstream after the port's base | Ported the invisible leaves bridge (d38df9bee) | GameTests `leaves_stay_*` (6): 12 leaves decay per tree without the fix, 0 with it |
| BUG-022 | Medium | Untamed creatures kept following or staying | `reassessTameGoals` was called manually and missed untaming paths | Override `applyTamingSideEffects` (be782c298) | GameTest `untamed_wanders_triceratops` (positive run only) |
| BUG-023 | Medium | Comfy bed top flickered and showed streaks as the camera moved (reported in a client) | The BUG-015 fix listed the comfy bed in `BlockEntityType.BED`, so vanilla `BedRenderer` drew a white vanilla bed through the comfy bed model (z-fighting). On 1.20 the renderer skipped block entities whose type did not list their block, so upstream never showed it. | `ComfyBedBlock.newBlockEntity` returns null; the `BED` registration is removed (f291d7f47). This supersedes the BUG-015 fix. | GameTest `comfybedhasnoblockentity` (A/B: fails with "Invalid block entity minecraft:bed" without the fix). Production: the bed places with no block entity, the Anu lair still generates (6226 blocks), and shutdown takes 1 s. **Client re-check pending (M-06).** |
| BUG-024 | Medium | Figurines (and dipteris, zamites, tempskya, mutant tree tumor) showed textures of other blocks, including other mods' (reported in a client) | The `fossil:plant_loader` bakery passed pixel UVs (0–16) to `TextureAtlasSprite#getU/getV`, which take a 0–1 fraction since 1.20.2 (confirmed in 1.21.1 bytecode). Faces sampled up to 16 sprites away in the block atlas. | Scale UVs by 1/16 (36d442725) | Bytecode check of `getU`. **Client re-check pending (M-09).** |
| BUG-025 | Low | Dinopedia creature preview was blurry (reported in a client); machine GUIs dimmed the world twice | Since 1.20.5 `Screen#render` calls `renderBackground`, which applies the menu blur. The port still called it manually first (1.20.1 style), so the blur ran over the already-drawn creature. Container screens drew their dim overlay and texture twice. | Dinopedia draws the book and creature in a `renderBackground` override; the extra calls are removed (eaff4d585) | Bytecode check of `Screen.render` and `AbstractContainerScreen.renderBackground`. **Client re-check pending (M-10).** |

## Open and limitations

| ID | Sev. | Issue | Notes |
|---|---|---|---|
| LIM-001 | Medium | Javelins stack to 1 (upstream: 16) | 1.21 rejects stackable damageable items (`MAX_DAMAGE` forces `MAX_STACK_SIZE=1`). The port keeps durability. Keeping 16 would need a different "ammo" model, which is a redesign. |
| LIM-002 | Low | NBT-based variant conditions have no spawn-data source | `finalizeSpawn` lost its `CompoundTag` argument in 1.21. No bundled variant uses an NBT condition, so this only affects datapacks. |
| LIM-003 | Low | GeckoLib additive-animation mixins are inert (`AnimationControllerMixin`, `AnimationProcessorMixin`, `require = 0`) | GeckoLib 4.7 moved the targeted internals. Client-side animation blending only; needs a client to re-target and verify. |
| LIM-004 | Low | Custom title-screen panorama disabled (`TitleScreenMixin`, `require = 0`) | 1.21 TitleScreen no longer calls the targeted method. Cosmetic, client only. |
| LIM-005 | Medium | Optional mod integrations not ported: REI, EMI, Jade, Farmer's Delight (and addons), Carry On, Create (7 crushing recipes), Alex's Mobs, Prehistoric Fauna (tags) | Each needs its 1.21.1 NeoForge API. The base mod works without them. |
| LIM-006 | Low | Client-only behaviour not verified at runtime: JEI UI, rider positions, sleeping visuals, animations, renderers, GUI screens, the Ankylosaurus player attack-box path | No display in the build environment. Procedures are in TEST_MATRIX.md (M-01 to M-08). |
| LIM-007 | Low | `FossilNetworkChannel` picks packet direction from class-name prefixes; the debug messages `InstructionMessage` and `SyncDebugInfoMessage` have no prefix | Debug tooling only (disabled unless debug is enabled). |

## Upstream behaviour kept as-is

| ID | Issue | Reason kept |
|---|---|---|
| UP-001 | Tar-site tents reference a jigsaw pool `fossil:tar_site/tent_options` that does not exist ("Empty or non-existent pool" warning) | Identical in upstream (same NBT, no pool). The tent option piece never generates upstream either. |
| UP-002 | `/summon fossil:dinosaur_egg` without NBT logs "No enum constant PrehistoricEntityInfo." and summons nothing | Identical upstream (`valueOf` of a missing tag). Command-only; no crash. |
| UP-003 | `System.out.println` in `DelayedAttackGoal` | Present upstream. |
| UP-005 | Compsognathus and ornitholestes sometimes leave prey at low health instead of finishing it | Matches upstream. Same scenario (3 pens per species, hungry adult vs chicken, 60 s): port 5/6 chickens killed and one at 1 HP; upstream 1.20.1 reference server also 5/6 killed and one at 1 HP. This closes the earlier open question of whether the port weakened them. |
| UP-004 | Unused lang key `entity.fossil.tropeognathus` | Present upstream; no such entity exists. |
