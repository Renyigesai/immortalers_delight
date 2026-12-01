package com.renyigesai.immortalers_delight.client.renderer.special_item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.item.weapon.WakimayaTantoItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class WakimayaTantoRender extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation MODEL = new ResourceLocation(ImmortalersDelightMod.MODID, "item/wakimaya_tanto_render");
    private static final ResourceLocation[] GLINT_FRAMES = new ResourceLocation[WakimayaTantoItem.CATCH_GLINT_TICKS];

    static {
        for (int frame = 0; frame < GLINT_FRAMES.length; frame++) {
            GLINT_FRAMES[frame] = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/particle/blade_light_" + frame + ".png");
        }
    }

    public WakimayaTantoRender(BlockEntityRenderDispatcher dispatcher, EntityModelSet models) {
        super(dispatcher, models);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffers, int light, int overlay) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getModelManager().getModel(MODEL);
        float partialTick = minecraft.getPartialTick();
        float release = WakimayaTantoItem.getReleaseProgress(stack, partialTick);
        float charge = WakimayaTantoItem.getVisualChargeProgress(stack, partialTick);
        boolean held = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;

        poseStack.pushPose();
        if (held || context == ItemDisplayContext.GUI) {
            poseStack.translate(0.5, 0.5, 0.5);
            if (release > 0f && release < WakimayaTantoItem.RELEASE_ANIMATION_END) {
                if (context.firstPerson()) {
                    applyReleaseAnimation(poseStack, release);
                }
            } else {
                applyChargeAnimation(poseStack, context, charge);
            }
            poseStack.translate(-0.5, -0.5, -0.5);
        }
        minecraft.getItemRenderer().renderModelLists(model, stack, light, overlay,
                poseStack, buffers.getBuffer(Sheets.translucentItemSheet()));
        if (held && charge >= 1f) {
            int frame = GLINT_FRAMES.length - WakimayaTantoItem.getCatchGlintTicks(stack);
            if (frame >= 0 && frame < GLINT_FRAMES.length) {
                renderBladeGlint(poseStack.last(), buffers, GLINT_FRAMES[frame]);
            }
        }
        poseStack.popPose();
    }

    private static void applyChargeAnimation(PoseStack poseStack, ItemDisplayContext context, float charge) {
        if (charge <= 0.5f) {
            return;
        }
        float progress = (charge - 0.5f) * 2f;
        float flight = smoothProgress(progress, 0.15f, 0.85f);
        float dip = smoothProgress(progress, 0f, 0.15f) - smoothProgress(progress, 0.85f, 1f);
        float arc = Mth.sin((float) Math.PI * flight);
        float y = 0.7f * arc * arc - 0.12f * dip;
        if (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            float offset = -0.2f * smoothProgress(progress, 0f, 1f);
            poseStack.translate(2f * offset, offset, 0);
        }
        poseStack.translate(0, y, 0);
        poseStack.mulPose(Axis.ZP.rotationDegrees(flight * (context == ItemDisplayContext.GUI ? 270f : 540f)));
    }

    private static float smoothProgress(float progress, float start, float end) {
        float t = Mth.clamp((progress - start) / (end - start), 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    private static void renderBladeGlint(PoseStack.Pose pose, MultiBufferSource buffers, ResourceLocation texture) {
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityTranslucentCull(texture));
        float min = 0.39f;
        float max = 0.77f;
        glintVertex(vertices, pose, min, min, 0.54f, 0, 1, 1);
        glintVertex(vertices, pose, max, min, 0.54f, 1, 1, 1);
        glintVertex(vertices, pose, max, max, 0.54f, 1, 0, 1);
        glintVertex(vertices, pose, min, max, 0.54f, 0, 0, 1);
        glintVertex(vertices, pose, max, min, 0.46f, 0, 1, -1);
        glintVertex(vertices, pose, min, min, 0.46f, 1, 1, -1);
        glintVertex(vertices, pose, min, max, 0.46f, 1, 0, -1);
        glintVertex(vertices, pose, max, max, 0.46f, 0, 0, -1);
    }

    private static void glintVertex(VertexConsumer vertices, PoseStack.Pose pose, float x, float y, float z,
                                    float u, float v, float normalZ) {
        vertices.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0, 0, normalZ).endVertex();
    }

    private static void applyReleaseAnimation(PoseStack poseStack, float progress) {
        float draw = Mth.clamp(progress / 0.25f, 0f, 1f);
        float windup = easeOut(progress, 0.25f, 0.35f);
        float sweep = easeOut(progress, 0.35f, 0.45f);
        float lift = (float) Math.sin(draw * Math.PI) * 0.5f;
        poseStack.translate(sweep * 0.5f, lift + windup - sweep * 2.5f, sweep * 0.5f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-360f * easeOut(progress, 0f, 0.25f) - 135f * sweep));
    }

    private static float easeOut(float progress, float start, float end) {
        float remaining = 1f - Mth.clamp((progress - start) / (end - start), 0f, 1f);
        return 1f - remaining * remaining * remaining;
    }
}
