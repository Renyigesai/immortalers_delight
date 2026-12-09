package com.renyigesai.immortalers_delight.block.sextlotus_lantern;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LotusLightGhostBlock extends Block implements SimpleWaterloggedBlock {
    // 建议最大衰变距离设为 7~8。如果距离太大，性能损耗成指数增加。
    public static final int MAX_DISTANCE = 7;
    public static final IntegerProperty DISTANCE = BlockStateProperties.DISTANCE;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public LotusLightGhostBlock(BlockBehaviour.Properties properties) {
        super(properties
                .noCollission()
                .noOcclusion()
                .air() // 标记为 air，让寻路和内部判定视作空气
                .replaceable() // 告诉 FlowingFluid：我和火把一样可以被随意替换/流过
//                .liquid()      // 标记为流体属性，流体寻路算法会把它当空气层计算下坡坡度
                .lightLevel(state -> 15) // 发出 15 级光照
        );
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(DISTANCE, MAX_DISTANCE)
                .setValue(WATERLOGGED, false));
    }

    // 允许玩家直接在其所在位置放置方块将其替换
    // 允许任何方块（包括流体流动）直接替换它
    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        return true;
    }

    // 核心重写：流体在做寻路检测时会调用此方法
    @Override
    public boolean canBeReplaced(BlockState state, Fluid fluid) {
        return true;
    }
    @Override
    public boolean canPlaceLiquid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        // 允许水注入（前提是目前尚未含水）
        if (!state.getValue(WATERLOGGED) && fluid == Fluids.WATER) {
            return true;
        }
        // 允许任何其他流体注入（比如岩浆，或者其他模组流体）将其冲刷覆盖
        return fluid != Fluids.WATER;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        // 情况 A：如果是水，且当前未含水 -> 设为含水状态（保留幽灵方块自身）
        if (!state.getValue(WATERLOGGED) && fluidState.getType() == Fluids.WATER) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(WATERLOGGED, true), Block.UPDATE_ALL);
                level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            }
            return true;
        }
        // 情况 B：如果是熔岩或其它流体 -> 幽灵方块被流体冲散消融，直接变为该流体方块
        else if (fluidState.getType() != Fluids.WATER) {
            if (!level.isClientSide()) {
                // 将自己替换为流体原本的方块表现（例如熔岩方块），不阻断流体蔓延
                level.setBlock(pos, fluidState.createLegacyBlock(), Block.UPDATE_ALL);
                level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            }
            return true;
        }

        return false;
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return Shapes.empty();
    }

//    @Override
//    public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pFacingPos) {
//        System.out.println("光源方块updateShape");
//        if (pState.getValue(WATERLOGGED)) {
//            pLevel.scheduleTick(pCurrentPos, Fluids.WATER, Fluids.WATER.getTickDelay(pLevel));
//        }
//        int neighborDist = getDistanceAt(pFacingState);
//        // 如果邻居发生变化，计划在 1 tick 后重新计算距离
//        if (neighborDist + 1 < pState.getValue(DISTANCE) || neighborDist == MAX_DISTANCE) {
//            System.out.println("光源方块准备计划刻更新");
//            pLevel.scheduleTick(pCurrentPos, this, 1);
//        } else System.out.println("光源方块新距离" + neighborDist);
//        return pState;
//    }


    /**
     * @return whether this block needs random ticking.
     */
    public boolean isRandomlyTicking(BlockState pState) {
        return decaying(pState);
    }

    /**
     * Performs a random tick on a block.
     */
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        if (this.decaying(pState)) {
//            dropResources(pState, pLevel, pPos);
            pLevel.removeBlock(pPos, false);
        }

    }


    protected boolean decaying(BlockState pState) {
        return !pState.getValue(WATERLOGGED) && pState.getValue(DISTANCE) == 7;
    }

    @Override
    public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState,
                                  LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pFacingPos) {
        if (pState.getValue(WATERLOGGED)) {
            pLevel.scheduleTick(pCurrentPos, Fluids.WATER, Fluids.WATER.getTickDelay(pLevel));
        }

        // 对齐树叶源码：只要邻居不是源头(i != 1) 或者 距离不吻合，全部排队自检
        int i = getDistanceAt(pFacingState) + 1;
        if (i != 1 || pState.getValue(DISTANCE) != i) {
            pLevel.scheduleTick(pCurrentPos, this, 1);
        }
        return pState;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int i = MAX_DISTANCE;
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.values()) {
            mutablePos.setWithOffset(pos, direction);
            BlockState neighborState = level.getBlockState(mutablePos);
            i = Math.min(i, getDistanceAt(neighborState) + 1);
            if (i == 1) break;
        }

        if (i >= MAX_DISTANCE) {
            // 距离断开，自杀蒸发
            BlockState replaceState = state.getValue(WATERLOGGED)
                    ? Fluids.WATER.defaultFluidState().createLegacyBlock()
                    : Blocks.AIR.defaultBlockState();

            level.setBlock(pos, replaceState, Block.UPDATE_ALL);
        } else if (state.getValue(DISTANCE) != i) {
            // 关键点：如果距离发生变化，必须使用 Flag 3 (UPDATE_ALL)！
            // 这样当前方块 distance 增加后，才能通过 updateShape 逼迫邻居也把 distance 增加上去
            level.setBlock(pos, state.setValue(DISTANCE, i), Block.UPDATE_ALL);
        }
    }

