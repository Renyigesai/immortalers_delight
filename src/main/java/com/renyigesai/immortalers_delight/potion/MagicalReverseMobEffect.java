package com.renyigesai.immortalers_delight.potion;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class MagicalReverseMobEffect extends MobEffect {
   public static Map<MobEffect, MobEffect> reverseNormalEffect = new HashMap<>();

   public boolean isInstantenous() {
      return true;
   }

   public MagicalReverseMobEffect() {
      super(MobEffectCategory.BENEFICIAL, -39424);
   }

   public void applyEffectTick(@NotNull LivingEntity pEntity, int amplifier) {
      if (this == ImmortalersDelightMobEffect.MAGICAL_REVERSE.get() && !pEntity.level().isClientSide()) {
         boolean isPowerful = DifficultyModeUtil.isPowerBattleMode();
         Map<MobEffect, MobEffectInstance> effectsMap = new HashMap<>(pEntity.getActiveEffectsMap());
         Map<MobEffect, MobEffectInstance> inputEffectsMap = new HashMap<>();
         Map<MobEffect, MobEffectInstance> outputEffectsMap = new HashMap<>();

         for(Map.Entry<MobEffect, MobEffectInstance> entry : effectsMap.entrySet()) {
            MobEffect mobeffect = entry.getKey();
            if (!mobeffect.isBeneficial()) {
               inputEffectsMap.put(entry.getKey(), entry.getValue());
            }
         }

         for(Map.Entry<MobEffect, MobEffectInstance> entry : inputEffectsMap.entrySet()) {
            boolean flag = isPowerful || entry.getValue().getAmplifier() <= amplifier && entry.getValue().getDuration() >= 0;
            if (flag && pEntity.removeEffect(entry.getKey())) {
               MobEffect reversedEffect = reverseNormalEffect.get(entry.getKey());
               if (reversedEffect != null) {
                  outputEffectsMap.put(reversedEffect, entry.getValue());
               }
            }
         }

         for(Map.Entry<MobEffect, MobEffectInstance> entry : outputEffectsMap.entrySet()) {
            int tureTime = entry.getValue().getDuration() > 3000 << amplifier ? 3000 << amplifier : entry.getValue().getDuration();
            int tureLv = entry.getValue().getAmplifier() > amplifier ? amplifier : entry.getValue().getAmplifier();
            if (isPowerful) {
               pEntity.addEffect(new MobEffectInstance(entry.getKey(), entry.getValue().getDuration(), entry.getValue().getAmplifier()));
            } else {
               pEntity.addEffect(new MobEffectInstance(entry.getKey(), tureTime, tureLv));
            }
         }
      }

   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
