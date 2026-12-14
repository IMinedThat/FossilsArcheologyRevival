# Test matrix: NeoForge 1.21.1 port

Last full run: 2026-12-13, branch `restoration/dev` at commit d38df9bee.

## Environments

| ID | Environment | What it covers |
|---|---|---|
| DEV | `./gradlew :neoforge:runServer` (dedicated dev server, Mojang names, GameTests enabled), driven over RCON | GameTests and scripted scenarios |
| PROD | Real NeoForge 21.1.233 server from the official installer. `mods/` holds only the release jar plus Architectury 13.0.8, GeckoLib 4.7.7, TerraBlender 4.1.0.8, MoreHitboxes 1.21.1-1.9.4-alpha | Packaging, access transformer, mixin application without dev remapping, worldgen, persistence, shutdown |
| CLIENT | A game client | **Not available.** The build machine has no display (GLFW: "Failed to locate a primary monitor"). The client-only rows below are manual procedures. |

Status:
- **Pass:** verified at runtime, with the evidence given.
- **Pass (A/B):** fails with the fix removed and passes with it.
- **Not verified:** needs a client or a manual check.
- **Limitation:** see BUG_TRACKER.md.

## Automated: GameTests (DEV)

Result of the last `/test runall`: **64 tests in 15 batches, 0 failures, no ERROR lines in the server log.**

| Area | Tests | Count | Status |
|---|---|---|---|
| Creature attacks player | `combattests.attacks_player_{tyrannosaurus,allosaurus,velociraptor,dilophosaurus,smilodon,megalania}` | 6 | Pass (A/B) |
| Creature hunts prey | `combattests.hunts_pig_{same six}` | 6 | Pass (A/B) |
| Herbivore retaliation | `combattests.retaliates_{triceratops,stegosaurus,brachiosaurus,mammoth,pachycephalosaurus}` | 5 | Pass (A/B) |
| Leash owner rule | `combattests.non_owner_cannot_leash_triceratops` | 1 | Pass (A/B) |
| Sleeping hitbox | `combattests.sleeping_hitbox_triceratops` | 1 | Pass (A/B) |
| Untaming resets orders | `combattests.untamed_wanders_triceratops` | 1 | Pass (positive run only) |
| Machine recipes (analyzer, culture vat, sifter, worktable): input, fuel, data, results, all recipes | `RecipeTests` (16 methods) | 16 | Pass |
| Hopper automation for each machine side | `HopperTests` (12 methods) | 12 | Pass |
| Javelin pierce and Punch | `javelinpierces`, `javelinpunchknockback` | 2 | Pass (A/B) |
| Dinopedia bios exist | `ensurealldinoshavebio` | 1 | Pass |
| Restored crafting recipes and `c:` tags | `restoredcraftingrecipesload` | 1 | Pass (A/B) |
| Thrown bird egg saved mid-flight | `loadedbirdegghatches` | 1 | Pass (A/B) |
| Culture vat save/load while idle | `idleculturevatsaves` | 1 | Pass (A/B) |
| Every fossil block entity accepts its block | `allblockentitiesaccepttheirblocks` | 1 | Pass (A/B) |
| Comfy bed has no block entity (no vanilla bed drawn over it) | `comfybedhasnoblockentity` | 1 | Pass (A/B) |
| Tar pathing | `mobspatharoundtar` | 1 | Pass (A/B) |
| Vanilla baby methods | `vanillababymethodswork` | 1 | Pass (A/B) |
| Tree leaves do not decay | `leaves_stay_{palm,cordaites}_{1,2,3}` | 6 | Pass (A/B) |

## Production install (PROD), scripted over RCON

| Feature | Procedure | Result |
|---|---|---|
| Server boots with only the required mods | Start; inspect the log | Pass: no errors. Refmap warnings for geckolib, terrablender, morehitboxes and fossil are harmless on Mojang-named NeoForge, as the next row shows. |
| MoreHitboxes mixins apply in production (BUG-001) | 6 hungry adult predators in glass pens, each with 1 pig, 40 s. A/B with the `[[mixins]]` entry stripped from a jar copy. | Pass (A/B): with the fix all 6 pigs die within 15 s and every predator's hunger rises. Without it, 5 of 6 pigs are untouched (velociraptor still kills via its leap). |
| Every entity type can exist and tick | Summon all 80 `fossil:` entity types on a platform; wait 30–45 s; check log and crash reports | Pass. The only messages are the expected warnings for `dinosaur_egg` without NBT (UP-002) and a bare bird egg (BUG-013 fix). Before BUG-012 and BUG-013 were fixed, this sweep crashed the server twice. |
| Javelin ticks and hits blocks (AT applied) | Summoned javelin flies into zombies and the floor | Pass: no `IllegalAccessError`. Piercing itself is covered by the DEV GameTest (summon NBT resets the pierce level). |
| Overworld structures locate and place | `/locate structure` for 10 fossil structures; `/place structure` for 4; nether `hell_boat` | Pass |
| Anu lair and treasure room generate | Count non-air blocks in chunk (0,0) of each dimension in new worlds | Pass: 6226 and 1566, with structures on and off (BUG-015, BUG-016) |
| Culture vat persists across restart | Place a vat with 3 seeds; restart; read the block data | Pass |
| Enchanted book trade | Six level-5 archeologist villagers | Pass: trade offered at 8–17 emeralds |
| Clean shutdown | `/stop`; time until the process exits | Pass: 2–3 s on every run after BUG-015 was fixed. Before it, the process hung after the failed lair chunk (jstack captured). |
| GameTests in production | `-Dneoforge.gameTestServer=true` | Not possible: NeoForge disables GameTests when `FMLLoader.isProduction()`. Covered by DEV. |

