package com.renyigesai.immortalers_delight.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.client.model.projectile.ModSkullModel;
import com.renyigesai.immortalers_delight.client.model.projectile.SoulFireHitboxEntityModel;
import com.renyigesai.immortalers_delight.entities.projectile.HatredFireHitBoxEntity;
import com.renyigesai.immortalers_delight.entities.projectile.SoulFireHitboxEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HatredFireHitBoxEntityRenderer extends EntityRenderer<HatredFireHitBoxEntity> {
    private static final ResourceLocation TEXTURE_LOCATION = new ResourceLocation(ImmortalersDelightMod.MODID,"textures/entity/projectile/hatred_fire_hitbox.png");
    private final SoulFireHitboxEntityModel<HatredFireHitBoxEntity> model;
    public HatredFireHitBoxEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.model = new SoulFireHitboxEntityModel<>(pContext.bakeLayer(SoulFireHitboxEntityModel.LAYER_LOCATION));
    }

    private static int degree = 0;
    public void render(HatredFireHitBoxEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        float r = pEntity.getRadius() / 2;
        if (pEntity.getAnimationProgress(pPartialTicks) >= 0.0F) {
            // 计算偏航角（水平旋转）的平滑插值
            float f = Mth.rotLerp(pPartialTicks, pEntity.yRotO, pEntity.getYRot());
            // 计算俯仰角（垂直旋转）的平滑插值
            float f1 = Mth.lerp(pPartialTicks, pEntity.xRotO, pEntity.getXRot());

            pPoseStack.pushPose();
            // 旋转模型以匹配实体的旋转
            pPoseStack.mulPose(Axis.YP.rotationDegrees(90.0F - pEntity.getYRot()));
            float f2 = 1.50F;
            pPoseStack.translate(0.0D, f2, 0.0D);
            pPoseStack.scale(-1, -1, 1);

            // 实现模型动画
            if (pEntity.getAnimationProgress(pPartialTicks) == 0.0F) {
                if (degree >= 30) {
                    degree = 0;
                }
                degree++;
            } else degree = 0;
            this.model.setupAnim(pEntity, f, degree, pEntity.getAnimationProgress(pPartialTicks), pEntity.getYRot(), pEntity.getXRot());
            float r2 = (float) (0.3f * Math.cos(degree * 6 * Mth.DEG_TO_RAD)) - 0.2f;
            this.model.scaleModel(r * (1 + r2));
            //实现半透明渲染
            Minecraft minecraft = Minecraft.getInstance();
            // 标记：实体是否处于"发光且隐身"状态（如玩家隐身但持发光物品）
            boolean flag = minecraft.shouldEntityAppearGlowing(pEntity) && pEntity.isInvisible();
            VertexConsumer vertexconsumer; // 顶点数据消费者，用于向缓冲区写入渲染数据
            // 渲染条件：实体非隐身 或 处于"发光且隐身"状态（保证发光隐身时仍能看到外层轮廓）
            if (!pEntity.isInvisible() || flag) {
                // 根据渲染状态选择对应的渲染类型
                if (flag) {
                    // 发光隐身状态：使用轮廓渲染类型（仅绘制外层轮廓）
                    vertexconsumer = pBuffer.getBuffer(RenderType.outline(this.getTextureLocation(pEntity)));
                } else {
                    // 正常状态：使用半透明实体渲染类型（贴合史莱姆外层果冻的半透明质感）
                    vertexconsumer = pBuffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(pEntity)));
                }
            } else vertexconsumer = pBuffer.getBuffer(this.model.renderType(this.getTextureLocation(pEntity)));
            float apl = 1.0f - 0.05f * (pEntity.getAnimationProgress(pPartialTicks) - 20);
            if (apl > 1) apl = 1.0f;
            this.model.renderToBuffer(pPoseStack, vertexconsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, apl);
            pPoseStack.popPose();
        }

        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
    }

    /**
     * 获取凋灵头颅对应的方块光照等级（用于渲染时的光照计算）
     * 凋灵头颅作为特殊投射物，强制返回最高光照等级15，确保在任何场景下都清晰可见
     * @param pEntity 凋灵头颅实体实例
     * @param pPos 凋灵头颅所在的方块坐标
     * @return 固定返回15（最高光照等级，无明暗衰减）
     */
    protected int getBlockLightLevel(HatredFireHitBoxEntity pEntity, BlockPos pPos) {
        return 15;
    }
   public ResourceLocation getTextureLocation(HatredFireHitBoxEntity pEntity) {
        return TEXTURE_LOCATION;
    }
}
