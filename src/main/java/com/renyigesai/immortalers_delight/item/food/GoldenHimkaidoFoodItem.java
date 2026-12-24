package com.renyigesai.immortalers_delight.item.food;

import com.renyigesai.immortalers_delight.item.EnchantAbleFoodItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class GoldenHimkaidoFoodItem extends EnchantAbleFoodItem {
    private static final int EAT_DURATION = 20;
    private final int reverseDuration;

    private final int reverseAmplifier;

    public GoldenHimkaidoFoodItem(Properties properties, boolean hasFoodEffectTooltip, boolean hasCustomToolTip, boolean isFoil) {
        super(properties, hasFoodEffectTooltip, hasCustomToolTip, isFoil);
        reverseDuration = 0;
        reverseAmplifier = 0;
    }
    public GoldenHimkaidoFoodItem(Properties properties, boolean hasFoodEffectTooltip, boolean isFoil, int reverseLevel, int reverseTime) {
        super(properties, hasFoodEffectTooltip, true, isFoil);
        reverseDuration = reverseTime;
        reverseAmplifier = reverseLevel;
    }

    public int getReverseDuration() {return this.reverseDuration;}

    public int getReverseAmplifier() {return this.reverseAmplifier;}
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity) {
        ItemStack outStack = pStack.copy();
        return super.finishUsingItem(outStack,pLevel,pLivingEntity);
    }

    public int getUseDuration(ItemStack p_42933_) {
        return EAT_DURATION;
    }

    public UseAnim getUseAnimation(ItemStack p_42931_) {
        return UseAnim.EAT;
    }

    public InteractionResultHolder<ItemStack> use(Level p_42927_, Player p_42928_, InteractionHand p_42929_) {
        return ItemUtils.startUsingInstantly(p_42927_, p_42928_, p_42929_);
    }

}
