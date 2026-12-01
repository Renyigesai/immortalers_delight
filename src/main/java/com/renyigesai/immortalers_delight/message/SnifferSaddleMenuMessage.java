package com.renyigesai.immortalers_delight.message;

import com.renyigesai.immortalers_delight.api.ISnifferSaddleData;
import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SnifferSaddleMenuMessage(int vehicleId, int menuId, int pageIndex) {
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(vehicleId);
        buffer.writeVarInt(menuId);
        buffer.writeVarInt(pageIndex);
    }

    public static SnifferSaddleMenuMessage read(FriendlyByteBuf buffer) {
        return new SnifferSaddleMenuMessage(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        SnifferSaddleStorage.Page[] pages = SnifferSaddleStorage.Page.values();
        if (player == null || pageIndex < 0 || pageIndex >= pages.length) {
            return;
        }
        if (menuId >= 0) {
            SnifferSaddleStorage.switchPage(player, menuId, pages[pageIndex]);
        } else if (player.getVehicle() instanceof Sniffer sniffer && sniffer.getId() == vehicleId
                && SnifferSaddleStorage.canUse(sniffer, player, true)) {
            ((ISnifferSaddleData) sniffer).immortalersDelight$getSaddleStorage().open(player, pages[pageIndex], true);
        }
    }
}
