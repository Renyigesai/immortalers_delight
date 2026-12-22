package com.renyigesai.immortalers_delight.potion;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.potion.immortaleffects.KuuvahkiEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

public class MoonBrightMobEffect extends BaseMobEffect {
    public MoonBrightMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 9055202);
    }

    @Override
    public boolean isDurationEffectTickInControl(int pDuration, int pAmplifier) {
        //发光持续200tick，每160tick刷新一次即可，减少大范围遍历实体的消耗；剩余时间较短时提高频率
        if (pDuration > 160) return pDuration % 160 == 0;
        else if (pDuration > 80) return pDuration % 80 == 0;
        else return pDuration % 40 == 0;
    }

    //周期性对范围内的实体添加发光效果
    @Override
    public void applyEffectTickInControl(LivingEntity pLivingEntity, int pAmplifier) {
        if (pLivingEntity.level() instanceof ServerLevel serverLevel && !serverLevel.isClientSide) {
            //在暗处时，令周围的实体发光
            if (isNight(serverLevel, pLivingEntity.getOnPos().above((int) pLivingEntity.getEyeHeight()))) {
                //检测大范围内实体，添加发光效果
                List<LivingEntity> entities = serverLevel.getEntitiesOfClass(
                        LivingEntity.class,
                        pLivingEntity.getBoundingBox().inflate(pLivingEntity instanceof Player ? 16 : 8)
                );
                for (LivingEntity livingEntity : entities) {
                    if (livingEntity != pLivingEntity && livingEntity.isAlive()) {
                        livingEntity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false, true));
                    }
                }
            }
        }
    }

    private static boolean isNight(Level pLevel, BlockPos pPos) {
        // 1. 获取天空亮度（扣除世界的天空暗化值）
        int i = pLevel.getBrightness(LightLayer.SKY, pPos) - pLevel.getSkyDarken();
        // 获取太阳角度
        float f = pLevel.getSunAngle(1.0F);

        if (i > 0) {
            // 3. 太阳角度修正（避免信号突变）
            float f1 = f < (float)Math.PI ? 0.0F : ((float)Math.PI * 2F);
            f += (f1 - f) * 0.2F;
            i = Math.round((float)i * Mth.cos(f)); // 结合太阳角度余弦值修正亮度
        }

        // 4. 限制信号范围在0-15
        i = Mth.clamp(i, 0, 15);
        // 5. 信号变化时更新方块状态
        i = 15 - i;
        return i >= 12;
    }
    @Mod.EventBusSubscriber(
            modid = ImmortalersDelightMod.MODID,
            bus = Mod.EventBusSubscriber.Bus.FORGE
    )
    public static class KuuvahkiPotionEffect{


        //当携带者对目标造成弹射物伤害时，对其施加负面状态
        //如果使用药水箭或光灵箭，debuff事件会大幅延长
        //当携带者受到伤害时，会对攻击者施加发光效果进行标记
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onLivingHurt(LivingHurtEvent event) {
            LivingEntity hurtOne = event.getEntity();
            if (hurtOne.level().isClientSide()) return;
            LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity ? (LivingEntity) event.getSource().getEntity() : null;

            //受到伤害时，发光标记攻击者
            MobEffectInstance thisEffect = hurtOne.getEffect(ImmortalersDelightMobEffect.MOONBRIGHT.get());
            if (thisEffect != null && attacker != null) {
                attacker.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            }

            Entity hiter = event.getSource().getDirectEntity();
            //箭矢造成伤害时，或超凡模式下任意弹射物伤害时，对目标施加负面状态
            if (attacker != null && (hurtOne.hasEffect(MobEffects.GLOWING) || hiter instanceof SpectralArrow)) {
                thisEffect = attacker.getEffect(ImmortalersDelightMobEffect.MOONBRIGHT.get());
                if (thisEffect != null) {
                    int lv = thisEffect.getAmplifier() + 1;
                    boolean isPowered = DifficultyModeUtil.isPowerBattleMode();
                    boolean flag = isPowered && event.getSource().is(DamageTypeTags.IS_PROJECTILE);
                    //判断伤害条件，普通模式需要为箭矢实体，超凡模式则满足弹射物伤害即可
                    if (flag || hiter instanceof AbstractArrow) {
                        //基础效果时间为4秒，每级再提升2秒
                        int time = 80 + 40 * lv;

                        //在满月夜，效果时间翻4倍(但是过长的效果时间也可能导致范围轰击迟迟打不出来(笑))
                        boolean isFullMoon = canSeeMoon(hurtOne.level()) && hurtOne.level().getMoonPhase() == 0;

                        if (isFullMoon) {time *= 4;}

                        //效果等级乘以（月明等级+1）/（2的月明等级次方）倍，月明等级越高，效果时间越短(但每级的dot伤害也翻倍)
                        time = time * (lv + 1) / (1 << lv);

                        //保底时间,确保不会出现time=0
                        time = Math.max(time, 2 + lv);
                        if (isFullMoon) time *= 3;

                        boolean isLevelUp = false;
                        if (hiter instanceof AbstractArrow abstractArrow) {
                            // 如果是可捡起的箭或药水箭（药水箭默认无法捡起），效果翻倍
                            if (abstractArrow.pickup == AbstractArrow.Pickup.ALLOWED
                                    || abstractArrow instanceof Arrow arrow && arrow.getColor() != -1) {
                                if (isFullMoon) isLevelUp = true;
                                else time *= 2;
                            }
                        }
                        KuuvahkiEffect.addImmortalEffectWithSource(hurtOne, time, isLevelUp ? lv : thisEffect.getAmplifier(), attacker);
                    }
                }
            }
        }

        /**
         * 判断维度是否能看到月亮
         * @param level 目标世界（如entity.level()）
         * @return true=能看到月亮
         */
        public static boolean canSeeMoon(Level level) {
            if (level == null) return false;

            DimensionType dimensionType = level.dimensionType();
            ResourceKey<Level> dimensionKey = level.dimension();

            // 原版维度快速判断
            if (dimensionKey == Level.OVERWORLD) return true;
            if (dimensionKey == Level.NETHER || dimensionKey == Level.END) return false;

            // 自定义维度通用判断
            return dimensionType.hasSkyLight() && !dimensionType.hasCeiling();
        }
        //================已废弃==================//

    }
}
