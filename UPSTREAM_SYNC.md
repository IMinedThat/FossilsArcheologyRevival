# Upstream sync status

Upstream repository: TeamFossilsArcheology/FossilsArcheologyRevival. It is configured locally as the git remote
`upstream`, with push disabled.

## Reference points (local)

| Ref | Meaning |
|---|---|
| tag `unofficial-port-original`, branch `unofficial-port-reference` | BM-Velvet's unofficial NeoForge 1.21.1 port, untouched |
| tag `upstream-base-b400cf242` | Upstream `1.20.1` head (`b400cf242`, 2026-06-07, "Merge 1.19.4 into 1.20.1"). The port's content matches this commit; the port is a snapshot, not a git descendant. |
| branch `restoration/dev` | This work |

## Upstream branches compared to the base (fetched 2026-12-13)

| Branch | Commits not in `b400cf242` | Status |
|---|---|---|
| `upstream/1.20.1` | 0 | In sync |
| `upstream/1.19.4` | 0 | In sync |
| `upstream/1.20.1-gallimimus-fix` | 2 | Both handled (below) |
| `upstream/1.18.2-architectury` | 3 | All three ported (below). This is upstream's active line: `b400cf242` merged it forward through 1.19.4, and these fixes came after that merge. |
| `upstream/1.19.3` | 0 | In sync |
| `upstream/1.19.2` | 1 | Not applicable (below) |
| `upstream/1.18.2-aoe-feeder` | 1 | Not ported: unmerged feature branch (below) |
| `upstream/1.7.10`, `1.10.2`, `1.12.2` | n/a | Legacy codebases, unrelated to this one |

## Commit-by-commit status

| Upstream commit | Description | Status in this port |
|---|---|---|
| `98934e3d9` (1.20.1-gallimimus-fix) | Gallimimus flock crash (leader cycle) | **Ported** in 94b8f31c3 (`PrehistoricFlocking.leaveGroupIfLeaderChainLoops`) |
| `712dca3bd` (1.20.1-gallimimus-fix) | Feeder shift-click set fish slot stack to 64 | **Already present** in the unofficial port's code |
| `b9e15f20b` (1.18.2-architectury) | Invisible leaves block to stop diagonal leaves decaying | **Ported** in d38df9bee, adapted to 1.21 (waterlogging kept, `RandomSource`, hand-written blockstate/model like `ash_vent`) |
| `8867aeea2` (1.18.2-architectury) | Postosuchus and therizinosaurus animation molang fix | **Ported** in 0db1a4e42 (postosuchus; the therizinosaurus expressions were already correct in the port) |
| `e9dc0d7b5` (1.18.2-architectury) | `setBaby` and `AgeableMobGroupData` for prehistoric mobs | **Ported** in 35620f6b2 |
| `d6a1e27e6` (1.19.2, 2026-11-24) | EMI support fix on Fabric | **Not applicable**: Fabric-only, and EMI compat is not ported (LIM-005) |
| `c07992158` (1.18.2-aoe-feeder) | New AOE feeder block with upgrade items and textures; includes the feeder shift-click fix | **Not ported**: a new feature on a branch upstream never merged into a release line, so it is not upstream's released gameplay. Its shift-click fix is the same as `712dca3bd`, already present. |

## Upstream content the port had dropped, now restored

| Item | Upstream location | Restored in |
|---|---|---|
| GameTest suite (machines, hoppers, recipes, bios) and its structure templates | `forge/src/main/java/.../forge/tests`, `forge/.../structures` | 05d6d4394 |
| Culture vat, feeder, bio goo crafting recipes; `c:` item tags they use | Forge/Fabric data | 847ebc15e |
| JEI integration | `common/.../compat/jei` (excluded from the build) | 854917a88 |
| Javelin piercing and Punch | `Javelin`, `JavelinItem` | 6637d2040, 22473ff8e |
| Rider seat offsets | `getMyRidingOffset` overrides | bfd2a31bc |
| Owner-only leashing | `canBeLeashed(Player)` | d8c15a889 |
| Sleeping hitbox | `getDimensions(Pose)` overrides | a14b45148 |
| Orders reset on untaming | `reassessTameGoals` override | be782c298 |
| Aquatic tag / Meganeura breathing | `MobType` | 4ff6b80ca |
| Structures in fossil dimensions when structures are disabled | `ChunkStatusMixin` | afca4e4a1 |
| Treasure enchantment trade price | `ModTrades` | eb3775a5d |

## Upstream content not yet restored

| Item | Reason |
|---|---|
| Compat: REI, EMI, Jade, Farmer's Delight and addons, Carry On (`PickupHandlerMixin`), Create (7 crushing recipes), Alex's Mobs, Prehistoric Fauna tags | Each needs its 1.21.1 NeoForge API; optional mods (LIM-005) |
| Additive animation blending (GeckoLib mixins) | GeckoLib 4.7 internals changed; needs client work (LIM-003) |
| Title-screen panorama | Client-only re-target (LIM-004) |
| Javelin stack size 16 | Not expressible with durability in 1.21 (LIM-001) |

## Upstream code replaced by NeoForge equivalents (checked as equivalent)

| Upstream (Forge 1.20.1) | Port (NeoForge 1.21.1) |
|---|---|
| `EnergyContainerBlockEntityMixin`, `MachineContainerBlockEntityMixin` (capabilities) | `RegisterCapabilitiesEvent` with `SidedInvWrapper` and energy providers in `NeoForgeFossilMod`. Same sided behaviour; hopper GameTests pass. |
| `ModDimensionsImpl` | Data-driven dimensions. Verified: both fossil dimensions generate (PROD). |
| `SpawnPlacements.register` | `RegisterSpawnPlacementsEvent` |
| `getCapability` overrides | Capability registration above |

## How to check for new upstream changes

```sh
git fetch upstream
for b in 1.20.1 1.18.2-architectury 1.20.1-gallimimus-fix; do
  echo "$b:"; git log --oneline upstream-base-b400cf242..upstream/$b
done
```

Compare any new commit against this table, port it in its own commit, and add a GameTest when the behaviour
can be tested on a server.
