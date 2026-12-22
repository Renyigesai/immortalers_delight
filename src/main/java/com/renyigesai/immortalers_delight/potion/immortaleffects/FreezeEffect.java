package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.util.ParticleUtil;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.potion.BaseMobEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nonnull;

@Mod.EventBusSubscriber
public class FreezeEffect {
    static final TimedEffectTracker TRACKER = new TimedEffectTracker(FreezeEffect::removeImmortalEffect);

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
        TimedEffectTracker.notifyPlayer(entity, "freeze");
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
            //为实体添加缓慢并造成冻结伤害
            if (entity.tickCount % 40 == 0) {
                boolean isPowerful = DifficultyModeUtil.isPowerBattleMode();
                MobEffect thisEffect = ImmortalersDelightMobEffect.LET_IT_FREEZE.get();
                int lv = entry.amplifier();
                if (thisEffect instanceof BaseMobEffect baseMobEffect) lv = baseMobEffect.getTruthUsingAmplifier(lv);

                //在普通模式下，冻结伤害遵守原版的冻伤规则；超凡模式下则将所有不免疫细雪的实体视为寒冷脆弱的，并且可以对免疫细雪的实体造成伤害
                boolean takesExtraFreezeDamage = entity.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES);
                float multiplier = takesExtraFreezeDamage || isPowerful ? 5.0f : 1.0f;
                if (entity.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) multiplier = isPowerful ? 1.0f : 0.0f;
                // LivingEntity.hurt already multiplies freezing damage by five for these entities.
                float vanillaMultiplier = takesExtraFreezeDamage ? 5.0f : 1.0f;
                float damage = (1 << lv) * multiplier / vanillaMultiplier;
                if (damage > 0) entity.hurt(entity.damageSources().freeze(), damage);

                //普通模式加最多附加缓慢V，即不能将实体的速度减速到0；
                int lv1 = lv + 1;
                if (!isPowerful && lv1 > 4) lv1 = 4;
                MobEffectInstance effect = new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40 + lv1 * 20, lv1);
                entity.addEffect( effect);
            }
            //令实体处于寒冷状态
            entity.setIsInPowderSnow(true);
            entity.setTicksFrozen(entity.getTicksRequiredToFreeze() + 4);
            ParticleUtil.spawnAboveHead(entity, ParticleTypes.SNOWFLAKE);
        } else removeImmortalEffect(entity);
    }

}
