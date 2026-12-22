package com.renyigesai.immortalers_delight.potion.immortaleffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

final class TimedEffectParticles {
    private TimedEffectParticles() {
    }

    /**
     * 每3tick在实体头顶生成一圈粒子，数量随实体宽度增加，合并为一次发包
     */
    static void spawnAboveHead(Entity entity, ParticleOptions particle) {
        if (!(entity.level() instanceof ServerLevel level) || entity.tickCount % 3 != 0) return;
        BlockPos pos = entity.blockPosition().above(1 + (int) entity.getEyeHeight());
        int count = Mth.ceil(1 + entity.getBbWidth() * 3);
        //客户端按高斯分布散布粒子，取半径的一半作为标准差，使大多数粒子落在原半径内
        double spread = entity.getBbWidth() * 0.5D;
        level.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, count, spread, 0, spread, 0.025);
    }
}
