package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.util.ParticleUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nonnull;

@Mod.EventBusSubscriber
public class DeathlessEffect {
    static final TimedEffectTracker TRACKER = new TimedEffectTracker(DeathlessEffect::removeImmortalEffect);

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
    }

    /**
     * 主动去除指定实体的特殊效果，因为要保证实体状态的善后，这里要求实体必须存在
     */
    public static void removeImmortalEffect(LivingEntity entity) {
        if (!TimedEffectTracker.isValidTarget(entity)) return;
        TRACKER.remove(entity);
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
            if (entity.invulnerableTime < 20) entity.invulnerableTime = 20;
        } else removeImmortalEffect(entity);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void unAttackAble(LivingAttackEvent event) {
        LivingEntity hurtOne = event.getEntity();
        if (event.getSource().getEntity() != null && TRACKER.isActive(hurtOne)) {
            ParticleUtil.spawnAboveHead(hurtOne, ParticleTypes.HAPPY_VILLAGER);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void unDamageAble(LivingDamageEvent event) {
        LivingEntity hurtOne = event.getEntity();
        if (TRACKER.isActive(hurtOne)) {
            event.setAmount(0.0F);
            ParticleUtil.spawnAboveHead(hurtOne, ParticleTypes.TOTEM_OF_UNDYING);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void unEffectAble(MobEffectEvent.Applicable event) {
        if (TRACKER.isActive(event.getEntity()) && !event.getEffectInstance().getEffect().isBeneficial()) {
            event.setResult(Event.Result.DENY);
        }
    }

}
