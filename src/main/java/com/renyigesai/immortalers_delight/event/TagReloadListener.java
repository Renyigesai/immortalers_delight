package com.renyigesai.immortalers_delight.event;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.util.StrengthFoodCache;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID)
public class TagReloadListener {

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        StrengthFoodCache.rebuild();
    }
}
