package com.renyigesai.immortalers_delight.init;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ImmortalersDelightSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ImmortalersDelightMod.MODID);
    public static final RegistryObject<SoundEvent> FRAGILE_SOUL_STAKE_BREAK =
            SOUNDS.register("fragile_soul_stake_break", () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ImmortalersDelightMod.MODID, "fragile_soul_stake_break")));

    private ImmortalersDelightSounds() {
    }
}
