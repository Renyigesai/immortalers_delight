package com.renyigesai.immortalers_delight.init;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.potion.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ImmortalersDelightMobEffect {

    public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ImmortalersDelightMod.MODID);
    public static final RegistryObject<MobEffect> INCANDESCENCE = REGISTRY.register("incandescence", IncandescenceMobEffect::new);


    public static final RegistryObject<MobEffect> LINGERING_FLAVOR = REGISTRY.register("lingering_flavor", IncandescenceMobEffect::new);
    public static final RegistryObject<MobEffect> WEAK_POISON = REGISTRY.register("weak_poison", DamageOnTimeMobEffect::new);
    public static final RegistryObject<MobEffect> WEAK_WITHER = REGISTRY.register("weak_wither", DamageOnTimeMobEffect::new);
    public static final RegistryObject<MobEffect> RELIEVE_POISON = REGISTRY.register("relieve_poison", RelievePotionEffectMobEffect::new);
    public static final RegistryObject<MobEffect> RESISTANCE_TO_UNDEAD = REGISTRY.register("resistance_to_undead", DamageResistMobEffect::new);
    public static final RegistryObject<MobEffect> RESISTANCE_TO_ARTHROPOD = REGISTRY.register("resistance_to_arthropod", DamageResistMobEffect::new);
    public static final RegistryObject<MobEffect> RESISTANCE_TO_ABYSSAL = REGISTRY.register("resistance_to_abyssal", DamageResistMobEffect::new);
    public static final RegistryObject<MobEffect> RESISTANCE_TO_ILLAGER = REGISTRY.register("resistance_to_illager", DamageResistMobEffect::new);
    public static final RegistryObject<MobEffect> RESISTANCE_TO_SURROUNDINGS = REGISTRY.register("resistance_to_surroundings", DamageResistMobEffect::new);
//    public static final RegistryObject<MobEffect> GREAT_MISERY = REGISTRY.register("great_misery", RelievePotionEffectMobEffect::new);
    public static final RegistryObject<MobEffect> KEEP_A_FAST = REGISTRY.register("keep_a_fast",KeepFastMobEffect::new);
    public static final RegistryObject<MobEffect> MAGICAL_REVERSE = REGISTRY.register("magical_reverse", MagicalReverseMobEffect::new);

    public static final RegistryObject<MobEffect> GAS_POISON = REGISTRY.register("gas_poison", GasPoisonMobEffect::new);
    public static final RegistryObject<MobEffect> ERYTHROVELITIS = REGISTRY.register("erythrovelitis", ErythrovelitisMobEffect::new);
    public static final RegistryObject<MobEffect> INEBRIATED = REGISTRY.register("inebriated", InebriatedMobEffect::new);
    public static final RegistryObject<MobEffect> BURN_THE_BOATS = REGISTRY.register("burn_the_boats", ()->
            new BurnTheBoatsMobEffect()
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, "5F8A2B7D-9C4E-4130-A729-6D3BF08C1E52", 3.0D, AttributeModifier.Operation.ADDITION)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, "73D1EC95-860F-475B-92AC-1578E406BD2F", (double)0.2F, AttributeModifier.Operation.MULTIPLY_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, "C29047A6-351D-482E-BF71-09536AC28D74", (double)0.1F, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> CULTURAL_LEGACY = REGISTRY.register("cultural_legacy", CulturalLegacyMobEffect::new);
    public static final RegistryObject<MobEffect> VITALITY = REGISTRY.register("vitality", VitalityMobEffect::new);
    public static final RegistryObject<MobEffect> SATIATED = REGISTRY.register("satiated", SatiatedMobEffect::new);
    public static final RegistryObject<MobEffect> WARM_CURRENT_SURGES = REGISTRY.register("warm_current_surges", WarmCurrentSurgesMobEffect::new);
    public static final RegistryObject<MobEffect> PREHISTORIC_POWERS = REGISTRY.register("prehistoric_powers",()->
            new PrehistoricPowersMobEffect()
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE,"dea196b4-3b49-e888-6b9b-a3d17013c587",0.15, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> COOL = REGISTRY.register("cool", CoolMobEffect::new);
    public static final RegistryObject<MobEffect> DEEPNESS = REGISTRY.register("deepness", DeepnessMobEffect::new);
    public static final RegistryObject<MobEffect> ESTEEMED_GUEST = REGISTRY.register("esteemed_guest", EsteemedGuestMobEffect::new);

    public static final RegistryObject<MobEffect> VULNERABLE = REGISTRY.register("vulnerable", VulnerableMobEffect::new);

    public static final RegistryObject<MobEffect> LINGERING_INFUSION = REGISTRY.register("lingering_infusion",()->
            new LingeringInfusionMobEffect()
            .addAttributeModifier(Attributes.ATTACK_DAMAGE,"7aadc50d-fcf7-43f6-a1c6-af5f56246aa7",-3.0, AttributeModifier.Operation.ADDITION));

    public static final RegistryObject<MobEffect> GAIXIA = REGISTRY.register("gaixia", GaixiaMobEffect::new);
    public static final RegistryObject<MobEffect> LET_IT_FREEZE = REGISTRY.register("let_it_freeze", LetItFreezeMobEffect::new);

    public static final RegistryObject<MobEffect> UNYIELDING = REGISTRY.register("unyielding", UnyieldingMobEffect::new);
    public static final RegistryObject<MobEffect> UP_SIDE_DOWN = REGISTRY.register("up_side_down", UpSideDownMobEffect::new);

    public static final RegistryObject<MobEffect> SMOKE_ABSTINENCE = REGISTRY.register("smoke_abstinence", ()->
            new SmokeAbstinenceEffect()
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 3.0D, AttributeModifier.Operation.ADDITION)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, "AF8B6E3F-3328-4C0A-AA36-5BA2BB9DBEF3", (double)0.1F, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> MOONBRIGHT = REGISTRY.register("moon_bright", MoonBrightMobEffect::new);

    public static final RegistryObject<MobEffect> INFERNAL_FORGING = REGISTRY.register("infernal_forging", ()->
            new InfernalForgingMobEffect()
                    .addAttributeModifier(Attributes.ATTACK_SPEED, "542ED100-19FA-469B-84DE-75366F22C68D", 0.05D, AttributeModifier.Operation.ADDITION)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, "BD000FB3-BAF4-4655-B917-27F6E9086DC5", 0.05D, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> CRISP_FORTITUDE = REGISTRY.register("crisp_fortitude", CrispFortitudeMobEffect::new);


}
