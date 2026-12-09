package com.renyigesai.immortalers_delight.screen.overlay.next_eat_hud;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BulkEatHudRenderer {

    private static final int WHITE = 0xFFFFFF;
    private static final int WARN = 0xFFC94D;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        BulkEatHudState.refresh();
    }

    private static final ResourceLocation HUD_MOCHA = new ResourceLocation(ImmortalersDelightMod.MODID, "textures/item/mocha_aoba.png");
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        BulkEatHudState.Snapshot snap = BulkEatHudState.snapshot();

        float alpha = BulkEatHudState.advanceFade(snap.visible());
        if (alpha <= 0.01f) return;

        GuiGraphics gui = event.getGuiGraphics();
        Font font = mc.font;

        MutableComponent text = snap.capped()
                ? Component.translatable("hud.immortalers_delight.bulk_eat.capped",
                snap.consumeCount(), snap.stackCount())
                : Component.translatable("hud.immortalers_delight.bulk_eat",
                snap.consumeCount());

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        int textW = font.width(text);
        int x = (width - textW) / 2;
        // 准星下方：避开上方物品名与下方快捷栏
        int y = height / 2 + 18;

        int argb = withAlpha(snap.capped() ? WARN : WHITE, alpha);

        gui.pose().pushPose();
        // 轻微缩放入场，避免突兀
        float scale = 0.95f + 0.05f * alpha;
        gui.pose().translate(x + textW / 2f, y, 0);
        gui.pose().scale(scale, scale, 1f);
        gui.pose().translate(-(x + textW / 2f), -y, 0);

        //计算坐标与尺寸
        int totalWidth = 16;
        int totalHeight = 16;
        gui.blit(HUD_MOCHA, x, y, 0, 0, totalWidth, totalHeight, totalWidth, totalHeight);
//        gui.drawString(font, text, x, y, argb, true);
        gui.pose().popPose();
    }

    /** drawString 的 color 是 ARGB，alpha 要自己拼进去 */
    private static int withAlpha(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    private BulkEatHudRenderer() {}
}
