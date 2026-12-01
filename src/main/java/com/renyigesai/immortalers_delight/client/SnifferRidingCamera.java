package com.renyigesai.immortalers_delight.client;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.message.SnifferRidingViewMessage;
import com.renyigesai.immortalers_delight.network.ImmortalersNetwork;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID, value = Dist.CLIENT)
public final class SnifferRidingCamera {
    private static CameraType previousCameraType;
    private static Sniffer lastControlledSniffer;
    private static boolean lastFirstPerson;

    private SnifferRidingCamera() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        boolean ridingSniffer = minecraft.player != null && minecraft.player.getVehicle() instanceof Sniffer;

        if (ridingSniffer && previousCameraType == null) {
            previousCameraType = minecraft.options.getCameraType();
            minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!ridingSniffer && previousCameraType != null) {
            minecraft.options.setCameraType(previousCameraType);
            previousCameraType = null;
        }

        Sniffer controlledSniffer = minecraft.player != null && minecraft.player.getVehicle() instanceof Sniffer sniffer
                && sniffer.getControllingPassenger() == minecraft.player ? sniffer : null;
        boolean firstPerson = minecraft.options.getCameraType().isFirstPerson();
        if (controlledSniffer != null && (controlledSniffer != lastControlledSniffer || firstPerson != lastFirstPerson)) {
            ImmortalersNetwork.getChannel().sendToServer(new SnifferRidingViewMessage(controlledSniffer.getId(), firstPerson));
        }
        lastControlledSniffer = controlledSniffer;
        lastFirstPerson = firstPerson;
    }
}
