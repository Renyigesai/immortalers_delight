package com.renyigesai.immortalers_delight.entities.projectile;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import com.renyigesai.immortalers_delight.potion.immortaleffects.StunEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class CollectiveSoulBoltEntity extends SpreadingBoltEntity {
    public CollectiveSoulBoltEntity(EntityType<? extends CollectiveSoulBoltEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public CollectiveSoulBoltEntity(Level level, LivingEntity shooter, @Nullable Entity target, int spreadDuration) {
        super(ImmortalersDelightEntities.COLLECTIVE_SOUL_BOLT.get(), level, shooter, target, spreadDuration);
    }

    public CollectiveSoulBoltEntity(Level level, LivingEntity shooter, @Nullable Entity target) {
        this(level, shooter, target, 20);
    }

    //实现不同等级大小不同
    public void refreshDimensions() {
        double d0 = this.getX();
        double d1 = this.getY();
        double d2 = this.getZ();
        super.refreshDimensions();
        this.setPos(d0, d1, d2);
    }
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pPose) {
        return this.isDangerous() ? super.getDimensions(pPose) : super.getDimensions(pPose).scale(0.5f);
    }

    @Override
    protected void onSpreadFinished() {
        //危险级(大的）进行分裂，否则直接射向目标
        if (this.isDangerous()) this.fission();
        else super.onSpreadFinished();
    }

    //分裂
    private void fission() {
        if (this.level().isClientSide) return;
        Vec3 baseDir;
        Vec3 currentMovement = this.getDeltaMovement();
        if (currentMovement.lengthSqr() > 1.0E-4D) {
            baseDir = currentMovement.normalize();
        } else if (this.customMoveDirection != null) {
            baseDir = new Vec3(this.customMoveDirection.getStepX(), this.customMoveDirection.getStepY(), this.customMoveDirection.getStepZ()).normalize();
        } else {
            baseDir = this.getLookAngle().normalize();
        }
        if (this.target != null && this.target.isAlive()) {
            baseDir = target.getEyePosition().subtract(this.getEyePosition()).normalize();

        }

        Vec3 spawnPos = new Vec3(this.getX(), this.getEyeY(), this.getZ());
        for (int i = 0; i < 4; i++) {
            double yawOffsetDeg = (this.random.nextDouble() - 0.5) * 30.0;
            double pitchOffsetDeg = (this.random.nextDouble() - 0.5) * 20.0;
            Vec3 spreadDir = rotateVec(baseDir, yawOffsetDeg, pitchOffsetDeg);
            spawnFireballWithDir(spreadDir);
        }
        this.playSound(SoundEvents.BLAZE_SHOOT, 1.2F, 0.9F);

        if (this.level() instanceof ServerLevel serverLevel) {
            // 发射点：小团灵魂粒子（非灵魂火，普通SOUL粒子体现"汇聚能量"感）
            spawnBurstParticles(serverLevel, ParticleTypes.SOUL, spawnPos, 10, 0.2, 0.02);

            // 自身周围：向外扩散的灵魂火粒子，体现散射的"发散"视觉主题
            Vec3 bodyCenter = this.position().add(0, this.getBbHeight() / 2, 0);
            spawnBurstParticles(serverLevel, ParticleTypes.SOUL_FIRE_FLAME, bodyCenter, 20, 0.6, 0.05);
        }
    }

    //发射单发的火球
    private void spawnFireballWithDir(Vec3 lookDirection) {
        SoulFireballEntity fireball = new SoulFireballEntity(this.getX(), this.getEyeY(), this.getZ(),
                lookDirection.x * 0.5D, lookDirection.y * 0.5D,lookDirection.z * 0.5D,
                this.level()
        );
        fireball.setPos(this.getX(), this.getEyeY(), this.getZ());
        this.level().addFreshEntity(fireball);
    }

    /**
     * 将方向向量按给定的水平（yaw）和俯仰（pitch）角度偏移（角度制）。
     */
    private Vec3 rotateVec(Vec3 dir, double yawOffsetDeg, double pitchOffsetDeg) {
        double yaw = Math.atan2(dir.z, dir.x) + Math.toRadians(yawOffsetDeg);
        double horizontalLen = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        double pitch = Math.atan2(dir.y, horizontalLen) + Math.toRadians(pitchOffsetDeg);

        double newHorizontalLen = Math.cos(pitch);
        double x = Math.cos(yaw) * newHorizontalLen;
        double y = Math.sin(pitch);
        double z = Math.sin(yaw) * newHorizontalLen;
        return new Vec3(x, y, z).normalize();
    }

    /**
     * 生成"向外扩散"的粒子团：以某点为中心，向随机方向发散。
     */
    private void spawnBurstParticles(ServerLevel serverLevel, net.minecraft.core.particles.ParticleOptions particle,
                                     Vec3 origin, int count, double spread, double speed) {
        serverLevel.sendParticles(particle, origin.x, origin.y, origin.z, count, spread, spread, spread, speed);
    }

    @Override
    protected void damageHitEntity(Entity hitEntity, float damage) {
        boolean hurtSuccess = hitEntity.hurt(this.damageSources().explosion(this, this.getOwner()), damage);

        if (hurtSuccess && hitEntity instanceof LivingEntity livingHit) {
            int stunDuration = DifficultyModeUtil.isPowerBattleMode() ? 40 : 15;
            double knockbackResist = livingHit.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null ?
                    livingHit.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) : 0;
            stunDuration *= (1.0 - knockbackResist);
            if (stunDuration > 0) {
                StunEffect.applyImmortalEffect(livingHit, stunDuration, 0);
            }
        }
    }

    @Override
    protected Entity createHitBox(BlockPos pos, float damage, @Nullable LivingEntity owner) {
        SoulFireHitboxEntity hitBox = new SoulFireHitboxEntity(this.level(),
                pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.5f,
                this.getYHeadRot(), 10, damage, owner);
        hitBox.setRadius(this.isDangerous() ? 4.0f : 2.5F);
        return hitBox;
    }
}
