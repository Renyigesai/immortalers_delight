package com.renyigesai.immortalers_delight.entities.projectile;

import com.google.common.collect.Lists;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
import com.renyigesai.immortalers_delight.potion.immortaleffects.StunEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class CollectiveSoulBoltEntity extends Projectile {
    @Nullable
    private Entity target;
    @Nullable
    private UUID targetUUID;

    private int spreadDuration = 25;
    private double baseDamage = 2.0D;
    public void setBaseDamage(double pBaseDamage) {this.baseDamage = pBaseDamage;}

    public double getBaseDamage() {return this.baseDamage;}
    private static final EntityDataAccessor<Boolean> DATA_LAUNCHED =
            SynchedEntityData.defineId(CollectiveSoulBoltEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> DATA_DANGEROUS =
            SynchedEntityData.defineId(CollectiveSoulBoltEntity.class, EntityDataSerializers.BOOLEAN);
    @Nullable
    private Direction customMoveDirection;
    private int customFlightSteps;
    private double customTargetDeltaX;
    private double customTargetDeltaY;
    private double customTargetDeltaZ;

    public CollectiveSoulBoltEntity(EntityType<? extends CollectiveSoulBoltEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.noPhysics = true; // 关键：关闭原版通用重力与方块物理卡位
    }

    public CollectiveSoulBoltEntity(Level level, LivingEntity shooter, @Nullable Entity target, int spreadDuration) {
        this(ImmortalersDelightEntities.COLLECTIVE_SOUL_BOLT.get(), level);
        this.setOwner(shooter);
        this.target = target;
        this.spreadDuration = spreadDuration;

        this.moveTo(shooter.getX(), shooter.getEyeY() - 0.2D, shooter.getZ(), shooter.getYRot(), shooter.getXRot());
        this.selectSpreadDirection(Direction.Axis.Y);
    }

    public CollectiveSoulBoltEntity(Level level, LivingEntity shooter, @Nullable Entity target) {
        this(level, shooter, target, 20);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_LAUNCHED, false);
        this.entityData.define(DATA_DANGEROUS, false);
    }

    public boolean isLaunched() {
        return this.entityData.get(DATA_LAUNCHED);
    }

    public void setLaunched(boolean launched) {
        if (!this.level().isClientSide()) this.entityData.set(DATA_LAUNCHED, launched);
    }

    public void setDangerous(boolean dangerous) {
        this.entityData.set(DATA_DANGEROUS, dangerous);
    }

    public boolean isDangerous() {return this.entityData.get(DATA_DANGEROUS);}
    // ========================================================
    // 关键补齐 1：覆写网络包接收时的插值机制，杜绝二次拉扯
    // ========================================================
    @Override
    public void lerpTo(double pX, double pY, double pZ, float pYaw, float pPitch, int pPosRotationIncrements, boolean pTeleport) {
        // 直接设置坐标，拒绝原版 Entity 默认的 3 步平滑排队拉扯
        this.setPos(pX, pY, pZ);
        this.setRot(pYaw, pPitch);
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
    protected boolean canHitEntity(@NotNull Entity pTarget) {
        // 关键补齐 3：判定哪些实体可以被撞击（继承自 Projectile 的标准过滤规范）
        return super.canHitEntity(pTarget) && !pTarget.noPhysics;
    }

    @Override
    public void tick() {
        super.tick();

        // 目标反序列化恢复 (服务端)
        if (!this.level().isClientSide && this.target == null && this.targetUUID != null && this.level() instanceof ServerLevel serverLevel) {
            this.target = serverLevel.getEntity(this.targetUUID);
            if (this.target == null) {
                this.targetUUID = null;
            }
        }

        // 阶段一：扩散避障期
        if (this.tickCount < this.spreadDuration) {
            if (!this.level().isClientSide) {
                this.customTargetDeltaX = Mth.clamp(this.customTargetDeltaX * 1.025D, -1.0D, 1.0D);
                this.customTargetDeltaY = Mth.clamp(this.customTargetDeltaY * 1.025D, -1.0D, 1.0D);
                this.customTargetDeltaZ = Mth.clamp(this.customTargetDeltaZ * 1.025D, -1.0D, 1.0D);

                Vec3 curMotion = this.getDeltaMovement();
                this.setDeltaMovement(curMotion.add(
                        (this.customTargetDeltaX - curMotion.x) * 0.2D,
                        (this.customTargetDeltaY - curMotion.y) * 0.2D,
                        (this.customTargetDeltaZ - curMotion.z) * 0.2D
                ));

                if (this.customFlightSteps > 0) {
                    --this.customFlightSteps;
                    if (this.customFlightSteps == 0) {
                        this.selectSpreadDirection(this.customMoveDirection == null ? null : this.customMoveDirection.getAxis());
                    }
                }

                if (this.customMoveDirection != null) {
                    BlockPos nextPos = this.blockPosition().relative(this.customMoveDirection);
                    if (this.level().loadedAndEntityCanStandOn(nextPos, this) || !this.level().isEmptyBlock(nextPos)) {
                        this.selectSpreadDirection(this.customMoveDirection.getAxis());
                    }
                }

                // 碰撞判定
                HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
                if (hitresult.getType() != HitResult.Type.MISS && !net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(this, hitresult)) {
                    this.onHit(hitresult);
                }
            }

            // 手动推进位移与朝向
            this.checkInsideBlocks();
            Vec3 motion = this.getDeltaMovement();
            this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
            ProjectileUtil.rotateTowardsMovement(this, 0.5F);

            if (this.tickCount + 11 >= this.spreadDuration && this.level() instanceof ServerLevel serverLevel) {
                if (this.tickCount + 11 != this.spreadDuration) {
                    this.setDeltaMovement(this.getDeltaMovement().scale(0.72).add(0, 0.04D, 0));
                } else serverLevel.sendParticles(ImmortalersDelightParticleTypes.WARMING_RING_BIG.get(),
                        this.getX() + motion.x, this.getY() + motion.y + 0.45D, this.getZ() + motion.z,
                        1,0,0,0,0);
            }
            clientTick(motion);
            return;
        }

        // 阶段二：冲刺爆发
        if (!this.level().isClientSide && !this.isLaunched()) {
            this.setLaunched(true);
            //不是危险级(大的）直接射向目标
            if (!this.isDangerous()) this.launchTowardsTargetOrLastMotion();
            //否则进行分裂
            else this.fission();
        }

        // 阶段三：超时清除
        if (!this.level().isClientSide) {
            if (this.tickCount > this.spreadDuration + 100) {
                this.discard();
                return;
            }

            HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitresult.getType() != HitResult.Type.MISS && !net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(this, hitresult)) {
                this.onHit(hitresult);
                return;
            }
        }

        this.checkInsideBlocks();
        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
        ProjectileUtil.rotateTowardsMovement(this, 1.0F);

        clientTick(motion);
    }

    private void clientTick(Vec3 motion) {

        if (this.level().isClientSide) {
            ParticleOptions particleOptions = ImmortalersDelightParticleTypes.HATRED_FLAME.get();
            RandomSource source = this.random;
            float dx = 0;
            float dy = 0;
            float dz = 0;
            if (!this.isLaunched()) {

                this.level().addParticle(ParticleTypes.SOUL,
                        this.getX() - motion.x, this.getY() - motion.y + 0.45D, this.getZ() - motion.z,
                        0.0D, 0.0D, 0.0D);

                dx = source.nextFloat() - 0.5f;
                dy = source.nextFloat() - 0.5f;
                dz = source.nextFloat() - 0.5f;
                particleOptions = ParticleTypes.WITCH;
            }

            this.level().addParticle(particleOptions,
                    this.getX() - motion.x * 0.25D + dx,
                    this.getY() + 0.45D + - motion.y * 0.25D + dy,
                    this.getZ() - motion.z * 0.25D + dz,
                    0, 0, 0);
        }
    }

    private void selectSpreadDirection(@Nullable Direction.Axis pAxis) {
        BlockPos currentPos = this.blockPosition();
        List<Direction> openDirections = Lists.newArrayList();

        for (Direction dir : Direction.values()) {
            if (pAxis != null && dir.getAxis() == pAxis) {
                continue;
            }
            BlockPos targetPos = currentPos.relative(dir);
            if (this.level().isEmptyBlock(targetPos) && !this.level().loadedAndEntityCanStandOn(targetPos, this)) {
                openDirections.add(dir);
            }
        }

        Direction chosenDir = !openDirections.isEmpty()
                ? openDirections.get(this.random.nextInt(openDirections.size()))
                : Direction.getRandom(this.random);

        this.customMoveDirection = chosenDir;

        this.customFlightSteps = 10 + this.random.nextInt(10);

        double spreadSpeed = 0.19D;

        this.customTargetDeltaX = (double) chosenDir.getStepX() * spreadSpeed;
        this.customTargetDeltaY = (double) chosenDir.getStepY() * spreadSpeed;
        this.customTargetDeltaZ = (double) chosenDir.getStepZ() * spreadSpeed;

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

    private void launchTowardsTargetOrLastMotion() {
        Vec3 launchDir;

        if (this.target != null && this.target.isAlive()) {
            Vec3 targetCenter = this.target.position().add(0, this.target.getBbHeight() * 0.5D, 0);
            launchDir = targetCenter.subtract(this.position()).normalize();
        } else {
            Vec3 currentMovement = this.getDeltaMovement();
            if (currentMovement.lengthSqr() > 1.0E-4D) {
                launchDir = currentMovement.normalize();
            } else if (this.customMoveDirection != null) {
                launchDir = new Vec3(this.customMoveDirection.getStepX(), this.customMoveDirection.getStepY(), this.customMoveDirection.getStepZ()).normalize();
            } else {
                launchDir = this.getLookAngle().normalize();
            }
        }

        double rushSpeed = 1.6D;
        this.setDeltaMovement(launchDir.scale(rushSpeed));
        this.hasImpulse = true;

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.SHULKER_BULLET_HIT, SoundSource.HOSTILE, 1.0F, 0.5F);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.8F, 1.7F);
    }

    @Override
    protected void onHitEntity(EntityHitResult pResult) {
        super.onHitEntity(pResult);
        if (!this.level().isClientSide) {
            Entity hitEntity = pResult.getEntity();
            Entity owner = this.getOwner();

            float damage = (float) this.getBaseDamage();
            if (damage < 8) damage = 8.0F;

            boolean hurtSuccess = hitEntity.hurt(this.damageSources().explosion(this, owner), damage);

            if (hurtSuccess && hitEntity instanceof LivingEntity livingHit) {
                int stunDuration = DifficultyModeUtil.isPowerBattleMode() ? 40 : 15;
                double knockbackResist = livingHit.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null ?
                        livingHit.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) : 0;
                stunDuration *= (1.0 - knockbackResist);
                if (stunDuration > 0) {
                    StunEffect.applyImmortalEffect(livingHit, stunDuration, 0);
                }
            }

            this.spawnHitBox(damage,target.blockPosition());
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult pResult) {
        super.onHitBlock(pResult);
        if (!this.level().isClientSide) {
            Entity owner = this.getOwner();

            float damage = (float) this.getBaseDamage();
            if (damage < 8) damage = 8.0F;

            this.spawnHitBox(damage,pResult.getBlockPos());
        }
    }

    private void spawnHitBox(float damage, BlockPos pos) {
        SoulFireHitboxEntity hitBoxEntity = new SoulFireHitboxEntity(
                this.level(),
                pos.getX() + 0.5f,
                pos.getY(),
                pos.getZ() + 0.5f,
                this.getYHeadRot(),
                10,
                damage,
                this.getOwner() instanceof LivingEntity ? (LivingEntity) this.getOwner() : null
        );
        hitBoxEntity.setRadius(this.isDangerous() ? 4.0f : 2.5F);
        this.level().addFreshEntity(hitBoxEntity);
        this.discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("Launched", this.isLaunched());
        pCompound.putInt("SpreadDuration", this.spreadDuration);
        pCompound.putDouble("damage", this.baseDamage);
        pCompound.putInt("CustomSteps", this.customFlightSteps);
        pCompound.putDouble("CustomTXD", this.customTargetDeltaX);
        pCompound.putDouble("CustomTYD", this.customTargetDeltaY);
        pCompound.putDouble("CustomTZD", this.customTargetDeltaZ);
        if (this.customMoveDirection != null) {
            pCompound.putInt("CustomDir", this.customMoveDirection.get3DDataValue());
        }
        if (this.target != null) {
            pCompound.putUUID("CustomTarget", this.target.getUUID());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.setLaunched(pCompound.getBoolean("Launched"));
        if (pCompound.contains("damage", 99)) {
            this.baseDamage = pCompound.getDouble("damage");
        }
        if (pCompound.contains("SpreadDuration")) {
            this.spreadDuration = pCompound.getInt("SpreadDuration");
        }
        this.customFlightSteps = pCompound.getInt("CustomSteps");
        this.customTargetDeltaX = pCompound.getDouble("CustomTXD");
        this.customTargetDeltaY = pCompound.getDouble("CustomTYD");
        this.customTargetDeltaZ = pCompound.getDouble("CustomTZD");
        if (pCompound.contains("CustomDir", 99)) {
            this.customMoveDirection = Direction.from3DDataValue(pCompound.getInt("CustomDir"));
        }
        if (pCompound.hasUUID("CustomTarget")) {
            this.targetUUID = pCompound.getUUID("CustomTarget");
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}


