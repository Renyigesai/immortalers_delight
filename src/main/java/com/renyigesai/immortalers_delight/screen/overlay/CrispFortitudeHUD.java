package com.renyigesai.immortalers_delight.screen.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.potion.BaseMobEffect;
import com.renyigesai.immortalers_delight.potion.CrispFortitudeMobEffect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

@OnlyIn(Dist.CLIENT)
public class CrispFortitudeHUD implements IGuiOverlay {
    // 定义一个静态常量 hud，用于存储 Hud 的单例对象
    private static final CrispFortitudeHUD hud = new CrispFortitudeHUD();
    // 定义一个 ResourceLocation 对象，用于存储 HUD 纹理的路径
    private final ResourceLocation HUD = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/gui/icons/crisp_fortitude.png");
    //缓存从玩家能力那获取的数据值


    public CrispFortitudeHUD() {
    }
    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {

        Player player = gui.getMinecraft().player;
        if (player == null) {
            return;
        }

        MobEffectInstance effectInstance = player.getEffect(ImmortalersDelightMobEffect.CRISP_FORTITUDE.get());
        if (effectInstance != null && effectInstance.getEffect() instanceof BaseMobEffect effect) {
            //拿生效等级
            int lv = effect.getTruthUsingAmplifier(effectInstance.getAmplifier());
            //计算叠层上限
            int maxCharge = CrispFortitudeMobEffect.getMaxCharges(lv);
            //计算透明度
            if (maxCharge > 0) {
                int charge = CrispFortitudeMobEffect.getEntitiesHurt().getOrDefault(player.getUUID(), (byte) 0);
                float opacity = (float) charge / maxCharge;
                if (opacity > 0.05 && opacity <= 1) {
                    this.renderTextureOverlay(guiGraphics, HUD, opacity, screenWidth, screenHeight);
                }
            }

        }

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
    public static CrispFortitudeHUD getInstance() {
        return hud;
    }

}
