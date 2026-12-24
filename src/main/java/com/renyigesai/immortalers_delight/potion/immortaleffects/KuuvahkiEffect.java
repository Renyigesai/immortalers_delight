package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.util.ParticleUtil;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.entities.projectile.MoonArrowHitboxEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
import com.renyigesai.immortalers_delight.potion.BaseMobEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.UUID;

@Mod.EventBusSubscriber
public class KuuvahkiEffect {
    private static final String SAVED_TIMER = "ImmortalersKuuvahkiTimer";
    static final TimedEffectTracker TRACKER = new TimedEffectTracker(KuuvahkiEffect::removeImmortalEffect);

    /**
     * 对指定的生物实体应用特殊效果，输入实体与持续时间（tick）
     */
    public static void applyImmortalEffect(LivingEntity entity, int duration, int amplifier) {
        if (!TimedEffectTracker.isValidTarget(entity)) return;
        saveTimer(entity, TRACKER.add(entity, duration, amplifier));
        TimedEffectTracker.notifyPlayer(entity, "kuuvahki");

        //为实体累积伤害标签，用于移除时进行范围轰击
        int lv = getTruthLevel(amplifier) + 1;

        long damage = 2L << lv;
        if (duration < 40 || DifficultyModeUtil.isPowerBattleMode()) {
            CompoundTag tag = entity.getPersistentData();
            if (!tag.contains(DEATH_BOMBARDMENT_COUNT, Tag.TAG_LONG)) {
                tag.putLong(DEATH_BOMBARDMENT_COUNT, damage * duration / 2 + 160L * lv);
            } else {
                long lastDamage = tag.getLong(DEATH_BOMBARDMENT_COUNT);
                tag.putLong(DEATH_BOMBARDMENT_COUNT, lastDamage + damage * duration / 2);
            }
        }
    }

    public static void addImmortalEffectWithSource(LivingEntity entity, int duration, int amplifier, @Nullable LivingEntity source) {
        /* 判断合理的实体目标 */
        if (entity == null || entity.isRemoved() || entity.level().isClientSide()) {return;}
        applyImmortalEffect(entity, duration, amplifier);
        if (source != null) {
            CompoundTag nbt = entity.getPersistentData();
            nbt.putUUID(MOON_ARROW_TAG, source.getUUID());
        }
    }

    /** 月明的等级按配置换算后的实际等级 */
    private static int getTruthLevel(int amplifier) {
        return ImmortalersDelightMobEffect.MOONBRIGHT.get() instanceof BaseMobEffect effect
                ? effect.getTruthUsingAmplifier(amplifier) : amplifier;
    }

    /**
     * 主动去除指定实体的特殊效果，若效果存在则触发一次范围轰击
     */
    public static void removeImmortalEffect(LivingEntity entity) {
        if (!TimedEffectTracker.isValidTarget(entity)) return;
        TimedEffectTracker.Entry entry = TRACKER.remove(entity);
        entity.getPersistentData().remove(SAVED_TIMER);
        if (entry != null) spawnBomb(entity, getTruthLevel(entry.amplifier()));
    }

    static void saveTimer(LivingEntity entity, TimedEffectTracker.Entry data) {
        CompoundTag timer = new CompoundTag();
        timer.putLong("Expires", data.expireTime());
        timer.putInt("Amplifier", data.amplifier());
        entity.getPersistentData().put(SAVED_TIMER, timer);
    }

    public static void safeRemoveEffect(LivingEntity entity) {
        CompoundTag nbt = entity.getPersistentData();
        if (nbt.contains(DEATH_BOMBARDMENT_COUNT)) {nbt.remove(DEATH_BOMBARDMENT_COUNT);}
        if (nbt.contains(MOON_ARROW_TAG)) {nbt.remove(MOON_ARROW_TAG);}
        removeImmortalEffect(entity);
    }
    @SubscribeEvent
    public static void onTick(@Nonnull TickEvent.LevelTickEvent evt) {
        TRACKER.onLevelTick(evt);
    }

//====================================具体逻辑部分，通过外部调用或事件执行具体的效果=========================================//
    public static final String DEATH_BOMBARDMENT_COUNT = ImmortalersDelightMod.MODID + "moonlight_bombardment_count";
    public static final String MOON_ARROW_TAG = ImmortalersDelightMod.MODID + "hit_by_moon_arrow";

