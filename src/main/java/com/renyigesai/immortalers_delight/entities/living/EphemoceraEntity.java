package com.renyigesai.immortalers_delight.entities.living;

import com.renyigesai.immortalers_delight.entities.projectile.PierceSoulEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

public class EphemoceraEntity extends FlyingMob implements TraceableEntity {
    public static final float FLAP_DEGREES_PER_TICK = 7.448451F;
    public static final int TICKS_PER_FLAP = Mth.ceil(24.166098F);
    private static final EntityDataAccessor<Integer> ID_SIZE = SynchedEntityData.defineId(EphemoceraEntity.class, EntityDataSerializers.INT);
    Vec3 moveTargetPoint = Vec3.ZERO;
    BlockPos anchorPoint = BlockPos.ZERO;
    EphemoceraEntity.AttackPhase attackPhase = EphemoceraEntity.AttackPhase.CIRCLE;

    private static final EntityDataAccessor<Optional<BlockPos>> DATA_BEAM_TARGET =
            SynchedEntityData.defineId(EphemoceraEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    @javax.annotation.Nullable
    Mob owner;
    private boolean hasLimitedLife;
    private int limitedLifeTicks;
    public EphemoceraEntity(EntityType<? extends EphemoceraEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.xpReward = 5;
        this.moveControl = new EphemoceraEntity.EphemoceraEntityMoveControl(this);
        this.lookControl = new EphemoceraEntity.EphemoceraEntityLookControl(this);
    }

    public boolean shouldRender(double pX, double pY, double pZ) {
        return true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }
    public boolean isFlapping() {
        return (this.getUniqueFlapTickOffset() + this.tickCount) % TICKS_PER_FLAP == 0;
    }

    protected BodyRotationControl createBodyControl() {
        return new EphemoceraEntity.EphemoceraEntityBodyRotationControl(this);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, new EphemoceraEntity.EphemoceraEntityAttackStrategyGoal());
        this.goalSelector.addGoal(2, new EphemoceraEntity.EphemoceraEntitySweepAttackGoal());
        this.goalSelector.addGoal(3, new EphemoceraEntityCircleAroundAnchorOrShootGoal());
        this.targetSelector.addGoal(1, new EphemoceraEntity.EphemoceraEntityAttackPlayerTargetGoal());
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ID_SIZE, 0);
        this.entityData.define(DATA_BEAM_TARGET, Optional.empty());
    }

    public void setEphemoceraEntitySize(int pEphemoceraEntitySize) {
        this.entityData.set(ID_SIZE, Mth.clamp(pEphemoceraEntitySize, 0, 64));
    }

    private void updateEphemoceraEntitySizeInfo() {
        this.refreshDimensions();
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue((double)(6 + this.getEphemoceraEntitySize()));
    }

    public int getEphemoceraEntitySize() {
        return this.entityData.get(ID_SIZE);
    }
    public void setBeamTarget(@javax.annotation.Nullable BlockPos pBeamTarget) {this.getEntityData().set(DATA_BEAM_TARGET, Optional.ofNullable(pBeamTarget));}

    @javax.annotation.Nullable
    public BlockPos getBeamTarget() {
        return this.getEntityData().get(DATA_BEAM_TARGET).orElse((BlockPos)null);
    }

    protected float getStandingEyeHeight(Pose pPose, EntityDimensions pSize) {
        return pSize.height * 0.35F;
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> pKey) {
        if (ID_SIZE.equals(pKey)) {
            this.updateEphemoceraEntitySizeInfo();
        }

        super.onSyncedDataUpdated(pKey);
    }

    public int getUniqueFlapTickOffset() {
        return this.getId() * 3;
    }

    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    /**
     * Called to update the entity's position/logic.
     */
    public void tick() {
        this.noPhysics = true;
        super.tick();
        this.noPhysics = false;
        //幻翼的客户端效果：在翅膀位置生成粒子
        if (this.level().isClientSide) {
            float f = Mth.cos((float)(this.getUniqueFlapTickOffset() + this.tickCount) * 7.448451F * ((float)Math.PI / 180F) + (float)Math.PI);
            float f1 = Mth.cos((float)(this.getUniqueFlapTickOffset() + this.tickCount + 1) * 7.448451F * ((float)Math.PI / 180F) + (float)Math.PI);
            if (f > 0.0F && f1 <= 0.0F) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.PHANTOM_FLAP, this.getSoundSource(), 0.95F + this.random.nextFloat() * 0.05F, 0.95F + this.random.nextFloat() * 0.05F, false);
            }

            int i = this.getEphemoceraEntitySize();
            float f2 = Mth.cos(this.getYRot() * ((float)Math.PI / 180F)) * (1.3F + 0.21F * (float)i);
            float f3 = Mth.sin(this.getYRot() * ((float)Math.PI / 180F)) * (1.3F + 0.21F * (float)i);
            float f4 = (0.3F + f * 0.45F) * ((float)i * 0.2F + 1.0F);
            this.level().addParticle(ParticleTypes.MYCELIUM, this.getX() + (double)f2, this.getY() + (double)f4, this.getZ() + (double)f3, 0.0D, 0.0D, 0.0D);
            this.level().addParticle(ParticleTypes.MYCELIUM, this.getX() - (double)f2, this.getY() + (double)f4, this.getZ() - (double)f3, 0.0D, 0.0D, 0.0D);
        }else {
            if (this.hasLimitedLife && --this.limitedLifeTicks <= 0) {
                this.limitedLifeTicks = 20;
                this.hurt(this.damageSources().starve(), 1.0F);
                if (this.getTarget() != null) {
                    LivingEntity target = this.getTarget();
                    if (this.getTarget() instanceof Player player && player.isCreative()) return;
                    float hp = this.getHealth() / this.getMaxHealth();
                    if (target.isAlive() && this.distanceToSqr(target) > 256 / hp) shoot(this);
                }
            }
        }

    }

    /**
     * Called every tick so the entity can update its state as required. For example, zombies and skeletons use this to
     * react to sunlight and start to burn.
     */
    public void aiStep() {
        if (this.isAlive() && this.isSunBurnTick()) {
            this.setSecondsOnFire(8);
        }

        super.aiStep();
    }

    protected void customServerAiStep() {
        super.customServerAiStep();
    }

    private static void shoot(EphemoceraEntity entity) {
        if (entity.isAlive()) {
            Vec3 phantomPos = entity.position().add(0, entity.getBbHeight() / 2, 0);
            LivingEntity target = entity.getTarget();
            if (target != null) {
//                if (entity.getOwner() != null)
                    entity.setBeamTarget(target.blockPosition().above((int) target.getEyeHeight()));

                if (entity.level() instanceof ServerLevel serverLevel) {
                    // 幻翼周围向中央聚拢的灵魂火粒子
                    spawnConvergingParticles(serverLevel, ParticleTypes.SOUL_FIRE_FLAME,
                            phantomPos, 1.2, 16, 0.15);
                }

                Vec3 lookDirection = target.getEyePosition().subtract(entity.position()).normalize();
                PierceSoulEntity throwntrident = new PierceSoulEntity(entity.level(), entity, new ItemStack(ImmortalersDelightItems.SOUL_SWORD.get()));
                throwntrident.shoot(lookDirection.x(), lookDirection.y(), lookDirection.z(), 2.5f + (float) entity.getEphemoceraEntitySize() * 0.5F, 1.0F);

                entity.level().addFreshEntity(throwntrident);
                entity.setHealth(0);
                entity.die(entity.damageSources().genericKill());
            }
        }
    }

    /**
     * 生成"向中心聚拢"的粒子效果：在球面上随机取点，计算指向中心的速度向量。
     */
    private static void spawnConvergingParticles(ServerLevel serverLevel, net.minecraft.core.particles.ParticleOptions particle,
                                                 Vec3 center, double radius, int count, double speed) {
        for (int i = 0; i < count; i++) {
            double theta = serverLevel.random.nextDouble() * Math.PI * 2;
            double phi = Math.acos(2 * serverLevel.random.nextDouble() - 1);
            double px = center.x + radius * Math.sin(phi) * Math.cos(theta);
            double py = center.y + radius * Math.cos(phi);
            double pz = center.z + radius * Math.sin(phi) * Math.sin(theta);

            Vec3 toCenter = center.subtract(px, py, pz).normalize().scale(speed);
            serverLevel.sendParticles(particle, px, py, pz, 0, toCenter.x, toCenter.y, toCenter.z, 1.0);
        }
    }

    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @javax.annotation.Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag pDataTag) {
        this.anchorPoint = this.blockPosition().above(5);
        this.setEphemoceraEntitySize(0);
        return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData, pDataTag);
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("AX")) {
            this.anchorPoint = new BlockPos(pCompound.getInt("AX"), pCompound.getInt("AY"), pCompound.getInt("AZ"));
        }

        this.setEphemoceraEntitySize(pCompound.getInt("Size"));

        if (pCompound.contains("LifeTicks")) {
            this.setLimitedLife(pCompound.getInt("LifeTicks"));
        }
    }

    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("AX", this.anchorPoint.getX());
        pCompound.putInt("AY", this.anchorPoint.getY());
        pCompound.putInt("AZ", this.anchorPoint.getZ());
        pCompound.putInt("Size", this.getEphemoceraEntitySize());

        if (this.hasLimitedLife) {
            pCompound.putInt("LifeTicks", this.limitedLifeTicks);
        }
    }

    /**
     * Checks if the entity is in range to render.
     */
    public boolean shouldRenderAtSqrDistance(double pDistance) {
        return true;
    }

    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.PHANTOM_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    /**
     * Returns the volume for the sounds this mob makes.
     */
    protected float getSoundVolume() {
        return 1.0F;
    }

    public boolean canAttackType(EntityType<?> pType) {
        return true;
    }

    public EntityDimensions getDimensions(Pose pPose) {
        int i = this.getEphemoceraEntitySize();
        EntityDimensions entitydimensions = super.getDimensions(pPose);
        float f = (entitydimensions.width + 0.2F * (float)i) / entitydimensions.width;
        return entitydimensions.scale(f);
    }

    /**
     * Returns the Y offset from the entity's position for any entity riding this one.
     */
    public double getPassengersRidingOffset() {
        return (double)this.getEyeHeight();
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public Entity getOwner() {
        return this.owner;
    }

    public void setLimitedLife(int pLimitedLifeTicks) {
        this.hasLimitedLife = true;
        this.limitedLifeTicks = pLimitedLifeTicks;
    }
    static enum AttackPhase {
        CIRCLE,
        SWOOP;
    }

    class EphemoceraEntityAttackPlayerTargetGoal extends Goal {
        private final TargetingConditions attackTargeting = TargetingConditions.forCombat().range(64.0D);
        private int nextScanTick = reducedTickDelay(20);

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this
         * method as well.
         */
        public boolean canUse() {
            if (this.nextScanTick > 0) {
                --this.nextScanTick;
                return false;
            } else {
                this.nextScanTick = reducedTickDelay(60);
                List<Player> list = EphemoceraEntity.this.level().getNearbyPlayers(this.attackTargeting, EphemoceraEntity.this, EphemoceraEntity.this.getBoundingBox().inflate(16.0D, 64.0D, 16.0D));
                if (!list.isEmpty()) {
                    list.sort(Comparator.<Entity, Double>comparing(Entity::getY).reversed());

                    for(Player player : list) {
                        if (EphemoceraEntity.this.canAttack(player, TargetingConditions.DEFAULT)) {
                            EphemoceraEntity.this.setTarget(player);
                            return true;
                        }
                    }
                }

                return false;
            }
        }

        /**
         * Returns whether an in-progress EntityAIBase should continue executing
         */
        public boolean canContinueToUse() {
            LivingEntity livingentity = EphemoceraEntity.this.getTarget();
            return livingentity != null ? EphemoceraEntity.this.canAttack(livingentity, TargetingConditions.DEFAULT) : false;
        }
    }

    class EphemoceraEntityAttackStrategyGoal extends Goal {
        private int nextSweepTick;

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this
         * method as well.
         */
        public boolean canUse() {
            LivingEntity livingentity = EphemoceraEntity.this.getTarget();
            return livingentity != null ? EphemoceraEntity.this.canAttack(livingentity, TargetingConditions.DEFAULT) : false;
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void start() {
            this.nextSweepTick = this.adjustedTickDelay(10);
            EphemoceraEntity.this.attackPhase = EphemoceraEntity.AttackPhase.CIRCLE;
            this.setAnchorAboveTarget();
        }

        /**
         * Reset the task's internal state. Called when this task is interrupted by another one
         */
        public void stop() {
            EphemoceraEntity.this.anchorPoint = EphemoceraEntity.this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EphemoceraEntity.this.anchorPoint).above(10 + EphemoceraEntity.this.random.nextInt(20));
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        public void tick() {
            if (EphemoceraEntity.this.attackPhase == EphemoceraEntity.AttackPhase.CIRCLE) {
                --this.nextSweepTick;
                if (this.nextSweepTick <= 0) {
                    EphemoceraEntity.this.attackPhase = EphemoceraEntity.AttackPhase.SWOOP;
                    this.setAnchorAboveTarget();
                    this.nextSweepTick = this.adjustedTickDelay((8 + EphemoceraEntity.this.random.nextInt(4)) * 20);
                    EphemoceraEntity.this.playSound(SoundEvents.PHANTOM_SWOOP, 10.0F, 0.95F + EphemoceraEntity.this.random.nextFloat() * 0.1F);
                }
            }

        }

        private void setAnchorAboveTarget() {
            EphemoceraEntity.this.anchorPoint = EphemoceraEntity.this.getTarget().blockPosition().above(20 + EphemoceraEntity.this.random.nextInt(20));
            if (EphemoceraEntity.this.anchorPoint.getY() < EphemoceraEntity.this.level().getSeaLevel()) {
                EphemoceraEntity.this.anchorPoint = new BlockPos(EphemoceraEntity.this.anchorPoint.getX(), EphemoceraEntity.this.level().getSeaLevel() + 1, EphemoceraEntity.this.anchorPoint.getZ());
            }

        }
    }

    class EphemoceraEntityBodyRotationControl extends BodyRotationControl {
        public EphemoceraEntityBodyRotationControl(Mob pMob) {
            super(pMob);
        }

        /**
         * Update the Head and Body rendering angles
         */
        public void clientTick() {
            EphemoceraEntity.this.yHeadRot = EphemoceraEntity.this.yBodyRot;
            EphemoceraEntity.this.yBodyRot = EphemoceraEntity.this.getYRot();
        }
    }

    class EphemoceraEntityCircleAroundAnchorOrShootGoal extends EphemoceraEntity.EphemoceraEntityMoveTargetGoal {
        private float angle;
        private float distance;
        private float height;
        private float clockwise;

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this
         * method as well.
         */
        public boolean canUse() {
            return EphemoceraEntity.this.getTarget() == null || EphemoceraEntity.this.attackPhase == EphemoceraEntity.AttackPhase.CIRCLE;
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void start() {
            this.distance = 5.0F + EphemoceraEntity.this.random.nextFloat() * 10.0F;
            this.height = -4.0F + EphemoceraEntity.this.random.nextFloat() * 9.0F;
            this.clockwise = EphemoceraEntity.this.random.nextBoolean() ? 1.0F : -1.0F;
            this.selectNext();
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        public void tick() {
            if (EphemoceraEntity.this.random.nextInt(this.adjustedTickDelay(350)) == 0) {
                this.height = -4.0F + EphemoceraEntity.this.random.nextFloat() * 9.0F;
            }

            if (EphemoceraEntity.this.random.nextInt(this.adjustedTickDelay(250)) == 0) {
                ++this.distance;
                if (this.distance > 15.0F) {
                    this.distance = 5.0F;
                    this.clockwise = -this.clockwise;
                }
            }

            if (EphemoceraEntity.this.random.nextInt(this.adjustedTickDelay(450)) == 0) {
                this.angle = EphemoceraEntity.this.random.nextFloat() * 2.0F * (float)Math.PI;
                this.selectNext();
            }

            if (this.touchingTarget()) {
                this.selectNext();
            }

            if (EphemoceraEntity.this.moveTargetPoint.y < EphemoceraEntity.this.getY() && !EphemoceraEntity.this.level().isEmptyBlock(EphemoceraEntity.this.blockPosition().below(1))) {
                this.height = Math.max(1.0F, this.height);
                this.selectNext();
            }

            if (EphemoceraEntity.this.moveTargetPoint.y > EphemoceraEntity.this.getY() && !EphemoceraEntity.this.level().isEmptyBlock(EphemoceraEntity.this.blockPosition().above(1))) {
                this.height = Math.min(-1.0F, this.height);
                this.selectNext();
            }

        }
        private void selectNext() {
            if (BlockPos.ZERO.equals(EphemoceraEntity.this.anchorPoint)) {
                EphemoceraEntity.this.anchorPoint = EphemoceraEntity.this.blockPosition();
            }

            this.angle += this.clockwise * 15.0F * ((float)Math.PI / 180F);
            EphemoceraEntity.this.moveTargetPoint = Vec3.atLowerCornerOf(EphemoceraEntity.this.anchorPoint).add((double)(this.distance * Mth.cos(this.angle)), (double)(-4.0F + this.height), (double)(this.distance * Mth.sin(this.angle)));
        }
    }

    class EphemoceraEntityLookControl extends LookControl {
        public EphemoceraEntityLookControl(Mob pMob) {
            super(pMob);
        }

        /**
         * Updates look
         */
        public void tick() {
        }
    }

    class EphemoceraEntityMoveControl extends MoveControl {
        private float speed = 0.1F;

        public EphemoceraEntityMoveControl(Mob pMob) {
            super(pMob);
        }

        public void tick() {
            if (EphemoceraEntity.this.horizontalCollision) {
                EphemoceraEntity.this.setYRot(EphemoceraEntity.this.getYRot() + 180.0F);
                this.speed = 0.1F;
            }

            double d0 = EphemoceraEntity.this.moveTargetPoint.x - EphemoceraEntity.this.getX();
            double d1 = EphemoceraEntity.this.moveTargetPoint.y - EphemoceraEntity.this.getY();
            double d2 = EphemoceraEntity.this.moveTargetPoint.z - EphemoceraEntity.this.getZ();
            double d3 = Math.sqrt(d0 * d0 + d2 * d2);
            if (Math.abs(d3) > (double)1.0E-5F) {
                double d4 = 1.0D - Math.abs(d1 * (double)0.7F) / d3;
                d0 *= d4;
                d2 *= d4;
                d3 = Math.sqrt(d0 * d0 + d2 * d2);
                double d5 = Math.sqrt(d0 * d0 + d2 * d2 + d1 * d1);
                float f = EphemoceraEntity.this.getYRot();
                float f1 = (float)Mth.atan2(d2, d0);
                float f2 = Mth.wrapDegrees(EphemoceraEntity.this.getYRot() + 90.0F);
                float f3 = Mth.wrapDegrees(f1 * (180F / (float)Math.PI));
                EphemoceraEntity.this.setYRot(Mth.approachDegrees(f2, f3, 4.0F) - 90.0F);
                EphemoceraEntity.this.yBodyRot = EphemoceraEntity.this.getYRot();
                if (Mth.degreesDifferenceAbs(f, EphemoceraEntity.this.getYRot()) < 3.0F) {
                    this.speed = Mth.approach(this.speed, 1.8F, 0.005F * (1.8F / this.speed));
                } else {
                    this.speed = Mth.approach(this.speed, 0.2F, 0.025F);
                }

                float f4 = (float)(-(Mth.atan2(-d1, d3) * (double)(180F / (float)Math.PI)));
                EphemoceraEntity.this.setXRot(f4);
                float f5 = EphemoceraEntity.this.getYRot() + 90.0F;
                double d6 = (double)(this.speed * Mth.cos(f5 * ((float)Math.PI / 180F))) * Math.abs(d0 / d5);
                double d7 = (double)(this.speed * Mth.sin(f5 * ((float)Math.PI / 180F))) * Math.abs(d2 / d5);
                double d8 = (double)(this.speed * Mth.sin(f4 * ((float)Math.PI / 180F))) * Math.abs(d1 / d5);
                Vec3 vec3 = EphemoceraEntity.this.getDeltaMovement();
                EphemoceraEntity.this.setDeltaMovement(vec3.add((new Vec3(d6, d8, d7)).subtract(vec3).scale(0.2D)));
            }

        }
    }

    abstract class EphemoceraEntityMoveTargetGoal extends Goal {
        public EphemoceraEntityMoveTargetGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        protected boolean touchingTarget() {
            return EphemoceraEntity.this.moveTargetPoint.distanceToSqr(EphemoceraEntity.this.getX(), EphemoceraEntity.this.getY(), EphemoceraEntity.this.getZ()) < 4.0D;
        }
    }

    class EphemoceraEntitySweepAttackGoal extends EphemoceraEntity.EphemoceraEntityMoveTargetGoal {
        private static final int TARGET_SEARCH_TICK_DELAY = 20;
        private boolean isScaredOfTarget;
        private int targetSearchTick;

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this
         * method as well.
         */
        public boolean canUse() {
            return EphemoceraEntity.this.getTarget() != null && EphemoceraEntity.this.attackPhase == EphemoceraEntity.AttackPhase.SWOOP;
        }

        /**
         * Returns whether an in-progress EntityAIBase should continue executing
         */
        public boolean canContinueToUse() {
            LivingEntity livingentity = EphemoceraEntity.this.getTarget();
            if (livingentity == null) {
                return false;
            } else if (!livingentity.isAlive()) {
                return false;
            } else {
                if (livingentity instanceof Player) {
                    Player player = (Player)livingentity;
                    if (livingentity.isSpectator() || player.isCreative()) {
                        return false;
                    }
                }

                if (!this.canUse()) {
                    return false;
                } else {
                    //判断是否要切远程攻击
                    if (EphemoceraEntity.this.tickCount > this.targetSearchTick) {
                        this.targetSearchTick = EphemoceraEntity.this.tickCount + TARGET_SEARCH_TICK_DELAY;
                        boolean flag = EphemoceraEntity.this.distanceToSqr(livingentity) > 225;
                        if (flag) EphemoceraEntity.shoot(EphemoceraEntity.this);

                        this.isScaredOfTarget = flag;
                    }

                    return !this.isScaredOfTarget;
                }
            }
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void start() {
            this.targetSearchTick = EphemoceraEntity.this.tickCount + TARGET_SEARCH_TICK_DELAY;
        }

        /**
         * Reset the task's internal state. Called when this task is interrupted by another one
         */
        public void stop() {
            EphemoceraEntity.this.setTarget((LivingEntity)null);
            EphemoceraEntity.this.attackPhase = EphemoceraEntity.AttackPhase.CIRCLE;
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        public void tick() {
            LivingEntity livingentity = EphemoceraEntity.this.getTarget();
            if (livingentity != null) {
                EphemoceraEntity.this.moveTargetPoint = new Vec3(livingentity.getX(), livingentity.getY(0.5D), livingentity.getZ());
                if (EphemoceraEntity.this.getBoundingBox().inflate((double)0.2F).intersects(livingentity.getBoundingBox())) {
                    EphemoceraEntity.this.doHurtTarget(livingentity);
                    EphemoceraEntity.this.attackPhase = EphemoceraEntity.AttackPhase.CIRCLE;
                    if (!EphemoceraEntity.this.isSilent()) {
                        EphemoceraEntity.this.level().levelEvent(1039, EphemoceraEntity.this.blockPosition(), 0);
                    }
                } else if (EphemoceraEntity.this.horizontalCollision || EphemoceraEntity.this.hurtTime > 0) {
                    EphemoceraEntity.this.attackPhase = EphemoceraEntity.AttackPhase.CIRCLE;
                }

            }
        }
    }
}