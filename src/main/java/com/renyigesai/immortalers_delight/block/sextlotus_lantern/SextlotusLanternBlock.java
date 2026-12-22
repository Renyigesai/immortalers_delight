package com.renyigesai.immortalers_delight.block.sextlotus_lantern;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

public class SextlotusLanternBlock extends LanternBlock implements EntityBlock {

    /**
     * 红石供电状态属性：true=接收到红石信号（范围照明关闭），false=未接收（范围照明开启）
     */
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public SextlotusLanternBlock(Properties pProperties) {
        super(pProperties);
        // 设置默认状态
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(HANGING, Boolean.valueOf(false))
                .setValue(WATERLOGGED, Boolean.valueOf(false))
                .setValue(POWERED, false));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new SextlotusLanternBlockEntity(pPos, pState);
    }
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(HANGING, WATERLOGGED, POWERED);
    }

    @Override
    public void onPlace(BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pMovedByPiston) {
        super.onPlace(pState, pLevel, pPos, pOldState, pMovedByPiston);
        if (!pLevel.isClientSide && !pOldState.is(pState.getBlock())) {
            spreadLightGhostBlocks(pLevel, pPos);
        }
    }

    private void spreadLightGhostBlocks(Level level, BlockPos startPos) {
        int maxReach = 7; // 允许蔓延的最大范围

        // 队列记录：坐标与当前距离
        java.util.Queue<BlockPos> queue = new java.util.LinkedList<>();
        java.util.Map<BlockPos, Integer> distMap = new java.util.HashMap<>();

        // 保护起始点：将月莲灯自身记录为距离 0，且绝对不能被替换！
        distMap.put(startPos, 0);

        // 仅把月莲灯相邻的 6 个方向作为扩散的起点加入队列
        for (Direction dir : Direction.values()) {
            BlockPos adjacent = startPos.relative(dir);
            BlockState adjState = level.getBlockState(adjacent);

            // 只有空气或水才能充当光源载体
            if (adjState.isAir() || (adjState.is(Blocks.WATER) && adjState.getFluidState().isSource())) {
                distMap.put(adjacent, 1);
                queue.add(adjacent);
            }
        }

        // BFS 广度蔓延
        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();
            int currentDist = distMap.get(current);

            // 在该位置放置光源方块
            BlockState currentState = level.getBlockState(current);
            boolean isWater = currentState.is(Blocks.WATER) && currentState.getFluidState().isSource();

            BlockState ghostState = ImmortalersDelightBlocks.LOTUS_LIGHT_GHOST.get().defaultBlockState()
                    .setValue(LotusLightGhostBlock.DISTANCE, Math.min(currentDist, LotusLightGhostBlock.MAX_DISTANCE))
                    .setValue(LotusLightGhostBlock.WATERLOGGED, isWater);

            /*
             * Flag 参数极其关键：
             * 2: 发送给客户端（更新渲染）
             * 16: 阻止相邻方块收到更新事件（Prevent neighbor reactions）
             * 合并使用 2 | 16 = 18。这样放置光源绝对不会导致月莲灯触发 canSurvive 掉落！
             */
            level.setBlock(current, ghostState, 18);

            // 如果已经达到最大蔓延距离，不再继续向周围寻路
            if (currentDist >= maxReach) {
                continue;
            }

            // 继续向四周遍历
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);

                // 如果未访问过
                if (!distMap.containsKey(next)) {
                    BlockState nextState = level.getBlockState(next);
                    // 只有是空气或水，才允许继续穿透并蔓延
                    if (nextState.isAir() || (nextState.is(Blocks.WATER) && nextState.getFluidState().isSource())) {
                        distMap.put(next, currentDist + 1);
                        queue.add(next);
                    }
                }
            }
        }
    }


}
