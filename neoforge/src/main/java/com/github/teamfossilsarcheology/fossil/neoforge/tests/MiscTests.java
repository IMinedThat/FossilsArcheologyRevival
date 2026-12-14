package com.github.teamfossilsarcheology.fossil.neoforge.tests;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.client.DinopediaBioLoader;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.ThrownBirdEgg;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.item.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.github.teamfossilsarcheology.fossil.block.entity.CultureVatBlockEntity;
import com.github.teamfossilsarcheology.fossil.inventory.CultureVatMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.MobSpawnType;
import java.util.List;

@PrefixGameTestTemplate(value = false)
@GameTestHolder(FossilMod.MOD_ID)
public class MiscTests {

    /**
     * Tests that every creature has an english dinopedia bio. The bio loader only runs on the client (client
     * resources), so on a dedicated server the bundled en_us file is checked instead.
     */
    @GameTest(batch = "misc", template = "empty", timeoutTicks = 2)
    public static void ensureAllDinosHaveBio(GameTestHelper helper) {
        for (PrehistoricEntityInfo info : PrehistoricEntityInfo.values()) {
            boolean hasBio = helper.getLevel().getServer().isDedicatedServer()
                    ? FossilMod.class.getClassLoader().getResource("assets/" + FossilMod.MOD_ID + "/dinopedia/en_us/" + info.resourceName + ".txt") != null
                    : DinopediaBioLoader.INSTANCE.hasFallback(info.resourceName);
            if (!hasBio) {
                throw new GameTestAssertException(info.resourceName + " should have an english bio");
            }
        }
        helper.succeed();
    }

    /**
     * Crafting recipes that upstream shipped only in its Forge/Fabric source sets and that the port had dropped. Each
     * must load and every ingredient must match at least one item, so the tags it uses (c:slime_balls,
     * c:glass_blocks, c:eggs) are resolved.
     */
    @GameTest(batch = "misc", template = "empty", timeoutTicks = 2)
    public static void restoredCraftingRecipesLoad(GameTestHelper helper) {
        for (String name : List.of("culture_vat", "feeder", "bio_goo_from_failuresaurus_flesh", "bio_goo_from_rotten_flesh")) {
            var holder = helper.getLevel().getRecipeManager().byKey(FossilMod.location(name))
                    .orElseThrow(() -> new GameTestAssertException("Recipe fossil:" + name + " is not loaded"));
            for (Ingredient ingredient : holder.value().getIngredients()) {
                if (!ingredient.isEmpty() && ingredient.getItems().length == 0) {
                    throw new GameTestAssertException("Recipe fossil:" + name + " has an ingredient that matches no item");
                }
            }
        }
        if (!new ItemStack(ModItems.TAR_DROP.get()).is(Tags.Items.SLIME_BALLS)) {
            throw new GameTestAssertException("fossil:tar_drop should be in c:slime_balls");
        }
        helper.succeed();
    }

    /**
     * A thrown bird egg loaded from disk (saved mid-flight) has no type set, because only the throwing code sets it.
     * It used to crash the server with a NullPointerException when it landed. It must now take its type from its
     * item: a cultivated dodo egg always hatches one dodo.
     */
    @GameTest(batch = "misc_egg", template = "combat_arena", timeoutTicks = 60)
    public static void loadedBirdEggHatches(GameTestHelper helper) {
        ThrownBirdEgg egg = ModEntities.THROWN_BIRD_EGG.get().create(helper.getLevel());
        if (egg == null) {
            throw new GameTestAssertException("Could not create thrown bird egg");
        }
        egg.setItem(new ItemStack(PrehistoricEntityInfo.DODO.cultivatedBirdEggItem));
        egg.moveTo(helper.absoluteVec(new Vec3(7.5, 3, 7.5)));
        helper.getLevel().addFreshEntity(egg);
        helper.succeedWhen(() -> helper.assertEntityPresent(ModEntities.DODO.get()));
    }

    /**
     * A culture vat with no fuel item in use must still save. 1.21's ItemStack.save throws on an empty stack, and
     * when the vat's save threw, the chunk dropped the vat's contents. The saved data must load back into a vat
     * with the same input.
     */
    @GameTest(batch = "misc", template = "culture_vat", timeoutTicks = 2)
    public static void idleCultureVatSaves(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        if (!(helper.getBlockEntity(pos) instanceof CultureVatBlockEntity vat)) {
            throw new GameTestAssertException("Culture vat not found");
        }
        vat.setItem(CultureVatMenu.INPUT_SLOT_ID, new ItemStack(Items.WHEAT_SEEDS, 3));
        var registries = helper.getLevel().registryAccess();
        CompoundTag tag;
        try {
            tag = vat.saveWithFullMetadata(registries);
        } catch (IllegalStateException e) {
            throw new GameTestAssertException("Saving an idle culture vat threw: " + e.getMessage());
        }
        BlockEntity loaded = BlockEntity.loadStatic(helper.absolutePos(pos), vat.getBlockState(), tag, registries);
        if (!(loaded instanceof CultureVatBlockEntity loadedVat) || loadedVat.getItem(CultureVatMenu.INPUT_SLOT_ID).getCount() != 3) {
            throw new GameTestAssertException("Culture vat input did not survive a save and load");
        }
        helper.succeed();
    }

