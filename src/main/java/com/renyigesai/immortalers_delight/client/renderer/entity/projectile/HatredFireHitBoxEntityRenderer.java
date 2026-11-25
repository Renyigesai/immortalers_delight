package com.renyigesai.immortalers_delight.client.renderer.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.client.model.projectile.ModSkullModel;
import com.renyigesai.immortalers_delight.entities.projectile.HatredFireHitBoxEntity;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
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
    private static final ResourceLocation LOCATION = new ResourceLocation(ImmortalersDelightMod.MODID,"textures/entity/custom/hatred_fire_warming.png");

    public HatredFireHitBoxEntityRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);

    }

    public void render(HatredFireHitBoxEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {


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
        return LOCATION;
    }
}
