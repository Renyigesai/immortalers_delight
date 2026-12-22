package com.renyigesai.immortalers_delight.entities.projectile;

import com.google.common.collect.Lists;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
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

/**
 * 先向四周扩散一段时间，再冲向目标的弹射物基类。
 * 子类负责扩散结束时的行为、命中实体的效果以及生成的范围伤害判定
 */
public abstract class SpreadingBoltEntity extends Projectile {
    @Nullable
    protected Entity target;
    @Nullable
    private UUID targetUUID;

    private int spreadDuration = 25;
    private double baseDamage = 2.0D;
    public void setBaseDamage(double pBaseDamage) {this.baseDamage = pBaseDamage;}

    public double getBaseDamage() {return this.baseDamage;}
    private static final EntityDataAccessor<Boolean> DATA_LAUNCHED =
            SynchedEntityData.defineId(SpreadingBoltEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> DATA_DANGEROUS =
            SynchedEntityData.defineId(SpreadingBoltEntity.class, EntityDataSerializers.BOOLEAN);
    @Nullable
    protected Direction customMoveDirection;
    private int customFlightSteps;
    private double customTargetDeltaX;
    private double customTargetDeltaY;
    private double customTargetDeltaZ;

    protected SpreadingBoltEntity(EntityType<? extends SpreadingBoltEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.noPhysics = true; // 关键：关闭原版通用重力与方块物理卡位
    }

    protected SpreadingBoltEntity(EntityType<? extends SpreadingBoltEntity> type, Level level, LivingEntity shooter, @Nullable Entity target, int spreadDuration) {
        this(type, level);
        this.setOwner(shooter);
        this.target = target;
        this.spreadDuration = spreadDuration;

        this.moveTo(shooter.getX(), shooter.getEyeY() - 0.2D, shooter.getZ(), shooter.getYRot(), shooter.getXRot());
        this.selectSpreadDirection(Direction.Axis.Y);
    }

    /** 扩散结束时在服务端调用一次，默认冲向目标 */
    protected void onSpreadFinished() {
        this.launchTowardsTargetOrLastMotion();
    }

    /** 直接命中实体时在服务端调用 */
    protected abstract void damageHitEntity(Entity hitEntity, float damage);

    /** 创建命中后的范围伤害判定实体 */
    protected abstract Entity createHitBox(BlockPos pos, float damage, @Nullable LivingEntity owner);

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
            this.onSpreadFinished();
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

    protected void launchTowardsTargetOrLastMotion() {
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
            this.damageHitEntity(hitEntity, this.getHitDamage());
            this.spawnHitBox(hitEntity.blockPosition());
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult pResult) {
        super.onHitBlock(pResult);
        if (!this.level().isClientSide) {
            this.spawnHitBox(pResult.getBlockPos());
        }
    }

    private float getHitDamage() {
        return Math.max((float) this.getBaseDamage(), 8.0F);
    }

    private void spawnHitBox(BlockPos pos) {
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
        this.level().addFreshEntity(this.createHitBox(pos, this.getHitDamage(), owner));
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
