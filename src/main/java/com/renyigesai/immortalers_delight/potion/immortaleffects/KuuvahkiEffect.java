package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.entities.projectile.MoonArrowHitboxEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
import com.renyigesai.immortalers_delight.potion.BaseMobEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import com.renyigesai.immortalers_delight.util.datautil.EffectData;
import com.renyigesai.immortalers_delight.util.task.TimekeepingTask;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber
public class KuuvahkiEffect {
   private static final String SAVED_TIMER = "ImmortalersKuuvahkiTimer";
   private static final Map<UUID, EffectData> entityHasEffect = new ConcurrentHashMap<>();
   public static final String DEATH_BOMBARDMENT_COUNT = "immortalers_delightmoonlight_bombardment_count";
   public static final String MOON_ARROW_TAG = "immortalers_delighthit_by_moon_arrow";

   public static Map<UUID, EffectData> getEntityMap() {
      return entityHasEffect;
   }

   public static void applyImmortalEffect(LivingEntity entity, int duration, int amplifier) {
      if (entity != null && !entity.isRemoved() && !entity.level().isClientSide()) {
         UUID uuid = entity.getUUID();
         long expireTime = TimekeepingTask.getImmortalTickTime() + (long)duration * 50L;
         EffectData effectData = new EffectData(entity.blockPosition(), expireTime, amplifier, entity.getRandom().nextInt());
         entityHasEffect.put(uuid, effectData);
         saveTimer(entity, effectData);
         if (entity instanceof Player) {
            Player player = (Player)entity;
            player.displayClientMessage(Component.translatable("message.immortalers_delight.effect.kuuvahki"), true);
         }

         MobEffect thisEffect = (MobEffect)ImmortalersDelightMobEffect.MOONBRIGHT.get();
         int lv = amplifier;
         if (thisEffect instanceof BaseMobEffect) {
            BaseMobEffect baseMobEffect = (BaseMobEffect)thisEffect;
            lv = baseMobEffect.getTruthUsingAmplifier(amplifier);
         }

         ++lv;
         long damage = 2L << lv;
         if (duration < 40 || DifficultyModeUtil.isPowerBattleMode()) {
            CompoundTag tag = entity.getPersistentData();
            if (!tag.contains("immortalers_delightmoonlight_bombardment_count", 4)) {
               tag.putLong("immortalers_delightmoonlight_bombardment_count", damage * (long)duration / 2L + 160L * (long)lv);
            } else {
               long lastDamage = tag.getLong("immortalers_delightmoonlight_bombardment_count");
               tag.putLong("immortalers_delightmoonlight_bombardment_count", lastDamage + damage * (long)duration / 2L);
            }
         }

      }
   }

   public static void addImmortalEffectWithSource(LivingEntity entity, int duration, int amplifier, @Nullable LivingEntity source) {
      if (entity != null && !entity.isRemoved() && !entity.level().isClientSide()) {
         applyImmortalEffect(entity, duration, amplifier);
         if (source != null) {
            CompoundTag nbt = entity.getPersistentData();
            nbt.putUUID("immortalers_delighthit_by_moon_arrow", source.getUUID());
         }

      }
   }

   public static void removeImmortalEffect(LivingEntity entity) {
      if (entity != null && !entity.isRemoved() && !entity.level().isClientSide()) {
         UUID uuid = entity.getUUID();
         int lv = -1;
         if (entityHasEffect.get(uuid) != null) {
            MobEffect thisEffect = (MobEffect)ImmortalersDelightMobEffect.MOONBRIGHT.get();
            lv = ((EffectData)entityHasEffect.get(uuid)).getAmplifier();
            if (thisEffect instanceof BaseMobEffect) {
               BaseMobEffect baseMobEffect = (BaseMobEffect)thisEffect;
               lv = baseMobEffect.getTruthUsingAmplifier(lv);
            }

            entityHasEffect.remove(uuid);
         }

         entity.getPersistentData().remove(SAVED_TIMER);
         onImmortalEffectRemove(entity, lv);
      }
   }

   static void saveTimer(LivingEntity entity, EffectData data) {
      CompoundTag timer = new CompoundTag();
      timer.putLong("Expires", data.getTime());
      timer.putInt("Amplifier", data.getAmplifier());
      entity.getPersistentData().put(SAVED_TIMER, timer);
   }

   public static void safeRemoveEffect(LivingEntity entity) {
      CompoundTag nbt = entity.getPersistentData();
      if (nbt.contains("immortalers_delightmoonlight_bombardment_count")) {
         nbt.remove("immortalers_delightmoonlight_bombardment_count");
      }

      if (nbt.contains("immortalers_delighthit_by_moon_arrow")) {
         nbt.remove("immortalers_delighthit_by_moon_arrow");
      }

      removeImmortalEffect(entity);
   }

