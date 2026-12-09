//package com.renyigesai.immortalers_delight.block;
//
//import net.minecraft.advancements.Advancement;
//import net.minecraft.core.BlockPos;
//import net.minecraft.core.Direction;
//import net.minecraft.resources.ResourceLocation;
//import net.minecraft.server.level.ServerLevel;
//import net.minecraft.server.level.ServerPlayer;
//import net.minecraft.sounds.SoundEvents;
//import net.minecraft.sounds.SoundSource;
//import net.minecraft.util.RandomSource;
//import net.minecraft.world.entity.item.FallingBlockEntity;
//import net.minecraft.world.item.ItemStack;
//import net.minecraft.world.item.Items;
//import net.minecraft.world.item.context.BlockPlaceContext;
//import net.minecraft.world.level.BlockGetter;
//import net.minecraft.world.level.Level;
//import net.minecraft.world.level.LevelAccessor;
//import net.minecraft.world.level.block.Block;
//import net.minecraft.world.level.block.Blocks;
//import net.minecraft.world.level.block.Fallable;
//import net.minecraft.world.level.block.FallingBlock;
//import net.minecraft.world.level.block.state.BlockBehaviour;
//import net.minecraft.world.level.block.state.BlockState;
//import net.minecraft.world.level.block.state.StateDefinition;
//import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//import net.minecraft.world.level.block.state.properties.IntegerProperty;
//import net.minecraft.world.level.storage.loot.LootParams;
//import net.minecraft.world.phys.AABB;
//import net.minecraft.world.phys.shapes.CollisionContext;
//import net.minecraft.world.phys.shapes.Shapes;
//import net.minecraft.world.phys.shapes.VoxelShape;
//import org.jetbrains.annotations.NotNull;
//
//import javax.annotation.Nullable;
//import java.util.Collections;
//import java.util.List;
//
//public class PeatLayerBlock extends Block implements Fallable {
//    public static final int MAX_HEIGHT = 8;
//    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
//
//    protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[]{
//            Shapes.empty(),
//            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D),
//            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D),
//            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 6.0D, 16.0D),
//            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D),
//            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 10.0D, 16.0D),
//            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 12.0D, 16.0D),
//            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.0D, 16.0D),
//            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D)
//    };
//
//    public PeatLayerBlock(BlockBehaviour.Properties properties) {
//        super(properties);
//        this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 1));
//    }
//
//    @Override
//    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
//        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
//    }
//
//    @Override
//    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
//        // 与雪片一致，避免实体站在半空
//        return SHAPE_BY_LAYER[state.getValue(LAYERS) - 1];
//    }
//
//    /* ---------------- 重力检测与下落逻辑 ---------------- */
//
//    @Override
//    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
//        level.scheduleTick(pos, this, 2);
//    }
//
//    @Override
//    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
//        level.scheduleTick(pos, this, 2);
//        return super.updateShape(state, facing, facingState, level, pos, facingPos);
//    }
//
//    @Override
//    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
//        // 下方如果是空气或可穿透方块，则下落
//        if (FallingBlock.isFree(level.getBlockState(pos.below())) && pos.getY() >= level.getMinBuildHeight()) {
//            // 一次只下落 1 层，还是整坨下落？
//            // 物理直觉：顶部或整块剥落下落。这里设计为整块下落，或每次剥离 1 层。
//            // 推荐逻辑：下落当前 state。
//            FallingBlockEntity.fall(level, pos, state);
//        }
//    }
//
//    /**
//     * 重写着陆回调：实现层数增加与压实为煤炭块的核心逻辑
//     */
//    @Override
//    public void onLand(Level level, @NotNull BlockPos pos, @NotNull BlockState fallingState, @NotNull BlockState hitState, @NotNull FallingBlockEntity entity) {
//        if (level.isClientSide) return;
//
//        BlockPos targetPos = pos;
////        BlockState targetState = level.getBlockState(targetPos);
//        BlockState  targetState =  hitState;
//
//        // 如果落地位置下方才是被击中的方块（处理实体落入当前格子的边界差异）
//        if (!targetState.is(this)) {
//            BlockPos belowPos = pos.below();
//            if (level.getBlockState(belowPos).is(this)) {
//                targetPos = belowPos;
//                targetState = level.getBlockState(targetPos);
//            } else System.out.println("下方也不是泥炭");
//        }
//
//        // 落地目标是泥炭方块
//        if (targetState.is(this)) {
//            System.out.println("是泥炭");
//            int currentLayers = targetState.getValue(LAYERS);
//            int fallingLayers = fallingState.hasProperty(LAYERS) ? fallingState.getValue(LAYERS) : 1;
//            System.out.println("层数：" + currentLayers + " " + fallingLayers);
//            if (currentLayers < MAX_HEIGHT) {
//                System.out.println("小于8层");
//                // 1. 厚度 + 落下层的厚度（最高不超过 8）
//                int newLayers = Math.min(MAX_HEIGHT, currentLayers + fallingLayers);
//                level.setBlock(targetPos, targetState.setValue(LAYERS, newLayers), Block.UPDATE_ALL);
//                level.playSound(null, targetPos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
//
//                System.out.println("泥炭叠加一层");
//                // 如果正好原本就是8层，再落下一块直接压实；或者合并后超出直接压实
//                if (currentLayers == MAX_HEIGHT) {
//                    compactToCoal(level, targetPos);
//                }
//            } else {
//                // 2. 当前已经是 8 层完整方块，再有泥炭落下 -> 压实为煤炭块
//                compactToCoal(level, targetPos);
//
//                System.out.println("压实");
//            }
//        } else System.out.println("不是泥炭");
//    }
//
//    /**
//     * 压实为煤炭块并触发进度
//     */
//    private void compactToCoal(Level level, BlockPos pos) {
//        level.setBlock(pos, Blocks.COAL_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
//        level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6F, 0.5F);
//
//        // 触发挑战进度：检索周围 10 格内的玩家
//        if (level instanceof ServerLevel serverLevel) {
//            AABB searchBox = new AABB(pos).inflate(10.0D);
//            List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, searchBox);
//
//            ResourceLocation advId = new ResourceLocation("immortalers_delight", "peat_to_coal");
//            Advancement adv = serverLevel.getServer().getAdvancements().getAdvancement(advId);
//
//            if (adv != null) {
//                for (ServerPlayer player : players) {
//                    player.getAdvancements().award(adv, "compact_peat"); // criteria 名称对应 json
//                }
//            }
//        }
//    }
//
//    /* ---------------- 破坏掉落相应数量煤炭 ---------------- */
//
//    @Override
//    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
//        int layers = state.getValue(LAYERS);
//        // 每 1 层掉落 1 个煤炭（或者你指定的泥炭物品）
//        return Collections.singletonList(new ItemStack(Items.COAL, layers));
//    }
//
//    /* ---------------- 方块放置与层叠交互 ---------------- */
//
//    @Override
//    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
//        int i = state.getValue(LAYERS);
//        if (context.getItemInHand().is(this.asItem()) && i < MAX_HEIGHT) {
//            return context.replacingClickedOnBlock() ? context.getClickedFace() == Direction.UP : true;
//        }
//        return i == 1;
//    }
//
//    @Nullable
//    @Override
//    public BlockState getStateForPlacement(BlockPlaceContext context) {
//        BlockState current = context.getLevel().getBlockState(context.getClickedPos());
//        if (current.is(this)) {
//            int currentLayers = current.getValue(LAYERS);
//            return current.setValue(LAYERS, Math.min(MAX_HEIGHT, currentLayers + 1));
//        }
//        return super.getStateForPlacement(context);
//    }
//
//    @Override
//    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
//        builder.add(LAYERS);
//    }
//}
package com.renyigesai.immortalers_delight.block;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class PeatLayerBlock extends Block implements Fallable {
    public static final int MAX_HEIGHT = 8;
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
    public static final BooleanProperty FALLING = BlockStateProperties.FALLING;

    protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[]{
            Shapes.empty(),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 6.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 10.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 12.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D)
    };

    public PeatLayerBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 1).setValue(FALLING,false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // 注意：1层时碰撞箱为 empty，实体会直接穿过 1 层落到地面，所以 1 层必须能被下落物覆盖
        return SHAPE_BY_LAYER[state.getValue(LAYERS) - 1];
    }

    /* ---------------- 重力检测与下落 ---------------- */

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        level.scheduleTick(pos, this, 2);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
        level.scheduleTick(pos, this, 2);
        return super.updateShape(state, facing, facingState, level, pos, facingPos);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        // 如果下方是空气/流体，或者下方是未满 8 层的泥炭，也允许继续下落合并！
        boolean canFallIntoBelowPeat = belowState.is(this) && belowState.getValue(LAYERS) < MAX_HEIGHT;
        if ((FallingBlock.isFree(belowState) || canFallIntoBelowPeat) && pos.getY() >= level.getMinBuildHeight()) {
            FallingBlockEntity.fall(level, pos, state.setValue(FALLING, true));
        }
    }

    /* ---------------- 核心修复：双通道接管着陆与破碎 ---------------- */

    /**
     * 通道 1：当落点原本是空气、草、或 1 层泥炭（canBeReplaced == true）时触发
     */
    @Override
    public void onLand(Level level, BlockPos pos, BlockState pFallingState, BlockState hitState, FallingBlockEntity entity) {
        if (level.isClientSide) return;

        // 确保落地后的最终方块状态 falling 属性还原为 false
        BlockState fallingState = pFallingState.setValue(FALLING, false);
        // 情况 1：落入 1~7 层泥炭内部，hitState 是被覆盖的泥炭
        if (hitState.is(this)) {
            int baseLayers = hitState.getValue(LAYERS);
            int addedLayers = fallingState.hasProperty(LAYERS) ? fallingState.getValue(LAYERS) : 1;
            applyPeatMerge(level, pos, baseLayers, addedLayers);
            return;
        }

        // 情况 2：落在 8 层满泥炭顶上，fallingState 刚被原版放在了 pos（8层泥炭的上方）
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (belowState.is(this) && belowState.getValue(LAYERS) == MAX_HEIGHT) {
            // 在上方空气格放置一层的泥炭，将下方 8 层压实为煤炭块
            compactToCoal(level, belowPos);
            level.setBlockAndUpdate(pos,this.defaultBlockState());
        }

        // 情况 3：普通着陆（落到实心地面上），把 falling 还原为 false
        level.setBlock(pos, fallingState, Block.UPDATE_ALL);
    }

    /**
     * 通道 2：当落点是 2~8 层泥炭，或其他不完整方块（半砖、楼梯、箱子等，canBeReplaced == false）时触发！
     */
    @Override
    public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity entity) {
        if (level.isClientSide) return;

        BlockState currentState = level.getBlockState(pos);
        BlockState belowState = level.getBlockState(pos.below());
        BlockState fallingState = entity.getBlockState();
        int fallingLayers = fallingState.hasProperty(LAYERS) ? fallingState.getValue(LAYERS) : 1;

        // 情况 A：卡在了 2~7 层泥炭的同一格坐标内（因为泥炭高度 < 1 格，实体中心点仍在 pos）
        if (currentState.is(this)) {
            entity.dropItem = false; // 阻止原版掉出物品！
            entity.disableDrop();
            entity.discard();
            applyPeatMerge(level, pos, currentState.getValue(LAYERS), fallingLayers);
            return;
        }

        // 情况 B：落在了完整的 8 层泥炭正上方（实体站在 8 层泥炭顶上，所以 pos 是空气，pos.below() 才是 8 层泥炭）
        if (currentState.isAir() && belowState.is(this) && belowState.getValue(LAYERS) == MAX_HEIGHT) {
            entity.dropItem = false; // 阻止原版掉出物品！
            entity.disableDrop();
            entity.discard();
            compactToCoal(level, pos.below());
            return;
        }

        // 情况 C：落在了其他不完整方块（如半砖、告示牌、火把）上
        // 保持原版默认行为（entity.dropItem 默认为 true，会自动变成掉落物），无需额外处理
    }

    /**
     * 统一处理层数叠加与压实逻辑
     */
    private void applyPeatMerge(Level level, BlockPos targetPos, int baseLayers, int addedLayers) {
        int totalLayers = baseLayers + addedLayers;

        if (totalLayers > MAX_HEIGHT) {
            // 超过 8 层（例如 8 层再落 1 层，或 5 层落 4 层）：压实为煤炭块！
            compactToCoal(level, targetPos);
            // 可选：如果有多余的层数（比如 8 层上落了 3 层，压实后还剩 2 层），可在上方生成剩余层数：
            int remainder = totalLayers - MAX_HEIGHT - 1;
            if (remainder > 0 && level.getBlockState(targetPos.above()).isAir()) {
                level.setBlock(targetPos.above(), this.defaultBlockState().setValue(LAYERS, remainder), Block.UPDATE_ALL);
            }
        } else {
            // 未超过 8 层：更新厚度
            level.setBlock(targetPos, this.defaultBlockState().setValue(LAYERS, totalLayers), Block.UPDATE_ALL);
            level.playSound(null, targetPos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
        }
    }

    private void compactToCoal(Level level, BlockPos pos) {
        level.setBlock(pos, Blocks.COAL_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6F, 0.5F);

        if (level instanceof ServerLevel serverLevel) {
            AABB searchBox = new AABB(pos).inflate(10.0D);
            List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, searchBox);

            ResourceLocation advId = new ResourceLocation("immortalers_delight", "peat_to_coal");
            Advancement adv = serverLevel.getServer().getAdvancements().getAdvancement(advId);

            if (adv != null) {
                for (ServerPlayer player : players) {
                    player.getAdvancements().award(adv, "compact_peat");
                }
            }
        }
    }

    /* ---------------- 破坏掉落与交互 ---------------- */

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        int layers = state.getValue(LAYERS);
        return Collections.singletonList(new ItemStack(Items.COAL, layers));
    }
    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        int currentLayers = state.getValue(LAYERS);

        // 特征 1：玩家手持泥炭物品右键叠加
        if (context.getItemInHand().is(this.asItem()) && currentLayers < MAX_HEIGHT) {
            return !context.replacingClickedOnBlock() || context.getClickedFace() == Direction.UP;
        }

        // 特征 2：FallingBlockEntity 从正上方落入此格（DirectionalPlaceContext 且手持为空）
        // 只要当前泥炭未满 8 层（或者满 8 层准备压实为煤炭块），都允许下落实体直接替换并进入 onLand 合并！
        if (context instanceof DirectionalPlaceContext && context.getItemInHand().isEmpty() && context.getClickedFace() == Direction.UP) {
            return true;
        }
        return currentLayers == 1;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState current = context.getLevel().getBlockState(context.getClickedPos());
        if (current.is(this)) {
            int currentLayers = current.getValue(LAYERS);
            return current.setValue(LAYERS, Math.min(MAX_HEIGHT, currentLayers + 1));
        }
        return super.getStateForPlacement(context);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS).add(FALLING);
    }
}

