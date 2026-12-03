package com.renyigesai.immortalers_delight.message;

import com.renyigesai.immortalers_delight.network.ImmortalersNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record PowerBattleModeMessage(boolean enabled) {
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(enabled);
    }

    public static PowerBattleModeMessage read(FriendlyByteBuf buffer) {
        return new PowerBattleModeMessage(buffer.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ImmortalersNetwork.PROXY.setSyncedPowerBattleMode(enabled);
    }
}
