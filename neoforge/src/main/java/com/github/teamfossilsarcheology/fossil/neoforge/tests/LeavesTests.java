package com.github.teamfossilsarcheology.fossil.neoforge.tests;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.block.custom_blocks.FossilLeavesBlock;
import com.github.teamfossilsarcheology.fossil.world.feature.ModFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Leaves of generated palm and cordaites trees must not decay. Leaves that touch the rest of the canopy only
 * diagonally used to lose their connection to the log as soon as a block update recomputed their distance, and then
 * decayed. Upstream b9e15f20b bridges them with invisible leaves.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(FossilMod.MOD_ID)
public class LeavesTests {
    private static final BlockPos TREE_POS = new BlockPos(11, 2, 11);

    @GameTestGenerator
    public static List<TestFunction> generatedTreesKeepTheirLeaves() {
        List<TestFunction> tests = new ArrayList<>();
        for (int seed = 1; seed <= 3; seed++) {
            tests.add(treeTest("palm", ModFeatures.PALM_TREE.feature(), seed));
            tests.add(treeTest("cordaites", ModFeatures.CORDAITES_TREE.feature(), seed));
        }
        return tests;
    }

    private static TestFunction treeTest(String name, Feature<NoneFeatureConfiguration> feature, int seed) {
        return new TestFunction("leaves", "leaves_stay_" + name + "_" + seed, FossilMod.MOD_ID + ":combat_arena_large",
                Rotation.NONE, 20, 0, true, false, 1, 1, true, helper -> checkTree(helper, feature, seed));
    }

    private static void checkTree(GameTestHelper helper, Feature<NoneFeatureConfiguration> feature, int seed) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(TREE_POS);
        RandomSource random = RandomSource.create(seed);
        if (!feature.place(NoneFeatureConfiguration.INSTANCE, level, level.getChunkSource().getGenerator(), random, origin)) {
            helper.fail("Tree did not generate");
            return;
        }
        List<BlockPos> leaves = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, 0, -8), origin.offset(8, 24, 8))) {
            if (level.getBlockState(pos).getBlock() instanceof LeavesBlock) {
                leaves.add(pos.immutable());
            }
        }
        long before = countFossilLeaves(level, leaves);
        if (before == 0) {
            helper.fail("Tree has no leaves");
            return;
        }
        //Recompute every distance as block updates would (repeated so changes propagate), then give every leaf a random tick
        for (int pass = 0; pass < 7; pass++) {
            for (BlockPos pos : leaves) {
                level.getBlockState(pos).tick(level, pos, random);
            }
        }
        for (BlockPos pos : leaves) {
            level.getBlockState(pos).randomTick(level, pos, random);
        }
        long after = countFossilLeaves(level, leaves);
        if (after != before) {
            helper.fail((before - after) + " of " + before + " leaves decayed");
            return;
        }
        helper.succeed();
    }

    private static long countFossilLeaves(ServerLevel level, List<BlockPos> positions) {
        return positions.stream().filter(pos -> level.getBlockState(pos).getBlock() instanceof FossilLeavesBlock).count();
    }
}
