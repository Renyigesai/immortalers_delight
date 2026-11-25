package com.renyigesai.immortalers_delight.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.client.model.FireMonolithEntityModel;
import com.renyigesai.immortalers_delight.client.renderer.ModRenderTypes;
import com.renyigesai.immortalers_delight.entities.living.FireMonolithEntity;
import com.renyigesai.immortalers_delight.entities.living.SoulInfuserTargetEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class FireMonolithRenderer extends EntityRenderer<FireMonolithEntity> {
    private final FireMonolithEntityModel<FireMonolithEntity> model;
    private static final ResourceLocation TEXTURE_0 = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/entity/fire_monolith/shadow_of_revenant_0.png");
    private static final ResourceLocation TEXTURE_1 = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/entity/fire_monolith/shadow_of_revenant_1.png");
    private static final ResourceLocation TEXTURE_SOUL_0 = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/entity/fire_monolith/shadow_of_soul_0.png");
    private static final ResourceLocation TEXTURE_SOUL_1 = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/entity/fire_monolith/shadow_of_soul_1.png");

    public static final ResourceLocation BEAM_OUTSIDE_LOCATION = new ResourceLocation(ImmortalersDelightMod.MODID,"textures/entity/beam/shadow_of_soul_beam.png");
    private static final RenderType BEAM = ModRenderTypes.UNLIT_TRANSLUCENT_NO_CULL.apply(BEAM_OUTSIDE_LOCATION);
    public ItemStack stack0;
    public ItemStack stack1;
    public ItemStack stack2;
    public ItemStack stack3;

    public FireMonolithRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.model = new FireMonolithEntityModel<>(pContext.bakeLayer(FireMonolithEntityModel.LAYER_LOCATION));
        this.stack0 = new ItemStack(ImmortalersDelightItems.HATRED_FIRE_GREATSWORD.get());
        this.stack1 = new ItemStack(ImmortalersDelightItems.HATRED_FIRE_ESTOC.get());
        this.stack2 = new ItemStack(ImmortalersDelightItems.HATRED_FIRE_DUAL_TIPPED_SPEAR.get());
        this.stack3 = new ItemStack(ImmortalersDelightItems.SOUL_SWORD.get());
    }

    @Override
    public void render(FireMonolithEntity pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        // 计算偏航角（水平旋转）的平滑插值
        float f = Mth.rotLerp(pPartialTick, pEntity.yRotO, pEntity.getYRot());
        // 计算俯仰角（垂直旋转）的平滑插值
        float f1 = Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot());

        pPoseStack.pushPose();
        pPoseStack.scale(-1, -1, 1);
        pPoseStack.translate(0.0D, -1.5D, 0.0D);

        this.model.setupAnim(pEntity, 0, 0.0F, pEntity.tickCount + pPartialTick, f, f1);
        VertexConsumer vertexconsumer = pBuffer.getBuffer(RenderType.entityTranslucentCull(this.getTextureLocation(pEntity)));
        this.model.renderToBuffer(pPoseStack, vertexconsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        //第一步：将铁剑放大两倍
        if (pEntity.getVariant() == FireMonolithEntity.LOST) pPoseStack.scale(2, 4, 4);
        else pPoseStack.scale(2, 2, 2);

        // 第二步：将PoseStack移动到base骨骼的位置（核心：复用骨骼动画的变换）
        this.model.translateToHead(pPoseStack);

        // 第三步：调整铁剑相对于base骨骼的偏移（根据需求微调）
        // 注意：此处的偏移是基于base骨骼的本地坐标系，无需再处理翻转
        if (pEntity.getVariant() == FireMonolithEntity.LOST) pPoseStack.translate(0.0f , -0.625F, 0.0f); // 可根据需要调整X/Y/Z偏移
        else pPoseStack.translate(0.0f , -0.25F, 0.0f); // 可根据需要调整X/Y/Z偏移
        // 可选：调整铁剑的旋转角度（比如让剑垂直/水平）
        pPoseStack.mulPose(Axis.YP.rotationDegrees(90.0F)); // 示例：绕X轴旋转90度
        pPoseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
        //pPoseStack.scale(1.0F, 1.0F, 1.0F); // 铁剑的缩放（可根据需求调整）
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        ItemStack stack = this.getSword(pEntity);
        BakedModel bakedModel = itemRenderer.getModel(stack,pEntity.level(),null,0);
        itemRenderer.render(stack, ItemDisplayContext.FIXED,true,pPoseStack,pBuffer,pPackedLight, OverlayTexture.NO_OVERLAY,bakedModel);

        pPoseStack.popPose();
        //渲染外层光束模型
        BlockPos blockpos = new BlockPos(0,0,0);
        if (blockpos != null) {
            pPoseStack.pushPose();
            pPoseStack.translate(0.0D, pEntity.getEyeHeight(), 0.0D);
            float f3 = (float)blockpos.getX() + 0.5F;
            float f4 = (float)blockpos.getY() + 0.5F;
            float f5 = (float)blockpos.getZ() + 0.5F;
            float f6 = (float)((double)f3 - pEntity.getX());
            float f7 = (float)((double)f4 - pEntity.getEyeY());
            float f8 = (float)((double)f5 - pEntity.getZ());

            if (pEntity.isAlive()) {
                //渲染光束
                renderFocusedSoulBeam(f6, f7, f8, pPartialTick, pEntity.tickCount, pPoseStack, pBuffer);
//                renderFocusedSoulBeam(-f6, -f7, -f8, pPartialTick, pEntity.tickCount, pPoseStack, pBuffer);
            }
            pPoseStack.popPose();
        }

        super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
    }
    public ItemStack getSword(FireMonolithEntity pEntity) {
        if (pEntity.getVariant() == FireMonolithEntity.FURIOUS) return stack0;
        if (pEntity.getVariant() == FireMonolithEntity.OBSESSED) return stack1;
        if (pEntity.getVariant() == FireMonolithEntity.LOST) return stack2;
        return stack3;
    }

    /**
     * 仿守卫者风格的十字形激光束渲染。
     * @param pXOffset 终点相对起点的X偏移
     * @param pYOffset 终点相对起点的Y偏移
     * @param pZOffset 终点相对起点的Z偏移
     * @param pPartialTick 分帧插值
     * @param pTickCount 实体存活tick数（用于驱动动画）
     * @param pPoseStack 位姿栈
     * @param pBuffer 多缓冲源
     */
    private static void renderFocusedSoulBeam(float pXOffset, float pYOffset, float pZOffset,
                                              float pPartialTick, int pTickCount,
                                              PoseStack pPoseStack, MultiBufferSource pBuffer) {
        pPoseStack.pushPose();

        // ---- 1. 旋转对齐：把局部+Y轴旋转到指向目标的方向 ----
        Vec3 dir = new Vec3(pXOffset, pYOffset, pZOffset);
        float beamLength = (float) dir.length();
        // 防止除0 / 极短距离导致十字形挤成一团或法线计算NaN
        if (beamLength < 0.05F) {
            pPoseStack.popPose();
            return;
        }
        Vec3 normalizedDir = dir.normalize();
        float pitch = (float) Math.acos(normalizedDir.y);
        float yaw = (float) Math.atan2(normalizedDir.z, normalizedDir.x);
        pPoseStack.mulPose(Axis.YP.rotationDegrees((((float) Math.PI / 2F) - yaw) * (180F / (float) Math.PI)));
        pPoseStack.mulPose(Axis.XP.rotationDegrees(pitch * (180F / (float) Math.PI)));

        float f1 = (float) pTickCount + pPartialTick;
        float f2 = f1 * 0.125F % 1.0F; // 末端UV纵向滚动相位（配合贴图纹理重复）

        int red = 255;
        int green = 255;
        int blue = 255;

        float f7 = f1 * 0.05F * -1.5F; // 自转角速度，保留原版系数

        // ---- 3. 十字形内层（2片交叉面）----
        float innerRadius = 0.4F;
        float f19 = Mth.cos(f7 + (float) Math.PI) * innerRadius;
        float f20 = Mth.sin(f7 + (float) Math.PI) * innerRadius;
        float f21 = Mth.cos(f7 + 0.0F) * innerRadius;
        float f22 = Mth.sin(f7 + 0.0F) * innerRadius;
        float f23 = Mth.cos(f7 + ((float) Math.PI / 2F)) * innerRadius;
        float f24 = Mth.sin(f7 + ((float) Math.PI / 2F)) * innerRadius;
        float f25 = Mth.cos(f7 + ((float) Math.PI * 1.5F)) * innerRadius;
        float f26 = Mth.sin(f7 + ((float) Math.PI * 1.5F)) * innerRadius;

        // ---- 4. 外层护罩（4点，用于末端封口面）----
        float outerRadius = 1.0F;
        float f11 = Mth.cos(f7 + 2.3561945F) * outerRadius;
        float f12 = Mth.sin(f7 + 2.3561945F) * outerRadius;
        float f13 = Mth.cos(f7 + ((float) Math.PI / 4F)) * outerRadius;
        float f14 = Mth.sin(f7 + ((float) Math.PI / 4F)) * outerRadius;
        float f15 = Mth.cos(f7 + 3.926991F) * outerRadius;
        float f16 = Mth.sin(f7 + 3.926991F) * outerRadius;
        float f17 = Mth.cos(f7 + 5.4977875F) * outerRadius;
        float f18 = Mth.sin(f7 + 5.4977875F) * outerRadius;

        // ---- 5. UV纵向滚动（纹理沿光柱长度重复拉伸）----
        float uvScale = innerRadius / 0.2f; // 半径相对基准的缩放倍数
//        float uHalf = 0.4999F * uvScale; // 横向UV跨度跟着半径等比例缩放

        float vStart = (1.0f-f2) / 4;
        vStart += ((pTickCount / 3) % 4) * 0.25F;
        float vEnd = beamLength * 0.125F/ uvScale + vStart; // 纵向重复密度同样乘上uvScale
//        float vStart = -1.0F + f2;
//        float vEnd = beamLength * 2.5F + vStart;

        VertexConsumer vertexconsumer = pBuffer.getBuffer(BEAM);
        PoseStack.Pose posestack$pose = pPoseStack.last();
        Matrix4f matrix4f = posestack$pose.pose();
        Matrix3f matrix3f = posestack$pose.normal();

        // 面片A（左右两侧）
        vertex(vertexconsumer, matrix4f, matrix3f, f19, beamLength, f20, red, green, blue, 0.4999F, vEnd);
        vertex(vertexconsumer, matrix4f, matrix3f, f19, 0.0F, f20, red, green, blue, 0.4999F, vStart);
        vertex(vertexconsumer, matrix4f, matrix3f, f21, 0.0F, f22, red, green, blue, 0.0F, vStart);
        vertex(vertexconsumer, matrix4f, matrix3f, f21, beamLength, f22, red, green, blue, 0.0F, vEnd);

        // 面片B（前后两侧，与A垂直交叉）
        vertex(vertexconsumer, matrix4f, matrix3f, f23, beamLength, f24, red, green, blue, 0.4999F, vEnd);
        vertex(vertexconsumer, matrix4f, matrix3f, f23, 0.0F, f24, red, green, blue, 0.4999F, vStart);
        vertex(vertexconsumer, matrix4f, matrix3f, f25, 0.0F, f26, red, green, blue, 0.0F, vStart);
        vertex(vertexconsumer, matrix4f, matrix3f, f25, beamLength, f26, red, green, blue, 0.0F, vEnd);

        // 面片C（末端封口光斑，双帧闪烁动画）
        int i31 = (pTickCount) % 16;
        float frameHeight = 1.0F / 16;
        float f31 = i31 * frameHeight;

        vertex(vertexconsumer, matrix4f, matrix3f, f11, beamLength, f12, red, green, blue, 0.5F, f31 + frameHeight);
        vertex(vertexconsumer, matrix4f, matrix3f, f13, beamLength, f14, red, green, blue, 1.0F, f31 + frameHeight);
        vertex(vertexconsumer, matrix4f, matrix3f, f17, beamLength, f18, red, green, blue, 1.0F, f31);
        vertex(vertexconsumer, matrix4f, matrix3f, f15, beamLength, f16, red, green, blue, 0.5F, f31);
//        int i31 = (pTickCount / 3) % 16;
//        float frameHeight = 0.5F / 16; // 每帧高度 = 封口区占比(0.5) / 帧数(16)
//        float f31 = 0.5F + i31 * frameHeight; // 起点从0.5开始偏移
//
//        vertex(vertexconsumer, matrix4f, matrix3f, f11, beamLength, f12, red, green, blue, 0.5F, f31 + frameHeight);
//        vertex(vertexconsumer, matrix4f, matrix3f, f13, beamLength, f14, red, green, blue, 1.0F, f31 + frameHeight);
//        vertex(vertexconsumer, matrix4f, matrix3f, f17, beamLength, f18, red, green, blue, 1.0F, f31);
//        vertex(vertexconsumer, matrix4f, matrix3f, f15, beamLength, f16, red, green, blue, 0.5F, f31);
//        float du = 1.0f / 16;
//        int i31 = (pTickCount / 3) % 16;
//        float f31 = (float) i31 / 16;
//        vertex(vertexconsumer, matrix4f, matrix3f, f11, beamLength, f12, red, green, blue, 0.5F, f31 + 0.5F);
//        vertex(vertexconsumer, matrix4f, matrix3f, f13, beamLength, f14, red, green, blue, 1.0F, f31 + 0.5F);
//        vertex(vertexconsumer, matrix4f, matrix3f, f17, beamLength, f18, red, green, blue, 1.0F, f31);
//        vertex(vertexconsumer, matrix4f, matrix3f, f15, beamLength, f16, red, green, blue, 0.5F, f31);

        pPoseStack.popPose();
    }

    private static void vertex(VertexConsumer pConsumer, Matrix4f pPose, Matrix3f pNormal,
                               float pX, float pY, float pZ,
                               int pRed, int pGreen, int pBlue, float pU, float pV) {
        pConsumer.vertex(pPose, pX, pY, pZ)
                .color(pRed, pGreen, pBlue, 255)
                .uv(pU, pV)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(15728880) // LightTexture.FULL_BRIGHT，强制全亮不受环境光影响
                .normal(pNormal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }
    @Override
    public @NotNull ResourceLocation getTextureLocation(FireMonolithEntity pEntity) {
        if (pEntity.getVariant() == FireMonolithEntity.NORMAL) {
            return pEntity.tickCount % 16 < 8 ? TEXTURE_SOUL_1 : TEXTURE_SOUL_0;
        }
        return pEntity.tickCount % 16 < 8 ? TEXTURE_1 : TEXTURE_0;
    }

    @Override
    public boolean shouldRender(@NotNull FireMonolithEntity pLivingEntity, @NotNull Frustum pCamera, double pCamX, double pCamY, double pCamZ) {
        return super.shouldRender(pLivingEntity, pCamera, pCamX, pCamY, pCamZ) || pLivingEntity.getBeamTarget() != null;
    }
}
