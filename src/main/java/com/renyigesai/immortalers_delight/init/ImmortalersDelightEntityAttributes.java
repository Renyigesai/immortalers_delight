package com.renyigesai.immortalers_delight.init;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.entities.living.*;
import com.renyigesai.immortalers_delight.entities.living.illager_archaeological_team.Scavenger;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid =ImmortalersDelightMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ImmortalersDelightEntityAttributes {
    @SubscribeEvent
    public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ImmortalersDelightEntities.SKELVERFISH_AMBUSHER.get(), SkelverfishAmbusher.createSkelverfishAmbusherAttributes().build());
        event.put(ImmortalersDelightEntities.SKELVERFISH_BOMBER.get(), SkelverfishBomber.createSkelverfishBomberAttributes().build());
        event.put(ImmortalersDelightEntities.SKELVERFISH_THRASHER.get(), SkelverfishThrasher.createSkelverfishThrasherAttributes().build());
        event.put(ImmortalersDelightEntities.STRANGE_ARMOUR_STAND.get(), StrangeArmourStand.createAttributes().build());
        event.put(ImmortalersDelightEntities.SCAVENGER.get(), Scavenger.createScavengerAttributes().build());
        event.put(ImmortalersDelightEntities.ANCIENT_MECHANISM_COMMANDER.get(), AncientMechanismCommander.createAttributes().build());
        event.put(ImmortalersDelightEntities.TERRACOTTA_GOLEM.get(), TerracottaGolem.createTerracottaGolemAttributes().build());
        event.put(ImmortalersDelightEntities.XIA_PIECES.get(), PiecesHitboxEntity.createPiecesAttributes().build());
        event.put(ImmortalersDelightEntities.HIJACKED_SOUL_INFUSER.get(), SoulInfuserEntity.createAttributes().build());
        event.put(ImmortalersDelightEntities.FOCUSED_SOUL.get(), SoulInfuserTargetEntity.createAttributes().build());
        event.put(ImmortalersDelightEntities.SHADOW_OF_REVENANT.get(), FireMonolithEntity.createAttributes().build());
        event.put(ImmortalersDelightEntities.EPHEMOCERA.get(), EphemoceraEntity.createAttributes().build());
        event.put(ImmortalersDelightEntities.SOULFUGUE.get(), EphemoceraEntity.createAttributes().build());
    }
}
