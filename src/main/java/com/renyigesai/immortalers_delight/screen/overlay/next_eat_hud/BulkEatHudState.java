package com.renyigesai.immortalers_delight.screen.overlay.next_eat_hud;

import com.renyigesai.immortalers_delight.item.food.MochaAobaItem;
import com.renyigesai.immortalers_delight.item.food.MochaAobaItem.BulkEatUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public final class BulkEatHudState {

    /** 一次快照，渲染端只看这个 */
    public record Snapshot(boolean visible, int consumeCount, int stackCount, boolean capped) {
        public static final Snapshot HIDDEN = new Snapshot(false, 0, 0, false);
    }

    private static volatile Snapshot snapshot = Snapshot.HIDDEN;
    /** 进场动画用的进度，0..1，渲染端按帧推进 */
    private static float fade = 0f;

    public static Snapshot snapshot() { return snapshot; }

    /** 每 tick 调一次（ClientTickEvent.Post） */
    public static void refresh() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || mc.options.hideGui || player.isSpectator() || !player.isAlive() || mc.screen != null) {
            snapshot = Snapshot.HIDDEN;
            return;
        }

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        ItemStack bread;
        if (main.getItem() instanceof MochaAobaItem && BulkEatUtil.canBulkEat(off)) {
            bread = off;
        } else if (off.getItem() instanceof MochaAobaItem && BulkEatUtil.canBulkEat(main)) {
            bread = main;
        } else {
            snapshot = Snapshot.HIDDEN;
            return;
        }

        int stackCount = bread.getCount();
        int consumeCount = BulkEatUtil.determineCount(bread);
        snapshot = new Snapshot(true, consumeCount, stackCount, consumeCount < stackCount);
    }

    /** 渲染端每帧推进淡入淡出，返回当前 alpha */
    public static float advanceFade(boolean target) {
        float step = 0.15f;
        fade = target ? Math.min(1f, fade + step) : Math.max(0f, fade - step);
        return fade;
    }

    private BulkEatHudState() {}
}
