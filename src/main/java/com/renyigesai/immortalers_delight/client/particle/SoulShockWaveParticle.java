package com.renyigesai.immortalers_delight.client.particle;

/* imports omitted */

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class SoulShockWaveParticle extends TextureSheetParticle {
    public static SoulShockWaveParticleProvider provider(SpriteSet spriteSet) {
        return new SoulShockWaveParticleProvider(spriteSet);
    }

    public static class SoulShockWaveParticleProvider implements ParticleProvider<IntParticleOption> {
        private final SpriteSet spriteSet;

        public SoulShockWaveParticleProvider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        public Particle createParticle(IntParticleOption pType, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new SoulShockWaveParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet,pType.getValue());
        }
    }

    private final SpriteSet spriteSet;
    private int extra_size;
    protected SoulShockWaveParticle(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteSet, int pSize) {
        super(world, x, y, z);
        this.spriteSet = spriteSet;
        this.setSize(8.0f, 8.0f);
        this.quadSize = 4f;
        this.extra_size = pSize;      // 设置额外缩放尺寸
        this.lifetime = 23;
        this.gravity = -0.01f;
        this.hasPhysics = false;
        this.xd = vx * 1;
        this.yd = vy * 1;
        this.zd = vz * 1;
        this.setSpriteFromAge(spriteSet);
    }

    @Override
    public void render(@NotNull VertexConsumer pBuffer, @NotNull Camera pRenderInfo, float pPartialTicks) {
        super.render(pBuffer, pRenderInfo, pPartialTicks);
    }

    /**
     * 获取粒子当前帧的四边形尺寸（动态缩放）
     * @param pScaleFactor 部分刻时间（0~1，用于帧间插值）
     * @return 缩放后的粒子尺寸
     */
    public float getQuadSize(float pScaleFactor) {
        // 动画进度，取值从0增长到1,
        float animation  = Mth.clamp((this.age + pScaleFactor) / (float)this.lifetime * 0.75F, 0.0F, 1.0F);
        // 初始粒子尺寸
        float quadSize0 = 0.5F;
        // 根据额外缩放尺寸，动态计算粒子的最终扩散尺寸
        float quadSize1 = 1.0F + (float) extra_size / 4;
        // 计算粒子尺寸变化
        float quadSize2 = quadSize1 - quadSize0;
        // 计算粒子的缩放，其将从quadSize0到quadSize1变化
        return this.quadSize * (easeOutExpo(animation) * quadSize2 + quadSize0);
    }

    public static float easeOutExpo(float t) {
        return t >= 1.0f ? 1.0f : 1 - (float) Math.pow(2, -10 * t);
    }

    public int getLightColor(float pPartialTick) {
        float f = ((float)this.age + pPartialTick) / (float)this.lifetime;
        f *= 3;
        f = Mth.clamp(f, 0.0F, 1.0F);
        int i = super.getLightColor(pPartialTick);
        int j = i & 255;
        int k = i >> 16 & 255;
        j += (int)(f * 15.0F * 16.0F);
        if (j > 240) {
            j = 240;
        }

        return j | k << 16;
    }
    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {
            this.setSprite(this.spriteSet.get((this.age / 2) % 12 + 1, 12));
        }
    }

}