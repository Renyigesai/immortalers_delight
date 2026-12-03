package com.renyigesai.immortalers_delight.entities.living;

import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import com.sun.jna.platform.win32.OaIdl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.UUID;

public class SoulfugueEntity extends FlyingMob implements Enemy {

    @Nullable
    private LivingEntity owner;
    @Nullable
    private UUID ownerUUID;

    @javax.annotation.Nullable
    private BlockPos boundOrigin;

    public void setBoundOrigin(@Nullable BlockPos boundOrigin) {this.boundOrigin = boundOrigin;}

    public BlockPos getBoundOrigin() {return this.boundOrigin;}
    private boolean canInWall;
    private int limitedLifeTicks;
    public void setLimitedLifeTicks(int limitedLifeTicks) {
        this.limitedLifeTicks = limitedLifeTicks;
    }
    public boolean hasLimitedLife() {return limitedLifeTicks > 0;}
    public SoulfugueEntity(EntityType<? extends FlyingMob> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.canInWall = false;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUUID = owner != null ? owner.getUUID() : null;
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            if (serverLevel.getEntity(this.ownerUUID) instanceof LivingEntity living) {
                this.owner = living;
            }
        }
        return this.owner;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        // 行为优先级：1. 协同俯冲进攻 -> 2. 无目标时环绕主人待命
        this.goalSelector.addGoal(1, new JavelinDiveAttackGoal(this));
        this.goalSelector.addGoal(2, new FollowOwnerHoverGoal(this));

