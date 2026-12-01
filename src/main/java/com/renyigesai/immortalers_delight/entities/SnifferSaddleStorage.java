package com.renyigesai.immortalers_delight.entities;

import com.renyigesai.immortalers_delight.api.ISnifferSaddleData;
import com.renyigesai.immortalers_delight.item.SnifferSaddleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;

public final class SnifferSaddleStorage {
    public enum Page {
        CRAFTING("crafting"), FURNACE("furnace"), CHEST("chest");

        private final String translationKey;

        Page(String id) {
            this.translationKey = "container.immortalers_delight.sniffer_saddle." + id;
        }

        public Component title() {
            return Component.translatable(translationKey);
        }
    }

    private final Sniffer sniffer;
    private final SaddleChest chest = new SaddleChest();
    private final SaddleFurnace furnace = new SaddleFurnace();

    public SnifferSaddleStorage(Sniffer sniffer) {
        this.sniffer = sniffer;
    }

    public static boolean hasWorkstation(Sniffer sniffer) {
        ISnifferSaddleData data = (ISnifferSaddleData) sniffer;
        return SnifferSaddleItem.hasSaddle(sniffer)
                && sniffer.getEntityData().get(data.immortalersDelight$getSaddleUpgradedAccessor());
    }

    public static boolean canUse(Sniffer sniffer, Player player, boolean mounted) {
        return sniffer.isAlive() && player.isAlive() && !player.isSpectator() && player.level() == sniffer.level()
                && hasWorkstation(sniffer)
                && (mounted ? player.getVehicle() == sniffer : !player.isPassenger() && player.canReach(sniffer, 0.0D));
    }

    public void open(ServerPlayer player, Page page, boolean mounted) {
        if (!canUse(sniffer, player, mounted)) {
            return;
        }
        MenuAccess access = new MenuAccess(this, mounted, page);
        player.openMenu(new SimpleMenuProvider((id, inventory, rider) -> createMenu(id, inventory, player, access), page.title()));
    }

    public static void switchPage(ServerPlayer player, int menuId, Page page) {
        if (player.containerMenu.containerId == menuId && player.containerMenu instanceof SaddleMenu menu) {
            MenuAccess access = menu.access();
            if (page != access.page() && access.stillValid(player)) {
                // Finish the old menu server-side while the client keeps its screen and cursor.
                player.doCloseContainer();
                access.storage().open(player, page, access.mounted());
            }
        }
    }

    private AbstractContainerMenu createMenu(int id, Inventory inventory, ServerPlayer player, MenuAccess access) {
        return switch (access.page()) {
            case CRAFTING -> new SaddleCraftingMenu(id, inventory,
                    ContainerLevelAccess.create(player.serverLevel(), sniffer.blockPosition()), access);
            case FURNACE -> {
                furnace.setLevel(player.serverLevel());
                yield new SaddleFurnaceMenu(id, inventory, furnace, access);
            }
            case CHEST -> new SaddleChestMenu(id, inventory, chest, access);
        };
    }

    private record MenuAccess(SnifferSaddleStorage storage, boolean mounted, Page page) {
        boolean stillValid(Player player) {
            return canUse(storage.sniffer, player, mounted);
        }
    }

    private interface SaddleMenu {
        MenuAccess access();
    }

    private static final class SaddleCraftingMenu extends CraftingMenu implements SaddleMenu {
        private final MenuAccess access;

        SaddleCraftingMenu(int id, Inventory inventory, ContainerLevelAccess levelAccess, MenuAccess access) {
            super(id, inventory, levelAccess);
            this.access = access;
        }

        @Override
        public MenuAccess access() {
            return access;
        }

        @Override
        public boolean stillValid(Player player) {
            return access.stillValid(player);
        }
    }

    private static final class SaddleFurnaceMenu extends FurnaceMenu implements SaddleMenu {
        private final MenuAccess access;

        SaddleFurnaceMenu(int id, Inventory inventory, SaddleFurnace furnace, MenuAccess access) {
            super(id, inventory, furnace, furnace.data());
            this.access = access;
        }

        @Override
        public MenuAccess access() {
            return access;
        }

