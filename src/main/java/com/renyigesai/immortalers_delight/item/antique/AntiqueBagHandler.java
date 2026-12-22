package com.renyigesai.immortalers_delight.item.antique;

import com.renyigesai.immortalers_delight.api.IPlayerLastAntiqueSlot;
import com.renyigesai.immortalers_delight.api.event.AntiqueBagTickEvent;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class AntiqueBagHandler {

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event){
        if (event.phase != TickEvent.Phase.END){
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide){
            return;
        }
        onAntiqueBagTick(player);
    }

    private static void onAntiqueBagTick(Player player){
        IPlayerLastAntiqueSlot holder = (IPlayerLastAntiqueSlot) player;
        BagRecord oldRecord = holder.getLastAntiqueSlot();
        BagRecord bagRecord = getOptimalBag(player, oldRecord);
        //仅在古物包或其内容变化时更新属性，避免每tick移除再添加导致持续同步
        if (bagRecord != oldRecord) {
            if (oldRecord != null && oldRecord.stack.getItem() instanceof AntiqueBagItem oldBag) {
                player.getAttributes().removeAttributeModifiers(oldBag.getAllAttributeModifier(oldRecord.stack));
            }
            holder.setLastAntiqueSlot(bagRecord);
            if (bagRecord != null && bagRecord.stack.getItem() instanceof AntiqueBagItem newBag) {
                player.getAttributes().addTransientAttributeModifiers(newBag.getAllAttributeModifier(bagRecord.stack));
            }
        }
        if (bagRecord != null){
            ItemStack realBag = getRealBag(bagRecord, player);
            if (!realBag.isEmpty() && realBag.getItem() instanceof AntiqueBagItem bagItem) {
                AntiqueBagTickEvent antiqueBagTickEvent = new AntiqueBagTickEvent(TickEvent.Phase.START, player, bagRecord);
                MinecraftForge.EVENT_BUS.post(antiqueBagTickEvent);
                bagItem.onAllAntiqueTick(realBag, player, player.level());
            }
        }
    }

    /** 优先使用背包内等级最高的古物包，背包内没有时才查找末影箱；与旧记录一致时直接返回旧记录 */
    private static BagRecord getOptimalBag(Player player, BagRecord oldRecord){
        boolean isEnderChest = false;
        Container container = player.getInventory();
        int slot = findBestBagSlot(container);
        if (slot < 0) {
            isEnderChest = true;
            container = player.getEnderChestInventory();
            slot = findBestBagSlot(container);
        }
        if (slot < 0) return null;

        ItemStack bag = container.getItem(slot);
        if (oldRecord != null && oldRecord.slot == slot && oldRecord.isEnderChest == isEnderChest
                && ItemStack.matches(oldRecord.stack, bag)) {
            return oldRecord;
        }
        return new BagRecord(bag.copy(), slot, isEnderChest);
    }

    private static int findBestBagSlot(Container container) {
        int bestSlot = -1;
        int bestLevel = 0;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (container.getItem(slot).getItem() instanceof AntiqueBagItem bagItem
                    && (bestSlot < 0 || bagItem.getLevel() > bestLevel)) {
                bestSlot = slot;
                bestLevel = bagItem.getLevel();
            }
        }
        return bestSlot;
    }

    public static ItemStack getRealBag(BagRecord bagRecord,Player player) {
        if (bagRecord == null) {
            return ItemStack.EMPTY;
        }
        if (bagRecord.isEnderChest()) {
            PlayerEnderChestContainer enderChest = player.getEnderChestInventory();
            if (bagRecord.slot < 0 || bagRecord.slot >= enderChest.getContainerSize()) {
                return ItemStack.EMPTY;
            }
            return enderChest.getItem(bagRecord.slot);
        } else {
            if (bagRecord.slot < 0 || bagRecord.slot >= player.getInventory().getContainerSize()) {
                return ItemStack.EMPTY;
            }
            return player.getInventory().getItem(bagRecord.slot);
        }
    }

    public record BagRecord(ItemStack stack, int slot,boolean isEnderChest) {

    }

}
