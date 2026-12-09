package com.renyigesai.immortalers_delight.block.soul_infuser;

import com.google.common.collect.Maps;
import com.renyigesai.immortalers_delight.client.particle.CircleTwinkleParticleOption;
import com.renyigesai.immortalers_delight.client.particle.SpiralSoulParticleOption;
import com.renyigesai.immortalers_delight.client.particle.TwinkleParticleOption;
import com.renyigesai.immortalers_delight.entities.living.SoulInfuserEntity;
import com.renyigesai.immortalers_delight.entities.projectile.HatredFireHitBoxEntity;
import com.renyigesai.immortalers_delight.entities.projectile.SoulFireHitboxEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
import com.renyigesai.immortalers_delight.message.ImmortalersEffectMessage;
import com.renyigesai.immortalers_delight.network.ImmortalersNetwork;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;
import java.util.Map;

//转阶段攻击
public class ChangeModeAttackAction extends SoulInfuserAttackAction{

    protected final Map<Entity, Integer> victims = Maps.newHashMap(); // 记录受影响实体及下次可再次受影响的刻数
    //记录当前变招，0,1,2分别为转入二阶段十字火、转入三阶段爆炸、转入四阶段螺旋；按顺序出招
    private int attackStep = 9;//注意这个参数是双端的，并且它们不一定有相同的行为
    public ChangeModeAttackAction(SoulInfuserAttackHelper attackHelper) {
        super(attackHelper);
        this.nextReadyTime = 99999;
        this.duration = 70;
        this.minDelay = 10;
    }

    //行为开始时执行的方法
    @Override
    public void startAction() {
        super.startAction();
//        this.attackStep++;
        this.attackStep = this.attackHelper.getModeID() - 1;
        if (attackStep < 0 || attackStep > 2) attackStep = 0;
        if (this.attackHelper.toolEntity != null) {
            if (attackStep == 1) {
                Component msg = Component.translatable("message.boss.armor_up",
                        ImmortalersDelightEntities.SHADOW_OF_REVENANT.get().getDescription(),
                        ImmortalersDelightEntities.HIJACKED_SOUL_INFUSER.get().getDescription());
                SoulInfuserAttackAction.sendMessageToNearbyPlayers(this.attackHelper.toolEntity, msg, 32.0);
            }
        }

//        System.out.println("服务端更新连招ID：" + this.attackStep);
    }

