package com.renyigesai.immortalers_delight.client;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage;
import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage.Page;
import com.renyigesai.immortalers_delight.message.SnifferSaddleMenuMessage;
import com.renyigesai.immortalers_delight.network.ImmortalersNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID, value = Dist.CLIENT)
public final class SnifferSaddleScreens {
    private static final int TAB_WIDTH = 24;
    private static final int TAB_HEIGHT = 22;

    private SnifferSaddleScreens() {
    }

    @SubscribeEvent
    public static void openWorkstationInsteadOfInventory(ScreenEvent.Opening event) {
        Sniffer sniffer = workstationMount();
        if ((event.getNewScreen() instanceof InventoryScreen || event.getNewScreen() instanceof CreativeModeInventoryScreen)
                && sniffer != null) {
            event.setCanceled(true);
            ImmortalersNetwork.getChannel().sendToServer(new SnifferSaddleMenuMessage(sniffer.getId(), -1, Page.CRAFTING.ordinal()));
        }
    }

    @SubscribeEvent
    public static void addTabs(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        Page currentPage = null;
        for (Page page : Page.values()) {
            if (screen.getTitle().equals(page.title())) {
                currentPage = page;
                break;
            }
        }
        if (currentPage == null) {
            return;
        }

        boolean above = screen.getGuiTop() >= TAB_HEIGHT + 2;
        for (Page page : Page.values()) {
            int x = above ? (screen.width - TAB_WIDTH * Page.values().length) / 2 + TAB_WIDTH * page.ordinal()
                    : screen.getGuiLeft() + screen.getXSize() + 2;
            int y = above ? screen.getGuiTop() - TAB_HEIGHT - 2 : screen.getGuiTop() + TAB_HEIGHT * page.ordinal();
            Button.Builder builder = Button.builder(page.title(), button -> ImmortalersNetwork.getChannel()
                    .sendToServer(new SnifferSaddleMenuMessage(-1, screen.getMenu().containerId, page.ordinal())))
                    .bounds(x, y, TAB_WIDTH, TAB_HEIGHT).tooltip(Tooltip.create(page.title()));
            ItemStack icon = new ItemStack(switch (page) {
                case CRAFTING -> Items.CRAFTING_TABLE;
                case FURNACE -> Items.FURNACE;
                case CHEST -> Items.CHEST;
            });
            Button tab = new Button(builder) {
                @Override
                public void renderString(GuiGraphics graphics, Font font, int color) {
                    graphics.renderItem(icon, getX() + (getWidth() - 16) / 2, getY() + (getHeight() - 16) / 2);
                }
            };
            tab.active = page != currentPage;
            event.addListener(tab);
        }
    }

    @Nullable
    private static Sniffer workstationMount() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getVehicle() instanceof Sniffer sniffer
                && SnifferSaddleStorage.canUse(sniffer, minecraft.player, true)) {
            return sniffer;
        }
        return null;
    }

}
