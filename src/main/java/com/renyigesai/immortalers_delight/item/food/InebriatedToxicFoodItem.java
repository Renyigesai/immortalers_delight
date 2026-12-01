package com.renyigesai.immortalers_delight.item.food;

import com.mojang.datafixers.util.Pair;
import com.renyigesai.immortalers_delight.api.ILivingEntityExtension;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.item.DrinkableItem;

@EventBusSubscriber
public class InebriatedToxicFoodItem extends DrinkableItem {
   private final boolean foil;
   private final boolean can_feed;

   public InebriatedToxicFoodItem(Item.Properties properties, boolean hasFoodEffectTooltip) {
      super(properties, hasFoodEffectTooltip, false);
      this.foil = false;
      this.can_feed = false;
   }

   public InebriatedToxicFoodItem(Item.Properties properties, boolean hasFoodEffectTooltip, boolean hasCustomTooltip) {
      super(properties, hasFoodEffectTooltip, hasCustomTooltip);
      this.foil = false;
      this.can_feed = false;
   }

   public InebriatedToxicFoodItem(Item.Properties properties, boolean hasFoodEffectTooltip, boolean hasCustomTooltip, boolean isFoil, boolean canFeed) {
      super(properties, hasFoodEffectTooltip, hasCustomTooltip);
      this.foil = isFoil;
      this.can_feed = canFeed;
   }

   public boolean isFoil(ItemStack p_41172_) {
      return this.foil;
   }

   public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, LivingEntity livingEntity) {
      addInebriatedEffect(stack, level, livingEntity);
      return super.finishUsingItem(stack, level, livingEntity);
   }

   public static void addInebriatedEffect(ItemStack stack, Level level, LivingEntity livingEntity) {
      Item item = stack.getItem();
      if (item.isEdible()) {
         for(Pair pair : stack.getFoodProperties(livingEntity).getEffects()) {
            if (!level.isClientSide && pair.getFirst() != null) {
               if (((MobEffectInstance)pair.getFirst()).getEffect() == ImmortalersDelightMobEffect.INEBRIATED.get()) {
                  int oldLv = livingEntity.hasEffect((MobEffect)ImmortalersDelightMobEffect.INEBRIATED.get()) ? livingEntity.getEffect((MobEffect)ImmortalersDelightMobEffect.INEBRIATED.get()).getAmplifier() : 0;
                  int oldTime = livingEntity.hasEffect((MobEffect)ImmortalersDelightMobEffect.INEBRIATED.get()) ? livingEntity.getEffect((MobEffect)ImmortalersDelightMobEffect.INEBRIATED.get()).getDuration() : 0;
                  int time = ((MobEffectInstance)pair.getFirst()).getDuration() + oldTime;
                  int lv = ((MobEffectInstance)pair.getFirst()).getAmplifier() > oldLv ? ((MobEffectInstance)pair.getFirst()).getAmplifier() : oldLv;
                  livingEntity.addEffect(new MobEffectInstance(((MobEffectInstance)pair.getFirst()).getEffect(), time, lv));
               } else {
                  livingEntity.addEffect((MobEffectInstance)pair.getFirst());
               }
            }
         }
      }

   }

   public static boolean addEffectWithoutCanBeAffected(LivingEntity livingEntity, MobEffectInstance pEffectInstance, @Nullable Entity source) {
      return ((ILivingEntityExtension)livingEntity).immortalers_delight$addEffectWithoutApplicabilityCheck(pEffectInstance, source);
   }

   public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag isAdvanced) {
      if (this.can_feed) {
         MutableComponent textValue = Component.translatable("tooltip.immortalers_delight.is_can_feed");
         tooltip.add(textValue.withStyle(ChatFormatting.YELLOW));
      }

      super.appendHoverText(stack, level, tooltip, isAdvanced);
   }
}
