package com.renyigesai.immortalers_delight.entities.projectile;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import com.renyigesai.immortalers_delight.potion.immortaleffects.StunEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.UUID;

public class SoulFireballEntity extends AbstractArrow {

    @Nullable
    private Entity target;
    @Nullable
    private UUID targetUUID;

    // 空间坐标目标（支持向方块/空地射击）
    @Nullable
    private Vec3 targetPos;

    // 兜底的发射朝向（支持从方块向指定方向直接发射）
    @Nullable
    private Vec3 fallbackDirection;
    private static final EntityDataAccessor<Boolean> ID_FOIL = SynchedEntityData.defineId(SoulFireballEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ID_LAUNCHED = SynchedEntityData.defineId(SoulFireballEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int LAUNCH_TICK = 100;

    private static final EntityDataAccessor<Boolean> DATA_DANGEROUS =
            SynchedEntityData.defineId(SoulFireballEntity.class, EntityDataSerializers.BOOLEAN);

    public SoulFireballEntity(EntityType<? extends SoulFireballEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    /**
     * 实体发射构造函数（锁定实体）
     */
    public SoulFireballEntity(Level pLevel, LivingEntity shooter, @Nullable Entity target) {
        super(ImmortalersDelightEntities.SOUL_FIREBALL.get(), pLevel);
        this.setOwner(shooter);
        this.target = target;
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.2D, shooter.getZ());
        this.fallbackDirection = shooter.getLookAngle().normalize();
        this.setDangerous(true);

        // 初始微弱散射炸开
        Vec3 forward = shooter.getLookAngle().scale(0.3D);
        Vec3 randomSpread = new Vec3(
                (this.random.nextDouble() - 0.5D) * 0.8D,
                (this.random.nextDouble() - 0.2D) * 0.6D,
                (this.random.nextDouble() - 0.5D) * 0.8D
        );
        this.setDeltaMovement(forward.add(randomSpread));
    }

    /**
     * 适配外部工具方法的坐标构造函数（由方块、技能点触发）
     */
    public SoulFireballEntity(double pX, double pY, double pZ, double pOffsetX, double pOffsetY, double pOffsetZ, Level pLevel) {
        super(ImmortalersDelightEntities.SOUL_FIREBALL.get(), pLevel);
        this.setPos(pX, pY, pZ);

        Vec3 initialMotion = new Vec3(pOffsetX, pOffsetY, pOffsetZ);
        if (initialMotion.lengthSqr() > 1.0E-4) {
            this.fallbackDirection = initialMotion.normalize();
        } else {
            this.fallbackDirection = new Vec3(0, 0, 1); // 极端防零除保护
        }

        // 初始悬停前给予轻微的散布抖动
        Vec3 randomSpread = new Vec3(
                (this.random.nextDouble() - 0.5D),
                (this.random.nextDouble() - 0.2D),
                (this.random.nextDouble() - 0.5D)
        );
        this.setDeltaMovement(initialMotion.add(randomSpread));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_DANGEROUS, false);
        this.entityData.define(ID_FOIL,false);
        this.entityData.define(ID_LAUNCHED,false);
    }

    public void setDangerous(boolean dangerous) {
        this.entityData.set(DATA_DANGEROUS, dangerous);
    }

    public boolean isDangerous() {
        return this.entityData.get(DATA_DANGEROUS);
    }

    public void setFoil(boolean isFoil) {
        this.entityData.set(ID_FOIL, isFoil);
    }
    public boolean isFoil() {return this.entityData.get(ID_FOIL);}

    public void setLaunched(boolean isLaunched) {
        this.entityData.set(ID_LAUNCHED, isLaunched);
    }
    public boolean isLaunched() {return this.entityData.get(ID_LAUNCHED);}
    public void setTargetPos(@Nullable Vec3 targetPos) {
        this.targetPos = targetPos;
    }

    public void setFallbackDirection(@Nullable Vec3 fallbackDirection) {
        if (fallbackDirection != null && fallbackDirection.lengthSqr() > 1.0E-4) {
            this.fallbackDirection = fallbackDirection.normalize();
        }
    }

    @Override
    public void tick() {
        super.tick();

        // 阶段一：散射与悬停阶段 (0 ~ 9 tick)
        if (this.tickCount < LAUNCH_TICK) {
            // 阻力衰减以浮游在半空；抵消原版箭矢重力导致的过快下坠
            this.setDeltaMovement(this.getDeltaMovement().scale(0.72).add(0, 0.04D, 0));

            if (this.level().isClientSide) {
                this.level().addParticle(ParticleTypes.SMOKE,
                        this.getX(), this.getY(), this.getZ(),
                        (this.random.nextDouble() - 0.5D) * 0.05D,
                        (this.random.nextDouble() - 0.5D) * 0.05D,
                        (this.random.nextDouble() - 0.5D) * 0.05D);
            }
            return;
        }

        // 阶段二：第 10 tick 爆发点射出
        if (!this.level().isClientSide && !this.isLaunched()) {
            this.setLaunched(true);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SONIC_BOOM,this.getX(),this.getY(),this.getZ(),
                        1,0,0,0,0);
            }
            this.launchTowardsTarget();
            //如果是危险级实体，设为无视重力
            if (isDangerous()) this.setNoGravity(true);
        }