    @Override
    public void actionTick() {
        super.actionTick();
        BlockPos pos = this.attackHelper.getBlockPos();
        if (this.attackHelper.level() == null) return;
        Level level = this.attackHelper.level();

        if (level.isClientSide()) return;
        if (this.attackHelper.toolEntity != null && this.attackHelper.toolEntity.isPowerMode()) {
            this.attackHelper.toolEntity.heal(this.attackHelper.toolEntity.getMaxHealth() * 0.01f);
            this.attackHelper.toolEntity.setIgnoreDamageTime(this.minDelay);
        }

        //转二阶段技能
        if (attackStep == 0) {
            if (actionTime == 1) castParametricTrackSoulFire(
                    level, this.attackHelper.toolEntity,
                    true,
                    4, 6,
                    3.0D, 1.0F,
                    this.attackHelper.attackDamage * (DifficultyModeUtil.isPowerBattleMode() ? 7.5f : 5), 1.5F
            );
            if (actionTime == 42) castParametricTrackSoulFire(
                    level, this.attackHelper.toolEntity,
                    false,
                    4, 6,
                    3.0D, 1.0F,
                    this.attackHelper.attackDamage * (DifficultyModeUtil.isPowerBattleMode() ? 7.5f : 5), 1.5F
            );

        }
        //转三阶段技能
        if (attackStep == 1) {
            int attackTime = this.actionTime;
            //振屏幕
            if (attackTime == 20 || attackTime == 25 || attackTime == 30 || attackTime == 40) {
                List<ServerPlayer> targets = level.getEntitiesOfClass(
                        ServerPlayer.class, new AABB(pos).inflate(16),
                        e -> e.isAlive());
                for (ServerPlayer serverPlayer : targets) {
                    ImmortalersNetwork.getChannel().send(
                            PacketDistributor.PLAYER.with(() -> serverPlayer),
                            new ImmortalersEffectMessage(4, 70 - attackTime / 2)
                    );
                }
            }
            //释放大量灵魂弹
            if (attackTime >24 && attackTime <= 56) {
                this.attackHelper.shootSoulFireBallRandom(level,pos.above(2));
//            if (attackTime % 5 == 0) shootSoulFireBallToPos();
            }

            //AOE伤害
            if (attackTime == 60 || attackTime == 65 || attackTime == 70) doSoulBurstAOE(level,pos,this.attackHelper.attackDamage);

            //清空缓存的不受伤害的实体记录
            if (attackTime % 5 == 0) victims.entrySet().removeIf((p_287380_) -> {
                return p_287380_.getKey().tickCount >= p_287380_.getValue();
            });

        }
        if (attackStep == 2) {
            // 顺时针臂（向右卷）
             if (actionTime == 1)castSpiral(level, this.attackHelper.toolEntity,
                     this.attackHelper.attackDamage * (DifficultyModeUtil.isPowerBattleMode() ? 7.5f : 5),
                     0.0F, true,
                     0, true);
            if (actionTime == 50)castSpiral(level, this.attackHelper.toolEntity,
                    this.attackHelper.attackDamage * (DifficultyModeUtil.isPowerBattleMode() ? 3 : 1.2f),
                    180.0F, true,
                    0, false);
            // 逆时针臂（向左卷）
            if (actionTime == 99)castSpiral(level, this.attackHelper.toolEntity,
                    this.attackHelper.attackDamage * (DifficultyModeUtil.isPowerBattleMode() ? 7.5f : 5),
                    0.0F, false,
                    0, true);
            if (actionTime == 148)castSpiral(level, this.attackHelper.toolEntity,
                    this.attackHelper.attackDamage * (DifficultyModeUtil.isPowerBattleMode() ? 3 : 1.2f),
                    180.0F, false,
                    0, false);
        }

    }


    @Override
    public void endAction() {
        if (attackStep == 0) {
            this.duration = 120;
            this.minDelay = 15;
        }
        if (attackStep == 1) {
            this.duration = 180;
            this.minDelay = 20;
        }
        if (attackStep == 2) {
            this.duration = 70;
            this.minDelay = 10;
        }
        super.endAction();
        victims.clear();
    }




