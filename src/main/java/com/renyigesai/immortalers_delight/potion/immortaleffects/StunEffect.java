package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.util.ParticleUtil;
import com.renyigesai.immortalers_delight.Config;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
import com.renyigesai.immortalers_delight.item.food.InebriatedToxicFoodItem;
import com.renyigesai.immortalers_delight.message.ImmortalersEffectMessage;
import com.renyigesai.immortalers_delight.network.ImmortalersNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nonnull;
import java.util.*;

@Mod.EventBusSubscriber
public class StunEffect {
    static final TimedEffectTracker TRACKER = new TimedEffectTracker(StunEffect::removeImmortalEffect);

    /** 实体是否带有本效果的记录 */
    public static boolean hasEffect(LivingEntity entity) {
        return TRACKER.has(entity);
    }

    /**
     * 对指定的生物实体应用特殊效果，输入实体与持续时间（tick）
     */
    public static void applyImmortalEffect(LivingEntity entity, int duration, int amplifier) {
        if (!TimedEffectTracker.isValidTarget(entity)) return;
        TRACKER.add(entity, duration, amplifier);
        TimedEffectTracker.notifyPlayer(entity, "stun");
        // 通知客户端更新眩晕剩余时间（用于HUD显示）
        syncToClient(entity, duration);
    }

    /**
     * 主动去除指定实体的特殊效果，因为要保证实体状态的善后，这里要求实体必须存在
     */
    public static void removeImmortalEffect(LivingEntity entity) {
        if (!TimedEffectTracker.isValidTarget(entity)) return;
        TRACKER.remove(entity);
        // 通知客户端眩晕已结束，清零HUD
        syncToClient(entity, 0);
    }

    private static void syncToClient(LivingEntity entity, int duration) {
        if (entity instanceof ServerPlayer serverPlayer) {
            ImmortalersNetwork.getChannel().send(
                    PacketDistributor.PLAYER.with(() -> serverPlayer),
                    new ImmortalersEffectMessage(4, duration)
            );
        }
    }

    @SubscribeEvent
    public static void onTick(@Nonnull TickEvent.LevelTickEvent evt) {
        TRACKER.onLevelTick(evt);
    }

//====================================具体逻辑部分，通过外部调用或事件执行具体的效果=========================================//

    /**
     * 在生物的tick事件处理眩晕效果的逻辑
     * @param event
     */
    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!TimedEffectTracker.isValidTarget(entity) || !entity.isAlive()) return;
        TimedEffectTracker.Entry entry = TRACKER.get(entity);
        if (entry == null) return;
        /* 具体效果的实现逻辑 */
        if (entry.isActive()) {
            int time = entry.remainingTicks();
            if (entity instanceof Player player) {
                extendHeldItemCooldown(player.getCooldowns(), player.getItemInHand(InteractionHand.MAIN_HAND), time);
                extendHeldItemCooldown(player.getCooldowns(), player.getItemInHand(InteractionHand.OFF_HAND), time);
            } else if (entity instanceof Mob mob) {
                mob.setTarget(null);
                mob.getBrain().setMemory(MemoryModuleType.ANGRY_AT, Optional.empty());
                mob.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, Optional.empty());
            }
            ParticleUtil.spawnAboveHead(entity, ImmortalersDelightParticleTypes.STUN.get());
            if (Config.useBetterStun) {
                InebriatedToxicFoodItem.addEffectWithoutCanBeAffected(entity, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, time, 9, true, false), null);
                InebriatedToxicFoodItem.addEffectWithoutCanBeAffected(entity, new MobEffectInstance(MobEffects.DIG_SLOWDOWN, time, 9, true, false), null);
            } else {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, time, 9, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, time, 9, true, false));
            }

        } else removeImmortalEffect(entity);
    }

    private static void extendHeldItemCooldown(ItemCooldowns cooldowns, ItemStack stack, int duration) {
        if (duration <= 0 || stack.isEmpty()) return;
        ItemCooldowns.CooldownInstance existing = cooldowns.cooldowns.get(stack.getItem());
        if (existing == null || existing.endTime - cooldowns.tickCount < duration) {
            cooldowns.addCooldown(stack.getItem(), duration);
        }
    }

    @SubscribeEvent
    public static void undoStunningAttack(LivingDamageEvent event) {
        LivingEntity hurtOne = event.getEntity();
        if (hurtOne.level().isClientSide()) return;
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            if (hasEffect(attacker)) {
                event.setAmount(0.0F);
                event.setCanceled(true);
            }
        }
    }

}
