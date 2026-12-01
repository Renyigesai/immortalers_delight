package com.renyigesai.immortalers_delight.item.food;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import com.renyigesai.immortalers_delight.potion.immortaleffects.FreezeEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import vectorwing.farmersdelight.common.Configuration;

public class FrostyCrownMousseItem extends EdibleBlockFoodItem {
   public static final String EAT_THIS = "immortalers_delight_frosty_crown_mousse_eater";

   public FrostyCrownMousseItem(Block pBlock, Item.Properties pProperties, FoodProperties poweredFoodProperties, boolean hasCustomTooltip) {
      super(pBlock, pProperties, poweredFoodProperties, hasCustomTooltip);
   }

   public FrostyCrownMousseItem(Block pBlock, Item.Properties pProperties) {
      super(pBlock, pProperties);
   }

   protected void addAheadFoodEffect(ItemStack stack, Level level, LivingEntity livingEntity) {
      livingEntity.setIsInPowderSnow(true);
      if (!level.isClientSide()) {
         livingEntity.setSharedFlagOnFire(false);
      }

   }

   public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag isAdvanced) {
      if (Configuration.FOOD_EFFECT_TOOLTIP.get()) {
         MutableComponent textValue = Component.translatable("tooltip.immortalers_delight.frosty_crown_mousse");
         tooltip.add(textValue.withStyle(ChatFormatting.RED));
      }

      super.appendHoverText(stack, level, tooltip, isAdvanced);
   }

   public void onUseTick(Level pLevel, LivingEntity livingEntity, ItemStack pStack, int pRemainingUseDuration) {
      if (this.getUseDuration(pStack) - pRemainingUseDuration > 32) {
         this.addAheadFoodEffect(pStack, livingEntity.level(), livingEntity);
      }

      if (pRemainingUseDuration == 1) {
         this.addEatEffect(pStack, pLevel, livingEntity);
         if (!livingEntity.isAlive() || livingEntity.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES) || livingEntity.level().isClientSide()) {
            return;
         }

         boolean isPowerful = DifficultyModeUtil.isPowerBattleMode();
         if (pStack.is((Item)ImmortalersDelightItems.FROSTY_CROWN_MOUSSE.get())) {
            FreezeEffect.applyImmortalEffect(livingEntity, isPowerful ? 3600 : 1200, 2);
            if (livingEntity instanceof Player) {
               Player player = (Player)livingEntity;
               CompoundTag tag = player.getPersistentData();
               tag.putInt("immortalers_delight_frosty_crown_mousse_eater", isPowerful ? 3600 : 1200);
            }
         }
      }

   }

   @EventBusSubscriber(
      modid = "immortalers_delight",
      bus = Bus.FORGE
   )
   public static class FrostyCrownMousseEvents {
      @SubscribeEvent
      public static void eatPeiCooldown(LivingEvent.LivingTickEvent event) {
         LivingEntity entity = event.getEntity();
         if (entity.isAlive() && entity.tickCount % 5 == 0 && !entity.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES) && !entity.level().isClientSide()) {
            CompoundTag tag = entity.getPersistentData();
            if (tag.contains("immortalers_delight_frosty_crown_mousse_eater", 3) && tag.getInt("immortalers_delight_frosty_crown_mousse_eater") > 0) {
               if (!FreezeEffect.getEntityMap().containsKey(entity.getUUID())) {
                  FreezeEffect.applyImmortalEffect(entity, tag.getInt("immortalers_delight_frosty_crown_mousse_eater"), 2);
               }

               if (tag.getInt("immortalers_delight_frosty_crown_mousse_eater") - 5 <= 0) {
                  tag.remove("immortalers_delight_frosty_crown_mousse_eater");
               } else {
                  tag.putInt("immortalers_delight_frosty_crown_mousse_eater", tag.getInt("immortalers_delight_frosty_crown_mousse_eater") - 5);
               }
            }
         }

      }

      @SubscribeEvent
      public static void removeOnDeath(LivingDeathEvent event) {
         LivingEntity entity = event.getEntity();
         CompoundTag tag = entity.getPersistentData();
         if (tag.contains("immortalers_delight_frosty_crown_mousse_eater", 3) && tag.getInt("immortalers_delight_frosty_crown_mousse_eater") > 0) {
            tag.remove("immortalers_delight_frosty_crown_mousse_eater");
            FreezeEffect.removeImmortalEffect(entity);
         }

      }
   }
}