    @Override
    public void animationTick() {

        int animationTime = this.attackHelper.getAnimationTime();
        BlockPos pos = this.attackHelper.getBlockPos();
        if (this.attackHelper.level() == null) return;
        Level level = this.attackHelper.level();

        if (!level.isClientSide()) return;
        Vec3 center = pos.getCenter();

        if (animationTime == 1) {
            if ( this.attackStep < 2) this.attackStep++;
            else this.attackStep = 0;

//            System.out.println("客户端更新连招ID：" + this.attackStep);
        }
        if (this.attackStep == 1) {
            //前摇期间特效
            if (animationTime < 15) {
                ParticleOptions spiralSoul = new SpiralSoulParticleOption(11);
                ParticleOptions circleTwinkle = new CircleTwinkleParticleOption(89);
                ParticleOptions twinkle = new TwinkleParticleOption(91);
                level.addParticle(spiralSoul,center.x(),center.y() + 2,center.z(),0,0,0);
                level.addParticle(circleTwinkle,center.x(),center.y() - 1,center.z(),0,0,0);
                level.addParticle(twinkle,center.x(),center.y() - 1,center.z(),0,0,0);
            } else if (animationTime < 25) {
                ParticleOptions circleTwinkle = new CircleTwinkleParticleOption(181);
                ParticleOptions twinkle = new TwinkleParticleOption(173);
                ParticleOptions circleTwinkle2 = new CircleTwinkleParticleOption(13);
                ParticleOptions twinkle2 = new TwinkleParticleOption(13);
                ParticleOptions soul_fire = ParticleTypes.SONIC_BOOM;
                level.addParticle(twinkle,center.x(),center.y() - 8,center.z(),0,0,0);
                level.addParticle(circleTwinkle,center.x(),center.y() - 8,center.z(),0,0,0);
                level.addParticle(twinkle2,center.x(),center.y() + 1,center.z(),0,0,0);
                level.addParticle(circleTwinkle2,center.x(),center.y() + 1,center.z(),0,0,0);
                float dx = level.getRandom().nextFloat() * 8 - 4;
                float dy = level.getRandom().nextFloat() * 6 - 1;
                float dz = level.getRandom().nextFloat() * 8 - 4;
                level.addParticle(soul_fire,center.x() + dx,center.y() + dy,center.z() + dz,0,0,0);
                //注意振屏的逻辑在服务端发出
            }
            if (animationTime == 30) spawnSoulBurstWarningParticles(level,pos);
            //焦点动画时间为30~45tick
            //后摇期间特效
            if (animationTime == 55) AOEDamageParticles(level,pos);
            if (animationTime > 57 && animationTime <= 62) {
                int r = (animationTime - 55) * 2 + 1;
                spawnRing(level,pos,r);
            }
        }
    }
    //========================转二阶段技能：在东西方向或南北方向放置4圈魂火喷涌==========================//

    /**
     * 支持方向选择的参数化跑道地火阵
     *
     * @param isWest        延伸方向 (NORTH_SOUTH 或 EAST_WEST)
     * @param totalRings         总圈数 (默认 4)
     * @param baseHalfLength     最内圈直道半长 (默认 6)
     * @param cellScale          区域缩放 (默认 3.0D)
     * @param tickDelayPerSpike  地火破土步长延迟 (默认 1.0F)
     */
    public static void castParametricTrackSoulFire(Level level, LivingEntity caster,
                                                   boolean isWest,
                                                   int totalRings, int baseHalfLength,
                                                   double cellScale, float tickDelayPerSpike,
                                                   float damage, float radius) {
        if (level.isClientSide || caster == null) return;

        double originX = caster.getX();
        double originZ = caster.getZ();

        double minY = caster.getY() - 3.0D;
        double maxY = caster.getY() + 3.0D;

        int orderIndex = 0;

        // 1. 圈层推进循环 (由内向外)
        for (int k = 1; k <= totalRings; k++) {
            int spanLimit = baseHalfLength - (k - 1);
            if (spanLimit < 0) break;

            // 2. 前半段直道 (网格 -k, 跨度从 -spanLimit 到 +spanLimit)
            int lateralLeft = -k;
            for (int longitudinal = -spanLimit; longitudinal <= spanLimit; longitudinal++) {
                spawnAtGrid(level, caster, originX, originZ, lateralLeft, longitudinal,
                        isWest, cellScale, orderIndex++, tickDelayPerSpike, damage, radius, minY, maxY);
            }

            // 3. 后半段直道 (网格 +k, 跨度从 +spanLimit 倒退回 -spanLimit)
            int lateralRight = k;
            for (int longitudinal = spanLimit; longitudinal >= -spanLimit; longitudinal--) {
                spawnAtGrid(level, caster, originX, originZ, lateralRight, longitudinal,
                        isWest, cellScale, orderIndex++, tickDelayPerSpike, damage, radius, minY, maxY);
            }
        }
    }

