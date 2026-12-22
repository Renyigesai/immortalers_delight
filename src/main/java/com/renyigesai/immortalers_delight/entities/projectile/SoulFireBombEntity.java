package com.renyigesai.immortalers_delight.entities.projectile;

import com.renyigesai.immortalers_delight.client.particle.IntParticleOption;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
import com.renyigesai.immortalers_delight.potion.immortaleffects.StunEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class SoulFireBombEntity extends AbstractHurtingProjectile {
    private Entity target;
    private UUID targetUUID;
    private float baseDamage = 8.0f;
    private boolean hasBoomed = false;//记录客户端是否已经生成过爆炸特效
    private int explosionTime = 0;//爆炸时间，用于服务端记录何时应该删除实体
    public void setBaseDamage(float baseDamage) {this.baseDamage = baseDamage;}

    // 同步实体数据访问器：标记该凋灵头颅是否为"危险级"（来自无敌状态的凋灵BOSS光环）
    // 使用SynchedEntityData实现服务端与客户端的数据同步，序列化类型为布尔值
    private static final EntityDataAccessor<Boolean> DATA_DANGEROUS = SynchedEntityData.defineId(SoulFireBombEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_LAUNCH_TICK = SynchedEntityData.defineId(SoulFireBombEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BOOM = SynchedEntityData.defineId(SoulFireBombEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Optional<BlockPos>> DATA_BEAM_TARGET =
            SynchedEntityData.defineId(SoulFireBombEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);


    public SoulFireBombEntity(EntityType<? extends SoulFireBombEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public SoulFireBombEntity(EntityType<? extends SoulFireBombEntity> pEntityType, double pX, double pY, double pZ, double pOffsetX, double pOffsetY, double pOffsetZ, Level pLevel) {
        super(pEntityType, pX, pY, pZ, pOffsetX, pOffsetY, pOffsetZ, pLevel);
    }

    public SoulFireBombEntity(EntityType<? extends SoulFireBombEntity> pEntityType, LivingEntity pShooter, double pOffsetX, double pOffsetY, double pOffsetZ, Level pLevel) {
        super(pEntityType, pShooter, pOffsetX, pOffsetY, pOffsetZ, pLevel);
    }

    public SoulFireBombEntity(Entity target, LivingEntity pShooter, double pOffsetX, double pOffsetY, double pOffsetZ, Level pLevel) {
        super(ImmortalersDelightEntities.SOUL_FIRE_BOMB.get(), pShooter, pOffsetX, pOffsetY, pOffsetZ, pLevel);
        this.target = target;
        this.targetUUID = target.getUUID();
    }


    @Override
    protected @NotNull ParticleOptions getTrailParticle() {return
            ParticleTypes.GLOW_SQUID_INK;
    }

    /**
     * 获取该投射物的运动惯性系数（原版重写方法）
     * 该系数会与原始运动速度相乘，控制投射物的运动衰减/增强
     * @return 惯性系数，此处返回0.96F（轻微的运动衰减，保持头颅飞行的稳定性）
     */
    protected float getInertia() {
        return 1.01F;
    }

    /**
     * 判断该实体是否处于着火状态（原版重写方法）
     * 用于客户端渲染着火特效，凋灵头颅本身不会着火，故返回false
     * @return 是否着火，固定返回false
     */
    public boolean isOnFire() {
        return false;
    }

    /**
     * 获取方块对该凋灵头颅爆炸的抗性（原版重写方法）
     * 用于计算爆炸对方块的破坏程度，区分危险级头颅和普通头颅的破坏能力
     * @param pExplosion 爆炸实例
     * @param pLevel 方块所在的世界视图
     * @param pPos 方块的坐标
     * @param pBlockState 方块的状态
     * @param pFluidState 方块所在位置的流体状态
     * @param pExplosionPower 原始爆炸威力
     * @return 修正后的爆炸抗性（影响方块是否被破坏）
     */
    public float getBlockExplosionResistance(Explosion pExplosion, BlockGetter pLevel, BlockPos pPos, BlockState pBlockState, FluidState pFluidState, float pExplosionPower) {
        return this.isDangerous() && pBlockState.canEntityDestroy(pLevel, pPos, this) ? pExplosionPower : 50.0f;
    }


@Override
public void tick() {
    // 如果已经处于爆炸后停留阶段，直接接管逻辑，不再执行飞行碰撞与位移
    if (this.isBoom()) {
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level().isClientSide) {
            if (!this.hasBoomed) {
                this.spawnShriekParticle();
                this.hasBoomed = true;
            }
            this.spawnBoomParticle();
        } else {
            if (this.tickCount > this.explosionTime + 20) {
                this.discard();
            }
        }
        return; // 必须 return，防止穿透到下方的飞行超时逻辑
    }

    super.tick();

    // 阶段一：散射与悬停阶段
    if (this.tickCount < getLaunchTick()) {
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(this.xOld, this.yOld, this.zOld);

        // 提前 20 tick（1秒）在服务端锁定目标，同步给客户端画预警圈
        if (!this.level().isClientSide && this.tickCount + 20 >= getLaunchTick() && this.getBeamTarget() == null) {
            prepareLaunch();
        }

        if (this.level().isClientSide) {
            // 悬停聚能粒子
            double dx = this.random.nextDouble() - 0.5D;
            double dy = this.random.nextDouble() - 0.5D;
            double dz = this.random.nextDouble() - 0.5D;
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    this.getX() + dx, this.getY() + dy, this.getZ() + dz,
                    dx * 0.05D, dy * 0.05D, dz * 0.05D);

            // 最后 1 秒渲染预警圈
            if (this.tickCount + 20 >= getLaunchTick() && this.getBeamTarget() != null) {
                BlockPos pos = this.getBeamTarget();
                if (pos != null) {
                    spawnWarmingParticle(pos);
                }
            }
        }
        return;
    }

    // 阶段二：定点发射
    if (!this.level().isClientSide && this.launching()) {
        this.launchTowardsTarget();
    }

    // 阶段三：飞行阶段超时与拖尾粒子
    if (!this.level().isClientSide) {
        if (this.tickCount > getLaunchTick() + 100) { // 建议基于发射时间计算超时，避免 LaunchTick 设大后刚发射就消失
            this.discard();
        }
    } else {
        double dx = this.random.nextDouble() - 0.5D;
        double dy = this.random.nextDouble() - 0.5D;
        double dz = this.random.nextDouble() - 0.5D;
        this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                this.getX() + dx, this.getY() + dy, this.getZ() + dz,
                dx * 0.05D, dy * 0.05D, dz * 0.05D);
    }
}


    /**
     * 检测实体从眼睛位置沿指定方向向量击中的第一个方块
     *
     * @param mob         目标实体
     * @param direction   目标方向向量（无需提前归一化，方法内部会处理）
     * @param maxDistance 最大检测距离（单位：格）
     * @return BlockHitResult 碰撞结果；若未击中任何方块，其 getType() 为 HitResult.Type.MISS
     */
    public static BlockHitResult raycastBlock(Entity mob, Vec3 direction, double maxDistance) {
        Level level = mob.level();

        // 1. 获取起点：通常使用实体眼部位置，避免射线从脚底发出直接撞击地面
        Vec3 startVec = mob.getEyePosition();

        // 2. 归一化方向向量并计算终点
        // 注意：若传入的 direction 可能是零向量，需做安全校验防止 NaN
        if (direction.lengthSqr() < 1.0E-7) {
            return BlockHitResult.miss(startVec, Direction.UP, BlockPos.containing(startVec));
        }
        Vec3 normalizedDir = direction.normalize();
        Vec3 endVec = startVec.add(normalizedDir.scale(maxDistance));

        // 3. 构建射线检测上下文
        ClipContext context = new ClipContext(
                startVec,
                endVec,
                ClipContext.Block.COLLIDER, // 使用物理碰撞箱
                ClipContext.Fluid.NONE,     // 忽略流体
                mob                         // 传入实体自身作为上下文
        );

        // 4. 执行检测并返回结果
        return level.clip(context);
    }

    /**
     * 调用示例：处理检测结果
     */
    @Nullable
    public BlockPos checkTargetBlock(BlockPos endPos) {
        // 示例 A：使用实体当前视线方向 -> Vec3 dir = mob.getLookAngle();
        // 示例 B：使用自定义向量（例如朝向东南方略微向下）
        Vec3 customVector = new Vec3(endPos.getX() - this.getX(),endPos.getY() -  this.getY(),endPos.getZ() -  this.getZ());
        double reachDistance = 40.0;

        BlockHitResult hitResult = raycastBlock(this, customVector, reachDistance);

        // 判断是否击中方块
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos hitPos = hitResult.getBlockPos();       // 被击中方块的坐标
            return hitPos;
        }
        return null;
    }

    private void spawnShriekParticle() {
        IntParticleOption particleOption = new IntParticleOption(ImmortalersDelightParticleTypes.SOUL_SHOCK_WAVE.get(),2);
        if (this.level().isClientSide()) {
            this.level().addAlwaysVisibleParticle(particleOption, this.getX(),this.getY() + 0.35, this.getZ(), 0.0D, 0.0D, 0.0D);

            ParticleOptions particleoptions = ImmortalersDelightParticleTypes.SOUL_EXPLOSION.get();
            float range = 3.0f;
            int i; // 粒子数量
            float f1; // 粒子生成范围半径

            // 非等待状态下，粒子数量与圆面积成正比（πr²）
            i = Mth.ceil((float)Math.PI * range * range);
            f1 = range - 0.2f; // 生成范围等于效果云半径

            for(int j = 0; j < (2 * i); ++j) {
                // 生成体积雾粒子
                if (j < i) {
                    // 随机计算粒子在圆上的位置（极坐标转直角坐标）
                    float f2 = this.random.nextFloat() * ((float)Math.PI * 2F); // 随机角度
                    float f3 = Mth.sqrt(this.random.nextFloat()) * f1; // 随机距离（确保在圆内均匀分布）
                    double d0 = this.getX() + (double)(Mth.cos(f2) * f3); // X坐标
                    double d2 = this.getY() + 0.25 + this.random.nextDouble() * f1; // Y坐标
                    double d4 = this.getZ() + (double)(Mth.sin(f2) * f3); // Z坐标

                    // 粒子运动速度（根据粒子类型和状态调整）
                    double d5, d6, d7;
                    // 非等待状态下其他粒子：随机轻微速度
                    d5 = (0.5D - this.random.nextDouble()) * 0.15D;
                    d6 = (double)0.1F;
                    d7 = (0.5D - this.random.nextDouble()) * 0.15D;
                    this.level().addAlwaysVisibleParticle(particleoptions, d0, d2, d4, d5, d6, d7);
                }
                // 粒子的位置（轻微浮动）
                double d0 = this.getX() + (0.5D - this.random.nextDouble()) * 0.15D;
                double d2 = this.getY() + 0.35; // Y坐标
                double d4 = this.getZ() + (0.5D - this.random.nextDouble()) * 0.15D;

                // 粒子运动速度（根据粒子类型和状态调整）
                double d5, d6, d7;
                float f2 = (float)j / (2 * i) * ((float)Math.PI * 2F); // 固定角度
                float f3 = 0.25f + 0.1f * f1; // 速度乘数
                // 粒子的速度：环向速度（极坐标转直角坐标）
                d5 = (double)(Mth.cos(f2) * f3); // X向量
                d6 = (double)0.05F + this.random.nextDouble() * 0.15D;             // Y向量
                d7 = (double)(Mth.sin(f2) * f3); // Z向量
                this.level().addAlwaysVisibleParticle(ImmortalersDelightParticleTypes.SOUL_EXPLOSION.get(), d0, d2, d4, d5, d6, d7);
            }
        }
    }
    private void spawnBoomParticle() {

        float f = 4.0f;
        boolean flag = this.random.nextBoolean();
        ParticleOptions particleoptions = flag ? ImmortalersDelightParticleTypes.SOUL_EXPLOSION.get() : ParticleTypes.SOUL_FIRE_FLAME;
        int i; // 粒子数量
        float f1; // 粒子生成范围半径

        // 根据等待状态调整粒子参数
        if (flag) {
            i = 2; // 等待状态下固定生成2个粒子
            f1 = 0.2F; // 生成范围缩小
        } else {
            // 非等待状态下，粒子数量与圆面积成正比（πr²）
            i = Mth.ceil((float)Math.PI * f * f);
            f1 = f; // 生成范围等于效果云半径
        }

        // 生成粒子
        for(int j = 0; j < i; ++j) {
            // 随机计算粒子在圆上的位置（极坐标转直角坐标）
            float f2 = this.random.nextFloat() * ((float)Math.PI * 2F); // 随机角度
            float f3 = Mth.sqrt(this.random.nextFloat()) * f1; // 随机距离（确保在圆内均匀分布）
            double d0 = this.getX() + (double)(Mth.cos(f2) * f3); // X坐标
            double d2 = this.getY() + (double)(this.random.nextFloat() * f1) ; // Y坐标
            double d4 = this.getZ() + (double)(Mth.sin(f2) * f3); // Z坐标

            // 粒子运动速度（根据粒子类型和状态调整）
            double d5, d6, d7;
            if (flag) {
                // 等待状态下其他粒子：无速度
                d5 = 0.0D;
                d6 = 0.0D;
                d7 = 0.0D;
            } else {
                // 非等待状态下其他粒子：随机轻微速度
                d5 = (0.5D - this.random.nextDouble()) * 0.15D;
                d6 = (double)0.01F;
                d7 = (0.5D - this.random.nextDouble()) * 0.15D;
            }

            // 向世界添加粒子（始终可见）
            this.level().addAlwaysVisibleParticle(particleoptions, d0, d2, d4, d5, d6, d7);
        }
    }
    private void spawnWarmingParticle(BlockPos center) {
        float radius = 6.0f; // 预警圈半径（与 Boom 的范围匹配）
        int count = 24;      // 圆周粒子数量
        // 随时间缓慢旋转的偏移角
        float angleOffset = (float) (this.tickCount % 20) / 20.0F * ((float) Math.PI * 2F);

        for (int j = 0; j < count; ++j) {
            // 均匀分布在 0 ~ 2π 整个圆周上
            float angle = ((float) j / count) * ((float) Math.PI * 2F) + angleOffset;

            double x = center.getX() + 0.5D + Mth.cos(angle) * radius;
            double y = center.getY() + 1.05D; // 关键：方块顶面为 Y+1.0，+1.05 避免被方块模型吞没
            double z = center.getZ() + 0.5D + Mth.sin(angle) * radius;

            this.level().addAlwaysVisibleParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }

    private boolean prepareLaunch() {
        // 目标恢复
        if (this.target == null && this.targetUUID != null && this.level() instanceof ServerLevel serverLevel) {
            this.target = serverLevel.getEntity(this.targetUUID);
        }

        if (this.target != null && this.target.isAlive()) {
            BlockPos aimPos = this.target.blockPosition();
            this.setBeamTarget(aimPos);
            return true;
        }
        return false;
    }
    /**
     * 仅在第 16 tick 执行一次：瞄准并锁定方向冲刺
     */
    private void launchTowardsTarget() {
        Vec3 aimPos;
        if (this.getBeamTarget() != null) {
            // 瞄准方块顶部（即预警圈贴地所在的平面）
            BlockPos bp = this.getBeamTarget();
            aimPos = new Vec3(bp.getX() + 0.5D, bp.getY() + 1.0D, bp.getZ() + 0.5D);
        } else {
            aimPos = this.position().add(this.getLookAngle().scale(10.0D));
        }

        Vec3 launchDir = aimPos.subtract(this.getX(), this.getY(), this.getZ()).normalize();

        // 1. 同步覆盖推进加速度，清除掉射出前 triangle 产生的随机偏移
        double accel = 0.1D;
        this.xPower = launchDir.x * accel;
        this.yPower = launchDir.y * accel;
        this.zPower = launchDir.z * accel;

        // 2. 赋予正确的初速度
        double boltSpeed = 0.3D;
        this.setDeltaMovement(launchDir.scale(boltSpeed));
        this.hasImpulse = true;

        // 3. 播放发射音效
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 1.6F);
    }


    public void checkDamage() {

        // 仅在服务端执行逻辑（避免客户端与服务端数据不一致）
        if (!this.level().isClientSide) {
            Entity ownerEntity = this.getOwner(); // 获取投射物的发射者（凋灵BOSS）

            // 分支1：发射者是活体实体
            if (ownerEntity instanceof LivingEntity livingOwner) {
                // 对被命中实体造成攻击力700%/195%的伤害，伤害值至少为5.0F
                float damage = livingOwner.getAttribute(Attributes.ATTACK_DAMAGE) != null ? (float) livingOwner.getAttributeValue(Attributes.ATTACK_DAMAGE) : 5.0f;
                damage = Math.max(damage, 5.0f) * (isDangerous() ? 7 : 1.95f);
                this.baseDamage = damage;
            }
            // 分支2：发射者不是活体实体（特殊场景），造成5.0F的魔法伤害
            else  {
                if (this.baseDamage < 5) this.baseDamage = 5;
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult pResult) {
        if (this.isBoom()) return; // 防止爆炸后停留期间重复触发
        super.onHitEntity(pResult);

        if (!this.level().isClientSide) {
            this.setBoom(true); // 关键：同步状态给客户端播放粒子
            this.explosionTime = this.tickCount;
            this.setDeltaMovement(Vec3.ZERO);
            checkDamage();
            this.Boom(pResult.getEntity());
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult pResult) {
        if (this.isBoom()) return; // 防止爆炸后停留期间重复触发
        super.onHitBlock(pResult);

        if (!this.level().isClientSide) {
            this.setBoom(true); // 关键：同步状态给客户端播放粒子
            this.explosionTime = this.tickCount;
            this.setDeltaMovement(Vec3.ZERO);
            checkDamage();
            this.Boom(null);
        }
    }



    protected void Boom(@Nullable Entity hitEntity) {
        if (!this.level().isClientSide()) {
            AABB selection = new AABB(this.blockPosition()).inflate(6);
            for(LivingEntity livingentity : this.level().getEntitiesOfClass(LivingEntity.class, selection)) {
                LivingEntity caster = null;
                Entity entity = this.getOwner(); // 获取效果所有者
                if (entity instanceof LivingEntity li) caster = li;

                // 只对未记录或已超过重应用延迟的生物施加效果
                if (livingentity.isAlive() && livingentity != caster) {
                    if (caster == null || (!caster.isAlliedTo(livingentity) && !livingentity.isAlliedTo(caster))) {

                        // 计算生物与效果云中心的水平距离平方（优化：避免开方）
                        double d8 = livingentity.getX() - this.getX();
                        double d1 = livingentity.getZ() - this.getZ();
                        double d3 = d8 * d8 + d1 * d1;

                        // 距离小于等于半径平方（在范围内）
                        double range = 6;
                        if (d3 <= (double)(range * range)) {
                            //对生物造成伤害或施加其他效果
                            boolean isHit = hitEntity != null && livingentity.is(hitEntity);
                            this.dealDamageTo(livingentity, isHit, d3);
                        }
                    }
                }
            }
        }
    }


    protected void dealDamageTo(LivingEntity pTarget, boolean isHitOne, double r) {
        float damage = this.baseDamage;
        if (r <= 9) damage *= 1.5f;
        if (DifficultyModeUtil.isPowerBattleMode() && isHitOne) damage *= 1.25f;
        if (pTarget.isAlive() && !pTarget.isInvulnerable()) {
            DamageSource source = this.damageSources().explosion(this,this.getOwner());
            boolean hurtSuccess = pTarget.hurt(source, damage);
            pTarget.invulnerableTime = 0;

            if (hurtSuccess) {
                int stunDuration = DifficultyModeUtil.isPowerBattleMode() ? 200 : 40;
                double knockbackResist = pTarget.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null ?
                        pTarget.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) : 0;
                stunDuration *= (1.0 - knockbackResist * 0.8);
                if (stunDuration > 0) {
                    StunEffect.applyImmortalEffect(pTarget, stunDuration, 0);
                }
            }

        }
    }

    /**
     * 判断其他实体是否应被阻止穿过该实体（原版重写方法）
     * 凋灵头颅为投射物，允许其他实体穿过，故返回false
     * @return 是否阻止其他实体穿过，固定返回false
     */
    public boolean isPickable() {
        return false;
    }

    /**
     * 当该实体受到攻击时的处理逻辑（原版重写方法）
     * 凋灵头颅无法被攻击伤害，故返回false，忽略所有攻击
     * @param pSource 伤害来源
     * @param pAmount 伤害值
     * @return 是否受到伤害，固定返回false
     */
    public boolean hurt(DamageSource pSource, float pAmount) {
        return false;
    }

    /**
     * 定义该实体的同步数据（原版重写方法，实体初始化时调用）
     * 用于注册需要在服务端和客户端之间同步的实体数据，此处注册危险级标记
     */
    protected void defineSynchedData() {
        // 初始化同步数据，默认该凋灵头颅为非危险级（false）
        this.entityData.define(DATA_DANGEROUS, false);
        this.entityData.define(DATA_LAUNCH_TICK, 60);
        this.entityData.define(DATA_BOOM, false);
        this.entityData.define(DATA_BEAM_TARGET,Optional.empty());
    }


    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putUUID("Target", this.targetUUID);
        pCompound.putBoolean("Dangerous",this.isDangerous());
        pCompound.putInt("LaunchTick", this.getLaunchTick());
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("Target")) {
            this.targetUUID = pCompound.getUUID("Target");
        }
        if (pCompound.contains("Dangerous")) {
            this.setDangerous(pCompound.getBoolean("Dangerous"));
        }
        if (pCompound.contains("LaunchTick")) {
            this.setLaunchTick(pCompound.getInt("LaunchTick"));
        }
    }

    /**
     * 判断该凋灵头颅是否为危险级（来自无敌状态的凋灵BOSS光环）
     * 危险级头颅具有更强的方块破坏能力
     * @return 是否为危险级凋灵头颅
     */
    public boolean isDangerous() {
        // 从同步实体数据中获取危险级标记
        return this.entityData.get(DATA_DANGEROUS);
    }
    public boolean launching() {
        return this.tickCount == this.entityData.get(DATA_LAUNCH_TICK);
    }
    public int getLaunchTick() {
        return this.entityData.get(DATA_LAUNCH_TICK);
    }
    public boolean isBoom() {
        // 从同步实体数据中获取危险级标记
        return this.entityData.get(DATA_BOOM);
    }
    public void setBoom(boolean pInvulnerable) {
        // 向同步实体数据中写入危险级标记，自动同步到客户端
        this.entityData.set(DATA_BOOM, pInvulnerable);
    }
    /**
     * 设置该凋灵头颅是否为危险级
     * 通常由凋灵BOSS在发射头颅时根据自身状态设置
     * @param pInvulnerable 是否为危险级（对应凋灵BOSS的无敌状态）
     */
    public void setDangerous(boolean pInvulnerable) {
        // 向同步实体数据中写入危险级标记，自动同步到客户端
        this.entityData.set(DATA_DANGEROUS, pInvulnerable);
    }

    public void setLaunchTick(int time) {
        this.entityData.set(DATA_LAUNCH_TICK,time);
    }
    public void setBeamTarget(@javax.annotation.Nullable BlockPos pBeamTarget) {this.getEntityData().set(DATA_BEAM_TARGET, Optional.ofNullable(pBeamTarget));}

    @javax.annotation.Nullable
    public BlockPos getBeamTarget() {
        return this.getEntityData().get(DATA_BEAM_TARGET).orElse((BlockPos)null);
    }

    /**
     * 判断该投射物是否应该在飞行中被火焰点燃（原版重写方法）
     * 凋灵头颅不会被火焰点燃，故返回false
     * @return 是否应该被点燃，固定返回false
     */
    protected boolean shouldBurn() {
        return false;
    }


}

