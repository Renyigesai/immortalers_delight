package com.renyigesai.immortalers_delight.potion;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class ErythrovelitisMobEffect extends BaseMobEffect {
    public ErythrovelitisMobEffect() {
        super(MobEffectCategory.HARMFUL, 0x9E304C);
    }

    public static void addExposure(LivingEntity target, int ticks) {
        var effect = ImmortalersDelightMobEffect.ERYTHROVELITIS.get();
        MobEffectInstance current = target.getEffect(effect);
        if (current == null) {
            target.addEffect(new MobEffectInstance(effect, ticks));
            return;
        }
        if (current.isInfiniteDuration()) return;

        int level = current.getAmplifier();
        long duration = (long) current.getDuration() + ticks;
        if (duration >= 6000) {
            if (target.removeEffect(effect)) {
                target.addEffect(new MobEffectInstance(effect, 1200, level + 1));
            }
        } else {
            target.addEffect(new MobEffectInstance(effect, (int) duration, level));
        }
    }

    @Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class Events {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void interceptAttack(LivingAttackEvent event) {
            if (event.isCanceled() || event.getEntity().level().isClientSide) return;
            if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
            var instance = attacker.getEffect(ImmortalersDelightMobEffect.ERYTHROVELITIS.get());
            if (instance == null) return;
            float chance = (float) Math.min(1.0D, 0.2D * Math.pow(1.5D, instance.getAmplifier()));
            if (attacker.getRandom().nextFloat() < chance) event.setCanceled(true);
        }
    }
}
