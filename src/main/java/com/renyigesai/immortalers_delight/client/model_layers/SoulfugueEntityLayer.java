package com.renyigesai.immortalers_delight.client.model_layers;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.client.model.SoulfugueModel;
import com.renyigesai.immortalers_delight.client.renderer.ModRenderTypes;
import com.renyigesai.immortalers_delight.entities.living.SoulfugueEntity;
import net.minecraft.client.model.PhantomModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Phantom;

public class SoulfugueEntityLayer <T extends SoulfugueEntity> extends EyesLayer<T, SoulfugueModel<T>> {
    private static final ResourceLocation PHANTOM_LOCATION = new ResourceLocation(ImmortalersDelightMod.MODID,"textures/entity/soul_fugue_layer.png");
    private static final RenderType PHANTOM_EYES = ModRenderTypes.UNLIT_TRANSLUCENT.apply(PHANTOM_LOCATION);

    public SoulfugueEntityLayer(RenderLayerParent<T, SoulfugueModel<T>> p_117342_) {
        super(p_117342_);
    }

    public RenderType renderType() {
        return PHANTOM_EYES;
    }
}
