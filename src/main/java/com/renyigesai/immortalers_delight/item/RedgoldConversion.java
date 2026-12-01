package com.renyigesai.immortalers_delight.item;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import vectorwing.farmersdelight.common.registry.ModItems;

import javax.annotation.Nullable;

public final class RedgoldConversion {
    private RedgoldConversion() {}

    @Nullable
    public static Item getOutput(Item input) {
        if (input == Items.GOLD_BLOCK) return ImmortalersDelightItems.COLUMNAR_GOLD.get();
        if (input == ModItems.GOLDEN_KNIFE.get()) return ImmortalersDelightItems.COLUMNAR_GOLD_BLADE.get();
        if (input == Items.GOLDEN_PICKAXE) return ImmortalersDelightItems.COLUMNAR_GOLD_PICKAXE.get();
        return null;
    }

    public static ItemStack transform(ItemStack input) {
        Item output = getOutput(input.getItem());
        return output == null ? ItemStack.EMPTY : new ItemStack(output, input.getCount());
    }
}
