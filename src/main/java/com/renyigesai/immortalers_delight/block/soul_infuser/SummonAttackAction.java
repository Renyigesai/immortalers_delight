package com.renyigesai.immortalers_delight.block.soul_infuser;

import com.renyigesai.immortalers_delight.client.particle.IntParticleOption;
import com.renyigesai.immortalers_delight.entities.living.EphemoceraEntity;
import com.renyigesai.immortalers_delight.entities.living.SoulfugueEntity;
import com.renyigesai.immortalers_delight.entities.projectile.SoulFireBombEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

//召唤技能，召唤召唤物进行脱手攻击
//该技能有三个变招(共用动画，但有特效区分)，分别为召唤蜉脂虫、召唤灵絮虫、半套爆裂黎明
public class SummonAttackAction extends SoulInfuserAttackAction{
    //记录当前变招，0,1,2分别为召唤爆裂黎明、召唤灵絮虫、召唤蜉脂虫；按顺序出招
    private int attackStep = 0;//注意这个参数是双端的，并且它们不一定有相同的行为



    public SummonAttackAction(SoulInfuserAttackHelper attackHelper) {
        super(attackHelper);
        this.cooldown = 100;
        this.duration = 50;
        this.minDelay = 100;
    }


    @Override
    public boolean isReady() {
        if (this.attackHelper.getDestroyTarget() == null || !this.attackHelper.getDestroyTarget().isAlive()) return false;
        else return super.isReady();
    }

    //行为开始时执行的方法
    @Override
    public void startAction() {
        super.startAction();
        this.attackStep++;
        if (attackStep < 0 || attackStep > 2) attackStep = 0;
        if (this.attackHelper.toolEntity != null) {
            if (attackStep == 0) {
                Component msg0 = Component.translatable("message.boss.soul_fire_bomb_max",
                        ImmortalersDelightEntities.SOULFUGUE.get().getDescription(),
                        ImmortalersDelightEntities.SOUL_FIRE_BOMB.get().getDescription());
                SoulInfuserAttackAction.sendMessageToNearbyPlayers(this.attackHelper.toolEntity, msg0, 32.0);
            }
            if (attackStep == 1) {
                Component msg1 = Component.translatable("message.boss.soul_fugue_warning",
                        ImmortalersDelightEntities.SOULFUGUE.get().getDescription(),
                        ImmortalersDelightEntities.HIJACKED_SOUL_INFUSER.get().getDescription());
                SoulInfuserAttackAction.sendMessageToNearbyPlayers(this.attackHelper.toolEntity, msg1, 32.0);
            }
            if (attackStep == 2 && isDangerous()) {
                Component msg2 = Component.translatable("message.boss.invincible_shield",
                        ImmortalersDelightEntities.SHADOW_OF_REVENANT.get().getDescription(),
                        ImmortalersDelightEntities.HIJACKED_SOUL_INFUSER.get().getDescription());
                SoulInfuserAttackAction.sendMessageToNearbyPlayers(this.attackHelper.toolEntity, msg2, 32.0);
            }
        }
    }

