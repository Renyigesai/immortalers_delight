package com.renyigesai.immortalers_delight.init;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.entities.boat.AncientWoodBoat;
import com.renyigesai.immortalers_delight.entities.boat.AncientWoodChestBoat;
import com.renyigesai.immortalers_delight.entities.boat.ImmortalersBoat;
import com.renyigesai.immortalers_delight.entities.boat.ImmortalersChestBoat;
import com.renyigesai.immortalers_delight.entities.living.*;
import com.renyigesai.immortalers_delight.entities.living.illager_archaeological_team.Scavenger;
import com.renyigesai.immortalers_delight.entities.projectile.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
@Mod.EventBusSubscriber
public class ImmortalersDelightEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ImmortalersDelightMod.MODID);
    public static final RegistryObject<EntityType<ImmortalersBoat>> IMMORTAL_BOAT =
            ENTITY_TYPES.register("immortal_boat", () -> EntityType.Builder.<ImmortalersBoat>of(ImmortalersBoat::new, MobCategory.MISC)
                    .sized(1.375f, 0.5625f).build("immortal_boat"));
    public static final RegistryObject<EntityType<ImmortalersChestBoat>> IMMORTAL_CHEST_BOAT =
            ENTITY_TYPES.register("immortal_chest_boat", () -> EntityType.Builder.<ImmortalersChestBoat>of(ImmortalersChestBoat::new, MobCategory.MISC)
                    .sized(1.375f, 0.5625f).build("immortal_chest_boat"));

    public static final RegistryObject<EntityType<AncientWoodBoat>> ANCIENT_WOOD_BOAT =
            ENTITY_TYPES.register("ancient_wood_boat", () -> EntityType.Builder.<AncientWoodBoat>of(AncientWoodBoat::new, MobCategory.MISC)
                    .sized(2.875f, 0.625f).build("ancient_wood_boat"));
    public static final RegistryObject<EntityType<AncientWoodChestBoat>> ANCIENT_WOOD_CHEST_BOAT =
            ENTITY_TYPES.register("ancient_wood_chest_boat", () -> EntityType.Builder.<AncientWoodChestBoat>of(AncientWoodChestBoat::new, MobCategory.MISC)
                    .sized(2.875f, 0.625f).build("ancient_wood_chest_boat"));

    public static final RegistryObject<EntityType<SkelverfishAmbusher>> SKELVERFISH_AMBUSHER =
            ENTITY_TYPES.register("skelverfish_ambusher", () -> EntityType.Builder.of(SkelverfishAmbusher::new, MobCategory.MONSTER)
                    .sized(0.4f, 0.3f).build("skelverfish_ambusher"));
    public static final RegistryObject<EntityType<SkelverfishBomber>> SKELVERFISH_BOMBER =
            ENTITY_TYPES.register("skelverfish_bomber", () -> EntityType.Builder.of(SkelverfishBomber::new, MobCategory.MONSTER)
                    .sized(0.5f, 0.4f).build("skelverfish_bomber"));
    public static final RegistryObject<EntityType<SkelverfishThrasher>> SKELVERFISH_THRASHER =
            ENTITY_TYPES.register("skelverfish_thrasher", () -> EntityType.Builder.of(SkelverfishThrasher::new, MobCategory.MONSTER)
                    .sized(0.5f, 0.4f).build("skelverfish_thrasher"));

    public static final RegistryObject<EntityType<StrangeArmourStand>> STRANGE_ARMOUR_STAND =
            ENTITY_TYPES.register("strange_armour_stand", () -> EntityType.Builder.of(StrangeArmourStand::new, MobCategory.MONSTER)
                    .sized(0.6f, 2.0f).build("strange_armour_stand"));

    public static final RegistryObject<EntityType<Scavenger>> SCAVENGER =
            ENTITY_TYPES.register("scavenger", () -> EntityType.Builder.of(Scavenger::new, MobCategory.MONSTER)
                    .sized(0.6f, 2.0f).build("scavenger"));

    public static final RegistryObject<EntityType<AncientMechanismCommander>> ANCIENT_MECHANISM_COMMANDER =
            ENTITY_TYPES.register("ancient_mechanism_commander", () -> EntityType.Builder.of(AncientMechanismCommander::new, MobCategory.MONSTER)
                    .sized(1.2f, 2.6f).build("ancient_mechanism_commander"));

    public static final RegistryObject<EntityType<SurveyorFangEntity>> SURVEYOR_FANG =
            ENTITY_TYPES.register("sword_tipped_long_pole", () -> EntityType.Builder.<SurveyorFangEntity>of(SurveyorFangEntity::new, MobCategory.MISC)
            .sized(0.6F, 2.5F)
            .clientTrackingRange(6)
            .updateInterval(2)
            .fireImmune()
            .build("sword_tipped_long_pole"));

    public static final RegistryObject<EntityType<EffectCloudBaseEntity>> BASE_EFFECT_CLOUD =
            ENTITY_TYPES.register("base_effect_cloud", () -> EntityType.Builder.<EffectCloudBaseEntity>of(EffectCloudBaseEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(6.0F, 6.0F)
                    .clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE)
                    .build("base_effect_cloud")
            );

    public static final RegistryObject<EntityType<GasCloudEntity>> GAS_EFFECT_CLOUD =
            ENTITY_TYPES.register("gas_effect_cloud", () -> EntityType.Builder.<GasCloudEntity>of(GasCloudEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(6.0F, 6.0F)
                    .clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE)
                    .build("gas_effect_cloud")
            );

    public static final RegistryObject<EntityType<RedgoldOrbEntity>> REDGOLD_ORB =
            ENTITY_TYPES.register("redgold_orb", () -> EntityType.Builder.<RedgoldOrbEntity>of(RedgoldOrbEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(1).build("redgold_orb"));

    public static final RegistryObject<EntityType<WarpedLaurelHitBoxEntity>> WARPED_LAUREL_HITBOX =
            ENTITY_TYPES.register("warped_laurel_hitbox", () -> EntityType.Builder.<WarpedLaurelHitBoxEntity>of(WarpedLaurelHitBoxEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(6.0F, 6.0F)
                    .clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE)
                    .build("warped_laurel_hitbox")
            );

    public static final RegistryObject<EntityType<KiBlastEntity>> KI_BLAST =
            ENTITY_TYPES.register("ki_blast", () -> EntityType.Builder.<KiBlastEntity>of(KiBlastEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("ki_blast"));

    public static final RegistryObject<EntityType<ToxicGasGrenadeEntity>> CAUSTIC_ESSENTIAL_OIL =
            ENTITY_TYPES.register("caustic_essential_oil", () -> EntityType.Builder.<ToxicGasGrenadeEntity>of(ToxicGasGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.375F, 0.375F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("caustic_essential_oil"));
    public static final RegistryObject<EntityType<AncientMechanismDynamiteEntity>> ANCIENT_MECHANISM_DYNAMITE =
            ENTITY_TYPES.register("ancient_mechanism_dynamite", () -> EntityType.Builder.<AncientMechanismDynamiteEntity>of(AncientMechanismDynamiteEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.5F).clientTrackingRange(6).updateInterval(1).build("ancient_mechanism_dynamite"));

    public static final RegistryObject<EntityType<BlazingObsidianWalnutThrowingEntity>> BLAZING_OBSIDIAN_WALNUT =
            ENTITY_TYPES.register("blazing_obsidian_walnut", () -> EntityType.Builder.<BlazingObsidianWalnutThrowingEntity>of(BlazingObsidianWalnutThrowingEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("blazing_obsidian_walnut"));

    public static final RegistryObject<EntityType<MoonArrowHitboxEntity>> MOON_ARROW_HITBOX =
            ENTITY_TYPES.register("moon_arrow_hitbox", () -> EntityType.Builder.<MoonArrowHitboxEntity>of(MoonArrowHitboxEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(6.0F, 6.0F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .build("moon_arrow_hitbox"));

    public static final RegistryObject<EntityType<TerracottaGolem>> TERRACOTTA_GOLEM =
            ENTITY_TYPES.register("terracotta_golem", () -> EntityType.Builder.of(TerracottaGolem::new, MobCategory.MISC)
                    .sized(2.0f, 2.0f).clientTrackingRange(10).build("terracotta_golem"));

    public static final RegistryObject<EntityType<PiecesHitboxEntity>> XIA_PIECES =
            ENTITY_TYPES.register("xia_pieces", () -> EntityType.Builder.<PiecesHitboxEntity>of(PiecesHitboxEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(4.0F, 2.0F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .build("xia_pieces"));

    public static final RegistryObject<EntityType<BlackPiecesHitboxEntity>> BLACK_PIECES =
            ENTITY_TYPES.register("black_pieces", () -> EntityType.Builder.<BlackPiecesHitboxEntity>of(BlackPiecesHitboxEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(4.0F, 2.0F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .build("black_pieces"));
    public static final RegistryObject<EntityType<WhitePiecesHitboxEntity>> WHITE_PIECES =
            ENTITY_TYPES.register("white_pieces", () -> EntityType.Builder.<WhitePiecesHitboxEntity>of(WhitePiecesHitboxEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(4.0F, 2.0F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .build("white_pieces"));

    public static final RegistryObject<EntityType<SoulFireballEntity>> SOUL_FIREBALL =
            ENTITY_TYPES.register("soul_fireball", () -> EntityType.Builder.<SoulFireballEntity>of(SoulFireballEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("soul_fireball"));

    public static final RegistryObject<EntityType<CollectiveSoulBoltEntity>> COLLECTIVE_SOUL_BOLT =
            ENTITY_TYPES.register("collective_soul_bolt", () -> EntityType.Builder.<CollectiveSoulBoltEntity>of(CollectiveSoulBoltEntity::new, MobCategory.MISC)
                    .sized(0.875F, 0.875F)
                    .clientTrackingRange(8)
//                    .updateInterval(10)
                    .build("collective_soul_bolt"));
    public static final RegistryObject<EntityType<SoulFireHitboxEntity>> SOUL_FIRE_HITBOX =
            ENTITY_TYPES.register("soul_fire_hitbox", () -> EntityType.Builder.<SoulFireHitboxEntity>of(SoulFireHitboxEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(6.0F, 6.0F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .build("soul_fire_hitbox"));

    public static final RegistryObject<EntityType<HatredfireBoltEntity>> HATREDFIRE_BOLT =
            ENTITY_TYPES.register("hatredfire_bolt", () -> EntityType.Builder.<HatredfireBoltEntity>of(HatredfireBoltEntity::new, MobCategory.MISC)
                    .sized(0.875F, 0.875F)
                    .clientTrackingRange(8)
//                    .updateInterval(10)
                    .build("hatredfire_bolt"));

    public static final RegistryObject<EntityType<HatredFireHitBoxEntity>> HATREDFIRE_HITBOX =
            ENTITY_TYPES.register("hatredfire_hitbox", () -> EntityType.Builder.<HatredFireHitBoxEntity>of(HatredFireHitBoxEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(6.0F, 6.0F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .build("hatredfire_hitbox"));
    public static final RegistryObject<EntityType<SoulInfuserEntity>> HIJACKED_SOUL_INFUSER =
            ENTITY_TYPES.register("hijacked_soul_infuser", () -> EntityType.Builder.<SoulInfuserEntity>of(SoulInfuserEntity::new, MobCategory.MONSTER)
                    .sized(3.0f, 2.0f).build("hijacked_soul_infuser"));

    public static final RegistryObject<EntityType<PierceSoulEntity>> PIERCE_SOUL =
            ENTITY_TYPES.register("pierce_soul", () -> EntityType.Builder.<PierceSoulEntity>of(PierceSoulEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("pierce_soul"));

    public static final RegistryObject<EntityType<BladeEnergy>> BLADE_ENERGY =
            ENTITY_TYPES.register("blade_energy", () -> EntityType.Builder.of(BladeEnergy::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(4)
                    .updateInterval(1)
                    .build("blade_energy"));

    public static final RegistryObject<EntityType<SoulInfuserTargetEntity>> FOCUSED_SOUL =
            ENTITY_TYPES.register("focused_soul", () -> EntityType.Builder.<SoulInfuserTargetEntity>of(SoulInfuserTargetEntity::new, MobCategory.MONSTER)
                    .fireImmune()
                    .sized(0.6F, 0.6F)
                    .clientTrackingRange(8)
                    .build("focused_soul"));

    public static final RegistryObject<EntityType<FireMonolithEntity>> SHADOW_OF_REVENANT =
            ENTITY_TYPES.register("shadow_of_revenant", () -> EntityType.Builder.<FireMonolithEntity>of(FireMonolithEntity::new, MobCategory.MONSTER)
                    .sized(1.0f, 3.0f).build("shadow_of_revenant"));

    public static final RegistryObject<EntityType<EphemoceraEntity>> EPHEMOCERA =
            ENTITY_TYPES.register("ephemocera", () -> EntityType.Builder.<EphemoceraEntity>of(EphemoceraEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.5F).clientTrackingRange(8).build("ephemocera"));

    public static final RegistryObject<EntityType<SoulfugueEntity>> SOULFUGUE =
            ENTITY_TYPES.register("soulfugue", () -> EntityType.Builder.<SoulfugueEntity>of(SoulfugueEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.5F).clientTrackingRange(8).build("soulfugue"));
    public static final RegistryObject<EntityType<SoulFireBombEntity>> SOUL_FIRE_BOMB =
            ENTITY_TYPES.register("soul_fire_bomb", () -> EntityType.Builder.<SoulFireBombEntity>of(SoulFireBombEntity::new, MobCategory.MISC)
                    .sized(0.875F, 0.875F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("soul_fire_bomb"));


}
