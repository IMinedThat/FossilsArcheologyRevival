package com.github.teamfossilsarcheology.fossil.neoforge.tests;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.entity.Javelin;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Javelin behaviour that 1.21 moved out of AbstractArrow and the port had dropped: piercing (upstream always pierces
 * up to 16 entities) and the extra knockback from the Punch enchantment.
 */
@PrefixGameTestTemplate(value = false)
@GameTestHolder(FossilMod.MOD_ID)
public class JavelinTests {

    /**
     * One javelin thrown down a lane must hurt both zombies standing in it.
     */
    @GameTest(batch = "javelin", template = "combat_arena", timeoutTicks = 60)
    public static void javelinPierces(GameTestHelper helper) {
        Zombie first = target(helper, new Vec3(5.5, 2, 3.5));
        Zombie second = target(helper, new Vec3(7.5, 2, 3.5));
        throwJavelin(helper, new Vec3(2.5, 2, 3.5), 0);
        helper.succeedWhen(() -> {
            if (first.getHealth() >= first.getMaxHealth() || second.getHealth() >= second.getMaxHealth()) {
                helper.fail("Both zombies should be hurt: first=" + first.getHealth() + " second=" + second.getHealth());
            }
        });
    }

    /**
     * A javelin with Punch II must knock its target back clearly harder than one without Punch.
     */
    @GameTest(batch = "javelin", template = "combat_arena", timeoutTicks = 60)
    public static void javelinPunchKnockback(GameTestHelper helper) {
        Zombie plain = target(helper, new Vec3(6.5, 2, 3.5));
        Zombie punched = target(helper, new Vec3(6.5, 2, 9.5));
        throwJavelin(helper, new Vec3(2.5, 2, 3.5), 0);
        throwJavelin(helper, new Vec3(2.5, 2, 9.5), 2);
        double[] speed = {-1, -1};
        helper.onEachTick(() -> {
            if (speed[0] < 0 && plain.hurtTime > 0) {
                speed[0] = plain.getDeltaMovement().horizontalDistance();
            }
            if (speed[1] < 0 && punched.hurtTime > 0) {
                speed[1] = punched.getDeltaMovement().horizontalDistance();
            }
        });
        helper.succeedWhen(() -> {
            if (speed[0] < 0 || speed[1] < 0) {
                helper.fail("Both zombies should have been hit");
            }
            // Punch II adds 2 * 0.6 horizontal knockback on top of the regular hit knockback.
            if (speed[1] < speed[0] + 0.6) {
                helper.fail("Punch II javelin knockback " + speed[1] + " is not clearly above plain " + speed[0]);
            }
        });
    }

    private static Zombie target(GameTestHelper helper, Vec3 pos) {
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, pos);
        // A helmet stops the zombie burning in daylight, which would also hurt it.
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        return zombie;
    }

    private static void throwJavelin(GameTestHelper helper, Vec3 from, int knockback) {
        LivingEntity thrower = helper.spawn(EntityType.ARMOR_STAND, from);
        Javelin javelin = new Javelin(helper.getLevel(), thrower, Tiers.IRON, false, 0);
        javelin.setKnockback(knockback);
        javelin.shoot(1, 0, 0, 2.5F, 0);
        helper.getLevel().addFreshEntity(javelin);
    }
}
