package com.renyigesai.immortalers_delight.item.weapon;

import com.renyigesai.immortalers_delight.potion.ErythrovelitisMobEffect;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class ColumnarGoldBladeItem extends BoneKnifeItem {
    public ColumnarGoldBladeItem(int type, Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(type, tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide && attacker.getMainHandItem() == stack) {
            if (getUseTime(stack) >= getMaxLoadTime()) {
                ErythrovelitisMobEffect.addExposure(target, 1200);
            }
            setUseTime(stack, 0);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.immortalers_delight.columnar_gold_blade").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
