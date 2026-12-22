package com.renyigesai.immortalers_delight.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.client.model.HatredfireBoltModel;
import com.renyigesai.immortalers_delight.client.renderer.ModRenderTypes;
import com.renyigesai.immortalers_delight.entities.projectile.HatredfireBoltEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HatredfireBoltRenderer extends EntityRenderer<HatredfireBoltEntity> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/entity/hatredfire_bolt.png");
    private final HatredfireBoltModel<HatredfireBoltEntity> model;

    public HatredfireBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.3F;
        this.model = new HatredfireBoltModel<>(context.bakeLayer(HatredfireBoltModel.LAYER_LOCATION));
    }

    @Override
    public void render(HatredfireBoltEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        // 1. 获取部分刻时间
        float ageInTicks = (float) entity.tickCount + partialTicks;

        // 2. 核心平滑插值：利用 rotLerp 对偏航角与俯仰角做无卡顿过渡
        // 注意：箭矢类实体通常朝向与移动方向一致，减 90 度是常规对齐操作（依据你自身模型摆放调整）
        float interpolatedYaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        float interpolatedPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());

        // 3. 将模型旋转对准运动航向
        poseStack.mulPose(Axis.YP.rotationDegrees(interpolatedYaw - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(interpolatedPitch));

        // 4. 驱动内部各层火焰转动与翻滚动画
        this.model.setupAnim(entity, 0.0F, 0.0F, ageInTicks, interpolatedYaw, interpolatedPitch);

        // 5. 自发光渲染输出 (满级光照 0xF000F0)
        VertexConsumer vertexConsumer = buffer.getBuffer(ModRenderTypes.UNLIT_TRANSLUCENT.apply(this.getTextureLocation(entity)));
        this.model.renderToBuffer(poseStack, vertexConsumer, 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(HatredfireBoltEntity entity) {
        return TEXTURE;
    }
}