        @Override
        public boolean stillValid(Player player) {
            return access.stillValid(player);
        }
    }

    private static final class SaddleChestMenu extends ChestMenu implements SaddleMenu {
        private final MenuAccess access;
        private boolean placementDenied;

        SaddleChestMenu(int id, Inventory inventory, SaddleChest chest, MenuAccess access) {
            super(MenuType.GENERIC_9x6, id, inventory, chest, 6);
            this.access = access;
        }

        @Override
        protected Slot addSlot(Slot slot) {
            if (slot.container instanceof SaddleChest storage) {
                return super.addSlot(new Slot(storage, slot.getContainerSlot(), slot.x, slot.y) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        if (storage.fits(getContainerSlot(), stack)) {
                            return true;
                        }
                        placementDenied = true;
                        return false;
                    }
                });
            }
            return super.addSlot(slot);
        }

        @Override
        public void clicked(int slotId, int button, ClickType type, Player player) {
            placementDenied = false;
            super.clicked(slotId, button, type, player);
            if (placementDenied) {
                player.displayClientMessage(Component.translatable("message.immortalers_delight.sniffer_saddle.too_large"), true);
            }
        }

        @Override
        public MenuAccess access() {
            return access;
        }

        @Override
        public boolean stillValid(Player player) {
            return access.stillValid(player);
        }
    }

    private static final class SaddleChest extends SimpleContainer {
        private static final int MAX_DATA_BYTES = 1024 * 1024;

        SaddleChest() {
            super(54);
        }

        boolean fits(int slot, ItemStack incoming) {
            long size = stackSize(incoming);
            for (int index = 0; index < getContainerSize(); index++) {
                if (index != slot) {
                    size += stackSize(getItem(index));
                    if (size > MAX_DATA_BYTES) {
                        return false;
                    }
                }
            }
            return size <= MAX_DATA_BYTES;
        }

        private static int stackSize(ItemStack stack) {
            return stack.isEmpty() ? 0 : stack.save(new CompoundTag()).sizeInBytes();
        }
    }

    public void tick(ServerLevel level) {
        furnace.setLevel(level);
        AbstractFurnaceBlockEntity.serverTick(level, sniffer.blockPosition(), furnace.getBlockState(), furnace);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        NonNullList<ItemStack> items = NonNullList.withSize(chest.getContainerSize(), ItemStack.EMPTY);
        for (int slot = 0; slot < items.size(); slot++) {
            items.set(slot, chest.getItem(slot));
        }
        ContainerHelper.saveAllItems(tag, items);
        tag.put("Furnace", furnace.saveWithoutMetadata());
        return tag;
    }

    public void load(CompoundTag tag) {
        NonNullList<ItemStack> items = NonNullList.withSize(chest.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
        for (int slot = 0; slot < items.size(); slot++) {
            chest.setItem(slot, items.get(slot));
        }
        furnace.load(tag.getCompound("Furnace"));
    }

    public void dropContents(ServerLevel level) {
        Containers.dropContents(level, sniffer, chest);
        Containers.dropContents(level, sniffer, furnace);
        furnace.getRecipesToAwardAndPopExperience(level, sniffer.position());
    }

    public final class SaddleFurnace extends FurnaceBlockEntity {
        private static final String FUEL_DURATION = "SaddleFuelDuration";
        private static final int REMAINING_FUEL_DATA = 0;
        private static final int TOTAL_FUEL_DATA = 1;

        private SaddleFurnace() {
            super(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        }

        private ContainerData data() {
            return dataAccess;
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.putInt(FUEL_DURATION, dataAccess.get(TOTAL_FUEL_DATA));
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            int total = tag.contains(FUEL_DURATION, Tag.TAG_INT) ? tag.getInt(FUEL_DURATION) : dataAccess.get(TOTAL_FUEL_DATA);
            dataAccess.set(TOTAL_FUEL_DATA, Math.max(total, dataAccess.get(REMAINING_FUEL_DATA)));
        }

        @Override
        public boolean stillValid(Player player) {
            return canUse(sniffer, player, player.getVehicle() == sniffer);
        }

        @Override
        public void setChanged() {
            // The owning entity saves this inventory with its own NBT.
        }
    }
}