    /**
     * 坐标映射与生成处理（在此处进行东西/南北轴向路由）
     */
    private static void spawnAtGrid(Level level, LivingEntity caster, double originX, double originZ,
                                    int lateral, int longitudinal, boolean isWest,
                                    double scale, int orderIndex, float tickDelayPerSpike,
                                    float damage, float radius, double minY, double maxY) {
        double targetX;
        double targetZ;

        // 根据朝向路由轴线
        if (isWest) {
            // 东西走向：长轴赋给 X，外扩赋给 Z
            targetX = originX + (double) longitudinal * scale;
            targetZ = originZ + (double) lateral * scale;
        } else {
            // 南北走向：长轴赋给 Z，外扩赋给 X
            targetX = originX + (double) lateral * scale;
            targetZ = originZ + (double) longitudinal * scale;
        }

        int warmupDelay = (int) (orderIndex * tickDelayPerSpike);

        spawnSoulFireEntity(level, targetX, targetZ, minY, maxY, 0.0F, warmupDelay, damage, radius, caster);
    }

    /**
     * 地面吸附与实体放置逻辑
     */
    private static void spawnSoulFireEntity(Level level, double pX, double pZ, double pMinY, double pMaxY,
                                            float pYRot, int pWarmupDelay, float damage, float radius, LivingEntity owner) {
        BlockPos checkPos = BlockPos.containing(pX, pMaxY, pZ);
        if (!level.hasChunkAt(checkPos)) return;

        boolean foundGround = false;
        double surfaceYOffset = 0.0D;

        do {
            BlockPos belowPos = checkPos.below();
            BlockState belowState = level.getBlockState(belowPos);

            if (belowState.isFaceSturdy(level, belowPos, Direction.UP)) {
                if (!level.isEmptyBlock(checkPos)) {
                    BlockState currentState = level.getBlockState(checkPos);
                    VoxelShape collisionShape = currentState.getCollisionShape(level, checkPos);
                    if (!collisionShape.isEmpty()) {
                        surfaceYOffset = collisionShape.max(Direction.Axis.Y);
                    }
                }
                foundGround = true;
                break;
            }

            checkPos = checkPos.below();
        } while (checkPos.getY() >= Mth.floor(pMinY) - 1);

        if (foundGround) {
            double finalSpawnY = (double) checkPos.getY() + surfaceYOffset;

            SoulFireHitboxEntity entity = new SoulFireHitboxEntity(
                    level,
                    pX, finalSpawnY, pZ,
                    pYRot,
                    2 + pWarmupDelay,
                    damage,
                    owner
            );

            entity.setRadius(radius);
            level.addFreshEntity(entity);
        }
    }


    //============================转三阶段技能：大爆炸=============================//
    private void doSoulBurstAOE(Level level, BlockPos pos, float attack) {
        if (level.isClientSide) return;

        boolean isPowerful = DifficultyModeUtil.isPowerBattleMode();
        //普通模式1000%倍率，超凡模式1500%倍率
        double damage = attack * (isPowerful ? 15 : 10);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class, new AABB(pos).inflate(16),
                e -> e.isAlive());

        Vec3 center = pos.above().getCenter();

