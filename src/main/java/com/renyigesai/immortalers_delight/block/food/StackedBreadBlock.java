package com.renyigesai.immortalers_delight.block.food;

import com.renyigesai.immortalers_delight.block.StackedFoodBlock;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class StackedBreadBlock extends StackedFoodBlock {

    public StackedBreadBlock(Properties p_54120_, Supplier<Item> servingItem, Supplier<Item> pileItem, int pilePerItem) {
        super(p_54120_, servingItem, pileItem, pilePerItem);
    }
}