## Feature coverage

| Area | Feature | How verified | Status |
|---|---|---|---|
| Creatures | Melee attacks on players, mobs and other creatures | GameTests and PROD hunt | Pass |
| Creatures | Hunting when hungry, eating prey | GameTests and PROD hunt (hunger rises) | Pass |
| Creatures | Retaliation by herbivores | GameTests | Pass |
| Creatures | Taming, untaming, orders | GameTests (leash, untaming) | Pass (partial) |
| Creatures | Spawning all 80 entity types | PROD sweep | Pass |
| Creatures | Baby/teen/adult ages, vanilla baby methods | GameTest | Pass |
| Creatures | Flocking (gallimimus) | DEV smoke test (5 gallimimus) | Pass |
| Creatures | Drowning, aquatic tag, Impaling | DEV scripted (BUG-002) | Pass |
| Creatures | Sleeping hitbox | GameTest | Pass |
| Creatures | Riding seat heights | Code and bytecode values; user client session (see below) | Reported OK by the user |
| Creatures | Small predators (compsognathus, ornitholestes) hunting | Same scenario on DEV and on an upstream 1.20.1 reference server | Pass: identical outcome (5/6 chickens killed each) |
| Fossils & genetics | Analyzer, culture vat, sifter, worktable recipes | GameTests | Pass |
| Fossils & genetics | Hopper automation of machines | GameTests | Pass |
| Fossils & genetics | Bird eggs: thrown, dispensed, saved mid-flight | GameTest (saved case) | Pass (saved case); throw/dispense use the same `onHit` |
| Fossils & genetics | Machine persistence | GameTest and PROD restart (culture vat) | Pass |
| World & archaeology | Overworld and nether structures | PROD locate/place | Pass |
| World & archaeology | Anu lair and treasure room dimensions | PROD block counts | Pass |
| World & archaeology | Custom trees (palm, cordaites) leaves | GameTests | Pass |
| World & archaeology | Tar pathing | GameTest | Pass |
| World & archaeology | Biome placement (TerraBlender region) and ore features | Server boots and registers them | Not exercised by a dedicated test |
| World & archaeology | Villager trades | PROD archeologist offers | Pass |
| Technical | Release jar contents (AT, mixin configs, no dev diagnostics) | Jar listing and PROD boot | Pass |
| Technical | AW/AT sync | `checkAccessTransformer` build task | Pass |
| Technical | Dedicated server | DEV and PROD | Pass |
| Technical | Multiplayer (client connection, sync packets) | None | Not verified (M-07) |
| Technical | JEI | Server boots with JEI 19.39; user client session | Analyzer category and recipes reported OK by the user |
| Technical | Client rendering (comfy bed, figurines and plants, Dinopedia, machine GUIs) | Bytecode checks, GameTest for the bed; fixes BUG-023 to BUG-025 | Fixed; client re-check pending (M-06, M-09, M-10) |

## User client session (2026-12-13)

The user ran the jar built at d38df9bee in a single-player world, inside a larger NeoForge modpack (Create Aeronautics
and others). They reported that the checklist items they tried worked: the Anu fight, creatures attacking the player
(including the ankylosaurus, M-03), riding, the analyzer's outputs from biofossils, and the JEI analyzer category
(M-01). They found three rendering bugs, now fixed: BUG-023 (comfy bed flicker), BUG-024 (figurine textures) and
BUG-025 (blurry Dinopedia preview). Multiplayer (M-07) was not part of that session.

## Manual procedures (need a client)

Run these with a NeoForge 21.1.233 client and the mod set from BUILD.md (plus JEI 19.39.0.372 for M-01).

| ID | Feature | Steps | Expected |
|---|---|---|---|
| M-01 | JEI categories | Open JEI; look up a fossil, a DNA item and an embryo; press R/U on them; open each machine GUI and click its progress arrow | Analyzer, Culture Vat, Sifter and Worktable categories show their recipes with output chances; the machines appear as catalysts; clicking the arrow opens the category; JEI's item list does not overlap the creative tab buttons |
| M-02 | Rider seat heights | Tame and saddle a triceratops and a quagga; ride each; compare with the same creatures in 1.20.1 if available | Player sits on the saddle, not floating above it (quagga about 1.09 above its feet) |
| M-03 | Ankylosaurus attack on a player | Anger an adult ankylosaurus in survival | It hits the player with its tail attack, and damage is applied |
| M-04 | Sleeping visuals | `/time set night` near diurnal creatures | Creatures play the sleep animation; their hitbox (F3+B) is the lower sleeping box |
| M-05 | Animations | Watch postosuchus running, therizinosaurus eating, a T-rex attacking | Animations play without errors in the client log |
| M-06 | Comfy bed | Craft and place a comfy bed; move the camera around it; sleep in it | Bed renders without flicker or a white vanilla bed showing through, can be slept in, and gives the Comfy Bed effect |
| M-07 | Multiplayer | Two clients on a dedicated server; tame, ride and order a creature; use each machine GUI | Both players see the same creature state; GUIs update; no disconnects |
| M-08 | Palm trees | `/place feature fossil:palm_tree` near the player | Tree renders normally; the invisible bridge leaves are not visible and do not block movement |
| M-09 | Figurine and plant textures | Place every figurine (pristine, restored, destroyed), dipteris, zamites, tempskya and a mutant tree tumor | Each shows its own texture, not pieces of other blocks |
| M-10 | Screen rendering | Right-click a creature with the Dinopedia; open the analyzer, sifter, culture vat, worktable and feeder | The creature preview is sharp; the world behind machine GUIs is dimmed like a vanilla furnace |
