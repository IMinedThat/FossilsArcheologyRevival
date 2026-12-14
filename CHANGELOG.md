## NeoForge 1.21.1 port: restoration (unreleased, local)

Changes on `restoration/dev` relative to the unofficial port (`unofficial-port-original`). Details, root causes
and evidence are in BUG_TRACKER.md. The upstream changelog follows below.

### Fixed
- Creatures chased targets but never attacked or dealt damage (MoreHitboxes mixins were not loaded)
- Server crash on a production install when a javelin was thrown or loaded (access transformer entry missing)
- Server crash when a thrown bird egg saved mid-flight, or created with /summon, landed
- Culture vat lost its contents and progress when saved without a burning fuel item
- Comfy beds could not be placed, and the Anu lair failed to generate (and then blocked server shutdown)
- Anu lair and treasure room were empty in worlds created with structures disabled
- Aquatic creatures were not affected by Impaling; adult Meganeura could not drown
- Javelins no longer pierced or applied Punch knockback
- Riders sat 0.35 blocks too high on rideable creatures
- Any player could leash another player's tamed creature
- Sleeping creatures kept their standing hitbox
- Untamed creatures kept following or staying
- Missing spawn placement for sentry piglins (startup error)
- Enchanted book trades did not double the price of treasure enchantments (vanilla 1.21 tag)
- Comfy bed flickered with a vanilla bed showing through it
- Figurines and some plants showed textures of other blocks
- Dinopedia creature preview was blurry; machine GUIs dimmed the world twice

### Restored from upstream
- Culture vat, feeder and bio goo crafting recipes, with the common item tags they use
- JEI integration (JEI 19 for 1.21.1; optional)
- GameTest suite for machines, hoppers, recipes and dinopedia bios
- Gallimimus flock crash fix (upstream 98934e3d9)
- Fix for diagonal palm and cordaites leaves decaying: new invisible leaves block (upstream b9e15f20b)
- Postosuchus run animation fix (upstream 8867aeea2)
- Vanilla baby spawning and setBaby work on prehistoric mobs (upstream e9dc0d7b5)

### Added (development only)
- GameTests for combat, javelins, leashing, sleeping hitboxes, untaming, bird eggs, culture vat persistence,
  block entity validation, tar pathing, baby methods and tree leaves (63 tests in total)
- Build check that every access widener entry has an access transformer counterpart

### Known limitations
- Javelins stack to 1 (1.21 does not allow stackable items with durability)
- Optional integrations other than JEI are not ported (REI, EMI, Jade, Farmer's Delight, Carry On, Create,
  Alex's Mobs, Prehistoric Fauna)
- Additive animation blending and the custom title screen are disabled
- Client-side features have not been run (no display available). See TEST_MATRIX.md.

---

### Added
- Missing recipe for Tyrannosaurus tooth dagger
- Analyzing frozen meat or tar fossils can now return turtle dna
- Reduced dna rates when analyzing ink sac, string or chicken eggs
- Fuel duration field to culture vat and worktable recipes
- Analyzing goat horns now gives goat dna
- Analyzing frozen meat or tar fossils can now return camel dna

### Fixed
- Deinonychus model jaw clipping
- World not loading if an entity has multiple variants of the same type
- Fossil entity not syncing the correct model and age on load
- Particles for various blocks
- Small texture issue in sifter menu
- Anu Boss music sometimes playing multiple times

### Mod Compatibility
- Fixed JEI display for recipes with "nothing" output
- Added support for EMI
- Added more items to fabric community tags
- Fixed Farmers Delight Roast Chicken not being considered meat
- Updated minimum required version for Farmers Delight (Forge) to 1.3.2
- Updated minimum required version for Festive Delight (Forge) to 2.0.0
- Updated minimum required version for Delightful (Forge) to 3.8