    @Override
    public void actionTick() {
        super.actionTick();
        BlockPos pos = this.attackHelper.getBlockPos();
        if (this.attackHelper.level() == null) return;
        Level level = this.attackHelper.level();

        if (level.isClientSide()) return;
        if (attackStep == 0) {
            if (this.actionTime == 6) {
                this.attackHelper.checkToolEntity();
                if (this.attackHelper.toolEntity == null) return;
                if (this.attackHelper.getDestroyTarget() == null) return;
                this.shootFireBomb(this.attackHelper.getDestroyTarget(),this.attackHelper.toolEntity,level,3,54);
            }
            if (this.actionTime == 16) {
                this.attackHelper.checkToolEntity();
                if (this.attackHelper.toolEntity == null) return;
                if (this.attackHelper.getDestroyTarget() == null) return;
                this.shootFireBomb(this.attackHelper.getDestroyTarget(),this.attackHelper.toolEntity,level,2,150);
            }
            if (this.actionTime == 41) {
                this.attackHelper.checkToolEntity();
                if (this.attackHelper.toolEntity == null) return;
                if (this.attackHelper.getDestroyTarget() == null) return;
                this.shootFireBomb(this.attackHelper.getDestroyTarget(),this.attackHelper.toolEntity,level,5,250);
            }
        }
        if (attackStep == 1) {
            if (this.actionTime == 41) {
                if (level instanceof ServerLevel serverLevel) {
                    this.attackHelper.checkToolEntity();
                    if (this.attackHelper.toolEntity == null) return;
                    summonSoulfugueFan(
                            serverLevel,
                            this.attackHelper.toolEntity,
                            ImmortalersDelightEntities.SOULFUGUE.get(), // 替换为你的 EntityType 注册对象
                            5,                           // 召唤 5 只
                            120.0F,                      // 120° 扇形张角
                            0.85D                        // 弹出初速度
                    );
                }
            }
        }
        if (attackStep == 2) {
            if (this.actionTime == 16) {
                this.attackHelper.checkToolEntity();
                if (this.attackHelper.toolEntity == null) return;
                summonPhantoms(1,level,this.attackHelper.toolEntity);
            }
            if (this.actionTime == 41) {
                this.attackHelper.checkToolEntity();
                if (this.attackHelper.toolEntity == null) return;
                summonPhantoms(2,level,this.attackHelper.toolEntity);
            }
        }
    }

