package com.renyigesai.immortalers_delight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 活塞基础方块类，继承自 DirectionalBlock，用于处理活塞方块的行为，包括放置、触发、移动方块等操作。
 */
public class MetalCaltropBlock extends DirectionalBlock {
    // 定义实体伤害值
    private float entity_damage = 1.0F;
    // 定义活塞的扩展状态属性，用于表示活塞是否处于扩展状态
    public static final BooleanProperty EXTENDED = BlockStateProperties.EXTENDED;
    // 触发活塞扩展的事件编号
    public static final int TRIGGER_EXTEND = 0;
    // 触发活塞收缩的事件编号
    public static final int TRIGGER_CONTRACT = 1;
    // 触发活塞掉落的事件编号
    public static final int TRIGGER_DROP = 2;
    // 活塞平台的厚度
    public static final float PLATFORM_THICKNESS = 4.0F;
    // 活塞面向东方时的碰撞形状
    protected static final VoxelShape EAST_AABB = Block.box(1.0D, 1.0D, 1.0D, 12.0D, 15.0D, 15.0D);
    // 活塞面向西方时的碰撞形状
    protected static final VoxelShape WEST_AABB = Block.box(4.0D, 1.0D, 1.0D, 15.0D, 15.0D, 15.0D);
    // 活塞面向南方时的碰撞形状
    protected static final VoxelShape SOUTH_AABB = Block.box(1.0D, 1.0D, 1.0D, 15.0D, 15.0D, 12.0D);
    // 活塞面向北方时的碰撞形状
    protected static final VoxelShape NORTH_AABB = Block.box(1.0D, 1.0D, 4.0D, 15.0D, 15.0D, 15.0D);
    // 活塞面向上方时的碰撞形状
    protected static final VoxelShape UP_AABB = Block.box(1.0D, 1.0D, 1.0D, 15.0D, 12.0D, 15.0D);
    // 活塞面向下方时的碰撞形状
    protected static final VoxelShape DOWN_AABB = Block.box(1.0D, 4.0D, 1.0D, 15.0D, 15.0D, 15.0D);
    // 表示该活塞是否为粘性活塞
    private final boolean isSticky;