    /**
     * Since 1.21 a block entity's constructor throws unless its type lists the block. The comfy bed inherited
     * minecraft:bed's block entity, so it could not be placed, and chunk generation in the Anu lair crashed. Every
     * fossil block's default state must be able to create its block entity.
     */
    @GameTest(batch = "misc", template = "empty", timeoutTicks = 2)
    public static void allBlockEntitiesAcceptTheirBlocks(GameTestHelper helper) {
        List<String> invalid = new java.util.ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(FossilMod.MOD_ID) || !(block instanceof EntityBlock entityBlock)) {
                continue;
            }
            try {
                entityBlock.newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
            } catch (IllegalStateException e) {
                invalid.add(BuiltInRegistries.BLOCK.getKey(block) + ": " + e.getMessage());
            }
        }
        if (!invalid.isEmpty()) {
            throw new GameTestAssertException("Blocks rejected by their block entity type: " + invalid);
        }
        helper.succeed();
    }

    /**
     * The comfy bed is drawn by its block model alone. If it had a vanilla BedBlockEntity, the vanilla BedRenderer
     * would draw a white bed through it, which flickers (upstream's 1.20 renderer skipped it). Both halves of a placed
     * comfy bed must have no block entity.
     */
    @GameTest(batch = "misc", template = "combat_arena", timeoutTicks = 2)
    public static void comfyBedHasNoBlockEntity(GameTestHelper helper) {
        BlockPos foot = new BlockPos(7, 2, 7);
        net.minecraft.world.level.block.state.BlockState state = ModBlocks.COMFY_BED.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.NORTH);
        helper.setBlock(foot, state);
        helper.setBlock(foot.north(), state.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
        helper.assertBlockPresent(ModBlocks.COMFY_BED.get(), foot);
        helper.assertBlockPresent(ModBlocks.COMFY_BED.get(), foot.north());
        if (helper.getLevel().getBlockEntity(helper.absolutePos(foot)) != null || helper.getLevel().getBlockEntity(helper.absolutePos(foot.north())) != null) {
            throw new GameTestAssertException("Comfy bed should have no block entity, so the vanilla bed renderer cannot draw over it");
        }
        helper.succeed();
    }

    /**
     * Mobs must path around tar, which upstream marked as a burning block. 1.21 removed isBurningBlock, so the port
     * marks tar as DAMAGE_FIRE in getPathTypeFromState. Tar must have that path type, and a pig's path across the arena
     * must avoid a tar pit that lies on the straight line to its goal.
     */
    @GameTest(batch = "misc_tar", template = "combat_arena", timeoutTicks = 40)
    public static void mobsPathAroundTar(GameTestHelper helper) {
        BlockPos tar = new BlockPos(7, 2, 7);
        helper.setBlock(tar, ModBlocks.TAR.get());
        Mob pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(3.5, 2, 7.5));
        //Ground navigation only builds paths once the mob is on the ground
        helper.runAfterDelay(10, () -> checkPathAvoids(helper, pig, tar));
    }

    private static void checkPathAvoids(GameTestHelper helper, Mob pig, BlockPos tar) {
        PathType tarType = WalkNodeEvaluator.getPathTypeStatic(pig, helper.absolutePos(tar));
        if (tarType != PathType.DAMAGE_FIRE) {
            throw new GameTestAssertException("Tar should path as DAMAGE_FIRE like upstream's burning blocks, got " + tarType);
        }
        Path path = pig.getNavigation().createPath(helper.absolutePos(new BlockPos(11, 2, 7)), 0);
        if (path == null || !path.canReach()) {
            throw new GameTestAssertException("Pig found no path across the arena");
        }
        BlockPos absoluteTar = helper.absolutePos(tar);
        for (int i = 0; i < path.getNodeCount(); i++) {
            if (path.getNodePos(i).equals(absoluteTar)) {
                throw new GameTestAssertException("Pig path goes through tar");
            }
        }
        helper.succeed();
    }

    /**
     * Other mods make mobs babies through vanilla: AgeableMobGroupData at spawn, or setBaby. Prehistoric mobs track
     * their own age, so both must map onto it (upstream e9dc0d7b5).
     */
    @GameTest(batch = "misc", template = "empty", timeoutTicks = 2)
    public static void vanillaBabyMethodsWork(GameTestHelper helper) {
        Prehistoric dino = ModEntities.TRICERATOPS.get().create(helper.getLevel());
        if (dino == null) {
            throw new GameTestAssertException("Could not create triceratops");
        }
        dino.finalizeSpawn(helper.getLevel(), helper.getLevel().getCurrentDifficultyAt(helper.absolutePos(BlockPos.ZERO)),
                MobSpawnType.SPAWN_EGG, new AgeableMob.AgeableMobGroupData(1.0f));
        if (!dino.isBaby()) {
            throw new GameTestAssertException("Spawn data with baby chance 1 should give a baby, got age " + dino.getAgeInDays() + " days");
        }
        dino.setBaby(false);
        if (!dino.isAdult()) {
            throw new GameTestAssertException("setBaby(false) should make an adult, got age " + dino.getAgeInDays() + " days");
        }
        dino.setBaby(true);
        if (!dino.isBaby()) {
            throw new GameTestAssertException("setBaby(true) should make a baby, got age " + dino.getAgeInDays() + " days");
        }
        helper.succeed();
    }
}
