package com.renyigesai.immortalers_delight;

import com.mojang.logging.LogUtils;
import com.renyigesai.immortalers_delight.advancement.*;
import com.renyigesai.immortalers_delight.client.model.*;
import com.renyigesai.immortalers_delight.client.model.entity.SnifferSaddleModel;
import com.renyigesai.immortalers_delight.client.model.entity.SnifferSaddleUpgradedModel;
import com.renyigesai.immortalers_delight.client.model.projectile.*;
import com.renyigesai.immortalers_delight.client.model_layers.BakaHelmLayer;
import com.renyigesai.immortalers_delight.client.renderer.*;
import com.renyigesai.immortalers_delight.client.renderer.entity.*;
import com.renyigesai.immortalers_delight.client.renderer.entity.projectile.*;
import com.renyigesai.immortalers_delight.client.renderer.special_item.LightsaberItemRenderer;
import com.renyigesai.immortalers_delight.client.renderer.special_item.ItemTESRenderer;
import com.renyigesai.immortalers_delight.compat.init.Ltc2Items;
import com.renyigesai.immortalers_delight.fluid.ImmortalersDelightFluidTypes;
import com.renyigesai.immortalers_delight.fluid.ImmortalersDelightFluids;
import com.renyigesai.immortalers_delight.init.*;
import com.renyigesai.immortalers_delight.item.SoulStakeItem;
import com.renyigesai.immortalers_delight.item.weapon.RepeatingCrossbowItem;
import com.renyigesai.immortalers_delight.item.weapon.SmolderingSplitAxeItem;
import com.renyigesai.immortalers_delight.item.weapon.WakimayaTantoItem;
import com.renyigesai.immortalers_delight.network.ImmortalersNetwork;
import com.renyigesai.immortalers_delight.screen.AntiqueBagScreen;
import com.renyigesai.immortalers_delight.screen.EnchantalCoolerScreen;
import com.renyigesai.immortalers_delight.screen.LargeCabinetScreen;
import com.renyigesai.immortalers_delight.screen.SoulInfuserScreen;
import com.renyigesai.immortalers_delight.screen.TerracottaGolemScreen;
import com.renyigesai.immortalers_delight.screen.overlay.*;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidInteractionRegistry;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.*;
import java.util.function.Supplier;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(ImmortalersDelightMod.MODID)
public class ImmortalersDelightMod {

