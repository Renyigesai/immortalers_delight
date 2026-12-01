package com.renyigesai.immortalers_delight.potion;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.renyigesai.immortalers_delight.Config;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.item.food.InebriatedToxicFoodItem;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import com.renyigesai.immortalers_delight.util.task.TimekeepingTask;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

public class InebriatedMobEffect extends BaseMobEffect {
   private static final ResourceKey DRUNK_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("immortalers_delight", "drunk"));
   private static final ThreadLocal ACTIVE_DRUNK_DAMAGE = new ThreadLocal();
   private static Map<UUID, Long> entitiesNeedExempt = new HashMap<>();
   private static Long timeNeedExempt = 0L;

   public InebriatedMobEffect() {
      super(MobEffectCategory.HARMFUL, 4959736);
   }

   public void applyEffectTick(LivingEntity pEntity, int amplifier) {
      if (this == ImmortalersDelightMobEffect.INEBRIATED.get() && !pEntity.level().isClientSide()) {
         int time = pEntity.hasEffect((MobEffect)ImmortalersDelightMobEffect.INEBRIATED.get()) ? Objects.requireNonNull(pEntity.getEffect((MobEffect)ImmortalersDelightMobEffect.INEBRIATED.get()).getDuration()) : 0;
         if (time > 3600) {
            super.applyEffectTick(pEntity, amplifier);
            if (Config.useBetterStun) {
               InebriatedToxicFoodItem.addEffectWithoutCanBeAffected(pEntity, new MobEffectInstance((MobEffect)ImmortalersDelightMobEffect.WEAK_POISON.get(), time, amplifier), (Entity)null);
            } else {
               pEntity.addEffect(new MobEffectInstance((MobEffect)ImmortalersDelightMobEffect.WEAK_POISON.get(), time, amplifier));
            }

            pEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, time, amplifier));
            pEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, time, amplifier));
            pEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, time, amplifier));
            pEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, time, amplifier));
         }
      }

   }

   public void applyEffectTickInControl(LivingEntity pEntity, int amplifier) {
      boolean isPowerful = DifficultyModeUtil.isPowerBattleMode();
      float maxHealth = pEntity.getMaxHealth();
      double baseHealth = 20.0D;
      if (!(pEntity instanceof Player) && pEntity.getAttribute(Attributes.MAX_HEALTH) != null) {
         baseHealth = pEntity.getAttributeBaseValue(Attributes.MAX_HEALTH);
      }

      float damage = (float)(1.6D * (double)maxHealth / baseHealth);
      if (!isPowerful && damage > (float)(8 + 4 * amplifier)) {
         damage = (float)(8 + 4 * amplifier);
      }

      boolean var10000;
      label96: {
         if (pEntity instanceof Player player) {
            if (player.isCreative()) {
               var10000 = true;
               break label96;
            }
         }

         var10000 = false;
      }

      boolean isOP = var10000;
      if (!isOP || isPowerful) {
         DamageSource source = new DamageSource(pEntity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DRUNK_DAMAGE));
         InebriatedMobEffect.DrunkDamageContext previous = (InebriatedMobEffect.DrunkDamageContext)ACTIVE_DRUNK_DAMAGE.get();
         ACTIVE_DRUNK_DAMAGE.set(new InebriatedMobEffect.DrunkDamageContext(pEntity, source));
         pEntity.invulnerableTime = 0;

         try {
            pEntity.hurt(source, damage);
         } finally {
            if (previous == null) {
               ACTIVE_DRUNK_DAMAGE.remove();
            } else {
               ACTIVE_DRUNK_DAMAGE.set(previous);
            }

            pEntity.invulnerableTime = 0;
         }
      }

   }

   public boolean isDurationEffectTickInControl(int pDuration, int pAmplifier) {
      int j = 64 >> pAmplifier;
      if (j > 0) {
         return pDuration % j == 0;
      } else {
         return true;
      }
   }

   private static final class DrunkDamageContext {
      private final LivingEntity target;
      private final DamageSource source;
      private Float targetHealth;

      private DrunkDamageContext(LivingEntity target, DamageSource source) {
         this.target = target;
         this.source = source;
      }

      @Nullable
      private static InebriatedMobEffect.DrunkDamageContext forHit(LivingEntity target, DamageSource source) {
         InebriatedMobEffect.DrunkDamageContext current = (InebriatedMobEffect.DrunkDamageContext)InebriatedMobEffect.ACTIVE_DRUNK_DAMAGE.get();
         return current != null && current.target == target && current.source == source ? current : null;
      }
   }

   @EventBusSubscriber(
      modid = "immortalers_delight",
      bus = Bus.FORGE
   )
   public static class InebriatedPotionEffect {
      @SubscribeEvent(
         priority = EventPriority.LOWEST
      )
      public static void onOpUseCommand(CommandEvent event) {
         if (!event.isCanceled()) {
            List nodes = event.getParseResults().getContext().getNodes();
            if (nodes.size() >= 2) {
               String rootNode = ((ParsedCommandNode)nodes.get(0)).getNode().getName();
               String subNode = ((ParsedCommandNode)nodes.get(1)).getNode().getName();
               if ("effect".equals(rootNode) && "clear".equals(subNode)) {
                  ParseResults<CommandSourceStack> parse = event.getParseResults();
                  boolean hasTargets = nodes.size() >= 3 && "targets".equals(((ParsedCommandNode)nodes.get(2)).getNode().getName());
                  if (!hasTargets) {
                     return;
                  }

                  CommandContext<CommandSourceStack> ctx = parse.getContext().build(parse.getReader().getString());

                  try {
                     for(Entity entity : EntityArgument.getEntities(ctx, "targets")) {
                        if (entity instanceof LivingEntity) {
                           LivingEntity living = (LivingEntity)entity;
                           InebriatedMobEffect.entitiesNeedExempt.put(living.getUUID(), TimekeepingTask.getImmortalTickTime());
                        }
                     }
                  } catch (CommandSyntaxException var11) {
                  }
               }

            }
         }
      }

      @SubscribeEvent(
         priority = EventPriority.HIGHEST
      )
      public static void onLivingAttack(LivingAttackEvent event) {
         LivingEntity target = event.getEntity();
         InebriatedMobEffect.DrunkDamageContext hit = InebriatedMobEffect.DrunkDamageContext.forHit(target, event.getSource());
         if (hit != null && !(target instanceof Enemy)) {
            hit.targetHealth = target.getHealth() - event.getAmount();
         }

      }

      @SubscribeEvent(
         priority = EventPriority.HIGHEST
      )
      public static void onLivingHurt(LivingHurtEvent event) {
         LivingEntity target = event.getEntity();
         InebriatedMobEffect.DrunkDamageContext hit = InebriatedMobEffect.DrunkDamageContext.forHit(target, event.getSource());
         if (hit != null && hit.targetHealth != null && DifficultyModeUtil.isPowerBattleMode()) {
            hit.targetHealth = Math.min(hit.targetHealth, target.getHealth() - event.getAmount());
         }

      }

      @SubscribeEvent(
         priority = EventPriority.HIGHEST
      )
      public static void onLivingDamage(LivingDamageEvent event) {
         LivingEntity target = event.getEntity();
         InebriatedMobEffect.DrunkDamageContext hit = InebriatedMobEffect.DrunkDamageContext.forHit(target, event.getSource());
         if (hit != null && hit.targetHealth != null) {
            float targetHealth = hit.targetHealth;
            hit.targetHealth = null;
            if (DifficultyModeUtil.isPowerBattleMode() && target.getHealth() - event.getAmount() > targetHealth) {
               target.setHealth(Math.max(0.0F, targetHealth));
               event.setAmount(0.0F);
            }

         }
      }

      @SubscribeEvent(
         priority = EventPriority.HIGHEST
      )
      public static void onAddToEntity(MobEffectEvent.Applicable event) {
         if (event != null && event.getEntity() != null) {
            LivingEntity entity = event.getEntity();
            if (!entity.getCommandSenderWorld().isClientSide && event.getEffectInstance().getEffect() == ImmortalersDelightMobEffect.INEBRIATED.get() && !entity.hasEffect((MobEffect)ImmortalersDelightMobEffect.MAGICAL_REVERSE.get())) {
               event.setResult(Result.ALLOW);
            }
         }

      }

      @SubscribeEvent
      public static void onRemoveFromEntity(MobEffectEvent.Remove event) {
         if (event != null && event.getEntity() != null) {
            LivingEntity entity = event.getEntity();
            if (entity instanceof Player) {
               Player player = (Player)entity;
               if (player.isCreative()) {
                  return;
               }
            }

            if (!entity.getCommandSenderWorld().isClientSide) {
               MobEffectInstance inebriated = entity.getEffect((MobEffect)ImmortalersDelightMobEffect.INEBRIATED.get());
               MobEffectInstance magicalReverse = entity.getEffect((MobEffect)ImmortalersDelightMobEffect.MAGICAL_REVERSE.get());
               int maxTime = magicalReverse == null ? 0 : magicalReverse.getDuration() * 100 << magicalReverse.getAmplifier();
               if (inebriated != null && inebriated.getDuration() > maxTime && event.getEffectInstance() != null && (event.getEffectInstance().getEffect() == ImmortalersDelightMobEffect.INEBRIATED.get() || event.getEffectInstance().getEffect() == ImmortalersDelightMobEffect.WEAK_POISON.get() || event.getEffectInstance().getEffect() == MobEffects.POISON || event.getEffectInstance().getEffect() == MobEffects.BLINDNESS || event.getEffectInstance().getEffect() == MobEffects.CONFUSION || event.getEffectInstance().getEffect() == MobEffects.MOVEMENT_SLOWDOWN || event.getEffectInstance().getEffect() == MobEffects.WEAKNESS) && !needExemptEntity(entity)) {
                  event.setCanceled(true);
               }
            }
         }

      }

      private static boolean needExemptEntity(LivingEntity entity) {
         if (InebriatedMobEffect.entitiesNeedExempt.get(entity.getUUID()) != null) {
            boolean needBreak = false;
            if (Math.abs(InebriatedMobEffect.entitiesNeedExempt.get(entity.getUUID()) - TimekeepingTask.getImmortalTickTime()) < 100L) {
               needBreak = true;
            }

            if (!needBreak) {
               InebriatedMobEffect.entitiesNeedExempt.remove(entity.getUUID());
            }

            return needBreak;
         } else {
            return false;
         }
      }
   }
}
