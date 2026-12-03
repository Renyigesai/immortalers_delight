package com.renyigesai.immortalers_delight.client.model;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.entities.living.EphemoceraEntity;
import com.renyigesai.immortalers_delight.entities.living.SoulfugueEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SoulfugueModel<T extends SoulfugueEntity> extends HierarchicalModel<T> {
    // This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(ImmortalersDelightMod.MODID, "soul_fugue"), "main");
    private final ModelPart bodyPart_2;
    private final ModelPart bodyPart_1;
    private final ModelPart bodyPart_0;
    private final ModelPart head;
    private final ModelPart ear_right;
    private final ModelPart trail;   //right
    private final ModelPart segment_base;
    private final ModelPart segment_mid;
    private final ModelPart segment_end;
    private final ModelPart ear_left;
    private final ModelPart trail2;  //left
    private final ModelPart segment_base2;
    private final ModelPart segment_mid2;
    private final ModelPart segment_end2;
    private final ModelPart tusk_1;  //left
    private final ModelPart tusk_2;  //right
    private final ModelPart bodyPart_3;
    private final ModelPart bodyPart_4;
    private final ModelPart bodyPart_5;
    private final ModelPart bodyPart_6;
    private final ModelPart tail_1;  //right
    private final ModelPart tail_2;  //left
    // 身体部分和层的数组，用于简化动画处理（适配蠹虫的动画）
    private final ModelPart[] bodyParts = new ModelPart[7];

    public SoulfugueModel(ModelPart root) {
        this.bodyPart_2 = root.getChild("bodyPart_2");
        this.bodyPart_1 = this.bodyPart_2.getChild("bodyPart_1");
        this.bodyPart_0 = this.bodyPart_1.getChild("bodyPart_0");
        this.head = this.bodyPart_0.getChild("head");
        this.ear_right = this.head.getChild("ear_right");
        this.trail = this.ear_right.getChild("trail");
        this.segment_base = this.trail.getChild("segment_base");
        this.segment_mid = this.segment_base.getChild("segment_mid");
        this.segment_end = this.segment_mid.getChild("segment_end");
        this.ear_left = this.head.getChild("ear_left");
        this.trail2 = this.ear_left.getChild("trail2");
        this.segment_base2 = this.trail2.getChild("segment_base2");
        this.segment_mid2 = this.segment_base2.getChild("segment_mid2");
        this.segment_end2 = this.segment_mid2.getChild("segment_end2");
        this.tusk_1 = this.head.getChild("tusk_1");
        this.tusk_2 = this.head.getChild("tusk_2");
        this.bodyPart_3 = this.bodyPart_2.getChild("bodyPart_3");
        this.bodyPart_4 = this.bodyPart_3.getChild("bodyPart_4");
        this.bodyPart_5 = this.bodyPart_4.getChild("bodyPart_5");
        this.bodyPart_6 = this.bodyPart_5.getChild("bodyPart_6");
        this.tail_1 = this.bodyPart_6.getChild("tail_1");
        this.tail_2 = this.bodyPart_6.getChild("tail_2");

        // 初始化数组，建立与蠹虫模型的对应关系
        bodyParts[0] = bodyPart_0;
        bodyParts[1] = bodyPart_1;
        bodyParts[2] = bodyPart_2;
        bodyParts[3] = bodyPart_3;
        bodyParts[4] = bodyPart_4;
        bodyParts[5] = bodyPart_5;
        bodyParts[6] = bodyPart_6;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bodyPart_2 = partdefinition.addOrReplaceChild("bodyPart_2", CubeListBuilder.create().texOffs(96, 13).addBox(4.0F, 1.0F, 4.0F, -8.0F, -5.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(30, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(22, 0).addBox(3.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(104, 84).addBox(7.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(128, 84).addBox(-2.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(42, 0).addBox(-7.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition bodyPart_1 = bodyPart_2.addOrReplaceChild("bodyPart_1", CubeListBuilder.create().texOffs(96, 26).addBox(4.0F, 1.0F, 4.0F, -8.0F, -5.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(30, 9).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(22, 9).addBox(3.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(104, 76).addBox(7.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(128, 76).addBox(-2.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(42, 9).addBox(-7.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -7.0F));

        PartDefinition bodyPart_0 = bodyPart_1.addOrReplaceChild("bodyPart_0", CubeListBuilder.create().texOffs(96, 39).addBox(4.0F, 1.0F, 4.0F, -8.0F, -5.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(30, 18).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(22, 18).addBox(3.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(104, 68).addBox(7.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(128, 68).addBox(-2.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(42, 18).addBox(-7.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -7.0F));

        PartDefinition head = bodyPart_0.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, -8.0F));

        PartDefinition ear_right = head.addOrReplaceChild("ear_right", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.5F, -9.0F, 4.5F, 0.0F, 0.0F, -1.5708F));

        PartDefinition trail = ear_right.addOrReplaceChild("trail", CubeListBuilder.create().texOffs(10, 73).addBox(1.0F, 0.0F, 0.5F, -3.0F, -5.0F, -1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 73).addBox(-1.5F, -7.0F, 0.0F, 2.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5F, 0.5F, 0.5F));

        PartDefinition segment_base = trail.addOrReplaceChild("segment_base", CubeListBuilder.create().texOffs(-5, 68).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -7.0F, 0.0F));

        PartDefinition segment_mid = segment_base.addOrReplaceChild("segment_mid", CubeListBuilder.create().texOffs(-5, 63).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 5.0F));

        PartDefinition segment_end = segment_mid.addOrReplaceChild("segment_end", CubeListBuilder.create().texOffs(-5, 58).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 5.0F));

        PartDefinition ear_left = head.addOrReplaceChild("ear_left", CubeListBuilder.create(), PartPose.offsetAndRotation(3.5F, -9.0F, 4.5F, 0.0F, 0.0F, 1.5708F));

        PartDefinition trail2 = ear_left.addOrReplaceChild("trail2", CubeListBuilder.create().texOffs(10, 67).mirror().addBox(2.0F, -0.5F, 0.5F, -3.0F, -5.0F, -1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(8, 73).mirror().addBox(-0.5F, -7.0F, 0.0F, 2.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-0.5F, 0.5F, 0.5F));

        PartDefinition segment_base2 = trail2.addOrReplaceChild("segment_base2", CubeListBuilder.create().texOffs(5, 68).mirror().addBox(-0.5F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, -7.0F, 0.0F));

        PartDefinition segment_mid2 = segment_base2.addOrReplaceChild("segment_mid2", CubeListBuilder.create().texOffs(5, 63).mirror().addBox(-0.5F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 5.0F));

        PartDefinition segment_end2 = segment_mid2.addOrReplaceChild("segment_end2", CubeListBuilder.create().texOffs(5, 58).mirror().addBox(-0.5F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 5.0F));

        PartDefinition tusk_1 = head.addOrReplaceChild("tusk_1", CubeListBuilder.create().texOffs(17, 57).addBox(0.5F, 11.5F, 1.5F, -1.0F, -13.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(18, 29).addBox(0.0F, -1.0F, -6.0F, 0.0F, 12.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, -9.0F, 5.0F));

        PartDefinition tusk_2 = head.addOrReplaceChild("tusk_2", CubeListBuilder.create().texOffs(17, 57).addBox(0.5F, 11.5F, 1.5F, -1.0F, -13.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(18, 29).addBox(0.0F, -1.0F, -6.0F, 0.0F, 12.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -9.0F, 5.0F));

        PartDefinition bodyPart_3 = bodyPart_2.addOrReplaceChild("bodyPart_3", CubeListBuilder.create().texOffs(128, 13).addBox(4.0F, 1.0F, 4.0F, -8.0F, -5.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(2, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(-6, 0).addBox(3.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(104, 92).addBox(7.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(128, 92).addBox(-2.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(14, 0).addBox(-7.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 7.0F));

        PartDefinition bodyPart_4 = bodyPart_3.addOrReplaceChild("bodyPart_4", CubeListBuilder.create().texOffs(128, 26).addBox(4.0F, 1.0F, 4.0F, -8.0F, -5.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(2, 9).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(-6, 9).addBox(3.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(104, 100).addBox(7.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(128, 100).addBox(-2.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(14, 9).addBox(-7.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 7.0F));

        PartDefinition bodyPart_5 = bodyPart_4.addOrReplaceChild("bodyPart_5", CubeListBuilder.create().texOffs(128, 39).addBox(4.0F, 1.0F, 4.0F, -8.0F, -5.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(2, 18).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(-6, 18).addBox(3.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(104, 108).addBox(7.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(128, 108).addBox(-2.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(14, 18).addBox(-7.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 7.0F));

        PartDefinition bodyPart_6 = bodyPart_5.addOrReplaceChild("bodyPart_6", CubeListBuilder.create().texOffs(128, 52).addBox(4.0F, 1.0F, 4.0F, -8.0F, -5.0F, -8.0F, new CubeDeformation(0.0F))
                .texOffs(2, 27).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(-6, 27).addBox(3.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(104, 116).addBox(7.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(128, 116).addBox(-2.5F, 0.5F, 3.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(14, 27).addBox(-7.0F, 0.0F, -3.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 7.0F));

        PartDefinition tail_1 = bodyPart_6.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(66, 64).addBox(1.5F, 0.5F, 6.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F))
                .texOffs(35, 58).addBox(-3.0F, 0.0F, 0.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -1.0F, 3.0F));

        PartDefinition tail_2 = bodyPart_6.addOrReplaceChild("tail_2", CubeListBuilder.create().texOffs(27, 58).addBox(-3.0F, 0.0F, 0.0F, 4.0F, 0.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(40, 64).addBox(1.5F, 0.5F, 6.5F, -5.0F, -1.0F, -7.0F, new CubeDeformation(0.05F)), PartPose.offset(4.0F, -1.0F, 3.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }


    public @NotNull ModelPart root() {
        return this.bodyPart_2;
    }

    /**
     * Sets this entity's model rotation angles
     */
    public void setupAnim(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
//        this.root().y = -4f;
        float f = ((float)pEntity.getUniqueFlapTickOffset() + pAgeInTicks) * 7.448451F * ((float)Math.PI / 180F);
        float f1 = 16.0F;
        float time = pAgeInTicks / 10;
        // 循环处理每个身体部分
        for (int i = 0; i < bodyParts.length; ++i) {
            // 计算身体部分的 y 轴旋转角度（与蠹虫模型相同）
            bodyParts[i].yRot = Mth.cos(time * 0.9F + i * 0.15F * (float) Math.PI) * (float) Math.PI * 0.05F * (1 + Math.abs(i - 2));
            // 计算身体部分的 x 轴偏移量（与蠹虫模型相同）
            bodyParts[i].x = Mth.sin(time * 0.9F + i * 0.15F * (float) Math.PI) * (float) Math.PI * 0.2F * Math.abs(i - 2);
        }

        this.trail2.zRot = Mth.cos(f) * f1 * ((float)Math.PI / 180F);
        this.segment_mid2.xRot = Mth.cos(f) * f1 * ((float)Math.PI / 180F);
        this.trail.zRot = -this.trail2.zRot;
        this.segment_mid.xRot = -this.segment_mid2.xRot;
        this.bodyPart_3.xRot = -(5.0F + Mth.cos(f * 2.0F) * 5.0F) * ((float)Math.PI / 180F);
        this.bodyPart_5.xRot = -(5.0F + Mth.cos(f * 2.0F) * 5.0F) * ((float)Math.PI / 180F);
    }

//    @Override
//    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
//
//    }

//    @Override
//    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
//        bodyPart_2.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
//    }

//    private static final String TAIL_BASE = "tail_base";
//    private static final String TAIL_TIP = "tail_tip";
//    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "ephemocera"), "main");



//    private final ModelPart root;
//    private final ModelPart leftWingBase;
//    private final ModelPart leftWingTip;
//    private final ModelPart rightWingBase;
//    private final ModelPart rightWingTip;
//    private final ModelPart tailBase;
//    private final ModelPart tailTip;
//
//    public SoulfugueModel(ModelPart pRoot) {
//        this.root = pRoot;
//        ModelPart modelpart = pRoot.getChild("body");
//        this.tailBase = modelpart.getChild("tail_base");
//        this.tailTip = this.tailBase.getChild("tail_tip");
//        this.leftWingBase = modelpart.getChild("left_wing_base");
//        this.leftWingTip = this.leftWingBase.getChild("left_wing_tip");
//        this.rightWingBase = modelpart.getChild("right_wing_base");
//        this.rightWingTip = this.rightWingBase.getChild("right_wing_tip");
//    }
//
//    public static LayerDefinition createBodyLayer() {
//        MeshDefinition meshdefinition = new MeshDefinition();
//        PartDefinition partdefinition = meshdefinition.getRoot();
//        PartDefinition partdefinition1 = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 8).addBox(-3.0F, -2.0F, -8.0F, 5.0F, 3.0F, 9.0F), PartPose.rotation(-0.1F, 0.0F, 0.0F));
//        PartDefinition partdefinition2 = partdefinition1.addOrReplaceChild("tail_base", CubeListBuilder.create().texOffs(3, 20).addBox(-2.0F, 0.0F, 0.0F, 3.0F, 2.0F, 6.0F), PartPose.offset(0.0F, -2.0F, 1.0F));
//        partdefinition2.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(4, 29).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 0.5F, 6.0F));
//        PartDefinition partdefinition3 = partdefinition1.addOrReplaceChild("left_wing_base", CubeListBuilder.create().texOffs(23, 12).addBox(0.0F, 0.0F, 0.0F, 6.0F, 2.0F, 9.0F), PartPose.offsetAndRotation(2.0F, -2.0F, -8.0F, 0.0F, 0.0F, 0.1F));
//        partdefinition3.addOrReplaceChild("left_wing_tip", CubeListBuilder.create().texOffs(16, 24).addBox(0.0F, 0.0F, 0.0F, 13.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1F));
//        PartDefinition partdefinition4 = partdefinition1.addOrReplaceChild("right_wing_base", CubeListBuilder.create().texOffs(23, 12).mirror().addBox(-6.0F, 0.0F, 0.0F, 6.0F, 2.0F, 9.0F), PartPose.offsetAndRotation(-3.0F, -2.0F, -8.0F, 0.0F, 0.0F, -0.1F));
//        partdefinition4.addOrReplaceChild("right_wing_tip", CubeListBuilder.create().texOffs(16, 24).mirror().addBox(-13.0F, 0.0F, 0.0F, 13.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1F));
//        partdefinition1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -2.0F, -5.0F, 7.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -7.0F, 0.2F, 0.0F, 0.0F));
//        return LayerDefinition.create(meshdefinition, 64, 64);
//    }
//
}