//    @Override
//    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
//        int i = MAX_DISTANCE;
//        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
//
//        for (Direction direction : Direction.values()) {
//            mutablePos.setWithOffset(pos, direction);
//            BlockState neighborState = level.getBlockState(mutablePos);
//            i = Math.min(i, getDistanceAt(neighborState) + 1);
//            if (i == 1) break;
//        }
//
//        if (i >= MAX_DISTANCE) {
//            // 距离已断开，直接腐烂蒸发（变回空气或水）
//            BlockState replaceState = state.getValue(WATERLOGGED)
//                    ? Fluids.WATER.defaultFluidState().createLegacyBlock()
//                    : Blocks.AIR.defaultBlockState();
//
//            level.setBlock(pos, replaceState, Block.UPDATE_ALL);
//        } else {
//            level.setBlock(pos, state.setValue(DISTANCE, i), 2); // 仅更新状态，不触发强物理更新
//        }
//    }
//    @Override
//    public void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
//        int i = MAX_DISTANCE;
//        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
//
//        for (Direction direction : Direction.values()) {
//            mutablePos.setWithOffset(pPos, direction);
//            BlockState neighborState = pLevel.getBlockState(mutablePos);
//            i = Math.min(i, getDistanceAt(neighborState) + 1);
//            if (i == 1) break;
//        }
//
//        if (i >= MAX_DISTANCE) {
//            // 距离已断开，直接腐烂蒸发（变回空气或水）
//            if (pState.getValue(WATERLOGGED)) {
//                pLevel.setBlock(pPos, Blocks.WATER.defaultBlockState(), 3);
//            } else {
//                pLevel.removeBlock(pPos, false);
//            }
//        } else {
//            pLevel.setBlock(pPos, pState.setValue(DISTANCE, i), 2); // 仅更新状态，不触发强物理更新
//        }
//    }

    private static int getDistanceAt(BlockState neighborState) {
        System.out.println("光源方块getDistanceAt" + neighborState);
        // 判断是否为源头：你的月莲灯方块
        if (neighborState.getBlock() instanceof SextlotusLanternBlock) {
            return 0;
        }
        // 如果是同类幽灵光源方块，返回其距离
        if (neighborState.getBlock() instanceof LotusLightGhostBlock) {
            return neighborState.getValue(DISTANCE);
        }
        // 其他遮挡物/普通方块
        return MAX_DISTANCE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE, WATERLOGGED);
    }

    @Override
    public FluidState getFluidState(BlockState pState) {
        return pState.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(pState);
    }

    @Override
    public boolean isAir(BlockState state) {
        return true;
    }

}
