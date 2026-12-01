package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.util.datautil.EffectData;
import com.renyigesai.immortalers_delight.util.task.TimekeepingTask;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber
public class DeathlessEffect {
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
      if (evt.phase.equals(Phase.START)) {
         int effectCount = entityHasEffect.size();
         if (effectCount > 0 && TimekeepingTask.getImmortalTickTime() % 1000L * (long)(effectCount + 1) <= 50L) {
            CheckAndClearMap(evt.level);
         }
      }

   }

   public static void CheckAndClearMap(Level level) {
      TimedEffectCleanup.clearExpired(level, entityHasEffect, DeathlessEffect::removeImmortalEffect);
   }

   @SubscribeEvent
   public static void onTick(LivingEvent.LivingTickEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity != null && !entity.isRemoved() && entity.isAlive()) {
         if (!entity.level().isClientSide()) {
            EffectData effectData = (EffectData)entityHasEffect.get(entity.getUUID());
            if (effectData == null) {
               return;
            }

            long expireTime = effectData.getTime();
            if (TimekeepingTask.getImmortalTickTime() <= expireTime) {
               if (entity.invulnerableTime < 20) {
                  entity.invulnerableTime = 20;
               }
            } else {
               removeImmortalEffect(entity);
            }
         }

      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void unAttackAble(LivingAttackEvent event) {
      LivingEntity hurtOne = event.getEntity();
      if (!hurtOne.level().isClientSide()) {
         if (entityHasEffect.get(hurtOne.getUUID()) != null) {
            Long expireTime = ((EffectData)entityHasEffect.get(hurtOne.getUUID())).getTime();
            if (TimekeepingTask.getImmortalTickTime() <= expireTime && event.getSource().getEntity() != null) {
               spawnParticle(hurtOne, 0);
               event.setCanceled(true);
            }
         }

      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public static void unDamageAble(LivingDamageEvent event) {
      LivingEntity hurtOne = event.getEntity();
      if (!hurtOne.level().isClientSide()) {
         if (entityHasEffect.get(hurtOne.getUUID()) != null) {
            Long expireTime = ((EffectData)entityHasEffect.get(hurtOne.getUUID())).getTime();
            if (TimekeepingTask.getImmortalTickTime() <= expireTime) {
               event.setAmount(0.0F);
               spawnParticle(hurtOne, 1);
               event.setCanceled(true);
            }
         }

      }
   }

   @SubscribeEvent
   public static void unEffectAble(MobEffectEvent.Applicable event) {
      LivingEntity entity = event.getEntity();
      if (!entity.level().isClientSide()) {
         if (entityHasEffect.get(entity.getUUID()) != null) {
            Long expireTime = ((EffectData)entityHasEffect.get(entity.getUUID())).getTime();
            if (TimekeepingTask.getImmortalTickTime() <= expireTime && !event.getEffectInstance().getEffect().isBeneficial()) {
               event.setResult(Result.DENY);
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
                  serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.025D);
               }

               if (type == 1) {
                  serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.025D);
               }
            }
         }
      }

   }
}
