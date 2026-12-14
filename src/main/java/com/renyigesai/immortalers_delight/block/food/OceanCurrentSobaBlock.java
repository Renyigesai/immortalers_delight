package com.renyigesai.immortalers_delight.block.food;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import vectorwing.farmersdelight.common.block.FeastBlock;

import java.util.function.Supplier;

public class OceanCurrentSobaBlock extends FeastBlock {

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    public OceanCurrentSobaBlock(Properties properties, Supplier<Item> servingItem, boolean hasLeftovers) {
        super(properties, servingItem, hasLeftovers);
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int servings = state.getValue(SERVINGS);
        boolean open = state.getValue(OPEN);
        if (servings > 0 && open && hand == InteractionHand.MAIN_HAND && player.getMainHandItem().isEmpty()
                && player.getOffhandItem().is(Items.BOWL)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (servings == 0) {
            level.destroyBlock(pos, true, player);
        } else if (open && player.getItemInHand(hand).is(Items.BOWL)) {
            InteractionResult result = takeServing(level, pos, state, player, hand);
            BlockState remaining = level.getBlockState(pos);
            if (result.consumesAction() && remaining.is(this) && remaining.getValue(SERVINGS) == 0) {
                level.destroyBlock(pos, true, player);
            }
            return result;
        } else {
            level.setBlock(pos, state.setValue(OPEN, !open), Block.UPDATE_ALL);
        }
        return InteractionResult.CONSUME;
    }

}
