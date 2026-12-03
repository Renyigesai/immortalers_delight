package com.renyigesai.immortalers_delight.message;

import com.renyigesai.immortalers_delight.api.SnifferRidingView;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SnifferRidingViewMessage(int vehicleId, boolean firstPerson) {
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(vehicleId);
        buffer.writeBoolean(firstPerson);
    }

    public static SnifferRidingViewMessage read(FriendlyByteBuf buffer) {
        return new SnifferRidingViewMessage(buffer.readVarInt(), buffer.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer rider = context.getSender();
            if (rider != null && rider.getVehicle() instanceof Sniffer sniffer
                    && sniffer.getId() == vehicleId && sniffer.getControllingPassenger() == rider
                    && sniffer instanceof SnifferRidingView view) {
                view.immortalersDelight$setFirstPersonRider(rider, firstPerson);
            }
        });
        context.setPacketHandled(true);
    }
}
