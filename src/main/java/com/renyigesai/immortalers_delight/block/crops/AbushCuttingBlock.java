package com.renyigesai.immortalers_delight.block.crops;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;

public class AbushCuttingBlock extends Block {
    private static final int LAVA_RADIUS = 4;
    private static final VoxelShape POST = box(6, 0, 6, 10, 16, 10);
    private static final VoxelShape COLLISION = box(6, 0, 6, 10, 24, 10);

    public AbushCuttingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos support = pos.below();
        return level.getBlockState(support).isFaceSturdy(level, support, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return POST;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt(100) == 0)) {
            return;
        }
        for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-LAVA_RADIUS, -1, -LAVA_RADIUS),
                pos.offset(LAVA_RADIUS, 0, LAVA_RADIUS))) {
            if (level.hasChunkAt(nearby) && level.getFluidState(nearby).is(FluidTags.LAVA)) {
                level.setBlockAndUpdate(pos, ImmortalersDelightBlocks.A_BUSH_LOG.get().defaultBlockState());
                return;
            }
        }
    }
}
