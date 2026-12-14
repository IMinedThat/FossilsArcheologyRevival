package com.github.teamfossilsarcheology.fossil.block.custom_blocks;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class FossilLeavesBlock extends LeavesBlock {
    public FossilLeavesBlock(Properties properties) {
        super(properties);
    }

    @ExpectPlatform
    public static FossilLeavesBlock get(BlockBehaviour.Properties properties) {
        throw new AssertionError();
    }

    //Upstream b9e15f20b: distance only counts face neighbours, like vanilla. Leaves that only touch diagonally are
    //bridged by InvisibleLeavesBlock, which counts as one step closer to the log.
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, updateDistance(state, level, pos), 3);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        //Keeps vanilla's persistent and waterlogged handling, then applies this block's distance rule
        return updateDistance(super.getStateForPlacement(context), context.getLevel(), context.getClickedPos());
    }

    public static BlockState updateDistance(BlockState state, LevelAccessor level, BlockPos pos) {
        int i = 7;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.values()) {
            mutableBlockPos.setWithOffset(pos, direction);
            i = Math.min(i, getDistanceAt(level.getBlockState(mutableBlockPos)) + 1);
            if (i == 1) {
                break;
            }
        }
        return state.setValue(DISTANCE, i);
    }

    private static int getDistanceAt(BlockState neighbor) {
        if (neighbor.is(BlockTags.LOGS)) {
            return 0;
        }
        if (neighbor.getBlock() instanceof InvisibleLeavesBlock) {
            return neighbor.getValue(DISTANCE) - 1;
        }
        if (neighbor.getBlock() instanceof LeavesBlock) {
            return neighbor.getValue(DISTANCE);
        }
        return 7;
    }
}