        // 阶段三：飞行超时销毁与拖尾渲染
        if (!this.level().isClientSide) {
            if (this.tickCount > 120) {
                this.discard();
            }
        } else {
            Vec3 motion = this.getDeltaMovement();
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    this.getX() - motion.x * 0.25D,
                    this.getY() - motion.y * 0.25D,
                    this.getZ() - motion.z * 0.25D,
                    0, 0, 0);
        }
    }

    /**
     * 瞄准核心逻辑：优先级 实体 -> 空间坐标 -> 保底预设方向 -> 朝向
     */
    private void launchTowardsTarget() {
        if (this.target == null && this.targetUUID != null && this.level() instanceof ServerLevel serverLevel) {
            this.target = serverLevel.getEntity(this.targetUUID);
        }

        Vec3 launchDir;

        // 1. 实体追踪优先
        if (this.target != null && this.target.isAlive()) {
            Vec3 aimPos = this.target.position().add(0, this.target.getBbHeight() * 0.55D, 0);
            launchDir = aimPos.subtract(this.position()).normalize();
        }
        // 2. 空间点追踪次之
        else if (this.targetPos != null) {
            Vec3 delta = this.targetPos.subtract(this.position());
            launchDir = delta.lengthSqr() > 1.0E-4 ? delta.normalize() : new Vec3(0, -1, 0);
        }
        // 3. 方向性保底（避免呆滞正南发射）
        else if (this.fallbackDirection != null) {
            launchDir = this.fallbackDirection;
        }
        // 4. 最终兜底
        else {
            launchDir = this.getLookAngle().lengthSqr() > 1.0E-4 ? this.getLookAngle().normalize() : new Vec3(0, 1, 0);
        }

        double boltSpeed = 1.6D;
        this.setDeltaMovement(launchDir.scale(boltSpeed));
        this.hasImpulse = true;

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 1.6F);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);

        if (!this.level().isClientSide) {
            Entity hitEntity = result.getEntity();
            Entity owner = this.getOwner();

            float damage = (float) this.getBaseDamage();
            if (damage < 6) damage = 6;

            boolean hurtSuccess = hitEntity.hurt(this.damageSources().indirectMagic(this, owner), damage);

            if (hurtSuccess && hitEntity instanceof LivingEntity livingHit) {
                livingHit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN));
            }

//            if (this.isDangerous()) this.triggerExplosion();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            this.triggerExplosion();
        }
    }

    private void triggerExplosion() {
        float explosionPower = DifficultyModeUtil.isPowerBattleMode() ? 2.0F : 1.0F;
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), explosionPower, false, Level.ExplosionInteraction.NONE);
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Launched", this.isLaunched());
        tag.putBoolean("Dangerous", this.isDangerous());
        if (this.target != null) {
            tag.putUUID("Target", this.target.getUUID());
        }
        if (this.targetPos != null) {
            tag.putDouble("TargetX", this.targetPos.x);
            tag.putDouble("TargetY", this.targetPos.y);
            tag.putDouble("TargetZ", this.targetPos.z);
        }
        if (this.fallbackDirection != null) {
            tag.putDouble("FallbackDirX", this.fallbackDirection.x);
            tag.putDouble("FallbackDirY", this.fallbackDirection.y);
            tag.putDouble("FallbackDirZ", this.fallbackDirection.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setLaunched(tag.getBoolean("Launched"));
        this.setDangerous(tag.getBoolean("Dangerous"));
        if (tag.hasUUID("Target")) {
            this.targetUUID = tag.getUUID("Target");
        }
        if (tag.contains("TargetX")) {
            this.targetPos = new Vec3(tag.getDouble("TargetX"), tag.getDouble("TargetY"), tag.getDouble("TargetZ"));
        }
        if (tag.contains("FallbackDirX")) {
            this.fallbackDirection = new Vec3(tag.getDouble("FallbackDirX"), tag.getDouble("FallbackDirY"), tag.getDouble("FallbackDirZ"));
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(Items.AIR);
    }
}