    public static final String MODID = "immortalers_delight";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final boolean isLtc2 = ModList.get().isLoaded("ltc2");
    private static final String PROTOCOL_VERSION = Integer.toString(5);
    public static SimpleChannel NETWORK_WRAPPER = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ImmortalersDelightMod.MODID, "main_channel"), // 通道唯一标识
            () -> PROTOCOL_VERSION, // 获取当前协议版本
            PROTOCOL_VERSION::equals, // 客户端是否接受该协议版本
            PROTOCOL_VERSION::equals  // 服务端是否接受该协议版本
    );
    public static final LevelUpEnchantmentTrigger LEVEL_UP_ENCHANTMENT_TRIGGER = new LevelUpEnchantmentTrigger();
    public static final PassSnifferCoolDownTrigger PASS_SNIFFER_COOLDOWN_TRIGGER = new PassSnifferCoolDownTrigger();
    public static final ResistGasPoisoningTrigger RESIST_GAS_POISONING_TRIGGER = new ResistGasPoisoningTrigger();
    public static final PowerBattleModeTrigger POWER_BATTLE_MODE_TRIGGER = new PowerBattleModeTrigger();
    public static final ImmBoatUpgradeTrigger IMM_BOAT_UPGRADE_TRIGGER = new ImmBoatUpgradeTrigger();


    public static final long RANDOM_SEED = System.currentTimeMillis();
    public static final Random RANDOM = new Random(RANDOM_SEED);

    public ImmortalersDelightMod() {
        MinecraftForge.EVENT_BUS.register(this);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ImmortalersDelightSounds.SOUNDS.register(bus);

        bus.addListener(CommonSetup::init);

        if (isLtc2){
            Ltc2Items.ITEMS.register(bus);
        }
        ImmortalersNetwork.initChannel();
        ImmortalersNetwork.registerPackets();

        ImmortalersDelightItems.REGISTER.register(bus);
        ImmortalersDelightBlocks.register(bus);
        ImmortalersDelightBlockEntityTypes.TILES.register(bus);
        ImmortalersDelightBlocks.BLOCK_ENTITY_REGISTRY.register(bus);
        ImmortalersDelightGroup.CREATIVE_TABS.register(bus);
        ImmortalersDelightFluidTypes.REGISTRY.register(bus);
        ImmortalersDelightFluids.REGISTRY.register(bus);
        ImmortalersDelightMobEffect.REGISTRY.register(bus);
        ImmortalersDelightParticleTypes.REGISTRY.register(bus);
        ImmortalersDelightPotions.REGISTRY.register(bus);
        ImmortalersDelightBiomeFeatures.FEATURES.register(bus);
        ImmortalersDelightStructureTypes.REGISTRY.register(bus);
        ImmortalersDelightMenuTypes.MENUS.register(FMLJavaModLoadingContext.get().getModEventBus());

        ImmortalersDelightEntities.ENTITY_TYPES.register(bus);
        registerCriterionTrigger();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static void registerItemSetAdditions() {
        Ingredient newPigFood = Ingredient.of(ModItems.CABBAGE.get(), ModItems.TOMATO.get());
        Pig.FOOD_ITEMS = new CompoundIngredient(Arrays.asList(Pig.FOOD_ITEMS, newPigFood))
        {
        };
    }

    //这个方法不起作用
    public static void registerFluidInteractions() {
        FluidType hotSpring = ImmortalersDelightFluidTypes.HOT_SPRING_TYPE.get();

        FluidInteractionRegistry.addInteraction(
                hotSpring,
                new FluidInteractionRegistry.InteractionInformation(
                        (level, currentPos, relativePos, currentState) -> {
                            boolean flag = level.getFluidState(relativePos).getFluidType() == ForgeMod.LAVA_TYPE.get();
                            LOGGER.info("Checking interaction at {} -> {}: {}", currentPos, relativePos, flag);
                            return flag;
                        },
                        Blocks.LAVA.defaultBlockState()
                )
        );
        FluidInteractionRegistry.addInteraction(
                ForgeMod.WATER_TYPE.get(),
                new FluidInteractionRegistry.InteractionInformation(
                        (level, currentPos, relativePos, currentState) ->{
                            boolean flag = level.getFluidState(relativePos).getFluidType() == hotSpring;
                            LOGGER.info("Checking interaction at {} -> {}: {}", currentPos, relativePos, flag);
                            return flag;
                        },
                        (fluidState) -> ImmortalersDelightBlocks.WRAITHSTONE.get().defaultBlockState()
                )
        );
    }
    public static void registerCriterionTrigger() {
        CriteriaTriggers.register(LEVEL_UP_ENCHANTMENT_TRIGGER);
        CriteriaTriggers.register(PASS_SNIFFER_COOLDOWN_TRIGGER);
        CriteriaTriggers.register(RESIST_GAS_POISONING_TRIGGER);
        CriteriaTriggers.register(POWER_BATTLE_MODE_TRIGGER);
        CriteriaTriggers.register(IMM_BOAT_UPGRADE_TRIGGER);
        ImmortalersTrigger.register();
    }

    @Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class CommonModSetup {
        //通用初始化事件，客户端服务端都会执行
        @SubscribeEvent
        public void commonSetup(final FMLCommonSetupEvent event) {
            event.enqueueWork(
                    () -> {
                        // 通用初始化内容
                        ImmortalersDelightMod.LOGGER.info("IMMORTALERS DELIGHT SETUP");
                        registerItemSetAdditions();
                        registerFluidInteractions();

                        // 依次注册自定义包：示例 - 玩家打开生物背包界面的包（客户端→服务端）
//                        ImmortalersNetwork.initChannel();
//                        ImmortalersNetwork.registerPackets();
//                        // 在这里获取版本号
//                        String modVersion = ModList.get()
//                                .getModContainerById(ImmortalersDelightMod.MODID)
//                                .map(c -> c.getModInfo().getVersion().toString())
//                                .orElse("default_version");
//                        System.out.println("modVersion: " + modVersion);
//                        // 生成固定种子
//                        RANDOM_SEED = modVersion.hashCode() & 0xFFFFFFFFL;
//
//                        // 创建全局静态随机数
//                        RANDOM = new Random(RANDOM_SEED);
                    }
            );
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        private static final Map<ModelLayerLocation, Supplier<LayerDefinition>> modelLayers = new HashMap<>();
        @SubscribeEvent
        public static void registerModelLayerListener(EntityRenderersEvent.RegisterLayerDefinitions event) {
            modelLayers.put(SkelverfishBomberModel.SKELVERFISH_BOMBER, SkelverfishBomberModel::createBodyLayer);
            modelLayers.put(SkelverfishThrasherModel.SKELVERFISH_THRASHER, SkelverfishThrasherModel::createBodyLayer);
            modelLayers.put(StrangeArmourStandModel.STRANGE_ARMOUR_STAND, StrangeArmourStandModel::createBodyLayer);
            modelLayers.put(TerracottaGolemModel.TERRACOTTA_GOLEM, TerracottaGolemModel::createBodyLayer);
            modelLayers.put(TerracottaGolemSideModel.TERRACOTTA_GOLEM_SIDE_LAYER, TerracottaGolemSideModel::createBodyLayer);
            modelLayers.put(AncientWoodBoatModel.ANCIENT_BOAT, AncientWoodBoatModel::createBodyLayer);
            modelLayers.put(AncientWoodChestBoatModel.ANCIENT_CHEST_BOAT, AncientWoodChestBoatModel::createBodyLayer);
            //modelLayers.put(ScavengerModel.SCARVENGER_MODEL, ScavengerModel::createBodyLayer);
            modelLayers.put(ScavengerModel.SCARVENGER_MODEL, IllagerModel::createBodyLayer);
            modelLayers.put(AncientMechanismCommanderModel.ANCIENT_MECHANISM_COMMANDER, AncientMechanismCommanderModel::createBodyLayer);
            modelLayers.put(AncientMechanismDynamiteModel.LAYER, AncientMechanismDynamiteModel::createBodyLayer);
            modelLayers.put(SurveyorFangModel.SURVEYOR_FANG, SurveyorFangModel::createBodyLayer);
            modelLayers.put(EffectCloudModel.EFFECT_CLOUD_BASE, EffectCloudModel::createBodyLayer);
            modelLayers.put(HugeSmokeParticleModel.HUGE_SMOKE_PARTICLE, HugeSmokeParticleModel::createBodyLayer);
            modelLayers.put(ScreenLayerParticleModel.SCREEN_LAYER_PARTICLE, ScreenLayerParticleModel::createBodyLayer);
            modelLayers.put(AlfalfaDababaModel.ALFALFA_DABABA, AlfalfaDababaModel::createBodyLayer);
            modelLayers.put(KiBlastRenderer.MODEL_LOCATION, KiBlastRenderer::createSkullLayer);
            modelLayers.put(WarpedLaurelHitBoxModel.LAYER_LOCATION, WarpedLaurelHitBoxModel::createBodyLayer);
            modelLayers.put(ToxicGasGrenadeRenderer.MODEL_LOCATION, ToxicGasGrenadeRenderer::createSkullLayer);
            modelLayers.put(MoonlightBeamModel.LAYER_LOCATION, MoonlightBeamModel::createBodyLayer);
            modelLayers.put(MoonArrowHitboxModel.LAYER_LOCATION, MoonArrowHitboxModel::createBodyLayer);
            modelLayers.put(BlazingObsidianWalnutEntityRenderer.MODEL_LOCATION, BlazingObsidianWalnutEntityRenderer::createSkullLayer);
            modelLayers.put(CircleTwinkleParticleModel.CIRCLE_TWINKLE_PARTICLE, CircleTwinkleParticleModel::createBodyLayer);
            modelLayers.put(TwinkleParticleModel.TWINKLE_PARTICLE, TwinkleParticleModel::createBodyLayer);
            modelLayers.put(PiecesCoreModel.PIECES_CORE, PiecesCoreModel::createBodyLayer);
            modelLayers.put(PiecesOutsideLayerModel.PIECES_OUTSIDE, PiecesOutsideLayerModel::createBodyLayer);
            modelLayers.put(PiecesPeripheryLayerModel.XIA_PIECES_LAYER, PiecesPeripheryLayerModel::createBodyLayer);
            modelLayers.put(SoulInfuserModel.LAYER_LOCATION, SoulInfuserModel::createBodyLayer);
            modelLayers.put(SoulInfuserTargetRenderer.MODEL_LOCATION,SoulInfuserTargetRenderer::createSkullLayer);
            modelLayers.put(SoulFireballEntityModel.LAYER_LOCATION,SoulFireballEntityModel::createBodyLayer);
            modelLayers.put(HatredfireBoltModel.LAYER_LOCATION, HatredfireBoltModel::createBodyLayer);
            modelLayers.put(SoulBoomModel.LAYER_LOCATION, SoulBoomModel::createBodyLayer);
            modelLayers.put(WarmingLayerModel.LAYER_LOCATION, WarmingLayerModel::createBodyLayer);
            modelLayers.put(SoulFireHitboxEntityModel.LAYER_LOCATION, SoulFireHitboxEntityModel::createBodyLayer);
            modelLayers.put(SoulFireBombRenderer.MODEL_LOCATION,SoulFireBombRenderer::createSkullLayer);
            modelLayers.put(FireMonolithEntityModel.LAYER_LOCATION, FireMonolithEntityModel::createBodyLayer);
            modelLayers.put(EphemoceraModel.LAYER_LOCATION, EphemoceraModel::createBodyLayer);
            modelLayers.put(SoulfugueModel.LAYER_LOCATION, SoulfugueModel::createBodyLayer);

            modelLayers.put(BreadOfWarModel.BREAD_OF_WAR, BreadOfWarModel::createBodyLayer);
            modelLayers.put(RotatingRoastMeatModel.ROTATING_ROAST_MEAT,RotatingRoastMeatModel::createBodyLayer);
            modelLayers.put(SnifferSaddleModel.LAYER_LOCATION, SnifferSaddleModel::createBodyLayer);
            modelLayers.put(SnifferSaddleUpgradedModel.LAYER_LOCATION, SnifferSaddleUpgradedModel::createBodyLayer);
            modelLayers.put(BakaHelmModel.LAYER_LOCATION, BakaHelmModel::createBodyLayer);
            modelLayers.put(BladeEnergyModel.BLADE_ENERGY, BladeEnergyModel::createBodyLayer);

            for (Map.Entry<ModelLayerLocation, Supplier<LayerDefinition>> entry : modelLayers.entrySet()) {
                event.registerLayerDefinition(entry.getKey(), entry.getValue());
            }
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ImmortalersDelightBlockEntityTypes.SIGN.get(), ImmortalersDelightSignRenderer::new);
            event.registerBlockEntityRenderer(ImmortalersDelightBlockEntityTypes.HANGING_SIGN.get(), ImmortalersDelightHangingSignRenderer::new);
            event.registerBlockEntityRenderer(ImmortalersDelightBlocks.ANCIENT_STOVE_ENTITY.get(), AncientStoveBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(ImmortalersDelightBlocks.SUPPORT_BLOCK_ENTITY.get(), SupportBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(ImmortalersDelightBlocks.UNFINISHED_TANGYUAN_ENTITY.get(),TangyuanBlockEntityRenderer::new);
            event.registerBlockEntityRenderer(ImmortalersDelightBlocks.SUSPICIOUS_ASH_PILE_BLOCK_ENTITY.get(),NaanPitBlockRenderer::new);
            event.registerBlockEntityRenderer(ImmortalersDelightBlocks.ROTATING_ROAST_MEAT_ENTITY.get(),RotatingRoastMeatRenderer::new);
            event.registerBlockEntityRenderer(ImmortalersDelightBlocks.SOUL_INFUSER_ENTITY.get(),SoulInfuserRenderer::new);

            event.registerEntityRenderer(ImmortalersDelightEntities.SKELVERFISH_AMBUSHER.get(), SkelverfishRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SKELVERFISH_BOMBER.get(), SkelverfishBomberRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SKELVERFISH_THRASHER.get(), SkelverfishThrasherRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.STRANGE_ARMOUR_STAND.get(), StrangeArmourStandRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SCAVENGER.get(), ScavengerRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.ANCIENT_MECHANISM_COMMANDER.get(), AncientMechanismCommanderRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.TERRACOTTA_GOLEM.get(), TerracottaGolemRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SURVEYOR_FANG.get(),SurveyorFangRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.BASE_EFFECT_CLOUD.get(),EffectCloudBaseRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.REDGOLD_ORB.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.GAS_EFFECT_CLOUD.get(), GasCloudRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.WARPED_LAUREL_HITBOX.get(), WarpedLaurelHitBoxRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.KI_BLAST.get(), KiBlastRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.CAUSTIC_ESSENTIAL_OIL.get(), ToxicGasGrenadeRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.ANCIENT_MECHANISM_DYNAMITE.get(), AncientMechanismDynamiteRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.MOON_ARROW_HITBOX.get(),MoonArrowHitboxRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.BLAZING_OBSIDIAN_WALNUT.get(),BlazingObsidianWalnutEntityRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.XIA_PIECES.get(),XiaPiecesHitboxRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SOUL_FIREBALL.get(),SoulFireballEntityRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.HATREDFIRE_BOLT.get(), HatredfireBoltRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.BLADE_ENERGY.get(), BladeEnergyRender::new);
//            event.registerEntityRenderer(ImmortalersDelightEntities.HIJACKED_SOUL_INFUSER.get(), HijackedSoulInfuserRenderer::new);

            event.registerEntityRenderer(ImmortalersDelightEntities.HIJACKED_SOUL_INFUSER.get(), HijackedSoulInfuserRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SOUL_FIRE_HITBOX.get(), SoulFireHitboxEntityRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.HATREDFIRE_HITBOX.get(), HatredFireHitBoxEntityRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.PIERCE_SOUL.get(), PierceSoulEntityRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.FOCUSED_SOUL.get(), SoulInfuserTargetRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SHADOW_OF_REVENANT.get(), FireMonolithRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.EPHEMOCERA.get(), EphemoceraEntityRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SOULFUGUE.get(), SoulfugueEntityRenderer::new);
            event.registerEntityRenderer(ImmortalersDelightEntities.SOUL_FIRE_BOMB.get(), SoulFireBombRenderer::new);
        }

        @SubscribeEvent
        public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
            // 获取嗅探兽渲染器并添加鞍座层
            var snifferRenderer = event.getRenderer(EntityType.SNIFFER);
            if (snifferRenderer instanceof net.minecraft.client.renderer.entity.SnifferRenderer renderer) {
                renderer.addLayer(new com.renyigesai.immortalers_delight.client.renderer.entity.layer.SnifferSaddleLayer(
                    renderer,
                    new SnifferSaddleModel<>(event.getEntityModels().bakeLayer(SnifferSaddleModel.LAYER_LOCATION)),
                    new SnifferSaddleUpgradedModel<>(event.getEntityModels().bakeLayer(SnifferSaddleUpgradedModel.LAYER_LOCATION))
                ));
            }
        }

        @SubscribeEvent
        public static void onAdditionalModel(ModelEvent.RegisterAdditional event){
            event.register(new ResourceLocation(MODID,"item/wakimaya_tanto_render"));
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
//            EntityRenderers.register(ImmortalersDelightEntities.IMMORTAL_BOAT.get(), pContext -> new ImmortalersBoatRenderer(pContext, false));
//            EntityRenderers.register(ImmortalersDelightEntities.ANCIENT_WOOD_BOAT.get(), pContext -> new AncientWoodBoatRenderer(pContext, false));
//            EntityRenderers.register(ImmortalersDelightEntities.IMMORTAL_CHEST_BOAT.get(), pContext -> new ImmortalersBoatRenderer(pContext, true));
//            EntityRenderers.register(ImmortalersDelightEntities.ANCIENT_WOOD_CHEST_BOAT.get(), pContext -> new AncientWoodBoatRenderer(pContext, true));
//            ItemBlockRenderTypes.setRenderLayer(ImmortalersDelightBlocks.LEISAMBOO_DOOR.get(), RenderType.cutout());
//            MenuScreens.register(ImmortalersDelightMenuTypes.ENCHANTAL_COOLER_MENU.get(), EnchantalCoolerScreen::new);
            // 注册UI界面
//            MenuScreens.register(ImmortalersDelightMenuTypes.TERRACOTTA_GOLEM_MENU.get(), TerracottaGolemScreen::new);

            event.enqueueWork(()->
                    {
                        EntityRenderers.register(ImmortalersDelightEntities.IMMORTAL_BOAT.get(), pContext -> new ImmortalersBoatRenderer(pContext, false));
                        EntityRenderers.register(ImmortalersDelightEntities.ANCIENT_WOOD_BOAT.get(), pContext -> new AncientWoodBoatRenderer(pContext, false));
                        EntityRenderers.register(ImmortalersDelightEntities.IMMORTAL_CHEST_BOAT.get(), pContext -> new ImmortalersBoatRenderer(pContext, true));
                        EntityRenderers.register(ImmortalersDelightEntities.ANCIENT_WOOD_CHEST_BOAT.get(), pContext -> new AncientWoodBoatRenderer(pContext, true));
                        ItemBlockRenderTypes.setRenderLayer(ImmortalersDelightBlocks.LEISAMBOO_DOOR.get(), RenderType.cutout());
                        ItemBlockRenderTypes.setRenderLayer(ImmortalersDelightBlocks.A_BUSH_DOOR.get(), RenderType.cutout());
                        ItemBlockRenderTypes.setRenderLayer(ImmortalersDelightBlocks.A_BUSH_TRAPDOOR.get(), RenderType.cutout());
                        MenuScreens.register(ImmortalersDelightMenuTypes.ENCHANTAL_COOLER_MENU.get(), EnchantalCoolerScreen::new);
                        MenuScreens.register(ImmortalersDelightMenuTypes.TERRACOTTA_GOLEM_MENU.get(), TerracottaGolemScreen::new);
                        MenuScreens.register(ImmortalersDelightMenuTypes.ANTIQUE_BAG_MENU.get(), AntiqueBagScreen::new);
                        MenuScreens.register(ImmortalersDelightMenuTypes.SOUL_INFUSER_MENU.get(), SoulInfuserScreen::new);
                        MenuScreens.register(ImmortalersDelightMenuTypes.LARGE_CABINET_MENU.get(), LargeCabinetScreen::new);
                        registerItemProperties();
                        WeakWitherHealthOverlay.init();
                        WeakPoisonHealthOverlay.init();
                        AftertasteHungerOverlay.init();
                        KeepFastHungerOverlay.init();
                        BurnTheBoatsHealthOverlay.init();
                    }
            );
            // Some client setup code
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
//            WeakWitherHealthOverlay.init();
//            WeakPoisonHealthOverlay.init();
//            AftertasteHungerOverlay.init();
//            KeepFastHungerOverlay.init();
//            BurnTheBoatsHealthOverlay.init();
        }

        @SubscribeEvent
        public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
            event.register(ItemTESRenderer.COLUMNAR_GOLD_BLADE_MODEL);
            // 注册额外需要烘焙的模型
            event.register(LightsaberItemRenderer.SOUL_SWORD_MODEL_LOC);
            event.register(LightsaberItemRenderer.HATRED_FIRE_GREATSWORD_MODEL_LOC);
            event.register(LightsaberItemRenderer.HATRED_FIRE_ESTOC_MODEL_LOC);
            event.register(LightsaberItemRenderer.HATRED_FIRE_DUAL_TIPPED_SPEAR_MODEL_LOC);
        }

        public static void registerItemProperties() {
            ResourceLocation filled = new ResourceLocation(MODID, "filled");
            ItemProperties.register(ImmortalersDelightItems.SOUL_STAKE.get(), filled,
                    (stack, level, entity, seed) -> SoulStakeItem.isFilled(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ImmortalersDelightItems.FRAGILE_SOUL_STAKE.get(), filled,
                    (stack, level, entity, seed) -> SoulStakeItem.isFilled(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ImmortalersDelightItems.DEBUG_ITEM.get(), new ResourceLocation(MODID + "_" + "model_type"), (stack, world, entity, seed) -> stack.getDamageValue());
            ItemProperties.register(ImmortalersDelightItems.SMOLDERING_SPLIT_AXE.get(), new ResourceLocation(MODID + "_" + "smoldering"),
                    (stack, world, entity, seed) -> SmolderingSplitAxeItem.isBurning(stack) ? 1.0F : 0.0F);
            ItemProperties.register(ImmortalersDelightItems.REPEATING_CROSSBOW.get(), new ResourceLocation(MODID + "_" + "pull"), (stack, world, entity, seed) -> {
                if (entity == null || entity.getUseItem() != stack) {
                    return 0.0F;
                } else {
                    return RepeatingCrossbowItem.isModCharged(stack) ? 0.0F : (float)(stack.getUseDuration() - entity.getUseItemRemainingTicks()) / RepeatingCrossbowItem.getChargeDuration(stack);
                }
            });
            ItemProperties.register(ImmortalersDelightItems.REPEATING_CROSSBOW.get(), new ResourceLocation(MODID + "_" + "pulling"), (stack, world, entity, seed) -> {
                return entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !RepeatingCrossbowItem.isModCharged(stack) ? 1.0F : 0.0F;
            });
            ItemProperties.register(ImmortalersDelightItems.REPEATING_CROSSBOW.get(), new ResourceLocation(MODID + "_" + "charged"), (stack, world, entity, seed) -> {
                return RepeatingCrossbowItem.isModCharged(stack) ? 1.0F : 0.0F;
            });
            ItemProperties.register(ImmortalersDelightItems.REPEATING_CROSSBOW.get(), new ResourceLocation(MODID + "_" + "firework"), (stack, world, entity, seed) -> {
                return RepeatingCrossbowItem.isModCharged(stack) && RepeatingCrossbowItem.containsChargedModProjectile(stack,Items.FIREWORK_ROCKET) ? 1.0F : 0.0F;
            });
            ItemProperties.register(ImmortalersDelightItems.LARGE_COLUMN.get(), new ResourceLocation(MODID + "_" + "blocking"), (stack, world, entity, seed) -> {
                return  entity != null &&  entity.isUsingItem() &&  entity.getUseItem() == stack ? 1.0F : 0.0F;
            });
            ItemProperties.register(ImmortalersDelightItems.JENG_NANU.get(), new ResourceLocation(MODID + "_" + "blocking"), (stack, world, entity, seed) -> {
                return  entity != null &&  entity.isUsingItem() &&  entity.getUseItem() == stack ? 1.0F : 0.0F;
            });
            ItemProperties.register(ImmortalersDelightItems.WAKIMAYA_TANTO.get(), new ResourceLocation(MODID + "_" + "progress"), (stack, world, entity, seed) -> {
                if (stack.getItem() instanceof WakimayaTantoItem){
                    return WakimayaTantoItem.getBladeEnergyCooling(stack) >= 0.25f && WakimayaTantoItem.getBladeEnergyCooling(stack) < 0.45F ? 1.0F : 0.0F;
                }
                return  0.0F;
            });
        }

        @SubscribeEvent
        public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
            // 使用 event.registerAboveAll 方法将 Hud 的实例注册为最高优先级的 HUD 覆盖
            // 第一个参数是一个 ResourceLocation 对象，用于指定 HUD 的唯一标识符
            // 第二个参数是 Hud 的单例对象，通过 Hud.getInstance() 获取
            event.registerAboveAll("infernal_forging_hud", InfernalForgingHUD.getInstance());
            event.registerAboveAll("crisp_fortitude_hud", CrispFortitudeHUD.getInstance());
            event.registerAboveAll("food_progress", FoodProgressIndicatorHUD.getInstance());
            event.registerAboveAll("fight_progress", FightProgressHUD.getInstance());
        }

        @SubscribeEvent
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            EntityModelSet modelSet = event.getEntityModels();

            // 1. 为玩家的所有皮肤模型注入
            for (String skinType : event.getSkins()) {
                PlayerRenderer playerRenderer = event.getSkin(skinType);
                if (playerRenderer != null) {
                    playerRenderer.addLayer(new BakaHelmLayer<>(playerRenderer, modelSet));
                }
            }

            // 2. 遍历整个实体注册表，通过辅助方法绕过泛型推导限制
            for (EntityType<?> entityType : ForgeRegistries.ENTITY_TYPES) {
                try {
                    processEntityType(entityType, event, modelSet);
                } catch (Exception e) {
                    // 防御外部 Mod 的异常渲染器
                }
            }
        }

        // 辅助方法：通过泛型 T extends LivingEntity 捕获类型
        @SuppressWarnings("unchecked")
        private static <T extends LivingEntity> void processEntityType(
                EntityType<?> entityType, EntityRenderersEvent.AddLayers event, EntityModelSet modelSet) {

            // 强转为 LivingEntity 约束的 EntityType
            EntityType<T> livingEntityType = (EntityType<T>) entityType;

            // 此时匹配 event.getRenderer 的泛型签名约束
            LivingEntityRenderer<T, ? extends EntityModel<T>> renderer = event.getRenderer(livingEntityType);

            if (renderer != null) {
                // 检查主模型是否为人型模型 (HumanoidModel)
                if (renderer.getModel() instanceof HumanoidModel<?>) {
                    // 进一步强转并安全挂载 Layer
                    LivingEntityRenderer<T, HumanoidModel<T>> humanoidRenderer =
                            (LivingEntityRenderer<T, HumanoidModel<T>>) renderer;

                    humanoidRenderer.addLayer(new BakaHelmLayer<>(humanoidRenderer, modelSet));
                }
            }
        }

        @SuppressWarnings("unchecked")
        private static <T extends LivingEntity, M extends HumanoidModel<T>> void tryAddBakaHelmLayer(
                LivingEntityRenderer<?, ?> renderer, EntityModelSet modelSet) {
            LivingEntityRenderer<T, M> castedRenderer = (LivingEntityRenderer<T, M>) renderer;
            castedRenderer.addLayer(new BakaHelmLayer<>(castedRenderer, modelSet));
        }

    }

    public static ResourceLocation prefix(String name) {
        return new ResourceLocation(MODID, name.toLowerCase(Locale.ROOT));
    }
}
