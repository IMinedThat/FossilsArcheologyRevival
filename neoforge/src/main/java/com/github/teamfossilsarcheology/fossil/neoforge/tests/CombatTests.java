package com.github.teamfossilsarcheology.fossil.neoforge.tests;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.OrderType;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Runtime regression tests for creature combat: a creature that has a target must close in AND deal damage.
 * <p>
 * These guard the port bug where MoreHitboxes' mixins were not loaded on NeoForge, which left every creature's
 * attack bounds at the world origin so creatures chased their target forever without hitting it.
 * <p>
 * Each test runs in a walled arena and passes as soon as the victim has taken damage from the attacker.
 */
@GameTestHolder(FossilMod.MOD_ID)
public class CombatTests {
    private static final String ARENA = FossilMod.MOD_ID + ":combat_arena";
    private static final String ARENA_LARGE = FossilMod.MOD_ID + ":combat_arena_large";
    private static final int TIMEOUT = 600;

    private record Species(String name, Supplier<? extends EntityType<? extends Mob>> type, boolean large) {
    }

    private static final List<Species> PREDATORS = List.of(
            new Species("tyrannosaurus", ModEntities.TYRANNOSAURUS, true),
            new Species("allosaurus", ModEntities.ALLOSAURUS, true),
            new Species("velociraptor", ModEntities.VELOCIRAPTOR, false),
            new Species("dilophosaurus", ModEntities.DILOPHOSAURUS, false),
            new Species("smilodon", ModEntities.SMILODON, false),
            new Species("megalania", ModEntities.MEGALANIA, false)
    );

    private static final List<Species> DEFENDERS = List.of(
            new Species("triceratops", ModEntities.TRICERATOPS, true),
            new Species("stegosaurus", ModEntities.STEGOSAURUS, true),
            new Species("brachiosaurus", ModEntities.BRACHIOSAURUS, true),
            new Species("mammoth", ModEntities.MAMMOTH, true),
            new Species("pachycephalosaurus", ModEntities.PACHYCEPHALOSAURUS, false)
    );

    /**
     * A predator given a survival player as target must damage that player.
     */
    @GameTestGenerator
    public static Collection<TestFunction> attacksPlayer() {
        List<TestFunction> tests = new ArrayList<>();
        for (Species species : PREDATORS) {
            tests.add(test("attacks_player", species, helper -> {
                if (helper.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
                    helper.fail("Difficulty is peaceful; creatures never attack players there");
                }
                Mob attacker = spawnAdult(helper, species.type().get(), new Vec3(2.5, 2, 2.5));
                ServerPlayer player = makeSurvivalPlayer(helper, new Vec3(center(species), 2, center(species)));
                attacker.setTarget(player);
                float startHealth = player.getHealth();
                helper.onEachTick(() -> {
                    if (attacker.getTarget() == null && player.isAlive()) {
                        attacker.setTarget(player);
                    }
                });
                helper.succeedWhen(() -> {
                    if (player.getHealth() >= startHealth || player.getLastHurtByMob() != attacker) {
                        helper.fail(species.name() + " has not damaged the player yet");
                    }
                });
            }));
        }
        return tests;
    }

    /**
     * A predator must find, chase and damage prey on its own (no target is set by the test).
     */
    @GameTestGenerator
    public static Collection<TestFunction> huntsPrey() {
        List<TestFunction> tests = new ArrayList<>();
        for (Species species : PREDATORS) {
            tests.add(test("hunts_pig", species, helper -> {
                Prehistoric predator = (Prehistoric) spawnAdult(helper, species.type().get(), new Vec3(2.5, 2, 2.5));
                predator.setHunger(0);
                // Well inside follow range (~16 blocks), even if the pig wanders to the far corner.
                double c = species.large() ? 9.5 : 7.5;
                LivingEntity prey = helper.spawn(EntityType.PIG, new Vec3(c, 2, c));
                float startHealth = prey.getHealth();
                helper.succeedWhen(() -> {
                    if (prey.getHealth() >= startHealth || prey.getLastHurtByMob() != predator) {
                        helper.fail(species.name() + " has not damaged the pig yet: target=" + predator.getTarget() + " hunger=" + predator.getHunger()
                                + " pos=" + predator.position() + " pig=" + prey.position() + " ticks=" + predator.tickCount);
                    }
                });
            }));
        }
        return tests;
    }

