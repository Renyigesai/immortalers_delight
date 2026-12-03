package com.renyigesai.immortalers_delight.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.client.model.projectile.ModSkullModel;
import com.renyigesai.immortalers_delight.client.renderer.ModRenderTypes;
import com.renyigesai.immortalers_delight.entities.projectile.SoulFireBombEntity;
import com.renyigesai.immortalers_delight.entities.projectile.SoulFireballEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;


public class SoulFireBombRenderer extends EntityRenderer<SoulFireBombEntity> {
    public static final ModelLayerLocation MODEL_LOCATION = new ModelLayerLocation(new ResourceLocation(ImmortalersDelightMod.MODID, "soul_fire_bomb"), "main");
    private static final ResourceLocation LOCATION = new ResourceLocation(ImmortalersDelightMod.MODID,"textures/entity/projectile/soul_fire_bomb.png");

    // 凋灵头颅的模型实例，基于SkullModel（骷髅头模型）实现
    private final ModSkullModel model;
    public SoulFireBombRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.model = new ModSkullModel(pContext.bakeLayer(MODEL_LOCATION));
    }

    @Override
    public void render(SoulFireBombEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {

        // 1. 保存当前矩阵堆栈状态（入栈），避免影响后续其他实体的渲染
        pPoseStack.pushPose();
//
//
//        BlockPos blockpos = pEntity.getBeamTarget();
//        if (blockpos != null) {
//            float f3 = (float)blockpos.getX() + 0.5F;
//            float f4 = (float)blockpos.getY() + 0.5F;
//            float f5 = (float)blockpos.getZ() + 0.5F;
//            float f6 = (float)((double)f3 - pEntity.getX());
//            float f7 = (float)((double)f4 - pEntity.getY());
//            float f8 = (float)((double)f5 - pEntity.getZ());
//
//            pPoseStack.pushPose();
//            pPoseStack.translate(f6, f7, f8);
//
//            //渲染光束起点模型
//            float boomRot = ((float)pEntity.tickCount + pPartialTicks) * 4.0F; // 可自定义自转速度
//            this.model.setupAnim(boomRot, 0,0);
//            VertexConsumer boomVertexConsumer = pBuffer.getBuffer(ModRenderTypes.UNLIT_TRANSLUCENT.apply(LOCATION));
//            this.model.renderToBuffer(pPoseStack, boomVertexConsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
//            pPoseStack.popPose();
//
//        }



        //射出后，渲染本体与单个火焰拖尾
        if (pEntity.tickCount > pEntity.getLaunchTick()) {

            // 2. 对模型进行缩放变换：X轴和Y轴翻转（-1.0F），Z轴保持不变，修正模型的朝向
            pPoseStack.scale(-1.0F, -1.0F, 1.0F);

            // 3. 计算偏航角（水平旋转）的平滑插值，基于部分游戏刻，实现旋转动作的平滑过渡
            float f = Mth.rotLerp(pPartialTicks, pEntity.yRotO, pEntity.getYRot());
            // 4. 计算俯仰角（垂直旋转）的平滑插值，实现上下摆动的平滑过渡
            float f1 = Mth.lerp(pPartialTicks, pEntity.xRotO, pEntity.getXRot());

            // 5. 获取顶点消费者：根据当前实体的纹理，绑定对应的渲染类型，从多缓冲区中获取可用的顶点缓冲区
            VertexConsumer vertexconsumer = pBuffer.getBuffer(this.model.renderType(this.getTextureLocation(pEntity)));

            // 6. 初始化模型姿态：设置模型的旋转参数（无额外摆动，传入计算后的偏航角和俯仰角）
            this.model.setupAnim(0.0F, f, f1);

            // 7. 将模型渲染到顶点缓冲区：提交模型的顶点数据、颜色、光照等信息
            //    - pPoseStack：当前的矩阵堆栈（包含缩放、旋转变换）
            //    - vertexconsumer：顶点消费者，用于写入渲染数据
            //    - pPackedLight：打包光照值，控制模型的明暗
            //    - OverlayTexture.NO_OVERLAY：无叠加纹理（禁用受伤、发光等叠加效果）
            //    - 后续四个1.0F：RGBA颜色值（纯白，不修改模型纹理颜色）
            this.model.renderToBuffer(pPoseStack, vertexconsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

            //渲染一个方块模型
            pPoseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pPartialTicks, pEntity.yRotO, pEntity.getYRot()) - 90.0F));
            pPoseStack.mulPose(Axis.ZP.rotationDegrees(-Mth.lerp(pPartialTicks, pEntity.xRotO, pEntity.getXRot()) - 90.0F));
//            pPoseStack.mulPose(Axis.XP.rotationDegrees(180));
            pPoseStack.translate(-0.25D, 0.5D, -0.5D);
            pPoseStack.scale(1.01F, 1.01F, 1.01F);

            BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderer();
            BlockState state = Blocks.SOUL_FIRE.defaultBlockState();
            blockRenderDispatcher.renderSingleBlock(state,pPoseStack,pBuffer,pPackedLight,OverlayTexture.NO_OVERLAY);
        } else {
            //射出前，渲染六面大火球
            BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
            renderSoulFireball(pPoseStack, pBuffer, blockRenderer, pPackedLight);
        }

        // 8. 恢复之前保存的矩阵堆栈状态（出栈），完成当前实体的渲染，不影响后续渲染
        pPoseStack.popPose();

        super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
    }

    /**
     * 创建凋灵头颅的模型层定义（用于模型烘焙）
     * 定义模型的网格结构、UV坐标映射、部件位置等，是渲染模型的基础数据
     * @return 凋灵头颅的模型层定义，包含完整的网格信息
     */
    public static LayerDefinition createSkullLayer() {
        // 1. 创建网格定义实例，作为模型的根容器
        MeshDefinition meshdefinition = new MeshDefinition();
        // 2. 获取模型根部件定义，所有模型部件都依附于根部件
        PartDefinition partdefinition = meshdefinition.getRoot();
        // 3. 向根部件添加/替换"head"（头部）部件
        //    - CubeListBuilder.create()：创建立方体列表构建器，定义模型的立方体形状
        //    - texOffs(0, 35)：设置该立方体的UV坐标起始点（对应纹理图的X=0，Y=35）
        //    - addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)：定义立方体的尺寸和位置
        //      前三个参数：立方体的起始坐标（相对部件原点）
        //      后三个参数：立方体的长宽高（X=8F，Y=8F，Z=8F，对应一个正方体头颅）
        //    - PartPose.ZERO：设置部件的姿态（无旋转、无平移、无缩放，默认原点姿态）
        partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 20).addBox(-8.0F, -12.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.ZERO);
        // 4. 创建模型层定义，指定网格定义、纹理宽度64、纹理高度64（对应原版凋灵纹理的尺寸）
        return LayerDefinition.create(meshdefinition, 64, 64);
    }
    private void renderSoulFireball(
            PoseStack poseStack,
            MultiBufferSource buffer,
            BlockRenderDispatcher blockRenderer,
            int packedLight
    ) {
        BlockState soulFire = Blocks.SOUL_FIRE.defaultBlockState();

        // 如果想调整整个火球相对于实体的位置，可以在这里加一次 translate
         poseStack.translate(-0.5D, -0.5D, -0.5D);

        for (Direction direction : Direction.values()) {
            poseStack.pushPose();

            // 把旋转中心移动到方块中心，避免旋转时火焰整体偏离位置
            poseStack.translate(0.5D, 0.5D, 0.5D);

            // 可选：让每个火焰沿自身方向向外偏移一点，形成更明显的火球轮廓
            double offset = 0.6D;
            poseStack.translate(
                    direction.getStepX() * offset,
                    direction.getStepY() * offset,
                    direction.getStepZ() * offset
            );
            // 将默认朝上的火焰旋转到目标方向
            rotateSoulFireToDirection(poseStack, direction);

            // 恢复方块模型原本的本地坐标原点
            poseStack.translate(-0.5D, -0.5D, -0.5D);


            // 防止多个面重叠产生深度冲突
            poseStack.scale(0.99F, 0.99F, 0.99F);

            blockRenderer.renderSingleBlock(
                    soulFire,
                    poseStack,
                    buffer,
                    packedLight,
                    OverlayTexture.NO_OVERLAY
            );

            poseStack.popPose();
        }
    }
    private void rotateSoulFireToDirection(PoseStack poseStack, Direction direction) {
        switch (direction) {
            case UP -> {
                // 默认就是朝上，不需要旋转
            }
            case DOWN -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            case NORTH -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case SOUTH -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            case WEST -> poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            case EAST -> poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
        }
    }

    protected int getBlockLightLevel(SoulFireBombEntity pEntity, BlockPos pPos) {
        return 15;
    }
    @Override
    public @NotNull ResourceLocation getTextureLocation(SoulFireBombEntity pEntity) {
        return LOCATION;
    }
}