   private static void onImmortalEffectRemove(LivingEntity hurtOne, int lv) {
      if (lv >= 0) {
         spawnBomb(hurtOne, lv);
      }
   }

   @SubscribeEvent
   public static void onTick(@Nonnull TickEvent.LevelTickEvent evt) {
      if (evt.phase.equals(Phase.START) && entityHasEffect.size() > 0 && TimekeepingTask.getImmortalTickTime() % 1000L * (long)(entityHasEffect.size() + 1) <= 50L) {
         CheckAndClearMap(evt.level);
      }

   }

   public static void CheckAndClearMap(Level level) {
      TimedEffectCleanup.clearExpired(level, entityHasEffect, KuuvahkiEffect::removeImmortalEffect);
   }

   public static DamageSource getDamageSource(Entity hurtOne, @Nullable Entity attacker) {
      return attacker != null ? new DamageSource(hurtOne.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("immortalers_delight:moon_arrow"))), attacker) : new DamageSource(hurtOne.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("immortalers_delight:moon_arrow"))));
   }

   @SubscribeEvent
   public static void onTick(LivingEvent.LivingTickEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity != null && !entity.isRemoved() && entity.isAlive()) {
         if (!entity.level().isClientSide()) {
            EffectData effectData = entityHasEffect.get(entity.getUUID());
            if (effectData == null && entity.getPersistentData().contains(SAVED_TIMER, Tag.TAG_COMPOUND)) {
               CompoundTag timer = entity.getPersistentData().getCompound(SAVED_TIMER);
               effectData = new EffectData(entity.blockPosition(), timer.getLong("Expires"), timer.getInt("Amplifier"));
               entityHasEffect.put(entity.getUUID(), effectData);
            }
            if (effectData != null) {
               long expireTime = effectData.getTime();
               if (TimekeepingTask.getImmortalTickTime() <= expireTime) {
                  if (entity.tickCount % 40 == 20) {
                     MobEffect thisEffect = (MobEffect)ImmortalersDelightMobEffect.MOONBRIGHT.get();
                     int lv = effectData.getAmplifier();
                     if (thisEffect instanceof BaseMobEffect) {
                        BaseMobEffect baseMobEffect = (BaseMobEffect)thisEffect;
                        lv = baseMobEffect.getTruthUsingAmplifier(lv);
                     }

                     ++lv;
                     long damage = 1L << lv;
                     spawnParticle(entity, 1);
                     if (!DifficultyModeUtil.isPowerBattleMode()) {
                        CompoundTag tag = entity.getPersistentData();
                        if (!tag.contains("immortalers_delightmoonlight_bombardment_count", 4)) {
                           tag.putLong("immortalers_delightmoonlight_bombardment_count", (damage + 16L * (long)lv) * 10L);
                        } else {
                           long lastDamage = tag.getLong("immortalers_delightmoonlight_bombardment_count");
                           tag.putLong("immortalers_delightmoonlight_bombardment_count", lastDamage + damage * 10L);
                        }
                     }

                     DamageSource source;
                     if (!DifficultyModeUtil.isPowerBattleMode() && !(entity.getHealth() <= (float)damage)) {
                        source = entity.damageSources().freeze();
                     } else {
                        source = getDamageSource(entity, (Entity)null);
                     }

                     entity.hurt(source, (float)damage);
                  }
               } else {
                  removeImmortalEffect(entity);
               }

            }
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDead(LivingDeathEvent event) {
      LivingEntity deadOne = event.getEntity();
      if (!deadOne.level().isClientSide()) {
         EffectData effectData = (EffectData)entityHasEffect.get(deadOne.getUUID());
         if (effectData != null) {
            long expireTime = effectData.getTime();
            if (TimekeepingTask.getImmortalTickTime() <= expireTime) {
               MobEffect thisEffect = (MobEffect)ImmortalersDelightMobEffect.MOONBRIGHT.get();
               int lv = effectData.getAmplifier();
               if (thisEffect instanceof BaseMobEffect) {
                  BaseMobEffect baseMobEffect = (BaseMobEffect)thisEffect;
                  lv = baseMobEffect.getTruthUsingAmplifier(lv);
               }

               spawnBomb(deadOne, lv);
            }
         }

      }
   }

   private static void spawnBomb(LivingEntity hurtOne, int lv) {
      spawnParticle(hurtOne, 0);
      CompoundTag nbt = hurtOne.getPersistentData();
      if (nbt.contains("immortalers_delightmoonlight_bombardment_count", 4)) {
         float damage = (float)nbt.getLong("immortalers_delightmoonlight_bombardment_count") / 20.0F;
         nbt.remove("immortalers_delightmoonlight_bombardment_count");
         UUID uuid = null;
         if (nbt.hasUUID("immortalers_delighthit_by_moon_arrow")) {
            uuid = nbt.getUUID("immortalers_delighthit_by_moon_arrow");
            nbt.remove("immortalers_delighthit_by_moon_arrow");
         }

         RandomSource random = hurtOne.level().getRandom();
         if (damage > 0.0F) {
            float radius = (float)lv * 0.5F + 1.5F;
            int count = 1;
            if (DifficultyModeUtil.isPowerBattleMode()) {
               for(int j = 0; j < 1 + lv; ++j) {
                  if (random.nextInt(4) != 0) {
                     ++count;
                  }
               }
            }

            for(int i = 0; i < count; ++i) {
               BlockPos pos = hurtOne.blockPosition();
               float R = 0.0F;

               for(int j = 1; j < count; ++j) {
                  R += radius / (float)j;
               }

               if (R <= 0.0F) {
                  R = radius;
               }

               if (i != 0) {
                  pos = pos.offset(random.nextInt((int)R * 2) - (int)R, 0, random.nextInt((int)R * 2) - (int)R);
               }

               if (hurtOne.level().isAreaLoaded(pos, 1)) {
                  createSpellEntity(i == 0 ? radius : radius * 0.666F, damage, uuid, hurtOne.level(), (double)pos.getX(), (double)pos.getZ(), hurtOne.getY() - 8.0D, hurtOne.getY() + 8.0D, hurtOne.getYRot(), i * 6);
               }
            }
         }
      }

   }

   private static void createSpellEntity(float radius, float damage, UUID uuid, Level level, double pX, double pZ, double pMinY, double pMaxY, float pYRot, int pWarmupDelay) {
      if (!level.isClientSide) {
         BlockPos blockpos = BlockPos.containing(pX, pMaxY, pZ);
         boolean flag = false;
         double d0 = 0.0D;

         do {
            BlockPos blockpos1 = blockpos.below();
            BlockState blockstate = level.getBlockState(blockpos1);
            if (blockstate.isFaceSturdy(level, blockpos1, Direction.UP)) {
               if (level.isEmptyBlock(blockpos)) {
                  BlockState blockstate1 = level.getBlockState(blockpos);
                  VoxelShape voxelshape = blockstate1.getCollisionShape(level, blockpos);
                  if (!voxelshape.isEmpty()) {
                     d0 = voxelshape.max(Axis.Y);
                  }
               }

               flag = true;
               break;
            }

            blockpos = blockpos.below();
         } while(blockpos.getY() >= Mth.floor(pMinY) - 1);

         if (flag) {
            MoonArrowHitboxEntity moonArrowHitboxEntity = new MoonArrowHitboxEntity(level, pX, (double)blockpos.getY() + d0, pZ, pYRot, 2 + pWarmupDelay, damage, (LivingEntity)null);
            if (uuid != null) {
               moonArrowHitboxEntity.setOwner(uuid);
            }

            moonArrowHitboxEntity.setRadius(radius);
            level.addFreshEntity(moonArrowHitboxEntity);
            if (pWarmupDelay > 0) {
               spawnParticle(moonArrowHitboxEntity, 1);
            }
         }

      }
   }

   public static float getDecimalPart(float num) {
      int integerPart = (int)num;
      return num - (float)integerPart;
   }

   private static void spawnParticle(@Nonnull Entity entity, int type) {
      Level level = entity.level();
      BlockPos pPos = entity.blockPosition();
      if (level instanceof ServerLevel serverLevel) {
         Vec3 center = new Vec3((double)pPos.getX() + 0.5D, (double)pPos.getY() + 0.05D, (double)pPos.getZ() + 0.5D);
         double radius = (double)entity.getBbWidth();
         if (type == 1 && radius > 0.6D) {
            radius = 0.6D;
         }

         for(int i = 0; (float)i < 1.0F + entity.getBbWidth() * 3.0F; ++i) {
            double angle = (Math.PI * 2D) * Math.random();
            double r = radius * Math.sqrt(Math.random());
            double x = center.x + r * Math.cos(angle);
            double z = center.z + r * Math.sin(angle);
            double y = center.y;
            if (type == 0) {
               serverLevel.sendParticles(ParticleTypes.END_ROD, x, y + (double)entity.getEyeHeight(), z, 1, 0.0D, 0.0D, 0.0D, 0.025D);
            }

            if (type == 1 && i % 3 == 0) {
               serverLevel.sendParticles((SimpleParticleType)ImmortalersDelightParticleTypes.MOONLIGHT_BEAM.get(), x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.025D);
            }
         }
      }

   }
}
