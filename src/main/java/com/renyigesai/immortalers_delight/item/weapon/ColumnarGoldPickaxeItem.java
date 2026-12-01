package com.renyigesai.immortalers_delight.item.weapon;

import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ColumnarGoldPickaxeItem extends PickaxeItem {
    public ColumnarGoldPickaxeItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float speed = super.getDestroySpeed(stack, state);
        return state.getBlock().defaultDestroyTime() > 10.0F ? speed * 6.0F : speed;
    }
}