    // ---------- 变招2：召唤蜉脂虫 ----------
    private void summonPhantoms(int count, Level level, Mob summoner) {
        if (level.isClientSide) return;
        LivingEntity target = summoner.getTarget();

        for (int i = 0; i < count; i++) {
            EphemoceraEntity phantom = ImmortalersDelightEntities.EPHEMOCERA.get().create(level);
            if (phantom != null) {
                double offsetX = level.random.nextInt(5) - 2;
                double offsetZ = level.random.nextInt(5) - 2;
                double spawnY = summoner.getY() + 2;
                phantom.moveTo(summoner.getX() + offsetX, spawnY, summoner.getZ() + offsetZ,
                        level.random.nextFloat() * 360F, 0F);
                if (level instanceof ServerLevel serverLevel) {
                    phantom.finalizeSpawn(serverLevel,
                            level.getCurrentDifficultyAt(summoner.blockPosition()),
                            MobSpawnType.MOB_SUMMONED, null, null);
                    serverLevel.sendParticles(ParticleTypes.GLOW_SQUID_INK,
                            summoner.getX() + offsetX, spawnY, summoner.getZ() + offsetZ,
                            15, 1.2, 0.8, 1.2, 0.04);
                }
                if (target != null) {
                    phantom.setTarget(target);
                }
                phantom.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, -1,0));
                level.addFreshEntity(phantom);
            }
        }
    }

    // ---------- 变招1：召唤灵絮虫 ----------
    /**
     * 以扇形阵列释放一批 SoulfugueEntity 召唤物
     *
     * @param level       服务端世界
     * @param summoner    召唤者（灵魂聚合体）
     * @param entityType  SoulfugueEntity 的 EntityType 注册项
     * @param count       召唤数量（建议 3 ~ 6 只）
     * @param fanAngleDeg 扇形总张角（角度制，例如 110.0F 表示左右各展开 55°）
     * @param launchSpeed 出舱初始弹出速率
     */
    public static void summonSoulfugueFan(ServerLevel level, LivingEntity summoner,
                                          EntityType<SoulfugueEntity> entityType,
                                          int count, float fanAngleDeg, double launchSpeed) {
        if (count <= 0) return;

        // 1. 构建召唤者的局部水平坐标系（忽略俯仰角，保证扇面水平展开不扎地）
        float yawRad = summoner.getYRot() * Mth.DEG_TO_RAD;
        // 前向单位向量
        Vec3 forward = new Vec3(-Mth.sin(yawRad), 0.0D, Mth.cos(yawRad)).normalize();
        // 右向单位向量（forward 与世界垂直轴 (0, 1, 0) 的叉积）
        Vec3 right = new Vec3(-forward.z, 0.0D, forward.x).normalize();

        // 出舱基准点：召唤者胸口前方 1.2 格处
        Vec3 origin = summoner.position()
                .add(0.0D, summoner.getBbHeight() * 0.65D, 0.0D)
                .add(forward.scale(1.2D));

        float halfAngleRad = (fanAngleDeg * 0.5F) * Mth.DEG_TO_RAD;

        for (int i = 0; i < count; i++) {
            SoulfugueEntity fugue = entityType.create(level);
            if (fugue == null) continue;

            // 2. 计算当前个体的扇形偏转角（当 count == 1 时直接正前方 0° 出舱）
            float ratio = (count == 1) ? 0.0F : ((float) i / (count - 1)) * 2.0F - 1.0F; // 归一化到 [-1.0, 1.0]
            float currentAngle = ratio * halfAngleRad;

            // 合成水平方向矢量：cos(θ)*forward + sin(θ)*right
            Vec3 horizontalDir = forward.scale(Mth.cos(currentAngle))
                    .add(right.scale(Mth.sin(currentAngle)))
                    .normalize();

            // 3. 确定出生坐标：在扇形弧线上错开 0.8 格，防止同 tick 碰撞箱重叠
            Vec3 spawnPos = origin.add(horizontalDir.scale(0.8D));
            float spawnYaw = (float) (Mth.atan2(horizontalDir.z, horizontalDir.x) * Mth.RAD_TO_DEG) - 90.0F;

            fugue.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, spawnYaw, -35.0F);
            fugue.setYBodyRot(spawnYaw);
            fugue.setYHeadRot(spawnYaw);

            // 4. 绑定主人与初始仇恨
            fugue.setOwner(summoner);
            if (summoner instanceof Mob mobSummoner && mobSummoner.getTarget() != null) {
                fugue.setTarget(mobSummoner.getTarget());
            }
            AttributeInstance attack = summoner.getAttribute(Attributes.ATTACK_DAMAGE);
            AttributeInstance attack2 = fugue.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null && attack2 != null) {
                float buffer = DifficultyModeUtil.isPowerBattleMode() ? 1.5f : 0.6f;
                attack2.setBaseValue(attack.getValue() * buffer);
            }

            // 5. 赋予斜向上 35° 的初速度，出舱即平滑衔接入 ASCENDING 高空拉升阶段
            Vec3 launchVelocity = horizontalDir.scale(0.82D)
                    .add(0.0D, 0.57D, 0.0D)
                    .normalize()
                    .scale(launchSpeed);
            fugue.setDeltaMovement(launchVelocity);

            // 6. 触发原版生成事件（保证战利品表、属性修正、模组事件正常触发）并加入世界
            fugue.finalizeSpawn(level, level.getCurrentDifficultyAt(fugue.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null, null);
            level.addFreshEntity(fugue);

            // 7. 单体出舱灵魂爆发粒子
            if (i % 2 == 0) level.sendParticles(ImmortalersDelightParticleTypes.SOUL_EXPLOSION.get(),
                    spawnPos.x, spawnPos.y, spawnPos.z,
                    3, 0.4D, 0.4D, 0.4D, 0.15D);
        }

        // 播放整组出舱音效
        level.playSound(null, origin.x, origin.y, origin.z,
                SoundEvents.VEX_CHARGE, SoundSource.HOSTILE, 1.0F, 1.2F);
    }

    private void shootFireBomb(LivingEntity target, Mob shooter, Level level,float dy, int delay) {
        double d0 = shooter.distanceToSqr(target);
        double d1 = target.getX() - shooter.getX();
        double d2 = target.getY(0.5D) - shooter.getY(0.5D);
        double d3 = target.getZ() - shooter.getZ();
        double d4 = Math.sqrt(Math.sqrt(d0)) * 0.5D;

        double offsetX = level.random.nextInt(5) - 2;
        double offsetZ = level.random.nextInt(5) - 2;
        double spawnY = shooter.getY() + dy;
        SoulFireBombEntity fireBomb = new SoulFireBombEntity(target, shooter, shooter.getRandom().triangle(d1, 2.297D * d4), d2, shooter.getRandom().triangle(d3, 2.297D * d4),level);
        fireBomb.setLaunchTick(delay);
        fireBomb.setPos( fireBomb.getX() + offsetX, spawnY + 0.5D,  fireBomb.getZ() + offsetZ);
        level.addFreshEntity(fireBomb);
    }

    @Override
    public void endAction() {
        if (attackStep == 0) {
            this.cooldown = 220;
            this.minDelay = 10;
        }
        if (attackStep == 1) {
            this.cooldown = 100;
            this.minDelay = 100;
        }
        if (attackStep == 2) {
            this.cooldown = 240;
            this.minDelay = 25;
        }
        super.endAction();
    }

    @Override
    public void animationTick() {
        int animationTime = this.attackHelper.getAnimationTime();
        BlockPos pos = this.attackHelper.getBlockPos();
        if (this.attackHelper.level() == null) return;
        Level level = this.attackHelper.level();

        if (!level.isClientSide()) return;
        if (animationTime == 1) {
            if ( this.attackStep < 2) this.attackStep++;
            else this.attackStep = 0;
        }
        if (attackStep == 0) {
            if (pos != null) {
                spawnArcBurst(
                        pos.getCenter(),
                        level,
                        ParticleTypes.SOUL_FIRE_FLAME, // 视频里的灵魂火粒子
                        animationTime,
                        15,   // 弧线寿命
                        2,    // 每tick发射2条
                        2.0,  // 速度放大，效果更明显
                        2.0   // 从实体1格高处发射
                );
            }
        }
    }

    /** 与原版经验球一致的物理参数 */
    private static final double GRAVITY = 0.03D;
    private static final double DRAG = 0.98D;

    /**
     * 在实体位置生成随机方向发散的抛物线粒子流（仅客户端有效）。
     *
     * @param center          特效中心位置
     * @param particle        粒子类型，如 ParticleTypes.SOUL_FIRE_FLAME
     * @param animationTick   动画计时（从 0 开始递增）
     * @param lifetime        每条弧线持续的tick数（对应命令里的 15）
     * @param launchesPerTick 每tick新发射的弧线数量
     * @param speedScale      初速度缩放，1.0 为原版经验球速度
     * @param yOffset         相对实体脚部的起点高度偏移
     */
    public static void spawnArcBurst(Vec3 center, Level level, ParticleOptions particle,
                                     int animationTick, int lifetime,
                                     int launchesPerTick, double speedScale,
                                     double yOffset) {
        if (!level.isClientSide || animationTick < 0 || lifetime <= 0 || launchesPerTick <= 0) {
            return;
        }

        double ox = center.x();
        double oy = center.y + yOffset;
        double oz = center.z();

        // 只有 (animationTick - lifetime, animationTick] 内发射的弧线仍"存活"
        int firstLaunch = Math.max(0, animationTick - lifetime + 1);

        for (int launchTick = firstLaunch; launchTick <= animationTick; launchTick++) {
            int age = animationTick - launchTick;

            for (int i = 0; i < launchesPerTick; i++) {
                RandomSource random = level.random;

                double vx = (random.nextDouble() * 0.2D - 0.1D) * 2.0D * speedScale;
                double vy = random.nextDouble() * 0.2D * 2.0D * speedScale;
                double vz = (random.nextDouble() * 0.2D - 0.1D) * 2.0D * speedScale;

                Vec3 offset = simulate(vx, vy, vz, age);

                // 速度传 0：粒子停在轨迹点上，轨迹由我们自己计算
                level.addParticle(particle,
                        ox + offset.x, oy + offset.y, oz + offset.z,
                        0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** 迭代模拟 age tick 后的位移，与 ExperienceOrb 的运动顺序一致 */
    private static Vec3 simulate(double vx, double vy, double vz, int age) {
        double x = 0, y = 0, z = 0;
        for (int t = 0; t < age; t++) {
            vy -= GRAVITY;
            x += vx;
            y += vy;
            z += vz;
            vx *= DRAG;
            vy *= DRAG;
            vz *= DRAG;
        }
        return new Vec3(x, y, z);
    }

    private static long seed(int entityId, int launchTick, int index) {
        return entityId * 341873128712L
                + launchTick * 132897987541L
                + index * 42317861L;
    }

}
