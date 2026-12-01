package com.renyigesai.immortalers_delight.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.renyigesai.immortalers_delight.client.model.entity.SnifferSaddleModel;
import com.renyigesai.immortalers_delight.client.model.entity.SnifferSaddleUpgradedModel;
import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage;
import com.renyigesai.immortalers_delight.item.SnifferSaddleItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SnifferModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

public class SnifferSaddleLayer extends RenderLayer<Sniffer, SnifferModel<Sniffer>> {
    private static final ResourceLocation SADDLE_TEXTURE = new ResourceLocation("immortalers_delight", "textures/entity/sniffer_saddle.png");
    
    private final SnifferSaddleModel<Sniffer> saddleModel;
    private final SnifferSaddleUpgradedModel<Sniffer> upgradedModel;

    public SnifferSaddleLayer(RenderLayerParent<Sniffer, SnifferModel<Sniffer>> parent, 
                             SnifferSaddleModel<Sniffer> saddleModel, SnifferSaddleUpgradedModel<Sniffer> upgradedModel) {
        super(parent);
        this.saddleModel = saddleModel;
        this.upgradedModel = upgradedModel;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Sniffer sniffer, 
                      float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        // 检查嗅探兽是否装备了鞍
        if (SnifferSaddleItem.hasSaddle(sniffer)) {
            poseStack.pushPose();
            // 策划要求：整个鞍具放大1.2倍
            poseStack.scale(1.2F, 1.2F, 1.2F);
            
            boolean upgraded = SnifferSaddleStorage.hasWorkstation(sniffer);
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(SADDLE_TEXTURE));
            EntityModel<Sniffer> model = upgraded ? upgradedModel : saddleModel;
            model.prepareMobModel(sniffer, limbSwing, limbSwingAmount, partialTick);
            this.getParentModel().copyPropertiesTo(model);
            model.setupAnim(sniffer, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            
            poseStack.popPose();
        }
    }
}