        // 目标优先级：1. 优先复制主人仇恨（协同集火） -> 2. 独立索敌（仅在无主人时兜底）
        this.targetSelector.addGoal(1, new CopyOwnerTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return SoulfugueEntity.this.getOwner() == null && super.canUse();
            }
        });
    }
    @Override
    public void aiStep() {
        super.aiStep();

        Vec3 motion = this.getDeltaMovement();
        if (motion.lengthSqr() > 0.01D) {
            double hLength = motion.horizontalDistance();
            float targetYRot = (float) (Math.atan2(motion.z, motion.x) * (180.0D / Math.PI)) - 90.0F;
            // 适配幻翼渲染器：去掉负号（上升时 XRot 为正，俯冲时 XRot 为负）
            float targetXRot = (float) (Math.atan2(motion.y, hLength) * (180.0D / Math.PI));

            this.setYRot(targetYRot);
            this.setXRot(targetXRot);
            this.yBodyRot = targetYRot;
            this.yHeadRot = targetYRot;

            // 同步上一帧角度，避免渲染插值回弹或抽搐
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
        }

        if (this.level().isClientSide && this.tickCount % 2 == 0) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(0.4D), this.getRandomY(), this.getRandomZ(0.4D), 0, 0, 0);
        }
    }
    @Override
    public void tick() {
        this.noPhysics = this.canInWall;
        super.tick();
        this.noPhysics = false;
    }

    public int getSize() {return 2;}
    public boolean isTiny() {
        return this.getSize() <= 1;
    }
    protected boolean isDealsDamage() {
        return !this.isTiny() && this.isEffectiveAi();
    }

    /**
     * Applies a velocity to the entities, to push them away from each other.
     */
    public void push(Entity pEntity) {
        super.push(pEntity);
        if (pEntity instanceof IronGolem && this.isDealsDamage()) {
            this.dealDamage((LivingEntity)pEntity);
        }

    }

    /**
     * Called by a player entity when they collide with an entity
     */
    public void playerTouch(Player pEntity) {
        if (this.isDealsDamage()) {
            this.dealDamage(pEntity);
        }

    }

    protected float getAttackDamage() {
        return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    protected void dealDamage(LivingEntity pLivingEntity) {
        if (this.isAlive()) {
            int i = this.getSize();
            if (this.distanceToSqr(pLivingEntity) < 0.6D * (double)i * 0.6D * (double)i && this.hasLineOfSight(pLivingEntity) && pLivingEntity.hurt(this.damageSources().mobAttack(this), this.getAttackDamage())) {
                this.playSound(SoundEvents.SLIME_ATTACK, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                this.doEnchantDamageEffects(this, pLivingEntity);
            }
        }

    }

//    @Override
//    public void aiStep() {
//        super.aiStep();
//
//        // 根据速度矢量同步俯仰角与偏航角
//        Vec3 motion = this.getDeltaMovement();
//        if (motion.lengthSqr() > 0.01D) {
//            double hLength = motion.horizontalDistance();
//            this.setYRot((float) (Math.atan2(motion.z, motion.x) * (180.0D / Math.PI)) - 90.0F);
//            this.setXRot((float) (-(Math.atan2(motion.y, hLength) * (180.0D / Math.PI))));
//            this.yBodyRot = this.getYRot();
//        }
//
//        // 客户端灵魂粒子拖尾
//        if (this.level().isClientSide && this.tickCount % 2 == 0) {
//            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(0.4D), this.getRandomY(), this.getRandomZ(0.4D), 0, 0, 0);
//        }
//    }

    public boolean hasLineOfSight(@NotNull Entity pEntity) {
        return this.canInWall && super.hasLineOfSight(pEntity);
    }

    public boolean hasLineOfSightSuper(@NotNull Entity pEntity) {
        return super.hasLineOfSight(pEntity);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // 免疫因高速机动穿入墙体导致的窒息伤害，以及主人误伤
        if (source.is(DamageTypes.IN_WALL) || (this.getOwner() != null && source.getEntity() == this.getOwner())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    /**
     * 共享的比例平滑导引与集群散布算法
     *
     * @param mob          当前召唤物实体
     * @param targetPos    理想目标坐标
     * @param speed        飞行标量速率
     * @param turnRate     角速度转向系数 (0.0 ~ 1.0)
     * @param spreadRadius 集群扰动散布半径（冲刺末端应减小以提高命中率）
     */
    public static void steerWithSwarmOffset(SoulfugueEntity mob, Vec3 targetPos, double speed, double turnRate, double spreadRadius) {
        Vec3 curMotion = mob.getDeltaMovement();
        Vec3 curDir = curMotion.lengthSqr() < 1.0E-4D ? mob.getLookAngle() : curMotion.normalize();

        // 基于实体 ID 的固定相位角 + 随时间推进的波频，使多只召唤物形成错落有致的螺旋散开轨迹
        double phase = mob.getId() * 2.39996D; // 黄金角弧度分布，避免多只实体相位重合
        double timeAngle = mob.tickCount * 0.15D + phase;

        Vec3 swarmOffset = new Vec3(
                Math.cos(timeAngle) * spreadRadius,
                Math.sin(timeAngle * 1.3D) * (spreadRadius * 0.6D),
                Math.sin(timeAngle) * spreadRadius
        );

        Vec3 adjustedTarget = targetPos.add(swarmOffset);
        Vec3 desiredDir = adjustedTarget.subtract(mob.position()).normalize();

        // 限制转向角速度
        Vec3 steer = desiredDir.subtract(curDir).scale(turnRate);
        Vec3 nextDir = curDir.add(steer).normalize();

        mob.setDeltaMovement(nextDir.scale(speed));
    }

    public int getUniqueFlapTickOffset() {
        return this.getId() * 3;
    }

    // ====================== 1. 协同集火目标选择器 ======================

    public static class CopyOwnerTargetGoal extends TargetGoal {
        private final SoulfugueEntity soulfugue;
        private final TargetingConditions copyOwnerTargeting = TargetingConditions.forNonCombat()
                .ignoreLineOfSight()
                .ignoreInvisibilityTesting();

        public CopyOwnerTargetGoal(FlyingMob mob) {
            super(mob, false);
            this.soulfugue = (SoulfugueEntity) mob;
        }

        @Override
        public boolean canUse() {
            LivingEntity owner = this.soulfugue.getOwner();
            if (owner instanceof Mob ownerMob) {
                LivingEntity ownerTarget = ownerMob.getTarget();
                return ownerTarget != null
                        && ownerTarget != this.soulfugue
                        && this.canAttack(ownerTarget, this.copyOwnerTargeting);
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            // 若主人切换了新目标，立即中断当前锁定以重新触发 start() 同步切换
            LivingEntity owner = this.soulfugue.getOwner();
            if (owner instanceof Mob ownerMob) {
                LivingEntity ownerTarget = ownerMob.getTarget();
                if (ownerTarget != null && ownerTarget != this.mob.getTarget()) {
                    return false;
                }
            }
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            if (this.soulfugue.getOwner() instanceof Mob ownerMob) {
                this.mob.setTarget(ownerMob.getTarget());
            }
            super.start();
        }
    }

    // ====================== 2. 核心三阶段攻顶俯冲 AI ======================

    public static class JavelinDiveAttackGoal extends Goal {
        private enum AttackPhase { ASCENDING, DIVING, RETURNING }

        private final SoulfugueEntity mob;
        private AttackPhase phase = AttackPhase.ASCENDING;
        private int phaseTicks = 0;

        public JavelinDiveAttackGoal(SoulfugueEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.mob.getTarget();
            return target != null && target.isAlive() && target != this.mob.getOwner();
        }

        @Override
        public void start() {
            this.mob.canInWall = true;
            this.phase = AttackPhase.ASCENDING;
            this.phaseTicks = 0;
            this.mob.setBoundOrigin(this.mob.blockPosition().above(4));
        }

        @Override
        public void tick() {
            this.phaseTicks++;
            LivingEntity target = this.mob.getTarget();
            if (target == null) return;

            switch (this.phase) {
                case ASCENDING -> this.handleAscend(target);
                case DIVING -> this.handleDive(target);
                case RETURNING -> this.handleReturn();
            }
        }

        private void handleAscend(LivingEntity target) {
            Vec3 targetAnchor = target.position().add(0, target.getBbHeight() + 9.0D, 0);
            // 爬升期给予较大的散布半径 (2.2格)，让虫群在空中呈扇形/螺旋状散开包抄
            steerWithSwarmOffset(this.mob, targetAnchor, 0.5D, 0.12D, 2.2D);

            double distSq = this.mob.position().distanceToSqr(targetAnchor);
            if (distSq < 20.0D || this.phaseTicks > 45) {
                this.phase = AttackPhase.DIVING;
                this.phaseTicks = 0;
                this.mob.setBoundOrigin(this.mob.blockPosition().above(4));
            }
        }

        private void handleDive(LivingEntity target) {
            if (this.phaseTicks % 5 == 0) this.mob.canInWall = !this.mob.hasLineOfSightSuper(target);
            Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5D, 0);
            // 俯冲期收束散布半径 (0.35格)，保证密集精准打击但不完全重叠
            double distance = 100 - Math.min(this.mob.distanceToSqr(targetPos),100);
            steerWithSwarmOffset(this.mob, targetPos, 0.8D, 0.28D, 0.35D);
            this.mob.setDeltaMovement(this.mob.getDeltaMovement().multiply(1d - 0.3D * (distance / 100),1,1d - 0.3D * (distance / 100)));

            AABB hitBox = this.mob.getBoundingBox().inflate(0.45D);
            boolean hit = hitBox.intersects(target.getBoundingBox());

            // 命中、超时或俯冲越过目标高度后，均平滑转入圆弧返航
            if (hit || this.phaseTicks > 40 || (this.mob.getY() <= targetPos.y() && this.phaseTicks > 10)) {
                if (hit) {
                    DamageSource source = this.mob.damageSources().mobAttack(this.mob);
                    target.hurt(source, 6.0F);
                }
                this.phase = AttackPhase.RETURNING;
                this.phaseTicks = 0;
            }
        }

        private void handleReturn() {
            this.mob.canInWall = false;
            LivingEntity owner = this.mob.getOwner();
            if (this.mob.getBoundOrigin() == null) this.mob.setBoundOrigin(this.mob.blockPosition().above(4));
            Vec3 returnAnchor = (owner != null && owner.isAlive())
                    ? owner.position().add(0, owner.getBbHeight(), 0)
                    : this.mob.getBoundOrigin().getCenter();

            // 返航期低转向率 (0.08) + 较大散布 (2.5格)，呈现优雅的弧线归巢轨迹
            double distance = 100 - Math.min(this.mob.distanceToSqr(returnAnchor),100);
            steerWithSwarmOffset(this.mob, returnAnchor, 0.3D - 0.2D * (distance / 100), 0.08D, 2.5D - ((double) this.phaseTicks / 150));

            double distToAnchor = this.mob.position().distanceToSqr(returnAnchor);
            if (distToAnchor < 12.0D || this.phaseTicks > 375) {
//                this.phase = AttackPhase.ASCENDING;
                this.mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY));
                if (this.mob.getOwner() != null && this.mob.getOwner().isAlive()) {
                    if (DifficultyModeUtil.isPowerBattleMode()) this.mob.getOwner().setHealth(this.mob.getOwner().getHealth() + this.mob.getOwner().getMaxHealth() * 0.03f);
                    this.mob.getOwner().heal(this.mob.getAttackDamage());
                }
                this.mob.setHealth(0);
                this.mob.die(this.mob.damageSources().genericKill());
                this.phaseTicks = 0;
            }
        }
    }

    // ====================== 3. 无目标时护航随行 AI ======================

    public static class FollowOwnerHoverGoal extends Goal {
        private final SoulfugueEntity mob;

        public FollowOwnerHoverGoal(SoulfugueEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            LivingEntity owner = this.mob.getOwner();
            return owner != null && owner.isAlive() && this.mob.getTarget() == null;
        }

        @Override
        public void tick() {
            LivingEntity owner = this.mob.getOwner();
            if (owner == null) return;

            Vec3 hoverPos = owner.position().add(0, owner.getBbHeight() + 2.5D, 0);
            double distSq = this.mob.position().distanceToSqr(hoverPos);
            // 距离较远时加速跟上，靠近后放缓速度在主人头顶盘旋
            double speed = distSq > 64.0D ? 0.75D : 0.35D;
            steerWithSwarmOffset(this.mob, hoverPos, speed, 0.10D, 2.8D);
        }
    }

    // ====================== NBT 存储 ======================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.ownerUUID != null) {
            tag.putUUID("OwnerUUID", this.ownerUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerUUID")) {
            this.ownerUUID = tag.getUUID("OwnerUUID");
        }
    }
}

