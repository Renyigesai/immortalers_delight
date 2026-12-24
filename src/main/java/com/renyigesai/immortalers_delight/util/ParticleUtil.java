package com.renyigesai.immortalers_delight.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** 服务端粒子工具：一次发包生成一团粒子，避免循环中逐个发包 */
public final class ParticleUtil {
    private static final double SPEED = 0.025;

    private ParticleUtil() {
    }

    /**
     * 在水平圆盘范围内散布粒子。
     * 客户端按高斯分布散布，取半径的一半作为标准差，使大多数粒子落在半径内
     */
    public static void sendDisk(ServerLevel level, ParticleOptions particle, double x, double y, double z, int count, double radius) {
        sendCloud(level, particle, x, y, z, count, radius, 0);
    }

    /** 与 sendDisk 相同，但额外在竖直方向上散布 */
    public static void sendCloud(ServerLevel level, ParticleOptions particle, double x, double y, double z, int count, double radius, double height) {
        level.sendParticles(particle, x, y, z, count, radius * 0.5, height * 0.5, radius * 0.5, SPEED);
    }

    /** 每3tick在实体头顶生成一圈粒子，数量随实体宽度增加 */
    public static void spawnAboveHead(Entity entity, ParticleOptions particle) {
        if (!(entity.level() instanceof ServerLevel level) || entity.tickCount % 3 != 0) return;
        BlockPos pos = entity.blockPosition().above(1 + (int) entity.getEyeHeight());
        sendDisk(level, particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, countByWidth(entity), entity.getBbWidth());
    }

    public static int countByWidth(Entity entity) {
        return Mth.ceil(1 + entity.getBbWidth() * 3);
    }
}
