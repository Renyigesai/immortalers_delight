package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.potion.BaseMobEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import com.renyigesai.immortalers_delight.util.datautil.EffectData;
import com.renyigesai.immortalers_delight.util.task.TimekeepingTask;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber
public class FreezeEffect {
   private static final Map<UUID, EffectData> entityHasEffect = new ConcurrentHashMap<>();

   public static Map<UUID, EffectData> getEntityMap() {
      return entityHasEffect;
   }

   public static void applyImmortalEffect(LivingEntity entity, int duration, int amplifier) {
      if (entity != null && !entity.isRemoved() && !entity.level().isClientSide()) {
         UUID uuid = entity.getUUID();
         long expireTime = TimekeepingTask.getImmortalTickTime() + (long)duration * 50L;
         EffectData effectData = new EffectData(entity.blockPosition(), expireTime, amplifier, entity.getRandom().nextInt());
         entityHasEffect.put(uuid, effectData);
         if (entity instanceof Player) {
            Player player = (Player)entity;
            player.displayClientMessage(Component.translatable("message.immortalers_delight.effect.freeze"), true);
         }

      }
   }

   public static void removeImmortalEffect(LivingEntity entity) {
      if (entity != null && !entity.isRemoved() && !entity.level().isClientSide()) {
         UUID uuid = entity.getUUID();
         if (entityHasEffect.get(uuid) != null) {
            entityHasEffect.remove(uuid);
         }

         onImmortalEffectRemove(entity);
      }
   }

   private static void onImmortalEffectRemove(LivingEntity entity) {
   }

   @SubscribeEvent
   public static void onTick(@Nonnull TickEvent.LevelTickEvent evt) {
      if (evt.phase.equals(Phase.START) && entityHasEffect.size() > 0 && TimekeepingTask.getImmortalTickTime() % 1000L * (long)(entityHasEffect.size() + 1) <= 50L) {
         CheckAndClearMap(evt.level);
      }

   }

   public static void CheckAndClearMap(Level level) {
      TimedEffectCleanup.clearExpired(level, entityHasEffect, FreezeEffect::removeImmortalEffect);
   }

   @SubscribeEvent
   public static void onTick(LivingEvent.LivingTickEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity != null && !entity.isRemoved() && entity.isAlive()) {
         if (!entity.level().isClientSide()) {
            UUID uuid = entity.getUUID();
            if (entityHasEffect.get(uuid) != null) {
               Long expireTime = ((EffectData)entityHasEffect.get(uuid)).getTime();
               if (TimekeepingTask.getImmortalTickTime() <= expireTime) {
                  if (entity.tickCount % 40 == 0) {
                     boolean isPowerful = DifficultyModeUtil.isPowerBattleMode();
                     MobEffect thisEffect = (MobEffect)ImmortalersDelightMobEffect.LET_IT_FREEZE.get();
                     int lv = ((EffectData)entityHasEffect.get(uuid)).getAmplifier();
                     if (thisEffect instanceof BaseMobEffect) {
                        BaseMobEffect baseMobEffect = (BaseMobEffect)thisEffect;
                        lv = baseMobEffect.getTruthUsingAmplifier(lv);
                     }

                     boolean takesExtraFreezeDamage = entity.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES);
                     float multiplier = !takesExtraFreezeDamage && !isPowerful ? 1.0F : 5.0F;
                     if (entity.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) {
                        multiplier = isPowerful ? 1.0F : 0.0F;
                     }

                     float vanillaMultiplier = takesExtraFreezeDamage ? 5.0F : 1.0F;
                     float damage = (float)(1 << lv) * multiplier / vanillaMultiplier;
                     if (damage > 0.0F) {
                        entity.hurt(entity.damageSources().freeze(), damage);
                     }

                     int lv1 = lv + 1;
                     if (!isPowerful && lv1 > 4) {
                        lv1 = 4;
                     }

                     MobEffectInstance effect = new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40 + lv1 * 20, lv1);
                     entity.addEffect(effect);
                  }

                  entity.setIsInPowderSnow(true);
                  entity.setTicksFrozen(entity.getTicksRequiredToFreeze() + 4);
                  spawnParticle(entity, 1);
               } else {
                  removeImmortalEffect(entity);
               }

            }
         }
      }
   }

   private static void spawnParticle(@Nonnull Entity entity, int type) {
      Level level = entity.level();
      BlockPos pPos = entity.blockPosition().above(1 + (int)entity.getEyeHeight());
      if (level instanceof ServerLevel serverLevel) {
         if (entity.tickCount % 3 == 0) {
            Vec3 center = new Vec3((double)pPos.getX() + 0.5D, (double)pPos.getY() + 0.5D, (double)pPos.getZ() + 0.5D);
            double radius = (double)entity.getBbWidth();

            for(int i = 0; (float)i < 1.0F + entity.getBbWidth() * 3.0F; ++i) {
               double angle = (Math.PI * 2D) * Math.random();
               double r = radius * Math.sqrt(Math.random());
               double x = center.x + r * Math.cos(angle);
               double z = center.z + r * Math.sin(angle);
               double y = center.y;
               if (type == 0) {
                  serverLevel.sendParticles(ParticleTypes.ANGRY_VILLAGER, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.025D);
               }

               if (type == 1) {
                  serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.025D);
               }
            }
         }
      }

   }
}
