package com.renyigesai.immortalers_delight.item.food.boost_other;

import com.renyigesai.immortalers_delight.item.EnchantAbleFoodItem;
import com.renyigesai.immortalers_delight.item.PowerfulAbleFoodItem;
import com.renyigesai.immortalers_delight.potion.PrehistoricPowersMobEffect;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class BoostOtherFoodItem extends PowerfulAbleFoodItem {
    private int type;

    public BoostOtherFoodItem(Properties properties, @Nullable FoodProperties powerFoodProperties, boolean hasFoodEffectTooltip, boolean hasCustomTooltip) {
        super(properties, powerFoodProperties, hasFoodEffectTooltip, hasCustomTooltip);
    }

    public BoostOtherFoodItem(Properties properties, @Nullable FoodProperties powerFoodProperties, boolean hasFoodEffectTooltip, boolean hasCustomTooltip, boolean isFoil) {
        super(properties, powerFoodProperties, hasFoodEffectTooltip, hasCustomTooltip, isFoil);
    }

    public BoostOtherFoodItem(Properties properties, @Nullable FoodProperties powerFoodProperties, boolean hasFoodEffectTooltip, boolean hasCustomTooltip, int toolTipColor, int type) {
        super(properties, powerFoodProperties, hasFoodEffectTooltip, hasCustomTooltip, toolTipColor);
        this.type = type;
    }

    public BoostOtherFoodItem(Properties properties, @Nullable FoodProperties powerFoodProperties, boolean hasFoodEffectTooltip, boolean hasCustomTooltip, boolean isFoil, int toolTipColor, int type) {
        super(properties, powerFoodProperties, hasFoodEffectTooltip, hasCustomTooltip, isFoil, toolTipColor);
        this.type = type;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        if (type==1) {
            if (consumer instanceof Player player && !player.level().isClientSide()) {
                CompoundTag nbt = player.getPersistentData();
                nbt.putBoolean(PrehistoricPowersMobEffect.USE_OLD_BUFFER,false); //添加临时强化标记
            }
        }

        return super.finishUsingItem(stack,level,consumer);
    }
}