    public static DamageSource getDamageSource(Entity hurtOne, @Nullable Entity attacker) {
        if (attacker != null) {
            return new DamageSource(hurtOne.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("immortalers_delight:moon_arrow"))), attacker);
        }
        return new DamageSource(hurtOne.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("immortalers_delight:moon_arrow"))));
    }
    /**
     * 在生物的tick事件处理效果的逻辑
     * @param event
     */
    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!TimedEffectTracker.isValidTarget(entity) || !entity.isAlive()) return;
        TimedEffectTracker.Entry entry = TRACKER.get(entity);
        //重进游戏后从实体数据恢复计时
        if (entry == null && entity.getPersistentData().contains(SAVED_TIMER, Tag.TAG_COMPOUND)) {
            CompoundTag timer = entity.getPersistentData().getCompound(SAVED_TIMER);
            entry = new TimedEffectTracker.Entry(timer.getLong("Expires"), timer.getInt("Amplifier"));
            TRACKER.put(entity, entry);
        }
        if (entry == null) return;
        /* 具体效果的实现逻辑 */
        if (entry.isActive()) {
            // 每秒对实体造成2点伤害，每级翻倍
            if (entity.tickCount % 40 == 20) {
                int lv = getTruthLevel(entry.amplifier()) + 1;

                long damage = 1L << lv;
                spawnParticle(entity, 1);

                // 为实体累积伤害标签, 超凡模式的结束爆炸伤害是一开始就叠满的，所以这里只在普通模式处理
                if (!DifficultyModeUtil.isPowerBattleMode()) {
                    CompoundTag tag = entity.getPersistentData();
                    if (!tag.contains(DEATH_BOMBARDMENT_COUNT, Tag.TAG_LONG)) {
                        tag.putLong(DEATH_BOMBARDMENT_COUNT, (damage + 16L * lv) * 10);
                    } else {
                        long lastDamage = tag.getLong(DEATH_BOMBARDMENT_COUNT);
                        tag.putLong(DEATH_BOMBARDMENT_COUNT, lastDamage + damage * 10);
                    }
                }

                //实际造成伤害，若在超凡模式下或将造成致命伤害，伤害类型会变为自定义的法术伤害
                DamageSource source;
                if (DifficultyModeUtil.isPowerBattleMode() || entity.getHealth() <= damage) {
                    source = KuuvahkiEffect.getDamageSource(entity, null);
                } else source = entity.damageSources().freeze();

                entity.hurt(source, damage);
            }
        } else removeImmortalEffect(entity);
    }

    //在生物死亡时，读取nbt中积累的伤害标签，触发轰击造成范围伤害
    @SubscribeEvent
    public static void onLivingDead(LivingDeathEvent event) {
        LivingEntity deadOne = event.getEntity();
        if (deadOne.level().isClientSide()) return;
        TimedEffectTracker.Entry entry = TRACKER.get(deadOne);
        if (entry != null && entry.isActive()) spawnBomb(deadOne, getTruthLevel(entry.amplifier()));
    }

    private static void spawnBomb(LivingEntity hurtOne, int lv) {
        spawnParticle(hurtOne, 0);
        // 读取nbt中积累的伤害标签
        CompoundTag nbt = hurtOne.getPersistentData();
        if (nbt.contains(DEATH_BOMBARDMENT_COUNT, Tag.TAG_LONG)) {
            float damage = (float) nbt.getLong(DEATH_BOMBARDMENT_COUNT) / 20;
            nbt.remove(DEATH_BOMBARDMENT_COUNT);
            // 读取伤害的来源
            UUID uuid = null;
            if (nbt.hasUUID(MOON_ARROW_TAG)) {
                uuid = nbt.getUUID(MOON_ARROW_TAG);
                nbt.remove(MOON_ARROW_TAG);
            }

            // 创建一个月光箭的范围轰击, 超凡模式下每级会有75%的概率额外进行一次轰击
            RandomSource random = hurtOne.level().getRandom();
            if (damage > 0) {
                float radius = lv * 0.5f + 1.5f;
                int count = 1;
                if (DifficultyModeUtil.isPowerBattleMode()) {
                    for (int j = 0; j < 1 + lv; j++) {
                        if (random.nextInt(4) != 0) count++;
                    }
                }
                for (int i = 0; i < count; i++) {
                    BlockPos pos = hurtOne.blockPosition();

                    float R = 0;
                    for (int j = 1; j < count; j++) {R += radius / j;}
                    if (R <= 0) R = radius;

                    if (i != 0) pos = pos.offset(random.nextInt((int)R * 2) - (int)R, 0, random.nextInt((int)R * 2) - (int)R);

                    if (hurtOne.level().isAreaLoaded(pos, 1)) {
                        createSpellEntity(i == 0 ? radius : radius * 0.666f, damage, uuid, hurtOne.level(),
                                pos.getX(), pos.getZ(),
                                hurtOne.getY() - 8, hurtOne.getY() + 8,
                                hurtOne.getYRot(), i * 6);
                    }

                }

            }
        }
    }

    private static void createSpellEntity(float radius, float damage, UUID uuid, Level level,
                                   double pX, double pZ, double pMinY, double pMaxY,
                                   float pYRot, int pWarmupDelay) {
        if (level.isClientSide) return;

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
                        d0 = voxelshape.max(Direction.Axis.Y);
                    }
                }

                flag = true;
                break;
            }

            blockpos = blockpos.below();
        } while(blockpos.getY() >= Mth.floor(pMinY) - 1);

        if (flag) {
            MoonArrowHitboxEntity moonArrowHitboxEntity = new MoonArrowHitboxEntity(level,
                    pX, (double)blockpos.getY() + d0, pZ, pYRot,
                    2 + pWarmupDelay, damage, null);
            if (uuid != null) moonArrowHitboxEntity.setOwner(uuid);
            moonArrowHitboxEntity.setRadius(radius);

            level.addFreshEntity(moonArrowHitboxEntity);
            if (pWarmupDelay > 0) spawnParticle(moonArrowHitboxEntity, 1);
        }

    }
    public static float getDecimalPart(float num) {
        // 步骤1：获取num的整数部分（强制类型转换会直接截断小数）
        int integerPart = (int) num;
        // 步骤2：原数减去整数部分，得到小数部分
        float decimalPart = num - integerPart;
        return decimalPart;
    }

    /** 类型0为触发轰击时的光点，类型1为月光束 */
    private static void spawnParticle(@Nonnull Entity entity, int type) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;
        BlockPos pos = entity.blockPosition();
        double x = pos.getX() + 0.5, y = pos.getY() + 0.05, z = pos.getZ() + 0.5;
        int count = ParticleUtil.countByWidth(entity);
        double radius = entity.getBbWidth();
        if (type == 0) {
            ParticleUtil.sendDisk(serverLevel, ParticleTypes.END_ROD, x, y + entity.getEyeHeight(), z, count, radius);
        } else {
            ParticleUtil.sendDisk(serverLevel, ImmortalersDelightParticleTypes.MOONLIGHT_BEAM.get(), x, y, z, Mth.positiveCeilDiv(count, 3), Math.min(radius, 0.6));
        }
    }
}
