package com.renyigesai.immortalers_delight.client.model;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class FireMonolithEntityModel<T extends Entity> extends EntityModel<T> {
    // This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "hatred_fire_column"), "main");
    private final ModelPart all;
    private final ModelPart head;

    public FireMonolithEntityModel(ModelPart root) {
        this.all = root.getChild("all");
        this.head = this.all.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition all = partdefinition.addOrReplaceChild("all", CubeListBuilder.create().texOffs(64, 64).addBox(8.0F, 8.0F, 8.0F, -16.0F, -48.0F, -16.0F, new CubeDeformation(0.0F))
                .texOffs(40, 90).addBox(5.0F, 7.0F, 5.0F, -10.0F, -16.0F, -10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition head = all.addOrReplaceChild("head", CubeListBuilder.create().texOffs(44, 64).addBox(-0.5F, -17.0F, -0.5F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.all.getAllParts().forEach(ModelPart::resetPose);
        //通过离散化90度旋转假冒动态贴图
        float f = ageInTicks % 8;//动画进度
        int i = (int) (f / 2);
        this.all.yRot = i * 90 * Mth.DEG_TO_RAD;
//        this.head.xRot = pPitch * ((float)Math.PI / 180F);
        this.head.yRot = netHeadYaw * ((float)Math.PI / 180F);

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        all.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public void translateToHead(PoseStack pPoseStack) {
        this.head.translateAndRotate(pPoseStack);
    }
}