    /**
     * A herbivore attacked by a mob must fight back and damage it.
     */
    @GameTestGenerator
    public static Collection<TestFunction> retaliates() {
        List<TestFunction> tests = new ArrayList<>();
        for (Species species : DEFENDERS) {
            tests.add(test("retaliates", species, helper -> {
                double d = species.large() ? 5.5 : 3.5;
                Mob defender = spawnAdult(helper, species.type().get(), new Vec3(d, 2, d));
                // Well inside follow range (~16 blocks): HurtByTargetGoal drops a target outside it straight away.
                double c = d + 6;
                Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(c, 2, c));
                zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
                zombie.setHealth(200);
                // Without a helmet the zombie burns in daylight, which would look like retaliation damage.
                zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
                // Not before the defender has ticked: HurtByTargetGoal ignores a hit whose timestamp (tickCount) is 0.
                boolean[] hit = {false};
                int[] hitTick = {-1};
                helper.onEachTick(() -> {
                    if (!hit[0] && defender.tickCount > 5) {
                        hit[0] = defender.hurt(helper.getLevel().damageSources().mobAttack(zombie), 1);
                        hitTick[0] = defender.tickCount;
                    }
                });
                helper.succeedWhen(() -> {
                    if (zombie.getLastHurtByMob() != defender) {
                        helper.fail(species.name() + " has not retaliated yet: hit=" + hit[0] + "@" + hitTick[0] + " target=" + defender.getTarget()
                                + " response=" + ((Prehistoric) defender).aiResponseType() + " pos=" + defender.position() + " zombie=" + zombie.position());
                    }
                });
            }));
        }
        return tests;
    }

    /**
     * Only its owner may leash a tamed creature (upstream checked the leashing player in canBeLeashed(Player)).
     */
    @GameTestGenerator
    public static Collection<TestFunction> leashing() {
        Species species = new Species("triceratops", ModEntities.TRICERATOPS, true);
        return List.of(test("non_owner_cannot_leash", species, helper -> {
            Prehistoric dino = (Prehistoric) spawnAdult(helper, species.type().get(), new Vec3(5.5, 2, 5.5));
            dino.setTame(true, true);
            dino.setOwnerUUID(UUID.randomUUID());
            ServerPlayer stranger = makeSurvivalPlayer(helper, new Vec3(8.5, 2, 8.5));
            stranger.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LEAD, 2));
            stranger.interactOn(dino, InteractionHand.MAIN_HAND);
            if (dino.isLeashed()) {
                helper.fail("A player who does not own the " + species.name() + " leashed it");
            }
            if (stranger.getMainHandItem().getCount() != 2) {
                helper.fail("The lead was used up although nothing was leashed");
            }
            helper.succeed();
        }));
    }

    /**
     * Species with a lower sleeping hitbox (here triceratops: 0.65 of its height) must shrink while asleep and grow
     * back on waking. The port no longer uses Pose.SLEEPING (1.21 collapses that pose to a 0.2 box), so this runs
     * on the sleeping flag.
     */
    @GameTestGenerator
    public static Collection<TestFunction> sleepingHitbox() {
        Species species = new Species("triceratops", ModEntities.TRICERATOPS, true);
        return List.of(test("sleeping_hitbox", species, helper -> {
            Prehistoric dino = (Prehistoric) spawnAdult(helper, species.type().get(), new Vec3(8.5, 2, 8.5));
            dino.setNoAi(true);
            float standing = dino.getBbHeight();
            dino.sleepSystem.setSleeping(true);
            float asleep = dino.getBbHeight();
            dino.sleepSystem.setSleeping(false);
            float awake = dino.getBbHeight();
            if (Math.abs(asleep - standing * 0.65f) > 0.01f) {
                helper.fail("Asleep height " + asleep + " should be 0.65 of standing height " + standing);
            }
            if (Math.abs(awake - standing) > 0.01f) {
                helper.fail("Height after waking " + awake + " should be back to " + standing);
            }
            helper.succeed();
        }));
    }

    /**
     * Losing its owner must put a creature back to wandering (upstream: reassessTameGoals on every setTame). Otherwise
     * an untamed creature could stay frozen on an old STAY order forever.
     */
    @GameTestGenerator
    public static Collection<TestFunction> untaming() {
        Species species = new Species("triceratops", ModEntities.TRICERATOPS, true);
        return List.of(test("untamed_wanders", species, helper -> {
            Prehistoric dino = (Prehistoric) spawnAdult(helper, species.type().get(), new Vec3(8.5, 2, 8.5));
            dino.setOwnerUUID(UUID.randomUUID());
            dino.setTame(true, true);
            dino.setCurrentOrder(OrderType.STAY);
            dino.setOwnerUUID(null);
            dino.setTame(false, true);
            if (dino.getCurrentOrder() != OrderType.WANDER) {
                helper.fail("Untamed " + species.name() + " kept order " + dino.getCurrentOrder());
            }
            helper.succeed();
        }));
    }

    private static TestFunction test(String prefix, Species species, Consumer<GameTestHelper> body) {
        String name = "combattests." + prefix + "_" + species.name();
        // Sky access: otherwise the test framework caps the arena with barriers just above the walls, which blocks the
        // line of sight of creatures whose head is taller than that (e.g. brachiosaurus).
        return new TestFunction("combat_" + prefix, name, species.large() ? ARENA_LARGE : ARENA, Rotation.NONE, TIMEOUT, 0,
                true, false, 1, 1, true, body);
    }

    private static double center(Species species) {
        return species.large() ? 14.5 : 9.5;
    }

    /**
     * Spawns the creature the way a spawn egg does, so that it is an adult with its normal attributes and hunger.
     */
    private static Mob spawnAdult(GameTestHelper helper, EntityType<? extends Mob> type, Vec3 relativePos) {
        ServerLevel level = helper.getLevel();
        Mob mob = type.create(level);
        if (mob == null) {
            throw new NullPointerException("Failed to create " + type);
        }
        Vec3 pos = helper.absoluteVec(relativePos);
        mob.moveTo(pos.x, pos.y, pos.z, 0, 0);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.SPAWN_EGG, null);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        return mob;
    }

    /**
     * A survival player that can be hurt. Vanilla's {@link GameTestHelper#makeMockServerPlayerInLevel()} is always
     * creative (creatures deliberately ignore creative players) and its embedded connection rejects mod payloads.
     * This uses NeoForge's {@link FakePlayer} network stub, but takes damage like a normal player. It does not tick,
     * so it stands still and, once hit, keeps its post-hit invulnerability; the tests only check for the first hit.
     */
    private static ServerPlayer makeSurvivalPlayer(GameTestHelper helper, Vec3 relativePos) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "fossil-test-player")) {
            @Override
            public boolean isInvulnerableTo(DamageSource source) {
                return false;
            }
        };
        player.setGameMode(GameType.SURVIVAL);
        // FakePlayer does not tick, so the 60-tick spawn protection of a new player would never run out.
        ObfuscationReflectionHelper.setPrivateValue(ServerPlayer.class, player, 0, "spawnInvulnerableTime");
        Vec3 pos = helper.absoluteVec(relativePos);
        player.moveTo(pos.x, pos.y, pos.z, 0, 0);
        return player;
    }
}