        for (LivingEntity e : targets) {
            //只对没有伤害过的实体造成伤害
            if (victims.containsKey(e)) return;

            // 计算生物与效果云中心的水平距离平方（优化：避免开方）
            double d8 = e.getX() - pos.getCenter().x();
            double d1 = e.getZ() - pos.getCenter().z();
            double d3 = d8 * d8 + d1 * d1;

            // 距离小于等于半径平方（在范围内）
            if (d3 <= 225) {

                DamageSource source = e instanceof Player p ? level.damageSources().playerAttack(p) : level.damageSources().mobAttack(e);
                if (isPowerful && !(e instanceof SoulInfuserEntity)){
                    e.setHealth(e.getHealth() - e.getMaxHealth() * 0.3f);
                    if (!e.isAlive()) e.die(source);
                }
                e.hurt(source, (float) damage);

//                if (level instanceof ServerLevel serverLevel) {
//                    Vec3 targetPos = e.getEyePosition();
//                    //缓存伤害过的实体避免重复伤害
                victims.put(e, e.tickCount + 20);
//                }
            }
        }
        level.playSound((Player)null, center.x(), center.y(),center.z(), SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, 1.5F, 1.0F);
    }


    /**
     * 自身周围生成闪光粒子
     */
    private void spawnSoulBurstWarningParticles(Level level, BlockPos pos) {
        Vec3 center = pos.above().getCenter();
        for (int i = 0;i < 20; i++) {
            float dx = level.getRandom().nextFloat() * 3 - 1.5f;
            float dy = level.getRandom().nextFloat() * 2;
            float dz = level.getRandom().nextFloat() * 3 - 1.5f;
            float xSpeed = dx * 0.02f;
            float ySpeed = dy * 0.02f;
            float zSpeed = dz * 0.02f;
            level.addParticle(ParticleTypes.SOUL, center.x + dx, center.y + dy, center.z + dz, xSpeed,ySpeed,zSpeed);
            if (i <= 3) {
                level.addParticle(ParticleTypes.FLASH, center.x + dx, center.y + dy, center.z + dz,0,0,0);
            }
        }

    }

    /**
     * 爆炸瞬间生成爆炸粒子
     */
    private void AOEDamageParticles(Level level, BlockPos pos) {

        int count = 0;
        Vec3 center = pos.above().getCenter();
        // 爆炸粒子：自身周围
        level.addParticle(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 0, 0, 0);
        do {
            float lastAngle = level.getRandom().nextFloat();
            float f2 = (lastAngle * ((float)Math.PI * 2F)); // 旋转角度
            float f3 = 6 + level.getRandom().nextFloat() * 4; // 距离
            double d0 = center.x() + (double)(Mth.cos(f2) * f3); // X坐标
            double d2 = center.y() + 10.1 - f3; // Y坐标
            double d4 = center.z() + (double)(Mth.sin(f2) * f3); // Z坐标
            Vec3 targetPos = new Vec3(d0,
                    d2,
                    d4
            );
            level.addParticle(ParticleTypes.EXPLOSION_EMITTER, targetPos.x, targetPos.y, targetPos.z, 0.5, 0.5, 0.5);
            count++;
            for (int i = 0;i <= 4;i++) {
                ParticleOptions twinkle = new TwinkleParticleOption(i % 2 == 0 ? -155 : -163);
                level.addParticle(twinkle,center.x(),center.y() - 8,center.z(),0,0,0);
            }
        } while (count <= 8);
    }



    /**
     * 在给定半径的圆周上均匀取点，对每个点做地面探测后生成粒子。
     */
    private void spawnRing(Level level,BlockPos pos,int radius) {

//        System.out.println("spawnRing尝试生成地面环");
        if (radius <= 0) return;

        // 根据半径动态计算角度步进，保证圆周上格子间距大致为 1 格，避免半径越大点越稀疏或半径小时点重叠过密
        // 圆周长 = 2 * PI * r，用 circumference 估算需要的采样点数
        double circumference = 2 * Math.PI * radius;
        int sampleCount = Math.max(8, (int) Math.ceil(circumference)); // 至少8个点，避免小半径时太稀疏

        // 用一个 Set 去重，因为角度采样在格子化后可能出现重复坐标（尤其小半径时）
        java.util.Set<Long> visited = new java.util.HashSet<>();

        for (int i = 0; i < sampleCount; i++) {
            double angle = (2 * Math.PI * i) / sampleCount;
            int dx = (int) Math.round(radius * Math.cos(angle));
            int dz = (int) Math.round(radius * Math.sin(angle));

            int worldX = pos.getX() + dx;
            int worldZ = pos.getZ() + dz;
            long key = (((long) worldX) << 32) ^ (worldZ & 0xffffffffL);

            if (!visited.add(key)) {
                continue; // 已处理过这个坐标，跳过（避免重复生成粒子造成密度不均）
            }

            trySpawnAt(level,pos,worldX, worldZ);
        }
    }

    /**
     * 在指定水平坐标上做地面探测，找到后在该格中心生成粒子。
     * 探测逻辑：以 center.getY() 为基准，向下搜索最近的"实心方块正上方的空气格"，
     * 若超过 maxHeightDiff 仍未找到，则放弃该坐标。
     */
    private void trySpawnAt(Level level, BlockPos pos, int worldX, int worldZ) {
        int baseY = pos.getY();

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos(worldX, baseY, worldZ);

        // 先检查基准高度本身是否已经是合适的地面
        BlockPos groundPos = findGround(level,mutablePos, baseY, 4);
        if (groundPos == null) {
//            System.out.println("trySpawnAt高度差超过限制");
            return; // 高度差超过限制，跳过该坐标
        }

        BlockState state = level.getBlockState(groundPos);
        if (state.isAir()) {
//            System.out.println("trySpawnAt发现地面是空气");
            return; // 理论上 findGround 已经保证非空气，这里是双重保险
        }

        spawnParticleAt(level,groundPos, state);
    }

    /**
     * 从 baseY 开始，先向下搜索，找不到再向上搜索，直到超过 maxHeightDiff。
     * 返回"实心方块正上方那一格"的坐标（即粒子应该生成的格子，而非方块本身所在格）。
     */
    private BlockPos findGround(Level level, BlockPos.MutableBlockPos mutablePos, int baseY, int maxHeightDiff) {

        // 向上搜索（应对地形是上坡的情况）
        for (int offset = 1; offset <= maxHeightDiff; offset++) {
            int y = baseY + offset;
            mutablePos.setY(y);
            BlockState state = level.getBlockState(mutablePos);
            if (!state.isAir() && state.isSolidRender(level, mutablePos)) {
                return mutablePos.immutable();
            }
        }
        // 向下搜索
        for (int offset = 0; offset <= maxHeightDiff; offset++) {
            int y = baseY - offset;
            mutablePos.setY(y);
            BlockState state = level.getBlockState(mutablePos);
            if (!state.isAir() && state.isSolidRender(level, mutablePos)) {
                return mutablePos.immutable();
            }
        }

//        System.out.println("findGround没有找到地面：" + mutablePos);
        return null; // 超出范围仍未找到地面
    }

    /**
     * 在指定格子中心生成 SHOCKED_BLOCK 粒子。
     */
    private void spawnParticleAt(Level level ,BlockPos pos, BlockState state) {
        // 注意：这里的方块状态应该是"地面方块"本身的状态，而不是above()那一格的状态
        BlockState groundState = level.getBlockState(pos);
//        System.out.println("spawnParticleAt检查地面" + groundState);

        level.addParticle(
                new net.minecraft.core.particles.BlockParticleOption(ImmortalersDelightParticleTypes.RISE_BLOCK.get(), groundState),
                false,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                0.0, 0.0, 0.0
        );
    }


    //=======================转四阶段技能：四联螺旋爆======================//


    /**
     * 极坐标通用阿基米德螺旋线
     *
     * @param level               世界
     * @param caster              施法者
     * @param damage              伤害
     * @param phaseOffsetDegrees  初始相位偏置（相对于施法者视线）
     * @param clockwise           true = 顺时针旋转，false = 逆时针旋转
     * @param initialDelayTicks   整体启动延迟（用于连段编排）
     */
    public static void castSpiral(Level level, LivingEntity caster, float damage,
                                  float phaseOffsetDegrees, boolean clockwise, int initialDelayTicks, boolean isSoul) {
        if (level.isClientSide || caster == null) return;

        final int totalCount = 48;
        final double r0 = 1.5D;
        final double pitch = 6.0D;
        final double b = pitch / (2.0D * Math.PI);
        final double pointSpacing = 2.0D;
        final float hitboxRadius = 1.5F;

        double minY = caster.getY() - 3.0D;
        double maxY = caster.getY() + 3.0D;

        // 1. 将 MC Yaw 偏航角转换为世界数学极坐标弧度，并叠加初始相位
        double baseAngleRad = Math.toRadians(caster.getYRot() + 90.0F);
        double phaseRad = Math.toRadians(phaseOffsetDegrees);
        double initialAngle = baseAngleRad + phaseRad;

        double currentRadius = r0;
        double accumulatedTheta = 0.0D; // 累积绝对转过的弧度（恒正）

        // 旋转方向符号：顺时针为 +1，逆时针为 -1
        double directionSign = clockwise ? 1.0D : -1.0D;

        for (int i = 0; i < totalCount; i++) {
            // 2. 当前物理空间角度：由方向符号决定是加还是减
            double currentAngle = initialAngle + directionSign * accumulatedTheta;

            double targetX = caster.getX() + currentRadius * Math.cos(currentAngle);
            double targetZ = caster.getZ() + currentRadius * Math.sin(currentAngle);

            int warmupDelay = initialDelayTicks + (i * 1);

            // 让实体的视觉朝向沿当前切线延伸
            float entityYaw = (float) Math.toDegrees(currentAngle);
            spawnHitBoxEntity(level, targetX, targetZ, minY, maxY, entityYaw, warmupDelay, damage, hitboxRadius, caster, isSoul);

            // 3. 等弧长微元步进（确保无论顺逆时针，间距保持一致）
            double dTheta = pointSpacing / Math.sqrt(currentRadius * currentRadius + b * b);
            accumulatedTheta += dTheta;
            // 4. 半径始终按总转过的绝对角度向外线性扩张
            currentRadius = r0 + b * accumulatedTheta;
        }
    }

    /**
     * 地面安全探测与生成逻辑
     */
    private static void spawnHitBoxEntity(Level level, double pX, double pZ, double pMinY, double pMaxY,
                                          float pYRot, int pWarmupDelay, float damage, float radius, LivingEntity owner, boolean isSoul) {
        BlockPos checkPos = BlockPos.containing(pX, pMaxY, pZ);
        if (!level.hasChunkAt(checkPos)) return;

        boolean foundGround = false;
        double surfaceYOffset = 0.0D;

        do {
            BlockPos belowPos = checkPos.below();
            BlockState belowState = level.getBlockState(belowPos);

            if (belowState.isFaceSturdy(level, belowPos, Direction.UP)) {
                if (!level.isEmptyBlock(checkPos)) {
                    BlockState currentState = level.getBlockState(checkPos);
                    VoxelShape collisionShape = currentState.getCollisionShape(level, checkPos);
                    if (!collisionShape.isEmpty()) {
                        surfaceYOffset = collisionShape.max(Direction.Axis.Y);
                    }
                }
                foundGround = true;
                break;
            }

            checkPos = checkPos.below();
        } while (checkPos.getY() >= Mth.floor(pMinY) - 1);

        if (foundGround) {
            double finalSpawnY = (double) checkPos.getY() + surfaceYOffset;

            if (isSoul) {
                SoulFireHitboxEntity entity = new SoulFireHitboxEntity(
                        level,
                        pX, finalSpawnY, pZ,
                        pYRot,
                        2 + pWarmupDelay,
                        damage,
                        owner
                );

                entity.setRadius(radius);
                level.addFreshEntity(entity);
            } else {
                HatredFireHitBoxEntity entity = new HatredFireHitBoxEntity(
                        level,
                        pX, finalSpawnY, pZ,
                        pYRot,
                        2 + pWarmupDelay,
                        damage,
                        owner
                );

                entity.setRadius(radius);
                level.addFreshEntity(entity);
            }
        }
    }
