package com.renyigesai.immortalers_delight.block.food;

import com.renyigesai.immortalers_delight.block.SpoonBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class StewedRottenMeatPot extends SpoonBlock {
    public static final VoxelShape BOX = box(0.0D,0.0D,0.0D,16.0D,14.0D,16.0D);

    public StewedRottenMeatPot(Properties p_49795_, Supplier<Item> spoonItem) {
        super(p_49795_, spoonItem);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BOX;
    }

    @Override
    public ItemStack getRemainItem() {
        return new ItemStack(Items.DECORATED_POT);
    }
}