    /**
     * 构造函数，初始化活塞方块的属性。
     * @param pIsSticky 是否为粘性活塞
     * @param pProperties 方块的行为属性
     */
    public MetalCaltropBlock(boolean pIsSticky, Properties pProperties) {
        super(pProperties);
        // 注册默认的方块状态，包括面向方向和扩展状态
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EXTENDED, Boolean.valueOf(false)));
        this.isSticky = pIsSticky;
    }

    public MetalCaltropBlock(boolean pIsSticky, float entity_damage,Properties pProperties) {
        super(pProperties);
        // 注册默认的方块状态，包括面向方向和扩展状态
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EXTENDED, Boolean.valueOf(false)));
        this.isSticky = pIsSticky;
        this.entity_damage = entity_damage;
    }

    /**
     * 根据方块状态返回其碰撞形状。
     * @param pState 方块状态
     * @param pLevel 方块所在的世界
     * @param pPos 方块的位置
     * @param pContext 碰撞上下文
     * @return 方块的碰撞形状
     */
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        if (!pState.getValue(EXTENDED)) {
            // 根据活塞的面向方向返回对应的碰撞形状
            switch ((Direction)pState.getValue(FACING)) {
                case DOWN:
                    return DOWN_AABB;
                case UP:
                default:
                    return UP_AABB;
                case NORTH:
                    return NORTH_AABB;
                case SOUTH:
                    return SOUTH_AABB;
                case WEST:
                    return WEST_AABB;
                case EAST:
                    return EAST_AABB;
            }
        } else {
            // 未扩展时返回完整方块的形状
            return Shapes.block();
        }
    }

    /**
     * 获取方块放置时的状态。
     * @param pContext 方块放置上下文
     * @return 方块放置时的状态
     */
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return this.defaultBlockState()
                .setValue(FACING, pContext.getNearestLookingDirection().getOpposite())
                .setValue(EXTENDED, Boolean.valueOf(false));
    }

    /**
     * 检查活塞周围的方块是否提供信号。
     * @param pSignalGetter 信号获取器
     * @param pPos 方块的位置
     * @param pDirection 活塞的面向方向
     * @return 是否有信号
     */
    private boolean getNeighborSignal(SignalGetter pSignalGetter, BlockPos pPos, Direction pDirection) {
        // 检查除面向方向外的其他方向是否有信号
        for(Direction direction : Direction.values()) {
            if (direction != pDirection && pSignalGetter.hasSignal(pPos.relative(direction), direction)) {
                return true;
            }
        }
        // 检查下方是否有信号
        if (pSignalGetter.hasSignal(pPos, Direction.DOWN)) {
            return true;
        } else {
            BlockPos blockpos = pPos.above();
            // 检查上方周围的方块是否有信号
            for(Direction direction1 : Direction.values()) {
                if (direction1 != Direction.DOWN && pSignalGetter.hasSignal(blockpos.relative(direction1), direction1)) {
                    return true;
                }
            }
            return false;
        }
    }

   public void entityInside(BlockState state, Level pLevel, BlockPos pPos, Entity pEntity) {
       if (pEntity instanceof LivingEntity livingentity) {
           //造成伤害并添加buff，对非玩家生物造成的伤害不会致死
           if (livingentity instanceof Player || livingentity.getHealth() > entity_damage) {
               livingentity.hurt(pLevel.damageSources().cactus(), entity_damage);
           }
       }
   }
   /**
    * Returns the blockstate with the given rotation from the passed blockstate. If inapplicable, returns the passed
    * blockstate.
    * 根据给定的旋转方向旋转方块状态。如果不适用，则返回传入的方块状态。
    * 
    * @param pState 要旋转的方块状态
    * @param pRot   旋转方向
    * @return 旋转后的方块状态
    * @deprecated call via {@link BlockStateBase#rotate} whenever
    * possible. Implementing/overriding is fine.
    */
   @Deprecated
   public BlockState rotate(BlockState pState, Rotation pRot) {
      // 根据旋转方向更新方块的朝向属性
      return pState.setValue(FACING, pRot.rotate(pState.getValue(FACING)));
   }

   /**
    * 根据给定的旋转方向旋转方块状态，考虑方块是否伸展的情况。
    * 
    * @param state     要旋转的方块状态
    * @param world     方块所在的世界访问器
    * @param pos       方块的位置
    * @param direction 旋转方向
    * @return 旋转后的方块状态
    */
   public BlockState rotate(BlockState state, net.minecraft.world.level.LevelAccessor world, BlockPos pos, Rotation direction) {
       // 如果方块处于伸展状态，则不进行旋转，直接返回原状态；否则调用父类的旋转方法
       return state.getValue(EXTENDED) ? state : super.rotate(state, world, pos, direction);
   }

   /**
    * Returns the blockstate with the given mirror of the passed blockstate. If inapplicable, returns the passed
    * blockstate.
    * 根据给定的镜像方式镜像方块状态。如果不适用，则返回传入的方块状态。
    * 
    * @param pState 要镜像的方块状态
    * @param pMirror 镜像方式
    * @return 镜像后的方块状态
    * @deprecated call via {@link BlockStateBase#mirror} whenever
    * possible. Implementing/overriding is fine.
    */
   @Deprecated
   public BlockState mirror(BlockState pState, Mirror pMirror) {
      // 根据镜像方式获取旋转方向，然后旋转方块状态
      return pState.rotate(pMirror.getRotation(pState.getValue(FACING)));
   }

   /**
    * 创建方块状态定义，添加方块的朝向和伸展属性。
    * 
    * @param pBuilder 方块状态定义构建器
    */
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
      // 向构建器中添加方块的朝向和伸展属性
      pBuilder.add(FACING, EXTENDED);
   }

   /**
    * 判断方块是否使用形状进行光照遮挡。
    * 
    * @param pState 方块状态
    * @return 如果方块处于伸展状态则返回true，否则返回false
    */
   public boolean useShapeForLightOcclusion(BlockState pState) {
      // 根据方块的伸展属性判断是否使用形状进行光照遮挡
      return pState.getValue(EXTENDED);
   }

   /**
    * 判断方块是否可用于路径计算。
    * 
    * @param pState 方块状态
    * @param pLevel 方块所在的世界
    * @param pPos   方块的位置
    * @param pType  路径计算类型
    * @return 始终返回false，表示方块不可用于路径计算
    */
   public boolean isPathfindable(BlockState pState, BlockGetter pLevel, BlockPos pPos, PathComputationType pType) {
      // 活塞方块不可用于路径计算，返回false
      return false;
   }
}