//
//    /**
//     * 以 Boss 为中心，沿阿基米德螺旋线由内而外生成 48 个地火漩涡
//     */
//    public static void castSpiralSoulFireBurst(Level level, LivingEntity caster, float damage) {
//        if (level.isClientSide || caster == null) return;
//
//        final int totalCount = 48;        // 共计 48 个地火
//        final double r0 = 1.5D;           // 起始内圈半径（避开 Boss 自身碰撞箱）
//        final double pitch = 3.0D;        // 每圈半径差（螺距 = 3）
//        final double b = pitch / (2.0D * Math.PI); // 极坐标斜率系数 b ≈ 0.477
//        final double pointSpacing = 2.0D; // 地火间的空间弧长间距（保持密度均匀）
//        final float hitboxRadius = 1.5F;  // 伤害半径
//
//        // 垂直高度安全探测区间
//        double minY = caster.getY() - 3.0D;
//        double maxY = caster.getY() + 3.0D;
//
//        double currentRadius = r0;
//        double currentTheta = 0.0D; // 当前旋转弧度
//
//        for (int i = 0; i < totalCount; i++) {
//            // 1. 根据当前极坐标 (currentRadius, currentTheta) 计算水平绝对坐标
//            double targetX = caster.getX() + currentRadius * Math.cos(currentTheta);
//            double targetZ = caster.getZ() + currentRadius * Math.sin(currentTheta);
//
//            // 2. 依次顺延破土延时：每个地火比上一个晚 1 tick (0.05秒)
//            // 48 个地火在 48 ticks (2.4秒) 内如多米诺骨牌般向外席卷破土，极具压迫感
//            int warmupDelay = i * 1;
//
//            // 3. 生成地火实体
//            spawnSoulFireHitBoxEntity(level, targetX, targetZ, minY, maxY, (float) currentTheta, warmupDelay, damage, hitboxRadius, caster);
//
//            // 4. 等弧长步进迭代：半径越大，转动的角度增量 dTheta 相应变小，确保间距均匀
//            double dTheta = pointSpacing / Math.sqrt(currentRadius * currentRadius + b * b);
//            currentTheta += dTheta;
//            currentRadius = r0 + b * currentTheta;
//        }
//    }
//
//    /**
//     * 坚固承载面探测与实体生成（同上，支持复杂台阶/半砖地形自适应）
//     */
//    private static void spawnSoulFireHitBoxEntity(Level level, double pX, double pZ, double pMinY, double pMaxY,
//                                            float pYRot, int pWarmupDelay, float damage, float radius, LivingEntity owner) {
//        BlockPos checkPos = BlockPos.containing(pX, pMaxY, pZ);
//        if (!level.hasChunkAt(checkPos)) return; // 边界保护
//
//        boolean foundGround = false;
//        double surfaceYOffset = 0.0D;
//
//        do {
//            BlockPos belowPos = checkPos.below();
//            BlockState belowState = level.getBlockState(belowPos);
//
//            if (belowState.isFaceSturdy(level, belowPos, Direction.UP)) {
//                if (!level.isEmptyBlock(checkPos)) {
//                    BlockState currentState = level.getBlockState(checkPos);
//                    VoxelShape collisionShape = currentState.getCollisionShape(level, checkPos);
//                    if (!collisionShape.isEmpty()) {
//                        surfaceYOffset = collisionShape.max(Direction.Axis.Y);
//                    }
//                }
//                foundGround = true;
//                break;
//            }
//
//            checkPos = checkPos.below();
//        } while (checkPos.getY() >= Mth.floor(pMinY) - 1);
//
//        if (foundGround) {
//            double finalSpawnY = (double) checkPos.getY() + surfaceYOffset;
//
//            SoulFireHitboxEntity entity = new SoulFireHitboxEntity(
//                    level,
//                    pX, finalSpawnY, pZ,
//                    pYRot,
//                    2 + pWarmupDelay,
//                    damage,
//                    owner
//            );
//
//            entity.setRadius(radius);
//            level.addFreshEntity(entity);
//        }
//    }

}
