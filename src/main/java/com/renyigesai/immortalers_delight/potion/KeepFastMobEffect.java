package com.renyigesai.immortalers_delight.potion;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

public class KeepFastMobEffect extends BaseMobEffect {
   public KeepFastMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -39424);
   }

   public void applyEffectTickInControl(LivingEntity pEntity, int amplifier) {
      if (!pEntity.getCommandSenderWorld().isClientSide && pEntity instanceof Player player) {
         FoodData foodData = player.getFoodData();
         int foodLevel = foodData.getFoodLevel();
         float saturation = foodData.getSaturationLevel();
         int differenceValue = foodData.getLastFoodLevel() - foodData.getFoodLevel();
         if (differenceValue > 0 && player.getRandom().nextInt(amplifier + 2) != 0) {
            player.getFoodData().eat(differenceValue, 0.1F);
         }

         boolean isPowerful = DifficultyModeUtil.isPowerBattleMode();
         int time = player.hasEffect((MobEffect)ImmortalersDelightMobEffect.KEEP_A_FAST.get()) ? player.getEffect((MobEffect)ImmortalersDelightMobEffect.KEEP_A_FAST.get()).getDuration() : 0;
         if (time > 0 && isPowerful && player.isHurt()) {
            int healInterval = Math.max(1, 10 / (amplifier + 1));
            if (time % healInterval == 0 && foodLevel >= 9) {
               float health = 0.0F;
               if (time % 40 == 0) {
                  foodData.setFoodLevel(foodLevel - 1);
                  ++health;
               }

               if (saturation > 0.0F) {
                  health += (saturation > 1.0F ? 1.0F : saturation) * (float)(amplifier + 1);
                  foodData.setSaturation(saturation - 1.5F > 0.0F ? saturation - 1.5F : 0.0F);
               }

               player.heal(health);
            }
         }
      }

   }

   public void restoreFood(Player player, int amplifier) {
      FoodData foodData = player.getFoodData();
      int foodLevel = foodData.getFoodLevel();
      float saturation = foodData.getSaturationLevel();
      int effectiveAmplifier = this.getTruthUsingAmplifier(amplifier);
      if (foodLevel > 0) {
         foodData.eat(foodLevel, saturation / (float)(foodLevel * 2));
      }

      if (foodLevel * 2 > 20 && effectiveAmplifier > 1) {
         player.heal((float)(foodLevel * 2 - 20));
      }

      if (saturation * 2.0F >= 20.0F && effectiveAmplifier > 0) {
         player.heal(saturation * 2.0F - 20.0F);
      }

   }

   public boolean isDurationEffectTickInControl(int duration, int amplifier) {
      return true;
   }

   @EventBusSubscriber(
      modid = "immortalers_delight",
      bus = Bus.FORGE
   )
   public static class KeepFastPotionEffect {
      @SubscribeEvent
      public static void onAddToEntity(MobEffectEvent.Added event) {
         if (event != null && event.getEntity() != null) {
            Entity entity = event.getEntity();
            if (!entity.getCommandSenderWorld().isClientSide && event.getEffectInstance().getEffect() == ImmortalersDelightMobEffect.KEEP_A_FAST.get() && entity instanceof Player) {
               Player player = (Player)entity;
               if (!player.hasEffect((MobEffect)ImmortalersDelightMobEffect.KEEP_A_FAST.get()) || event.getOldEffectInstance() == null || event.getOldEffectInstance().getEffect() != ImmortalersDelightMobEffect.KEEP_A_FAST.get()) {
                  FoodData foodData = player.getFoodData();
                  foodData.setFoodLevel(foodData.getFoodLevel() / 2);
                  foodData.setSaturation(foodData.getSaturationLevel() / 2.0F);
               }
            }
         }

      }
   }
}
