package com.renyigesai.immortalers_delight.screen.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.capabilitiy.EffectOverlayPlayerCapability;
import com.renyigesai.immortalers_delight.capabilitiy.ImmortalersCapabilities;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.common.capabilities.Capability;

@OnlyIn(Dist.CLIENT)
public class InfernalForgingHUD implements IGuiOverlay {
    // 定义一个静态常量 hud，用于存储 Hud 的单例对象
    private static final InfernalForgingHUD hud = new InfernalForgingHUD();
    // 定义一个 ResourceLocation 对象，用于存储 HUD 纹理的路径
    private final ResourceLocation HUD = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/gui/icons/infernal_forging.png");
    //缓存从玩家能力那获取的数据值


    public InfernalForgingHUD() {
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {

        Player player = gui.getMinecraft().player;
        if (player == null) {
            return;
        }

        //获取能力，绘制hud
        Capability<EffectOverlayPlayerCapability> playerEffectOverlay = ImmortalersCapabilities.PLAYER_EFFECT_OVERLAY;
        gui.getMinecraft().player.getCapability(playerEffectOverlay).ifPresent((cap) -> {
            float f2 = cap.getInfernalForgingData();
            if (f2 > 0.05 && f2 <= 1) {
                this.renderTextureOverlay(guiGraphics, HUD, f2, screenWidth, screenHeight);
            }
        });

    }

    protected void renderTextureOverlay(GuiGraphics pGuiGraphics, ResourceLocation pShaderLocation, float pAlpha, int screenWidth, int screenHeight) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, pAlpha);
        pGuiGraphics.blit(pShaderLocation, 0, 0, -90, 0.0F, 0.0F, screenWidth,screenHeight, screenWidth, screenHeight);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
    // 提供一个静态方法用于获取 Hud 的单例对象
    public static InfernalForgingHUD getInstance() {
        return hud;
    }

}
