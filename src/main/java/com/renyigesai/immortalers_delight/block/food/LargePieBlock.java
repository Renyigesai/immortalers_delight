package com.renyigesai.immortalers_delight.block.food;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.block.PieBlock;
import vectorwing.farmersdelight.common.registry.ModSounds;
import vectorwing.farmersdelight.common.utility.ItemUtils;

import java.util.function.Supplier;

public class LargePieBlock extends PieBlock {
    public static final BooleanProperty HALF = BooleanProperty.create("half");
    public LargePieBlock(Properties properties, Supplier<Item> pieSlice) {
        super(properties, pieSlice);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(BITES, 0)
                .setValue(HALF,true)
        );
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF);
    }

    protected @NotNull InteractionResult consumeBite(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, Player player) {
        if (!player.canEat(false)) {
            return InteractionResult.PASS;
        } else if (state.getValue(HALF)){
            ItemStack sliceStack = this.getPieSliceItem();
            ItemStack sliceCopy = sliceStack.copy();
            sliceCopy.finishUsingItem(level,player);

            level.setBlock(pos, (BlockState)state.setValue(HALF,false), 3);

            level.playSound((Player)null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 0.8F);
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), (double)pos.getX() + 0.5, (double)pos.getY() + 0.3, (double)pos.getZ() + 0.5, 3, 0.1, 0.1, 0.1, 0.001);
            }

            return InteractionResult.SUCCESS;
        } else {
            return super.consumeBite(level, pos, state.setValue(HALF,true), player);
        }
    }

    @Override
    protected @NotNull InteractionResult cutSlice(Level level, BlockPos pos, BlockState state, Player player) {
        ItemStack mainHand = player.getMainHandItem();
        Item knife = com.renyigesai.immortalers_delight.util.ItemUtils.isKnives(mainHand)
                ? mainHand.getItem() : player.getOffhandItem().getItem();
        return cutSlice(level, pos, state, player, knife);
    }

    protected @NotNull InteractionResult cutSlice(Level level, BlockPos pos, BlockState state, Player player, Item knife) {
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;

        int bites = state.getValue(BITES);
        if (state.getValue(HALF)) {
            level.setBlock(pos, state.setValue(HALF, false), Block.UPDATE_ALL);
        } else if (bites < getMaxBites() - 1) {
            level.setBlock(pos, state.setValue(HALF, true).setValue(BITES, bites + 1), Block.UPDATE_ALL);
        } else {
            level.removeBlock(pos, false);
        }

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.3;
        double z = pos.getZ() + 0.5;
        Direction direction = player.getDirection().getOpposite();
        ItemUtils.spawnItemEntity(level, getPieSliceItem(), x, y, z,
                direction.getStepX() * 0.15, 0.05, direction.getStepZ() * 0.15);
        level.playSound(null, pos, ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), SoundSource.PLAYERS, 0.8F, 0.8F);
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                x, y, z, 3, 0.1, 0.1, 0.1, 0.001);
        player.awardStat(Stats.ITEM_USED.get(knife));
        return InteractionResult.CONSUME;
    }
}
