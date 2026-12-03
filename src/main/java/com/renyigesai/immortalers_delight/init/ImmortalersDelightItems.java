package com.renyigesai.immortalers_delight.init;

import com.google.common.collect.Sets;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.api.annotation.ItemData;
import com.renyigesai.immortalers_delight.entities.boat.ImmortalersBoat;
import com.renyigesai.immortalers_delight.entities.boat.ImmortalersChestBoat;
import com.renyigesai.immortalers_delight.fluid.ImmortalersDelightFluids;
import com.renyigesai.immortalers_delight.item.*;
//import com.renyigesai.immortalers_delight.util.datautil.worlddata.BaseImmortalWorldData;
import com.renyigesai.immortalers_delight.item.antique.AlfalfaMassItem;
import com.renyigesai.immortalers_delight.item.antique.AntiqueBagItem;
import com.renyigesai.immortalers_delight.item.antique.NoBurningFireItem;
import com.renyigesai.immortalers_delight.item.antique.RaggedPaperClipsItem;
import com.renyigesai.immortalers_delight.item.food.*;
import com.renyigesai.immortalers_delight.item.food.obsidian_walnut.BakedObsidianWalnutItem;
import com.renyigesai.immortalers_delight.item.food.obsidian_walnut.BlazingObsidianWalnutItem;
import com.renyigesai.immortalers_delight.item.food.obsidian_walnut.ObsidianWalnutItem;
import com.renyigesai.immortalers_delight.item.food.obsidian_walnut.PieBoostFoodItem;
import com.renyigesai.immortalers_delight.item.weapon.*;
import com.renyigesai.immortalers_delight.potion.PrehistoricPowersMobEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.item.DrinkableItem;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Supplier;


public class ImmortalersDelightItems {
    public static final DeferredRegister<Item> REGISTER = DeferredRegister.create(ForgeRegistries.ITEMS, ImmortalersDelightMod.MODID);

    public static LinkedHashSet<RegistryObject<Item>> CREATIVE_TAB_ITEMS = Sets.newLinkedHashSet();

    public static final String OFF_MAIN = ImmortalersDelightMod.MODID + "_decorative_blocks";
    public static final String NOT = ImmortalersDelightMod.MODID + "_not";

    public static final RegistryObject<Item> DEBUG_ITEM;

    /*系列装饰方块--姬海棠*/

    /*捆装类物品*/

    @ItemData(zhCn = "远古花蜜果冻冰",model = ItemData.ModelType.CUSTOM,group = NOT)
    public static final RegistryObject<Item> ANCIENT_NECTAR_JELLY;
    @ItemData(zhCn = "白垩玉黍粒袋",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> EVOLUTCORN_GRAIN_BAG;
    @ItemData(zhCn = "箱装姬海棠",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_CRATE;
    @ItemData(zhCn = "箱装珍珠棱蕉",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_CRATE;
    @ItemData(zhCn = "白垩玉黍捆",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> EVOLUTCORN_BLOCK;
    @ItemData(zhCn = "瓦斯麦捆",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> KWAT_WHEAT_BLOCK;
    @ItemData(zhCn = "古苜蓿捆",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ALFALFA_BLOCK;
    @ItemData(zhCn = "溪竹块",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_BLOCK;
    @ItemData(zhCn = "瓦斯麦种袋",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> KWAT_WHEAT_SEEDS_BAG;

    /*系列装饰方块--溪竹*/

    /*系列装饰方块--棱蕉*/


    /*系列装饰方块--嗅探兽毛*/
    @ItemData(zhCn = "嗅探兽毛块",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> SNIFFER_FUR_BLOCK;
    @ItemData(zhCn = "嗅探兽毛榻榻米方块",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item> SNIFFER_FUR_TATAMI;
    @ItemData(zhCn = "嗅探兽毛长榻榻米垫",group = OFF_MAIN)
    public static final RegistryObject<Item> SNIFFER_FUR_FULL_TATAMI_MAT;
    @ItemData(zhCn = "嗅探兽毛短榻榻米垫",group = OFF_MAIN)
    public static final RegistryObject<Item> SNIFFER_FUR_HALF_TATAMI_MAT;
    @ItemData(zhCn = "嗅探兽鞍")
    public static final RegistryObject<Item> SNIFFER_SADDLE;
    @ItemData(zhCn = "生活升级", enUs = "Utility Upgrade", model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> SNIFFER_SADDLE_UPGRADE;
    @ItemData(zhCn = "嗅探兽三座鞍升级套件", enUs = "Sniffer Three-Seat Saddle Upgrade", model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> SNIFFER_THREE_SEAT_UPGRADE;

    /**主物品栏物品**/

    /*工作方块*/
    @ItemData(zhCn = "魔凝机",model = ItemData.ModelType.BLOCK)
    public static final RegistryObject<Item> ENCHANTAL_COOLER;
    @ItemData(zhCn = "远古炉灶",model = ItemData.ModelType.BLOCK)
    public static final RegistryObject<Item> ANCIENT_STOVE;
    @ItemData(zhCn = "风化远古炉灶",model = ItemData.ModelType.BLOCK)
    public static final RegistryObject<Item> EXPOSED_ANCIENT_STOVE;
    @ItemData(zhCn = "锈蚀远古炉灶",model = ItemData.ModelType.BLOCK)
    public static final RegistryObject<Item> WEATHERED_ANCIENT_STOVE;
    @ItemData(zhCn = "氧化远古炉灶",model = ItemData.ModelType.BLOCK)
    public static final RegistryObject<Item> OXIDIZED_ANCIENT_STOVE;
    @ItemData(zhCn = "凃蜡的远古炉灶",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> WAXED_ANCIENT_STOVE;
    @ItemData(zhCn = "凃蜡的风化远古炉灶",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> WAXED_EXPOSED_ANCIENT_STOVE;
    @ItemData(zhCn = "凃蜡的锈蚀远古炉灶",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> WAXED_WEATHERED_ANCIENT_STOVE;
    @ItemData(zhCn = "凃蜡的氧化远古炉灶",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> WAXED_OXIDIZED_ANCIENT_STOVE;

    /*工具和武器*/
    @ItemData(zhCn = "谷物香囊")
    public static final RegistryObject<Item> SACHETS;
    @ItemData(zhCn = "攀绳")
    public static final RegistryObject<Item> CLIMBING_ROPE;
    @ItemData(zhCn = "龙骨钎【WIP】",enUs = "Drill Rod Wand【WIP】",model = ItemData.ModelType.TOOL,group = NOT)
    public static final RegistryObject<Item> DRILL_ROD_WAND;
    @ItemData(zhCn = "锈蚀古刀",model = ItemData.ModelType.TOOL)
    public static final RegistryObject<Item> RUSTY_ANCIENT_BLADE;
    @ItemData(zhCn = "新硎古刀",model = ItemData.ModelType.TOOL)
    public static final RegistryObject<Item> ANCIENT_BLADE;
    @ItemData(zhCn = "阴燃分段斧",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> SMOLDERING_SPLIT_AXE;
    @ItemData(zhCn = "柱状金",model = ItemData.ModelType.GENERAL)
    public static final RegistryObject<Item> COLUMNAR_GOLD;
    @ItemData(zhCn = "盘错金球",model = ItemData.ModelType.GENERAL)
    public static final RegistryObject<Item> REDGOLD_ORB;
    @ItemData(zhCn = "柱状金刃",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> COLUMNAR_GOLD_BLADE;
    @ItemData(zhCn = "柱状金镐",model = ItemData.ModelType.TOOL)
    public static final RegistryObject<Item> COLUMNAR_GOLD_PICKAXE;
    @ItemData(zhCn = "灾厄匕首",model = ItemData.ModelType.TOOL)
    public static final RegistryObject<Item> PILLAGER_KNIFE;
    @ItemData(zhCn = "骨质匕首",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> BONE_KNIFE;
    @ItemData(zhCn = "手持式砂轮",model = ItemData.ModelType.TOOL)
    public static final RegistryObject<Item> GRINDSTONE_HAMMER;
    @ItemData(zhCn = "古代连弩",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> REPEATING_CROSSBOW;
    @ItemData(zhCn = "汤勺",model = ItemData.ModelType.TOOL)
    public static final RegistryObject<Item> SPOON;
    @ItemData(zhCn = "刷子",model = ItemData.ModelType.CUSTOM,group = NOT)
    public static final RegistryObject<Item> BRUSH;
    @ItemData(zhCn = "嗅探兽毛刷")
    public static final RegistryObject<Item> SNIFFER_FUR_BRUSH;
    @ItemData(zhCn = "绯炵金纱")
    public static final RegistryObject<Item> GOLDEN_FABRIC_VEIL;
    @ItemData(zhCn = "若宫太刀",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> WAKIMAYA_TANTO;
    @ItemData(zhCn = "易碎天魂桩", enUs = "Fragile Soul Stake", model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> FRAGILE_SOUL_STAKE;
    @ItemData(zhCn = "天魂桩", enUs = "Soul Stake", model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> SOUL_STAKE;
    @ItemData(zhCn = "古物包")
    public static final RegistryObject<Item> ANTIQUE_BAG;
    @ItemData(zhCn = "苜蓿团块")
    public static final RegistryObject<Item> ALFALFA_MASS;
    @ItemData(zhCn = "碎镇纸")
    public static final RegistryObject<Item> RAGGED_PAPER_CLIPS;
    @ItemData(zhCn = "无灼火")
    public static final RegistryObject<Item> NO_BURNING_FIRE;
    @ItemData(zhCn = "刺魂针",model = ItemData.ModelType.CUSTOM,group = NOT)
    public static final RegistryObject<Item> SOUL_SWORD;
    @ItemData(zhCn = "戾怒之断",enUs = "Wrathcleaver",model = ItemData.ModelType.CUSTOM,group = NOT)
    public static final RegistryObject<Item> HATRED_FIRE_GREATSWORD;
    @ItemData(zhCn = "执迷之刺",enUs = "Obsesspierce",model = ItemData.ModelType.CUSTOM,group = NOT)
    public static final RegistryObject<Item> HATRED_FIRE_ESTOC;
    @ItemData(zhCn = "迷惘之舞",enUs = "Delirtwirl",model = ItemData.ModelType.CUSTOM,group = NOT)
    public static final RegistryObject<Item> HATRED_FIRE_DUAL_TIPPED_SPEAR;

    /*合成材料*/
    @ItemData(zhCn = "金丝织缕")
    public static final RegistryObject<Item> GOLDEN_FABRIC;
    @ItemData(zhCn = "嗅探兽毛")
    public static final RegistryObject<Item> SNIFFER_FUR;
    @ItemData(zhCn = "菅板材")
    public static final RegistryObject<Item> TRAVAPLANK;

    /*种子和果实*/
    @ItemData(zhCn = "白垩玉黍")
    public static final RegistryObject<Item> EVOLUTCORN;
    @ItemData(zhCn = "棱蕉")
    public static final RegistryObject<Item> PEARLIP;
    @ItemData(zhCn = "棱珠",
              zhInfo = "由嗅探兽在丛林、竹林、稀疏丛林挖掘获得。",
              enInfo = "It is obtained by sniffing beasts digging in the jungle, bamboo forest, and sparse jungle."
    )
    public static final RegistryObject<Item> PEARLIPEARL;
    @ItemData(zhCn = "姬海棠果")
    public static final RegistryObject<Item> HIMEKAIDO;
    @ItemData(zhCn = "金姬海棠果")
    public static final RegistryObject<Item> GOLDEN_HIMEKAIDO;
    @ItemData(zhCn = "金魔法果",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> ENCHANTED_GOLDEN_HIMEKAIDO;
    @ItemData(zhCn = "含茶竹节",
            zhInfo = "由嗅探兽在河流、冻河挖掘获得。",
            enInfo = "It is obtained by sniffing beasts digging in rivers and frozen rivers."
    )
    public static final RegistryObject<Item> CONTAINS_TEA_LEISAMBOO;
    @ItemData(zhCn = "菅米",
            zhInfo = "由嗅探兽在草甸、冰封山峰、尖峭山峰、裸岩山峰、积雪的山坡、樱花树林挖掘获得。",
            enInfo = "It is obtained by sniffing beasts digging in meadows, frozen peaks, steep peaks, bare rock peaks, snowy slopes, and cherry blossom forests."
    )
    public static final RegistryObject<Item> TRAVARICE;
    @ItemData(zhCn = "菅米粉")
    public static final RegistryObject<Item> TRAVA_RICE_FLOUR;
    @ItemData(zhCn = "瓦斯麦")
    public static final RegistryObject<Item> KWAT_WHEAT;
    @ItemData(zhCn = "古苜蓿")
    public static final RegistryObject<Item> ALFALFA;
    @ItemData(zhCn = "诡怨桂果")
    public static final RegistryObject<Item> WARPED_LAUREL;
    @ItemData(zhCn = "冰蛟果",
            zhInfo = "由嗅探兽在冰刺之地挖掘获得。",
            enInfo = "Obtained by sniffing beasts digging in the Ice Spike Land."
    )
    public static final RegistryObject<Item> GELPITAYA;
    @ItemData(zhCn = "烬烟杆",
            enUs = "A'bush")
    public static final RegistryObject<Item> A_BUSH;
    @ItemData(zhCn = "烬烟杆种子",
            enUs = "A'bush Seeds",
            model = ItemData.ModelType.CUSTOM,
            zhInfo = "由嗅探兽在下界荒地挖掘获得。",
            enInfo = "Dug up by sniffers in the Nether Wastes."
    )
    public static final RegistryObject<Item> A_BUSH_SEEDS;
    @ItemData(zhCn = "既望芜菁")
    public static final RegistryObject<Item> SEXTLOTUS_ROOT;
    @ItemData(zhCn = "氧葡萄",
            zhInfo = "氧葡萄植株自然生成于海底神殿。",
            enInfo = "Oxygen grape plants naturally grow in the undersea temple."
    )
    public static final RegistryObject<Item> OXYGRAPE;

    @ItemData(zhCn = "白垩玉黍粒",
            zhInfo = "由嗅探兽在平原、雪原、草甸、向日葵平原挖掘获得。",
            enInfo = "It was obtained by the sniffing animals by digging in the plains, snowfields, meadows and sunflower plains."
    )
    public static final RegistryObject<Item> EVOLUTCORN_GRAINS;
    @ItemData(zhCn = "姬海棠种子",
            zhInfo = "由嗅探兽在森林、繁花森林、桦木森林、原始桦木森林 、黑森林、雪林挖掘获得。",
            enInfo = "It can be obtained by digging in the Forest, Flower Forest, Birch Forest, Primeval Birch Forest, Black Forest, and Snow Forest using a Sniffing Beast."
    )
    public static final RegistryObject<Item> HIMEKAIDO_SEED;
    @ItemData(zhCn = "瓦斯麦种子",
            zhInfo = "由嗅探兽在绯红森林挖掘获得。",
            enInfo = "Obtained by sniffing beasts in the Crimson Forest.")
    public static final RegistryObject<Item> KWAT_WHEAT_SEEDS;
    @ItemData(zhCn = "古苜蓿种子",
            zhInfo = "由嗅探兽在任意群系挖掘获得。",
            enInfo = "Obtained by sniffing beasts in any biome.")
    public static final RegistryObject<Item> ALFALFA_SEEDS;
    @ItemData(zhCn = "诡怨桂种子",
            zhInfo = "由嗅探兽在诡异森林挖掘获得。",
            enInfo = "Obtained by sniffing beasts digging in the eerie forest."
    )
    public static final RegistryObject<Item> WARPED_LAUREL_SEEDS;
    @ItemData(zhCn = "冰蛟果种子")
    public static final RegistryObject<Item> GELPITAYA_SEEDS;
    @ItemData(zhCn = "既望莲子",
            zhInfo = "由嗅探兽在森林、繁花森林、桦木森林、原始桦木森林 、黑森林、雪林挖掘获得。",
            enInfo = "It can be obtained by digging in the Forest, Flower Forest, Birch Forest, Primeval Birch Forest, Black Forest, and Snow Forest with a Sniffing Beast."
    )
    public static final RegistryObject<Item> SEXTLOTUS_SEEDS;


    /*玉米系列物品*/

    @ItemData(zhCn = "烤白垩玉黍")
    public static final RegistryObject<Item> ROAST_EVOLUTCORN;
    @ItemData(zhCn = "烤白垩玉黍粒")
    public static final RegistryObject<Item> ROAST_EVOLUTCORN_CHOPS;
    @ItemData(zhCn = "爆黍花")
    public static final RegistryObject<Item> POPOLUTCORN;
    @ItemData(zhCn = "玉黍饭团")
    public static final RegistryObject<Item> CRETACEOUS_ZEA_BALL;
    @ItemData(zhCn = "缤纷谷串")
    public static final RegistryObject<Item> COLORFUL_GRILLED_SKEWERS;
    @ItemData(zhCn = "玉黍烙")
    public static final RegistryObject<Item> ZEA_PANCAKE;
    @ItemData(zhCn = "玉黍烙切片")
    public static final RegistryObject<Item> ZEA_PANCAKE_SLICE;
    @ItemData(zhCn = "玉黍酥皮")
    public static final RegistryObject<Item> EVOLUTCORN_PIE_CRUST;
    @ItemData(zhCn = "玉黍啤酒")
    public static final RegistryObject<Item> EVOLUTCORN_BEER;
    @ItemData(zhCn = "蛋挞坯")
    public static final RegistryObject<Item> CUSTARD_TART_PASTRY;
    @ItemData(zhCn = "玉黍硬糖")
    public static final RegistryObject<Item> EVOLUTCORN_HARD_CANDY;
    @ItemData(zhCn = "桶装白垩玉黍面糊")
    public static final RegistryObject<Item> EVOLUTCORN_PASTE_BUCKET;
    @ItemData(zhCn = "白垩玉黍面糊")
    public static final RegistryObject<Item> EVOLUTCORN_PASTE;
    @ItemData(zhCn = "白垩玉黍面包")
    public static final RegistryObject<Item> EVOLUTCORN_BREAD;
    @ItemData(zhCn = "玉黍饺子")
    public static final RegistryObject<Item> EVOLUTCORN_JIAOZI;
    @ItemData(zhCn = "千年竹")
    public static final RegistryObject<Item> MILLENIAN_BAMBOO;
    @ItemData(zhCn = "碗装千年竹")
    public static final RegistryObject<Item> BOWL_OF_MILLENIAN_BAMBOO;

    /*香蕉系列物品*/
    @ItemData(zhCn = "棱蕉壳")
    public static final RegistryObject<Item> PEARLIP_SHELL;
    @ItemData(zhCn = "热带沙拉")
    public static final RegistryObject<Item> PEATIC_MUSA_SALAD;
    @ItemData(zhCn = "珍珠棱蕉奶昔")
    public static final RegistryObject<Item> PEARLIP_MILK_SHAKE;
    @ItemData(zhCn = "珍珠棱蕉南瓜派")
    public static final RegistryObject<Item> PEARLIP_PUMPKIN_PIE;
    @ItemData(zhCn = "珍珠棱蕉蛋挞")
    public static final RegistryObject<Item> PEARLIPEARL_TART;
    @ItemData(zhCn = "蕉香蒸蛋")
    public static final RegistryObject<Item> PEARLIPEARL_EGGSTEAM;
    @ItemData(zhCn = "珍珠棱蕉果冻")
    public static final RegistryObject<Item> PEARLIP_JELLY;
    @ItemData(zhCn = "珍珠棱蕉派")
    public static final RegistryObject<Item> PEARLIP_PIE;
    @ItemData(zhCn = "珍珠棱蕉派切片")
    public static final RegistryObject<Item> PEARLIP_PIE_SLICE;
    @ItemData(zhCn = "冻棱蕉")
    public static final RegistryObject<Item> ICE_PEARLIP;
    @ItemData(zhCn = "巧克力棱蕉棒")
    public static final RegistryObject<Item> CHOCOLATE_PEARLIP_STICKS;
    @ItemData(zhCn = "完美夏冰")
    public static final RegistryObject<Item> PERFECT_SUMMER_ICE;
    @ItemData(zhCn = "黄昏冰淇淋")
    public static final RegistryObject<Item> TWILIGHT_GELATO;
    @ItemData(zhCn = "棱珠牛奶")
    public static final RegistryObject<Item> PEARLIP_BUBBLE_MILK;
    @ItemData(zhCn = "巧乐风")
    public static final RegistryObject<Item> CHOCOREEZE;
    @ItemData(zhCn = "热带果味风暴")
    public static final RegistryObject<Item> TROPICAL_FRUITY_CYCLONE;
    @ItemData(zhCn = "蕉盒鲑")
    public static final RegistryObject<Item> BANANA_BOX_SALMON;
    @ItemData(zhCn = "蕉盒鳕")
    public static final RegistryObject<Item> BANANA_BOX_COD;
    @ItemData(zhCn = "棱蕉寿司船")
    public static final RegistryObject<Item> PEARLIP_RICE_ROLL_BOAT;

    /*姬海棠系列物品*/
    @ItemData(zhCn = "马铃薯泥")
    public static final RegistryObject<Item> MASHED_POTATOES;
    @ItemData(zhCn = "毒马铃薯泥")
    public static final RegistryObject<Item> MASHED_POISONOUS_POTATO;
    @ItemData(zhCn = "果酱薯泥")
    public static final RegistryObject<Item> MASHED_POTATO_WITH_JAM;
    @ItemData(zhCn = "果酱毒薯泥")
    public static final RegistryObject<Item> MASHED_POISONOUS_POTATO_WITH_JAM;
    @ItemData(zhCn = "腐肉碎")
    public static final RegistryObject<Item> ROTTEN_FLESH_CUTS;
    @ItemData(zhCn = "姬海棠果酱")
    public static final RegistryObject<Item> HIMEKAIDO_JELLY;
    @ItemData(zhCn = "酸奶")
    public static final RegistryObject<Item> YOGURT;
    @ItemData(zhCn = "烤毒马铃薯")
    public static final RegistryObject<Item> BAKED_POISONOUS_POTATO;
    @ItemData(zhCn = "碗装四眼丸子")
    public static final RegistryObject<Item> BRAISED_SPIDER_EYES_IN_GRAVY;
    @ItemData(zhCn = "酱蘸腐肉")
    public static final RegistryObject<Item> DIPPED_ROTTEN_FLESH;
    @ItemData(zhCn = "腐肉酸奶脆")
    public static final RegistryObject<Item> CRISPY_YOGURT_ROTTEN_FLESH;
    @ItemData(zhCn = "烂茄肉汤")
    public static final RegistryObject<Item> MEATY_ROTTEN_TOMATO_BROTH;
    @ItemData(zhCn = "填馅毒马铃薯")
    public static final RegistryObject<Item> STUFFED_POISONOUS_POTATO;
    @ItemData(zhCn = "河豚寿司")
    public static final RegistryObject<Item> PUFFERFISH_ROLL;

    @ItemData(zhCn = "碗装的瓦罐烂肉炖")
    public static final RegistryObject<Item> BOWL_OF_STEWED_ROTTEN_MEAT_IN_CLAY_POT;
    @ItemData(zhCn = "鞑靼鸡肉")
    public static final RegistryObject<Item> TARTARE_CHICKEN;
    @ItemData(zhCn = "姬海棠酸奶派")
    public static final RegistryObject<Item> HIMEKAIDO_YOGURT_PIE;
    @ItemData(zhCn = "姬海棠酸奶派切片")
    public static final RegistryObject<Item> HIMEKAIDO_YOGURT_PIE_SLICE;

    @ItemData(zhCn = "极巨蛋挞")
    public static final RegistryObject<Item> GIANT_TART;
    @ItemData(zhCn = "极巨蛋挞切块")
    public static final RegistryObject<Item> GIANT_TART_SLICE;
    @ItemData(zhCn = "醉梦姬")
    public static final RegistryObject<Item> DREUMK_WINE;
    @ItemData(zhCn = "红楼冰淇淋")
    public static final RegistryObject<Item> SCARLET_GELATO;
    @ItemData(zhCn = "红楼大圣代")
    public static final RegistryObject<Item> SCARLET_SUNDAE;
    @ItemData(zhCn = "姬海棠茶泡饭")
    public static final RegistryObject<Item> HIMEKAIDO_CHAZUKE;
    @ItemData(zhCn = "姬海糖")
    public static final RegistryObject<Item> HIMEKANDY;
    @ItemData(zhCn = "瓦罐烂肉炖")
    public static final RegistryObject<Item> STEWED_ROTTEN_MEAT_POT;
    @ItemData(zhCn = "四眼丸子")
    public static final RegistryObject<Item> BRAISED_SPIDER_EYES_BLOCK;
    @ItemData(zhCn = "远古纤维")
    public static final RegistryObject<Item> ANCIENT_FIBER;


    /*
     溪竹相关物品
     */
    @ItemData(zhCn = "树叶茶")
    public static final RegistryObject<Item> LEAF_TEA;
    @ItemData(zhCn = "空竹杯")
    public static final RegistryObject<Item> EMPTY_BAMBOO_CUP;
    @ItemData(zhCn = "溪竹茶")
    public static final RegistryObject<Item> LEISAMBOO_TEA;
    @ItemData(zhCn = "冰红茶")
    public static final RegistryObject<Item> ICED_BLACK_TEA;
    @ItemData(zhCn = "棱珠奶茶")
    public static final RegistryObject<Item> PEARLIPEARL_MILK_TEA;
    @ItemData(zhCn = "棱珠奶绿")
    public static final RegistryObject<Item> PEARLIPEARL_MILK_GREEN;
    @ItemData(zhCn = "炉红茶")
    public static final RegistryObject<Item> STOVE_BLACK_TEA;
    @ItemData(zhCn = "叶绿茶")
    public static final RegistryObject<Item> LEAF_GREEN_TEA;
    @ItemData(zhCn = "英黄茶")
    public static final RegistryObject<Item> BRITISH_YELLOW_TEA;
    @ItemData(zhCn = "樱花棱蕉茶")
    public static final RegistryObject<Item> CHERRY_PEARLIPEARL_TEA;
    @ItemData(zhCn = "伶人露")
    public static final RegistryObject<Item> GLEEMAN_TEAR;
    @ItemData(zhCn = "水果茶")
    public static final RegistryObject<Item> FRUIT_TEA;
    @ItemData(zhCn = "溪竹茶饼")
    public static final RegistryObject<Item> LEISAMBOO_TEA_CAKE;


    /*
    通天菅相关
    */
    @ItemData(zhCn = "菅米饭")
    public static final RegistryObject<Item> COOKED_TRAVARICE;
    @ItemData(zhCn = "菅米八宝饭")
    public static final RegistryObject<Item> EIGHT_BERRY_TRAVARICE_CAKE;
    @ItemData(zhCn = "菅粥")
    public static final RegistryObject<Item> TRAVA_CONGEE;
    @ItemData(zhCn = "菅米加州卷",group = NOT)
    public static final RegistryObject<Item> TRAVA_CALIFORNIA_ROLL;
    @ItemData(zhCn = "切块菅米加州卷",group = NOT)
    public static final RegistryObject<Item> TRAVA_CALIFORNIA_ROLL_SLICE;
    @ItemData(zhCn = "菅粑")
    public static final RegistryObject<Item> TRAVA_BAO;
    @ItemData(zhCn = "菅米茶")
    public static final RegistryObject<Item> TRAVARICE_TEA;
    @ItemData(zhCn = "菅牧典")
    public static final RegistryObject<Item> TRAVEER;


    /*
    瓦斯麦相关物品
    */
    @ItemData(zhCn = "瓦斯麦面团")
    public static final RegistryObject<Item> KWAT_WHEAT_DOUGH;
    @ItemData(zhCn = "瓦斯麦浆")
    public static final RegistryObject<Item> KWAT_WHEAT_PASTE;
    @ItemData(zhCn = "瓦斯麦豆腐")
    public static final RegistryObject<Item> KWAT_WHEAT_DOUFU;
    @ItemData(zhCn = "炸瓦斯麦豆腐")
    public static final RegistryObject<Item> FRY_KWAT_WHEAT_DOUFU;
    @ItemData(zhCn = "臭豆腐")
    public static final RegistryObject<Item> STINKY_DOUFU;
    @ItemData(zhCn = "酿瓦斯麦豆腐")
    public static final RegistryObject<Item> SUTFFED_KWAT_WHEAT_DOUFU;
    @ItemData(zhCn = "麻婆豆腐")
    public static final RegistryObject<Item> MAPO_DOUFU;
    @ItemData(zhCn = "翡翠红玉汤")
    public static final RegistryObject<Item> JADE_AND_RUBY_SOUP;
    @ItemData(zhCn = "瓦斯麦吐司")
    public static final RegistryObject<Item> KWAT_WHEAT_TOAST;
    @ItemData(zhCn = "瓦斯麦吐司片")
    public static final RegistryObject<Item> KWAT_WHEAT_TOAST_SLICE;
    @ItemData(zhCn = "金瓦斯麦吐司")
    public static final RegistryObject<Item> GOLDEN_KWAT_TOAST;
    @ItemData(zhCn = "金瓦斯麦吐司片")
    public static final RegistryObject<Item> GOLDEN_KWAT_TOAST_SLICE;
    @ItemData(zhCn = "下界奶油面包浓汤")
    public static final RegistryObject<Item> NETHER_BREAD_CREAM_SOUP;
    @ItemData(zhCn = "下界奶油浓汤")
    public static final RegistryObject<Item> NETHER_CREAM_SOUP;
    @ItemData(zhCn = "下界奶油面包")
    public static final RegistryObject<Item> NETHER_CREAM_BREAD;
    @ItemData(zhCn = "下界巨无霸")
    public static final RegistryObject<Item> SUPER_KWAT_WHEAT_HAMBURGER;
    @ItemData(zhCn = "红魔鬼蛋糕")
    public static final RegistryObject<Item> SCARLET_DEVILS_CAKE;
    @ItemData(zhCn = "红魔鬼蛋糕切片")
    public static final RegistryObject<Item> SCARLET_DEVILS_CAKE_SLICE;
    @ItemData(zhCn = "大红包子")
    public static final RegistryObject<Item> RED_STUFFED_BUN;

    /*
    火把花相关物品
    */
    @ItemData(zhCn = "火花芥末")
    public static final RegistryObject<Item> TORCHFLOWER_MUSTARD;
    @ItemData(zhCn = "热嗨汤")
    public static final RegistryObject<Item> HOT_HI_SOUP;
    @ItemData(zhCn = "火热寿司")
    public static final RegistryObject<Item> INCANDESCENCE_SUSHI;
    @ItemData(zhCn = "火把花饼")
    public static final RegistryObject<Item> TORCHFLOWER_CAKE;
    @ItemData(zhCn = "火把花咖喱饭")
    public static final RegistryObject<Item> TORCHFLOWER_CURRY_RICE;
    @ItemData(zhCn = "特辣意面")
    public static final RegistryObject<Item> EXTRA_SPICY_PASTA;
    @ItemData(zhCn = "火花芥末曲奇")
    public static final RegistryObject<Item> TORCHFLOWER_COOKIE;
    @ItemData(zhCn = "灼菇披萨")
    public static final RegistryObject<Item> ROASTED_MUSHROOM_PIZZA;
    @ItemData(zhCn = "灼菇披萨片")
    public static final RegistryObject<Item> ROASTED_MUSHROOM_PIZZA_SLICE;


    /*酒水相关物品*/
    @ItemData(zhCn = "清水伏特加")
    public static final RegistryObject<Item> CLEAR_WATER_VODKA;
    @ItemData(zhCn = "火神鸡尾酒")
    public static final RegistryObject<Item> VULCAN_COKTAIL;
    @ItemData(zhCn = "地狱格瓦斯")
    public static final RegistryObject<Item> NETHER_KVASS;
    @ItemData(zhCn = "炼狱麦酒")
    public static final RegistryObject<Item> PURGATORY_ALE;
    @ItemData(zhCn = "猪灵踊")
    public static final RegistryObject<Item> PIGLIN_ODORI_SAKE;
    @ItemData(zhCn = "黏糊啤酒")
    public static final RegistryObject<Item> STICKY_BEER;

    /*ALFALFA*/
    @ItemData(zhCn = "古苜蓿七草粥")
    public static final RegistryObject<Item> ALFALFA_PORRIDGE;


    /*考古与冒险相关*/
    @ItemData(zhCn = "虫蚀的沙砾",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_GRAVEL;
    @ItemData(zhCn = "虫蚀的沙子",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_SAND;
    @ItemData(zhCn = "煤炭块？",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_COAL_BLOCK;
    @ItemData(zhCn = "铜块？",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_COPPER_BLOCK;
    @ItemData(zhCn = "铁块？",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_IRON_BLOCK;
    @ItemData(zhCn = "红石块？",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_REDSTONE_BLOCK;
    @ItemData(zhCn = "青金石块？",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_LAPIS_BLOCK;
    @ItemData(zhCn = "金块？",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_GOLD_BLOCK;
    @ItemData(zhCn = "绿宝石块？",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_EMERALD_BLOCK;
    @ItemData(zhCn = "钻石块？",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> INFESTED_DIAMOND_BLOCK;
//    @ItemData(zhCn = "Sniffer Rotating Roast Meat",model = ItemData.ModelType.CUSTOM,group = NOT)
//    public static final RegistryObject<Item> SNIFFER_ROTATING_ROAST_MEAT;
    @ItemData(zhCn = "生成 匿伏骷蛊<一点都没完成,备战2027年上半年>",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> SKELVERFISH_AMBUSHER_SPAWN_EGG;
    @ItemData(zhCn = "生成 高能骷蛊<一点都没完成,备战2027年上半年>",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> SKELVERFISH_BOMBER_SPAWN_EGG;
    @ItemData(zhCn = "生成 重锤骷蛊<一点都没完成,备战2027年上半年>",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> SKELVERFISH_THRASHER_SPAWN_EGG;
    @ItemData(zhCn = "生成 可疑的盔甲架<一点都没完成,备战2027年下半年>",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> STRANGE_ARMOUR_STAND_SPAWN_EGG;
    @ItemData(zhCn = "生成 陶瓦傀儡<一点都没完成,备战2027年下半年>",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> TERRACOTTA_GOLEM_SPAWN_EGG;
    @ItemData(zhCn = "生成 拼凑者",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> SCAVENGER_SPAWN_EGG;
    @ItemData(zhCn = "古械统领刷怪蛋",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> ANCIENT_MECHANISM_COMMANDER_SPAWN_EGG;

    @ItemData(zhCn = "古代口粮包")
    public static final RegistryObject<Item> SEALED_ANCIENT_RATIONS;
    @ItemData(zhCn = "尖刺栅栏",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item> SPIKE_BAR_BASE;

    /*诡怨藤*/

    @ItemData(zhCn = "卤鸡腿")
    public static final RegistryObject<Item> LU_CHICKEN_LEGS;
    @ItemData(zhCn = "下界汤")
    public static final RegistryObject<Item> NETHER_SOUP;
    @ItemData(zhCn = "红烧肉")
    public static final RegistryObject<Item> BRAISED_PORK;
    @ItemData(zhCn = "亚波伦蛋卷")
    public static final RegistryObject<Item> APOLLYON_CAKE_ROLL;
    @ItemData(zhCn = "诡怨灯",group = OFF_MAIN)
    public static final RegistryObject<Item> WARPED_LANTERN;
    @ItemData(zhCn = "月莲灯",group = OFF_MAIN)
    public static final RegistryObject<Item> SEXTLOTUS_LANTERN;


    /*瓶子草*/
    @ItemData(zhCn = "瓶子草荚果瓣")
    public static final RegistryObject<Item> PITCHER_POD_PETAL;
    @ItemData(zhCn = "瓶子草烤肉")
    public static final RegistryObject<Item> PITCHER_PLANT_BARBECUE;
    @ItemData(zhCn = "荚壳汉堡肉")
    public static final RegistryObject<Item> POD_SHELL_BURGER_MEAT;
    @ItemData(zhCn = "荚壳汉堡肉块")
    public static final RegistryObject<Item> POD_SHELL_BURGER_MEAT_CUBE;
    @ItemData(zhCn = "辛荚佳朵")
    public static final RegistryObject<Item> AROMATIC_POD_AFFOGATO;
    @ItemData(zhCn = "瓶子皇烧麦")
    public static final RegistryObject<Item> PITCHER_PLANT_SHAO_MAI;
    @ItemData(zhCn = "瓶子福袋饺")
    public static final RegistryObject<Item> PITCHER_PLANT_JIAO_ZI;
    @ItemData(zhCn = "芝香瓜果汁")
    public static final RegistryObject<Item> CHEESE_MELON_JUICE;
    @ItemData(zhCn = "瓶装芝香瓜果汁")
    public static final RegistryObject<Item> BOTTLE_MELON_JUICE;
    @ItemData(zhCn = "瓶子煲仔饭")
    public static final RegistryObject<Item> PITCHER_PLANT_CLAYPOT_RICE;
    @ItemData(zhCn = "碗装瓶子煲仔饭")
    public static final RegistryObject<Item> BOWL_PITCHER_PLANT_CLAYPOT_RICE;


    /*冰龙果*/
    @ItemData(zhCn = "冰蛟果肉")
    public static final RegistryObject<Item> GELPITAYA_FLESH;
    @ItemData(zhCn = "冰蛟棍")
    public static final RegistryObject<Item> GELPITAYA_ICEPOP;
    @ItemData(zhCn = "冰蛋挞")
    public static final RegistryObject<Item> GELPITAYA_TART;
    @ItemData(zhCn = "脆筒")
    public static final RegistryObject<Item> EGG_CONE;
    @ItemData(zhCn = "瓦斯麦汤")
    public static final RegistryObject<Item> KWAT_SOUP;
    @ItemData(zhCn = "冰瓦斯麦汤")
    public static final RegistryObject<Item> ICED_KWAT_SOUP;;
    @ItemData(zhCn = "归魂茶")
    public static final RegistryObject<Item> SOUL_TEA;
    @ItemData(zhCn = "汉堡肉寿司")
    public static final RegistryObject<Item> HAMBURGER_MEAT_SUSHI;
    @ItemData(zhCn = "红美玲")
    public static final RegistryObject<Item> HONG_MEI_LING;
    @ItemData(zhCn = "胡萝卜特饮")
    public static final RegistryObject<Item> CARROT_TEA;
    @ItemData(zhCn = "荚壳奶酪棒")
    public static final RegistryObject<Item> POD_PETAL_CHEESE_STICK;
    @ItemData(zhCn = "棱蕉啤酒")
    public static final RegistryObject<Item> PEARLIP_BEER;
    @ItemData(zhCn = "古苜蓿大列巴",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> LARGE_COLUMN;
    @ItemData(zhCn = "列巴切片")
    public static final RegistryObject<Item> LARGE_COLUMN_SLICE;
    @ItemData(zhCn = "麦腐味增汤")
    public static final RegistryObject<Item> KWAT_TOFU_MISO_SOUP;
    @ItemData(zhCn = "瓶张寿司")
    public static final RegistryObject<Item> PITCHER_SUSHI;
    @ItemData(zhCn = "石锅炖麦腐")
    public static final RegistryObject<Item> STONE_POT_KWAT_TOFU_STEW;
    @ItemData(zhCn = "碗装石锅炖麦腐")
    public static final RegistryObject<Item> BOWL_OF_KWAT_TOFU_STEW;
    @ItemData(zhCn = "溪茶冰")
    public static final RegistryObject<Item> LEISAMBOO_ICECREAM;
    @ItemData(zhCn = "小盒子的饺")
    public static final RegistryObject<Item> HAKO_JIAOZI;
    @ItemData(zhCn = "野蜂玉黍饼")
    public static final RegistryObject<Item> EVOLUTCORN_HONEYCOMB_CAKE;
    @ItemData(zhCn = "玉麦寿司")
    public static final RegistryObject<Item> KWAT_POCKET_SUSHI;
    @ItemData(zhCn = "玉黍挞")
    public static final RegistryObject<Item> EVOLUTCORN_MILLEFEUILLE;
    @ItemData(zhCn = "玉黍锅贴")
    public static final RegistryObject<Item> EVOLUTCORN_POT_STICKERS;
    @ItemData(zhCn = "玉黍雪糕")
    public static final RegistryObject<Item> EVOLUTCORN_ICECREAM;
    @ItemData(zhCn = "玉黍汁")
    public static final RegistryObject<Item> EVOLUTCORN_JUICE;
    @ItemData(zhCn = "熔烬烤馕",enUs = "Kümesh Non")
    public static final RegistryObject<Item> KU_MESH_NON;
    @ItemData(zhCn = "战争面包",enUs = "Jeng Nanu",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> JENG_NANU;
    @ItemData(zhCn = "熔烬烤馕切片",enUs = "Kümesh Non Slice")
    public static final RegistryObject<Item> KU_MESH_NON_SLICE;
    @ItemData(zhCn = "战争面包切片",enUs = "Jeng Nanu Slice")
    public static final RegistryObject<Item> JENG_NANU_SLICE;
    @ItemData(zhCn = "灼酒盗")
    public static final RegistryObject<Item> SHUTORCH;
    @ItemData(zhCn = "瓶子香肠")
    public static final RegistryObject<Item> PITCHER_SAUSAGE;
    @ItemData(zhCn = "诡异香肠")
    public static final RegistryObject<Item> BIZARRE_SAUSAGE;
    @ItemData(zhCn = "冷宫姬")
    public static final RegistryObject<Item> LONELY_SPIRIT_WINE;
    @ItemData(zhCn = "玉黍鸡腿堡")
    public static final RegistryObject<Item> EVOLUTCORN_CHICKEN_BURGER;
    @ItemData(zhCn = "瓦拉吉")
    public static final RegistryObject<Item> VARA_JI;
    @ItemData(zhCn = "烁金西瓜汁")
    public static final RegistryObject<Item> GLISTERING_WATERMELON_JUICE;
    @ItemData(zhCn = "凉拌麦腐")
    public static final RegistryObject<Item> COLD_KWAT_TOFU_SALAD;
    @ItemData(zhCn = "寒冽霜冠慕斯")
    public static final RegistryObject<Item> FROSTY_CROWN_MOUSSE;
    @ItemData(zhCn = "霜冠慕斯切片")
    public static final RegistryObject<Item> FROSTY_CROWN_MOUSSE_SLICE;
    @ItemData(zhCn = "冰披萨")
    public static final RegistryObject<Item> ICE_PIZZA;
    @ItemData(zhCn = "冰披萨片")
    public static final RegistryObject<Item> ICE_PIZZA_SLICE;
    @ItemData(zhCn = "玛格丽特酒冻")
    public static final RegistryObject<Item> FROZEN_MARGARITA_JELLY;
    @ItemData(zhCn = "炽烈精油")
    public static final RegistryObject<Item> CAUSTIC_ESSENTIAL_OIL;
    @ItemData(zhCn = "馕坯",model = ItemData.ModelType.CUSTOM)
    public static final RegistryObject<Item> NAN_DOUGH;
    @ItemData(zhCn = "火馕坑",model = ItemData.ModelType.BLOCK)
    public static final RegistryObject<Item> NAAN_BAKING_PIT;
    @ItemData(zhCn = "可疑的灰堆",model = ItemData.ModelType.BLOCK)
    public static final RegistryObject<Item> SUSPICIOUS_ASH_PILE;
    @ItemData(zhCn = "古老温泉蛋")
    public static final RegistryObject<Item> ANCIENT_ONSEN_TAMAGO;
    @ItemData(zhCn = "温泉蛋")
    public static final RegistryObject<Item> ONSEN_TAMAGO;

    /*石锅与新烹饪*/
    @ItemData(zhCn = "怨泉桶",enUs = "Grudge Spring Bucket")
    public static final RegistryObject<Item> HOT_SPRING_BUCKET;
    @ItemData(zhCn = "石锅")
    public static final RegistryObject<Item> STONE_POT;
    @ItemData(zhCn = "怨桂鸡汤锅")
    public static final RegistryObject<Item> UNIVERSAL_CHICKEN_SOUP;
    @ItemData(zhCn = "碗装怨桂鸡汤")
    public static final RegistryObject<Item> BOWL_OF_UNIVERSAL_CHICKEN_SOUP;
    @ItemData(zhCn = "天地无用")
    public static final RegistryObject<Item> TENCHIMUYO;
    @ItemData(zhCn = "碗装天地无用")
    public static final RegistryObject<Item> BOWL_OF_TENCHIMUYO;
    @ItemData(zhCn = "天地有用")
    public static final RegistryObject<Item> THIS_SIDE_DOWN;
    @ItemData(zhCn = "碗装天地有用")
    public static final RegistryObject<Item> BOWL_OF_THIS_SIDE_DOWN;

    /*烬烟杆*/
    @ItemData(zhCn = "烬烟粉",enUs = "A'b'ash")
    public static final RegistryObject<Item> AB_ASH;
    @ItemData(zhCn = "苦烟曲奇",enUs = "A'B'C'ookie")
    public static final RegistryObject<Item> ABC_OOKIE;
    @ItemData(zhCn = "烬烟咖啡",enUs = "A'B'C'offee")
    public static final RegistryObject<Item> ABC_OFFEE;
    @ItemData(zhCn = "蓝嫣枝咖啡",enUs = "A'B' Blue Beauty C'offee")
    public static final RegistryObject<Item> ABBLUE_BEAUTY_C_OFFEE;
    @ItemData(zhCn = "Jvav",enUs = "Jvav")
    public static final RegistryObject<Item> JVAV_OFFEE;

    /*既望莲*/
    @ItemData(zhCn = "既望莲叶")
    public static final RegistryObject<Item> SEXTLOTUS_LEAF;
    @ItemData(zhCn = "既望芜菁切块")
    public static final RegistryObject<Item> SEXTLOTUS_ROOT_CUTS;
    @ItemData(zhCn = "月油")
    public static final RegistryObject<Item> MOON_OIL;
    @ItemData(zhCn = "老北京鸡肉卷")
    public static final RegistryObject<Item> OLD_BEIJING_CHICKEN_ROLL;
    @ItemData(zhCn = "拍既望芜菁")
    public static final RegistryObject<Item> SMASHED_SEXTLOTUS_ROOT;
    @ItemData(zhCn = "酸既望芜菁")
    public static final RegistryObject<Item> PICKLED_SEXTLOTUS_ROOT;
    @ItemData(zhCn = "氧葡萄干")
    public static final RegistryObject<Item> OXYRAISINS;
    @ItemData(zhCn = "氧葡萄玉黍麦芬")
    public static final RegistryObject<Item> OXYGRAPE_EVOLUTCORN_MUFFIN;
    @ItemData(zhCn = "气泡水")
    public static final RegistryObject<Item> SPARKLING_WATER;
    @ItemData(zhCn = "会馆菲士")
    public static final RegistryObject<Item> MORNING_FIZZ;
    @ItemData(zhCn = "烁金菲士")
    public static final RegistryObject<Item> GLISTERING_FIZZ;
    @ItemData(zhCn = "绿茶菲士")
    public static final RegistryObject<Item> GREEN_TEA_FIZZ;
    @ItemData(zhCn = "月莲菲士")
    public static final RegistryObject<Item> SEXTLOTUS_FIZZ;
    @ItemData(zhCn = "彩虹菲士")
    public static final RegistryObject<Item> RAINBOW_FIZZ;
    @ItemData(zhCn = "雀酒")
    public static final RegistryObject<Item> SPARROW_WINE;
    @ItemData(zhCn = "弑龙诀")
    public static final RegistryObject<Item> DRAGON_SLAYING_ART;

    /*嗅探兽相关食物*/
    @ItemData(zhCn = "煎嗅探兽蛋")
    public static final RegistryObject<Item> FRIED_SNIFFER_EGG;
    @ItemData(zhCn = "生嗅探兽尾")
    public static final RegistryObject<Item> RAW_SNIFFER_TAIL;
    @ItemData(zhCn = "熟嗅探兽尾")
    public static final RegistryObject<Item> COOKED_SNIFFER_TAIL;
    @ItemData(zhCn = "生嗅探兽肉片",group = NOT)
    public static final RegistryObject<Item> RAW_SNIFFER_SLICE;
    @ItemData(zhCn = "熟嗅探兽肉片",group = NOT)
    public static final RegistryObject<Item> COOKED_SNIFFER_SLICE;
    @ItemData(zhCn = "生嗅探兽肉排")
    public static final RegistryObject<Item> RAW_SNIFFER_STEAK;
    @ItemData(zhCn = "熟嗅探兽肉排")
    public static final RegistryObject<Item> COOKED_SNIFFER_STEAK;
    @ItemData(zhCn = "嗅菅粽子")
    public static final RegistryObject<Item> SNIFFER_TRAVA_ZONGZI;



    /*
    耀石胡桃相关物品
    */
    @ItemData(zhCn = "曜石胡桃",
            zhInfo = "由嗅探兽在玄武岩三角洲挖掘获得。",
            enInfo = "It was excavated by a sniffing beast in the basalt delta."
    )
    public static final RegistryObject<Item> OBSIDIAN_WALNUT;
    @ItemData(zhCn = "烤曜石胡桃")
    public static final RegistryObject<Item> BAKED_OBSIDIAN_WALNUT;
    @ItemData(zhCn = "燃曜石胡桃")
    public static final RegistryObject<Item> BLAZING_OBSIDIAN_WALNUT;
    @ItemData(zhCn = "曜石胡桃仁")
    public static final RegistryObject<Item> OBSIDIAN_WALNUT_KERNEL;
    @ItemData(zhCn = "胡桃仁奶")
    public static final RegistryObject<Item> OBSIDIAN_WALNUT_MILK;
    @ItemData(zhCn = "胡桃仁豆腐")
    public static final RegistryObject<Item> OBSIDIAN_KERNELCURD;
    @ItemData(zhCn = "胡桃冰淇淋")
    public static final RegistryObject<Item> WALNUT_ICECREAM;
    @ItemData(zhCn = "凉仁碗")
    public static final RegistryObject<Item> SYRUP_WITH_KERNELCURD;
    @ItemData(zhCn = "胡桃仁派")
    public static final RegistryObject<Item> WALNUT_PIE;
    @ItemData(zhCn = "胡桃仁派切片")
    public static final RegistryObject<Item> WALNUT_PIE_SLICE;


    /*
    1.2.4更新合集
    */
    @ItemData(zhCn = "灵魂炸锅[WIP]", model = ItemData.ModelType.BLOCK)
    public static final RegistryObject<Item> SOUL_INFUSER;
    @ItemData(zhCn = "宿苜冰棍")
    public static final RegistryObject<Item> ALFALFA_POPSICLE;

    @ItemData(zhCn = "青叶摩卡")
    public static final RegistryObject<Item> MOCHA_AOBA;

    @ItemData(zhCn = "古老亲子丼")
    public static final RegistryObject<Item> ANCIENT_OYAKODON;
    @ItemData(zhCn = "碗装古老亲子丼")
    public static final RegistryObject<Item> BOWL_OF_ANCIENT_OYAKODON;

    @ItemData(zhCn = "洋流冷面")
    public static final RegistryObject<Item> OCEAN_CURRENT_SOBA;
    @ItemData(zhCn = "盘装洋流冷面")
    public static final RegistryObject<Item> BOWL_OF_OCEAN_CURRENT_SOBA;

    @ItemData(zhCn = "大酱炒笨蛋")
    public static final RegistryObject<Item> SOY_PASTE_SCRAMBLED_EGGS;
    @ItemData(zhCn = "大酱炒笨蛋盖饭")
    public static final RegistryObject<Item> BOWL_OF_SOY_PASTE_SCRAMBLED_EGGS;

    @ItemData(zhCn = "镀金蛋糕")
    public static final RegistryObject<Item> GOLDEN_CAKE;
    @ItemData(zhCn = "镀金蛋糕切片")
    public static final RegistryObject<Item> GOLDEN_CAKE_SLICE;

    @ItemData(zhCn = "月亮蛋糕")
    public static final RegistryObject<Item> MOONLIGHT_CAKE;
    @ItemData(zhCn = "月亮蛋糕切片")
    public static final RegistryObject<Item> MOONLIGHT_CAKE_SLICE;

    @ItemData(zhCn = "烟烬苦冰山熔岩")
    public static final RegistryObject<Item> ABC_LAVA_GLACIER;
    @ItemData(zhCn = "冰山熔岩切片")
    public static final RegistryObject<Item> ABC_LAVA_GLACIER_SLICE;

    @ItemData(zhCn = "既望巴斯克")
    public static final RegistryObject<Item> SEXTLOTUS_BASQUE_CHEESECAKE;
    @ItemData(zhCn = "巴斯克切片")
    public static final RegistryObject<Item> SEXTLOTUS_BASQUE_CHEESECAKE_SLICE;

    @ItemData(zhCn = "笨蛋三明治")
    public static final RegistryObject<Item> BAKA_SANDWICH;


    @ItemData(zhCn = "冰川薯条")
    public static final RegistryObject<Item> GLACIER_FIRES;
    @ItemData(zhCn = "冰火淇淋")
    public static final RegistryObject<Item> ICE_AND_FIRE_CREAM;
    @ItemData(zhCn = "合素肉饼")
    public static final RegistryObject<Item> COMPOSITE_FLESHPLATE;
    @ItemData(zhCn = "火鸟串")
    public static final RegistryObject<Item> FIREBIRD_YAKITORI;
    @ItemData(zhCn = "火神酥")
    public static final RegistryObject<Item> VULCAN_PASTRY;
    @ItemData(zhCn = "瓦斯麦米糕")
    public static final RegistryObject<Item> KWAT_TTEOK;
    @ItemData(zhCn = "丸子蛋菜汤")
    public static final RegistryObject<Item> MEATBALL_EGG_VEG_SOUP;
    @ItemData(zhCn = "芜菁糖")
    public static final RegistryObject<Item> SUGAR_COATED_SEXTLOTUS;
    @ItemData(zhCn = "芜菁天妇罗")
    public static final RegistryObject<Item> SEXTLOTUS_MOCHI;
    @ItemData(zhCn = "粗粝三明治")
    public static final RegistryObject<Item> ROUGH_SANDWICH;
    @ItemData(zhCn = "苜蓿花茶")
    public static final RegistryObject<Item> ALFALFA_FLOWER_TEA;
    @ItemData(zhCn = "盆底捞")
    public static final RegistryObject<Item> PEN_DI_LAO;
    @ItemData(zhCn = "炸水")
    public static final RegistryObject<Item> FIRED_WATER;

    /*船*/
    @ItemData(zhCn = "姬海棠木船")
    public static final RegistryObject<Item> HIMEKAIDO_BOAT;
    @ItemData(zhCn = "姬海棠木运输船")
    public static final RegistryObject<Item> HIMEKAIDO_CHEST_BOAT;
    @ItemData(zhCn = "棱蕉木船")
    public static final RegistryObject<Item> PEARLIP_SHELL_BOAT;
    @ItemData(zhCn = "棱蕉木运输船")
    public static final RegistryObject<Item> PEARLIP_SHELL_CHEST_BOAT;
    @ItemData(zhCn = "古木船")
    public static final RegistryObject<Item> ANCIENT_WOOD_BOAT;
    @ItemData(zhCn = "古木运输船")
    public static final RegistryObject<Item> ANCIENT_WOOD_CHEST_BOAT;

    /**副物品栏物品（装饰方块）**/
    /*姬海棠装饰方块*/
    @ItemData(zhCn = "姬海棠原木",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_LOG;
    @ItemData(zhCn = "姬海棠木头",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_WOOD;
    @ItemData(zhCn = "去皮姬海棠木头",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> STRIPPED_HIMEKAIDO_WOOD;
    @ItemData(zhCn = "去皮姬海棠原木",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> STRIPPED_HIMEKAIDO_LOG;
    @ItemData(zhCn = "姬海棠木板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_PLANKS;
    @ItemData(zhCn = "姬海棠木楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_STAIRS;
    @ItemData(zhCn = "姬海棠木台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_SLAB;
    @ItemData(zhCn = "姬海棠木门",group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_DOOR;
    @ItemData(zhCn = "姬海棠木活板门",model = ItemData.ModelType.TRAPDOOR,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_TRAPDOOR;
    @ItemData(zhCn = "姬海棠木栅栏",model = ItemData.ModelType.FENCE,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_FENCE;
    @ItemData(zhCn = "姬海棠木栅栏门",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_FENCE_GATE;
    @ItemData(zhCn = "姬海棠木压力板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_PRESSURE_PLATE;
    @ItemData(zhCn = "姬海棠木按钮",model = ItemData.ModelType.BUTTON,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_BUTTON;
    @ItemData(zhCn = "姬海棠木橱柜",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_CABINET;
    @ItemData(zhCn = "姬海棠木告示牌",group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_SIGN;
    @ItemData(zhCn = "姬海棠木悬挂告示牌",group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_HANGING_SIGN;
    @ItemData(zhCn = "结果的姬海棠树叶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_FRUITED_LEAVES;
    @ItemData(zhCn = "盛开的姬海棠树叶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_FLOWERING_LEAVES;
    @ItemData(zhCn = "姬海棠树叶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> HIMEKAIDO_LEAVES;
    /*溪竹装饰方块*/
    @ItemData(zhCn = "溪竹板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_PLANKS;
    @ItemData(zhCn = "溪竹楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_STAIRS;
    @ItemData(zhCn = "溪竹台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_SLAB;
    @ItemData(zhCn = "溪竹橱柜",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_CABINET;
    @ItemData(zhCn = "溪竹门",group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_DOOR;
    @ItemData(zhCn = "溪竹活板门",model = ItemData.ModelType.TRAPDOOR,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_TRAPDOOR;
    @ItemData(zhCn = "溪竹栅栏",model = ItemData.ModelType.FENCE,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_FENCE;
    @ItemData(zhCn = "溪竹栅栏门",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_FENCE_GATE;
    @ItemData(zhCn = "溪竹压力板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_PRESSURE_PLATE;
    @ItemData(zhCn = "溪竹按钮",model = ItemData.ModelType.BUTTON,group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_BUTTON;
    @ItemData(zhCn = "溪竹告示牌",group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_SIGN;
    @ItemData(zhCn = "溪竹悬挂告示牌",group = OFF_MAIN)
    public static final RegistryObject<Item> LEISAMBOO_HANGING_SIGN;
    /*棱蕉装饰方块*/
    @ItemData(zhCn = "棱蕉木板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_PLANKS;
    @ItemData(zhCn = "棱蕉木楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_STAIRS;
    @ItemData(zhCn = "棱蕉木台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_SLAB;
    @ItemData(zhCn = "棱蕉木橱柜",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_CABINET;
    @ItemData(zhCn = "棱蕉木门",group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_DOOR;
    @ItemData(zhCn = "棱蕉木活板门",model = ItemData.ModelType.TRAPDOOR,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_TRAPDOOR;
    @ItemData(zhCn = "棱蕉木栅栏",model = ItemData.ModelType.FENCE,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_FENCE;
    @ItemData(zhCn = "棱蕉木栅栏门",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_FENCE_GATE;
    @ItemData(zhCn = "棱蕉木压力板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_PRESSURE_PLATE;
    @ItemData(zhCn = "棱蕉木按钮",model = ItemData.ModelType.BUTTON,group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_BUTTON;
    @ItemData(zhCn = "棱蕉木告示牌",group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_SIGN;
    @ItemData(zhCn = "棱蕉木悬挂告示牌",group = OFF_MAIN)
    public static final RegistryObject<Item> PEARLIP_SHELL_HANGING_SIGN;
    /*烬烟木装饰方块*/
    @ItemData(zhCn = "烬烟木",enUs = "A'bush Log",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_LOG;
    @ItemData(zhCn = "去皮烬烟木",enUs = "Stripped A'bush Log",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> STRIPPED_A_BUSH_LOG;
    @ItemData(zhCn = "烬烟木头",enUs = "A'bush Wood",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_WOOD;
    @ItemData(zhCn = "去皮烬烟木头",enUs = "Stripped A'bush Wood",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> STRIPPED_A_BUSH_WOOD;
    @ItemData(zhCn = "烬烟木板",enUs = "A'bush Planks",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_PLANKS;
    @ItemData(zhCn = "烬烟木橱柜",enUs = "A'bush Cabinet",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_CABINET;
    @ItemData(zhCn = "烬烟木楼梯",enUs = "A'bush Stairs",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_STAIRS;
    @ItemData(zhCn = "烬烟木台阶",enUs = "A'bush Slab",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_SLAB;
    @ItemData(zhCn = "烬烟木门",enUs = "A'bush Door",group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_DOOR;
    @ItemData(zhCn = "烬烟木活板门",enUs = "A'bush Trapdoor",model = ItemData.ModelType.TRAPDOOR,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_TRAPDOOR;
    @ItemData(zhCn = "烬烟木栅栏",enUs = "A'bush Fence",model = ItemData.ModelType.FENCE,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_FENCE;
    @ItemData(zhCn = "烬烟木栅栏门",enUs = "A'bush Fence Gate",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_FENCE_GATE;
    @ItemData(zhCn = "烬烟木压力板",enUs = "A'bush Pressure Plate",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_PRESSURE_PLATE;
    @ItemData(zhCn = "烬烟木按钮",enUs = "A'bush Button",model = ItemData.ModelType.BUTTON,group = OFF_MAIN)
    public static final RegistryObject<Item> A_BUSH_BUTTON;
    /*系列装饰方块--古木*/
    @ItemData(zhCn = "古木原木",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_LOG;
    @ItemData(zhCn = "去皮古木原木",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> STRIPPED_ANCIENT_WOOD_LOG;
    @ItemData(zhCn = "古木",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD;
    @ItemData(zhCn = "去皮古木",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> STRIPPED_ANCIENT_WOOD;
    @ItemData(zhCn = "古木板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_PLANKS;
    @ItemData(zhCn = "古木橱柜",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_CABINET;
    @ItemData(zhCn = "古木楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_STAIRS;
    @ItemData(zhCn = "古木台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_SLAB;
    @ItemData(zhCn = "古木门",group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_DOOR;
    @ItemData(zhCn = "古木活板门",model = ItemData.ModelType.TRAPDOOR,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_TRAPDOOR;
    @ItemData(zhCn = "古木栅栏",model = ItemData.ModelType.FENCE,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_FENCE;
    @ItemData(zhCn = "古木栅栏门",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_FENCE_GATE;
    @ItemData(zhCn = "古木压力板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_PRESSURE_PLATE;
    @ItemData(zhCn = "古木按钮",model = ItemData.ModelType.BUTTON,group = OFF_MAIN)
    public static final RegistryObject<Item> ANCIENT_WOOD_BUTTON;
    /*通天菅装饰方块*/
    @ItemData(zhCn = "通天菅节",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> TRAVASTRUGGLER_LOG;
    @ItemData(zhCn = "去皮通天菅节",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> STRIPPED_TRAVASTRUGGLER_LOG;
    @ItemData(zhCn = "通天菅叶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> TRAVASTRUGGLER_LEAVES;
    @ItemData(zhCn = "结实的通天菅叶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> TRAVASTRUGGLER_LEAVES_TRAVARICE;
    @ItemData(zhCn = "菅草板",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> TRAVA_PLANKS;
    /*系列装饰方块--泥砖*/
    @ItemData(zhCn = "泥瓦",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> MUD_TILES;
    @ItemData(zhCn = "泥瓦楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> MUD_TILES_STAIRS;
    @ItemData(zhCn = "泥瓦台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> MUD_TILES_SLAB;
    @ItemData(zhCn = "泥瓦墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item> MUD_TILES_WALL;
    @ItemData(zhCn = "裂泥瓦",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item> CRACKED_MUD_TILES;
    @ItemData(zhCn = "裂泥瓦楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> CRACKED_MUD_TILES_STAIRS;
    @ItemData(zhCn = "裂泥瓦台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> CRACKED_MUD_TILES_SLAB;
    @ItemData(zhCn = "裂泥瓦墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item> CRACKED_MUD_TILES_WALL;
    @ItemData(zhCn = "苔泥砖",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> MOSSY_MUD_BRICK;
    @ItemData(zhCn = "苔泥砖楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> MOSSY_MUD_BRICK_STAIRS;
    @ItemData(zhCn = "苔泥砖台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> MOSSY_MUD_BRICK_SLAB;
    @ItemData(zhCn = "苔泥砖墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item> MOSSY_MUD_BRICK_WALL;
    @ItemData(zhCn = "裂泥砖",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item>CRACKED_MUD_BRICK;
    @ItemData(zhCn = "裂泥砖楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item>CRACKED_MUD_BRICK_STAIRS;
    @ItemData(zhCn = "裂泥砖台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item>CRACKED_MUD_BRICK_SLAB;
    @ItemData(zhCn = "裂泥砖墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item>CRACKED_MUD_BRICK_WALL;
    @ItemData(zhCn = "雕纹泥砖",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item>CHISELED_MUD_BRICK;
    @ItemData(zhCn = "泥坯楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item>PACKED_MUD_STAIRS;
    @ItemData(zhCn = "泥坯台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item>PACKED_MUD_SLAB;
    @ItemData(zhCn = "泥坯墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item>PACKED_MUD_WALL;

    /*系列装饰方块--怨灵石*/
    @ItemData(zhCn = "怨灵石",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item> WRAITHSTONE;
    @ItemData(zhCn = "怨灵石楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> WRAITHSTONE_STAIRS;
    @ItemData(zhCn = "怨灵石台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> WRAITHSTONE_SLAB;
    @ItemData(zhCn = "怨灵石墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item> WRAITHSTONE_WALL;
    @ItemData(zhCn = "磨制怨灵石",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item> POLISHED_WRAITHSTONE;
    @ItemData(zhCn = "磨制怨灵石楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> POLISHED_WRAITHSTONE_STAIRS;
    @ItemData(zhCn = "磨制怨灵石台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> POLISHED_WRAITHSTONE_SLAB;
    @ItemData(zhCn = "磨制怨灵石墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item> POLISHED_WRAITHSTONE_WALL;
    @ItemData(zhCn = "苔怨灵石",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item> MOSSY_WRAITHSTONE;
    @ItemData(zhCn = "苔怨灵石楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> MOSSY_WRAITHSTONE_STAIRS;
    @ItemData(zhCn = "苔怨灵石台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> MOSSY_WRAITHSTONE_SLAB;
    @ItemData(zhCn = "苔怨灵石墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item> MOSSY_WRAITHSTONE_WALL;
    @ItemData(zhCn = "怨灵石砖",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item>WRAITHSTONE_BRICK;
    @ItemData(zhCn = "怨灵石砖楼梯",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item>WRAITHSTONE_BRICK_STAIRS;
    @ItemData(zhCn = "怨灵石砖台阶",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item>WRAITHSTONE_BRICK_SLAB;
    @ItemData(zhCn = "怨灵石砖墙",model = ItemData.ModelType.WALL,group = OFF_MAIN)
    public static final RegistryObject<Item>WRAITHSTONE_BRICK_WALL;
    @ItemData(zhCn = "雕纹怨灵石",model = ItemData.ModelType.CUSTOM,group = OFF_MAIN)
    public static final RegistryObject<Item>CHISELED_WRAITHSTONE;
    @ItemData(zhCn = "恨火",model = ItemData.ModelType.BLOCK,group = NOT)
    public static final RegistryObject<Item>HATRED_FIRE;

    @ItemData(zhCn = "通天橱柜", model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> TRAVASTRUGGLER_CABINET;
    @ItemData(zhCn = "灵魂砖块",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> SOUL_BRICKS;
    @ItemData(zhCn = "灵魂陶瓦",model = ItemData.ModelType.BLOCK,group = OFF_MAIN)
    public static final RegistryObject<Item> SOUL_TERRACOTTA;


    static {
        DEBUG_ITEM = register("debug_item", () -> new DebugItem(new Item.Properties().durability(1024)));

        ENCHANTAL_COOLER = block(ImmortalersDelightBlocks.ENCHANTAL_COOLER);

        ANCIENT_STOVE = block(ImmortalersDelightBlocks.ANCIENT_STOVE);

        EXPOSED_ANCIENT_STOVE = block(ImmortalersDelightBlocks.EXPOSED_ANCIENT_STOVE);

        WEATHERED_ANCIENT_STOVE = block(ImmortalersDelightBlocks.WEATHERED_ANCIENT_STOVE);

        OXIDIZED_ANCIENT_STOVE = block(ImmortalersDelightBlocks.OXIDIZED_ANCIENT_STOVE);

        WAXED_ANCIENT_STOVE = block(ImmortalersDelightBlocks.WAXED_ANCIENT_STOVE);
        WAXED_EXPOSED_ANCIENT_STOVE = block(ImmortalersDelightBlocks.WAXED_EXPOSED_ANCIENT_STOVE);
        WAXED_WEATHERED_ANCIENT_STOVE = block(ImmortalersDelightBlocks.WAXED_WEATHERED_ANCIENT_STOVE);
        WAXED_OXIDIZED_ANCIENT_STOVE = block(ImmortalersDelightBlocks.WAXED_OXIDIZED_ANCIENT_STOVE);

        EVOLUTCORN_GRAIN_BAG = registerWithTab("evolutcorn_grain_bag", () ->
                new BlockItem(ImmortalersDelightBlocks.EVOLUTCORN_GRAIN_BAG.get(), basicItem()));
        HIMEKAIDO_CRATE = registerWithTab("himekaido_crate", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_CRATE.get(), basicItem()));
        PEARLIP_CRATE = registerWithTab("pearlip_crate", () ->
                new BlockItem(ImmortalersDelightBlocks.PEARLIP_CRATE.get(), basicItem()));
        EVOLUTCORN_BLOCK = registerWithTab("evolutcorn_block", () ->
                new BlockItem(ImmortalersDelightBlocks.EVOLUTCORN_BLOCK.get(), basicItem()));
        KWAT_WHEAT_BLOCK = registerWithTab("kwat_wheat_block", () ->
                new BlockItem(ImmortalersDelightBlocks.KWAT_WHEAT_BLOCK.get(), basicItem()));
        ALFALFA_BLOCK = registerWithTab("alfalfa_block", () ->
                new BlockItem(ImmortalersDelightBlocks.ALFALFA_BLOCK.get(), basicItem()));
        LEISAMBOO_BLOCK = registerWithTab("leisamboo_block", () ->
                new BlockItem(ImmortalersDelightBlocks.LEISAMBOO_BLOCK.get(), basicItem()));
        KWAT_WHEAT_SEEDS_BAG = registerWithTab("kwat_wheat_seeds_bag", () ->
                new BlockItem(ImmortalersDelightBlocks.KWAT_WHEAT_SEEDS_BAG.get(), basicItem()));

        HIMEKAIDO_LOG = registerWithTab("himekaido_log", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_LOG.get(), basicItem()));
        HIMEKAIDO_WOOD = registerWithTab("himekaido_wood", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_WOOD.get(), basicItem()));

        STRIPPED_HIMEKAIDO_WOOD = registerWithTab("stripped_himekaido_wood", () ->
                new BlockItem(ImmortalersDelightBlocks.STRIPPED_HIMEKAIDO_WOOD.get(), basicItem()));

        STRIPPED_HIMEKAIDO_LOG = registerWithTab("stripped_himekaido_log", () ->
                new BlockItem(ImmortalersDelightBlocks.STRIPPED_HIMEKAIDO_LOG.get(), basicItem()));

        HIMEKAIDO_FRUITED_LEAVES = registerWithTab("himekaido_fruited_leaves", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_FRUITED_LEAVES.get(), basicItem()));

        HIMEKAIDO_FLOWERING_LEAVES = registerWithTab("himekaido_flowering_leaves", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_FLOWERING_LEAVES.get(), basicItem()));

        HIMEKAIDO_LEAVES = registerWithTab("himekaido_leaves", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_LEAVES.get(), basicItem()));

        HIMEKAIDO_PLANKS = registerWithTab("himekaido_planks", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_PLANKS.get(), basicItem()));
        HIMEKAIDO_CABINET = registerWithTab("himekaido_cabinet", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_CABINET.get(), basicItem()));
        HIMEKAIDO_STAIRS = registerWithTab("himekaido_stairs", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_STAIRS.get(), basicItem()));

        HIMEKAIDO_SLAB = registerWithTab("himekaido_slab", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_SLAB.get(), basicItem()));

        HIMEKAIDO_DOOR = registerWithTab("himekaido_door", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_DOOR.get(), basicItem()));

        HIMEKAIDO_TRAPDOOR = registerWithTab("himekaido_trapdoor", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_TRAPDOOR.get(), basicItem()));

        HIMEKAIDO_FENCE = registerWithTab("himekaido_fence", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_FENCE.get(), basicItem()));

        HIMEKAIDO_FENCE_GATE = registerWithTab("himekaido_fence_gate", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_FENCE_GATE.get(), basicItem()));

        HIMEKAIDO_PRESSURE_PLATE = registerWithTab("himekaido_pressure_plate", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_PRESSURE_PLATE.get(), basicItem()));

        HIMEKAIDO_BUTTON = registerWithTab("himekaido_button", () ->
                new BlockItem(ImmortalersDelightBlocks.HIMEKAIDO_BUTTON.get(), basicItem()));
        HIMEKAIDO_SIGN = registerWithTab("himekaido_sign",() ->
                new SignItem((new Item.Properties()).stacksTo(16),
                        ImmortalersDelightBlocks.HIMEKAIDO_SIGN.get(),
                        ImmortalersDelightBlocks.HIMEKAIDO_WALL_SIGN.get()
                ));
        HIMEKAIDO_HANGING_SIGN = registerWithTab("himekaido_hanging_sign",() ->
                new HangingSignItem(
                        ImmortalersDelightBlocks.HIMEKAIDO_HANGING_SIGN.get(),
                        ImmortalersDelightBlocks.HIMEKAIDO_WALL_HANGING_SIGN.get(),
                        (new Item.Properties()).stacksTo(16)
                ));
        HIMEKAIDO_BOAT = registerWithTab("himekaido_boat",()->
                new ImmortalersBoatItem(ImmortalersBoat.Type.HIMEKAIDO, basicItem().stacksTo(1)));
        HIMEKAIDO_CHEST_BOAT = registerWithTab("himekaido_chest_boat",()->
                new ImmortalersChestBoatItem(ImmortalersChestBoat.Type.HIMEKAIDO, basicItem().stacksTo(1)));

        /*
        溪竹装饰方块
         */
        LEISAMBOO_PLANKS = registerWithTab("leisamboo_planks", () ->
                new BlockItem(ImmortalersDelightBlocks.LEISAMBOO_PLANKS.get(), basicItem()));

        LEISAMBOO_CABINET = block(ImmortalersDelightBlocks.LEISAMBOO_CABINET);

        LEISAMBOO_STAIRS = registerWithTab("leisamboo_stairs", () ->
                new BlockItem(ImmortalersDelightBlocks.LEISAMBOO_STAIRS.get(), basicItem()));;

        LEISAMBOO_SLAB = registerWithTab("leisamboo_slab", () ->
                new BlockItem(ImmortalersDelightBlocks.LEISAMBOO_SLAB.get(), basicItem()));

        LEISAMBOO_DOOR = block(ImmortalersDelightBlocks.LEISAMBOO_DOOR);

        LEISAMBOO_TRAPDOOR = block(ImmortalersDelightBlocks.LEISAMBOO_TRAPDOOR);

        LEISAMBOO_FENCE = registerWithTab("leisamboo_fence", () ->
                new BlockItem(ImmortalersDelightBlocks.LEISAMBOO_FENCE.get(), basicItem()));

        LEISAMBOO_FENCE_GATE = registerWithTab("leisamboo_fence_gate", () ->
                new BlockItem(ImmortalersDelightBlocks.LEISAMBOO_FENCE_GATE.get(), basicItem()));

        LEISAMBOO_PRESSURE_PLATE = registerWithTab("leisamboo_pressure_plate", () ->
                new BlockItem(ImmortalersDelightBlocks.LEISAMBOO_PRESSURE_PLATE.get(), basicItem()));

        LEISAMBOO_BUTTON = registerWithTab("leisamboo_button", () ->
                new BlockItem(ImmortalersDelightBlocks.LEISAMBOO_BUTTON.get(), basicItem()));
        LEISAMBOO_SIGN = registerWithTab("leisamboo_sign",() ->
                new SignItem((new Item.Properties()).stacksTo(16),
                        ImmortalersDelightBlocks.LEISAMBOO_SIGN.get(),
                        ImmortalersDelightBlocks.LEISAMBOO_WALL_SIGN.get()
                ));
        LEISAMBOO_HANGING_SIGN = registerWithTab("leisamboo_hanging_sign",() ->
                new HangingSignItem(
                        ImmortalersDelightBlocks.LEISAMBOO_HANGING_SIGN.get(),
                        ImmortalersDelightBlocks.LEISAMBOO_WALL_HANGING_SIGN.get(),
                        (new Item.Properties()).stacksTo(16)
                ));

        /*
        棱蕉装饰方块
         */
        PEARLIP_SHELL_PLANKS = registerWithTab("pearlip_shell_planks", () ->
                new BlockItem(ImmortalersDelightBlocks.PEARLIP_SHELL_PLANKS.get(), basicItem()));

        PEARLIP_SHELL_STAIRS = registerWithTab("pearlip_shell_stairs", () ->
                new BlockItem(ImmortalersDelightBlocks.PEARLIP_SHELL_STAIRS.get(), basicItem()));

        PEARLIP_SHELL_CABINET = block(ImmortalersDelightBlocks.PEARLIP_SHELL_CABINET);

        PEARLIP_SHELL_SLAB = registerWithTab("pearlip_shell_slab", () ->
                new BlockItem(ImmortalersDelightBlocks.PEARLIP_SHELL_SLAB.get(), basicItem()));

        PEARLIP_SHELL_DOOR = block(ImmortalersDelightBlocks.PEARLIP_SHELL_DOOR);

        PEARLIP_SHELL_TRAPDOOR = block(ImmortalersDelightBlocks.PEARLIP_SHELL_TRAPDOOR);

        PEARLIP_SHELL_FENCE = registerWithTab("pearlip_shell_fence", () ->
                new BlockItem(ImmortalersDelightBlocks.PEARLIP_SHELL_FENCE.get(), basicItem()));

        PEARLIP_SHELL_FENCE_GATE = registerWithTab("pearlip_shell_fence_gate", () ->
                new BlockItem(ImmortalersDelightBlocks.PEARLIP_SHELL_FENCE_GATE.get(), basicItem()));

        PEARLIP_SHELL_PRESSURE_PLATE = registerWithTab("pearlip_shell_pressure_plate", () ->
                new BlockItem(ImmortalersDelightBlocks.PEARLIP_SHELL_PRESSURE_PLATE.get(), basicItem()));

        PEARLIP_SHELL_BUTTON = registerWithTab("pearlip_shell_button", () ->
                new BlockItem(ImmortalersDelightBlocks.PEARLIP_SHELL_BUTTON.get(), basicItem()));
        PEARLIP_SHELL_SIGN = registerWithTab("pearlip_shell_sign",() ->
                new SignItem((new Item.Properties()).stacksTo(16),
                        ImmortalersDelightBlocks.PEARLIP_SHELL_SIGN.get(),
                        ImmortalersDelightBlocks.PEARLIP_SHELL_WALL_SIGN.get()
                ));
        PEARLIP_SHELL_HANGING_SIGN = registerWithTab("pearlip_shell_hanging_sign",() ->
                new HangingSignItem(
                        ImmortalersDelightBlocks.PEARLIP_SHELL_HANGING_SIGN.get(),
                        ImmortalersDelightBlocks.PEARLIP_SHELL_WALL_HANGING_SIGN.get(),
                        (new Item.Properties()).stacksTo(16)
                ));
        PEARLIP_SHELL_BOAT = registerWithTab("pearlip_shell_boat",()->
                new ImmortalersBoatItem(ImmortalersBoat.Type.PEARLIP_SHELL, basicItem().stacksTo(1)));
        PEARLIP_SHELL_CHEST_BOAT = registerWithTab("pearlip_shell_chest_boat",()->
                new ImmortalersChestBoatItem(ImmortalersChestBoat.Type.PEARLIP_SHELL, basicItem().stacksTo(1)));

        /*
        古木
        */
        ANCIENT_WOOD_LOG = block(ImmortalersDelightBlocks.ANCIENT_WOOD_LOG);
        STRIPPED_ANCIENT_WOOD_LOG = block(ImmortalersDelightBlocks.STRIPPED_ANCIENT_WOOD_LOG);
        ANCIENT_WOOD = block(ImmortalersDelightBlocks.ANCIENT_WOOD);
        STRIPPED_ANCIENT_WOOD = block(ImmortalersDelightBlocks.STRIPPED_ANCIENT_WOOD);
        ANCIENT_WOOD_PLANKS = block(ImmortalersDelightBlocks.ANCIENT_WOOD_PLANKS);
        ANCIENT_WOOD_CABINET = block(ImmortalersDelightBlocks.ANCIENT_WOOD_CABINET);
        ANCIENT_WOOD_SLAB = block(ImmortalersDelightBlocks.ANCIENT_WOOD_SLAB);
        ANCIENT_WOOD_DOOR = block(ImmortalersDelightBlocks.ANCIENT_WOOD_DOOR);
        ANCIENT_WOOD_TRAPDOOR = block(ImmortalersDelightBlocks.ANCIENT_WOOD_TRAPDOOR);
        ANCIENT_WOOD_STAIRS = block(ImmortalersDelightBlocks.ANCIENT_WOOD_STAIRS);
        ANCIENT_WOOD_FENCE = block(ImmortalersDelightBlocks.ANCIENT_WOOD_FENCE);
        ANCIENT_WOOD_FENCE_GATE = block(ImmortalersDelightBlocks.ANCIENT_WOOD_FENCE_GATE);
        ANCIENT_WOOD_PRESSURE_PLATE = block(ImmortalersDelightBlocks.ANCIENT_WOOD_PRESSURE_PLATE);
        ANCIENT_WOOD_BUTTON = block(ImmortalersDelightBlocks.ANCIENT_WOOD_BUTTON);
        ANCIENT_WOOD_BOAT = registerWithTab("ancient_wood_boat",()->
                new ImmortalersBoatItem(ImmortalersBoat.Type.ANCIENT_WOOD, basicItem().stacksTo(1)));
        ANCIENT_WOOD_CHEST_BOAT = registerWithTab("ancient_wood_chest_boat",()->
                new ImmortalersChestBoatItem(ImmortalersChestBoat.Type.ANCIENT_WOOD, basicItem().stacksTo(1)));

        ANCIENT_FIBER = registerWithTab("ancient_fiber", () ->
                new Item(basicItem()));

        A_BUSH_LOG = block(ImmortalersDelightBlocks.A_BUSH_LOG);
        STRIPPED_A_BUSH_LOG = block(ImmortalersDelightBlocks.STRIPPED_A_BUSH_LOG);
        A_BUSH_WOOD = block(ImmortalersDelightBlocks.A_BUSH_WOOD);
        STRIPPED_A_BUSH_WOOD = block(ImmortalersDelightBlocks.STRIPPED_A_BUSH_WOOD);
        A_BUSH_PLANKS = block(ImmortalersDelightBlocks.A_BUSH_PLANKS);
        A_BUSH_CABINET = block(ImmortalersDelightBlocks.A_BUSH_CABINET);
        A_BUSH_STAIRS = block(ImmortalersDelightBlocks.A_BUSH_STAIRS);
        A_BUSH_SLAB = block(ImmortalersDelightBlocks.A_BUSH_SLAB);
        A_BUSH_DOOR = block(ImmortalersDelightBlocks.A_BUSH_DOOR);
        A_BUSH_TRAPDOOR = block(ImmortalersDelightBlocks.A_BUSH_TRAPDOOR);
        A_BUSH_FENCE = block(ImmortalersDelightBlocks.A_BUSH_FENCE);
        A_BUSH_FENCE_GATE = block(ImmortalersDelightBlocks.A_BUSH_FENCE_GATE);
        A_BUSH_PRESSURE_PLATE = block(ImmortalersDelightBlocks.A_BUSH_PRESSURE_PLATE);
        A_BUSH_BUTTON = block(ImmortalersDelightBlocks.A_BUSH_BUTTON);


        /*嗅探兽毛*/
        SNIFFER_FUR_BLOCK = block(ImmortalersDelightBlocks.SNIFFER_FUR_BLOCK);
        SNIFFER_FUR_TATAMI = block(ImmortalersDelightBlocks.SNIFFER_FUR_TATAMI);
        SNIFFER_FUR_FULL_TATAMI_MAT = block(ImmortalersDelightBlocks.SNIFFER_FUR_FULL_TATAMI_MAT);
        SNIFFER_FUR_HALF_TATAMI_MAT = block(ImmortalersDelightBlocks.SNIFFER_FUR_HALF_TATAMI_MAT);

        /*通天菅*/
        TRAVASTRUGGLER_LOG = block(ImmortalersDelightBlocks.TRAVASTRUGGLER_LOG);
        STRIPPED_TRAVASTRUGGLER_LOG = block(ImmortalersDelightBlocks.STRIPPED_TRAVASTRUGGLER_LOG);
        TRAVASTRUGGLER_LEAVES = block(ImmortalersDelightBlocks.TRAVASTRUGGLER_LEAVES);
        TRAVASTRUGGLER_LEAVES_TRAVARICE = block(ImmortalersDelightBlocks.TRAVASTRUGGLER_LEAVES_TRAVARICE);
        TRAVA_PLANKS = block(ImmortalersDelightBlocks.TRAVA_PLANKS);

        /*泥砖*/
        MUD_TILES = block(ImmortalersDelightBlocks.MUD_TILES);
        MUD_TILES_STAIRS = block(ImmortalersDelightBlocks.MUD_TILES_STAIRS);
        MUD_TILES_SLAB = block(ImmortalersDelightBlocks.MUD_TILES_SLAB);
        MUD_TILES_WALL = block(ImmortalersDelightBlocks.MUD_TILES_WALL);
        CRACKED_MUD_TILES = block(ImmortalersDelightBlocks.CRACKED_MUD_TILES);
        CRACKED_MUD_TILES_STAIRS = block(ImmortalersDelightBlocks.CRACKED_MUD_TILES_STAIRS);
        CRACKED_MUD_TILES_SLAB = block(ImmortalersDelightBlocks.CRACKED_MUD_TILES_SLAB);
        CRACKED_MUD_TILES_WALL = block(ImmortalersDelightBlocks.CRACKED_MUD_TILES_WALL);
        MOSSY_MUD_BRICK = block(ImmortalersDelightBlocks.MOSSY_MUD_BRICK);
        MOSSY_MUD_BRICK_STAIRS = block(ImmortalersDelightBlocks.MOSSY_MUD_BRICK_STAIRS);
        MOSSY_MUD_BRICK_SLAB = block(ImmortalersDelightBlocks.MOSSY_MUD_BRICK_SLAB);
        MOSSY_MUD_BRICK_WALL = block(ImmortalersDelightBlocks.MOSSY_MUD_BRICK_WALL);
        CRACKED_MUD_BRICK = block(ImmortalersDelightBlocks.CRACKED_MUD_BRICK);
        CRACKED_MUD_BRICK_STAIRS = block(ImmortalersDelightBlocks.CRACKED_MUD_BRICK_STAIRS);
        CRACKED_MUD_BRICK_SLAB = block(ImmortalersDelightBlocks.CRACKED_MUD_BRICK_SLAB);
        CRACKED_MUD_BRICK_WALL = block(ImmortalersDelightBlocks.CRACKED_MUD_BRICK_WALL);
        CHISELED_MUD_BRICK = block(ImmortalersDelightBlocks.CHISELED_MUD_BRICK);
        PACKED_MUD_STAIRS = block(ImmortalersDelightBlocks.PACKED_MUD_STAIRS);
        PACKED_MUD_SLAB = block(ImmortalersDelightBlocks.PACKED_MUD_SLAB);
        PACKED_MUD_WALL = block(ImmortalersDelightBlocks.PACKED_MUD_WALL);


        /*怨灵石*/
        WRAITHSTONE = block(ImmortalersDelightBlocks.WRAITHSTONE);
        WRAITHSTONE_STAIRS = block(ImmortalersDelightBlocks.WRAITHSTONE_STAIRS);
        WRAITHSTONE_SLAB = block(ImmortalersDelightBlocks.WRAITHSTONE_SLAB);
        WRAITHSTONE_WALL = block(ImmortalersDelightBlocks.WRAITHSTONE_WALL);
        POLISHED_WRAITHSTONE = block(ImmortalersDelightBlocks.POLISHED_WRAITHSTONE);
        POLISHED_WRAITHSTONE_STAIRS = block(ImmortalersDelightBlocks.POLISHED_WRAITHSTONE_STAIRS);
        POLISHED_WRAITHSTONE_SLAB = block(ImmortalersDelightBlocks.POLISHED_WRAITHSTONE_SLAB);
        POLISHED_WRAITHSTONE_WALL = block(ImmortalersDelightBlocks.POLISHED_WRAITHSTONE_WALL);
        MOSSY_WRAITHSTONE = block(ImmortalersDelightBlocks.MOSSY_WRAITHSTONE);
        MOSSY_WRAITHSTONE_STAIRS = block(ImmortalersDelightBlocks.MOSSY_WRAITHSTONE_STAIRS);
        MOSSY_WRAITHSTONE_SLAB = block(ImmortalersDelightBlocks.MOSSY_WRAITHSTONE_SLAB);
        MOSSY_WRAITHSTONE_WALL = block(ImmortalersDelightBlocks.MOSSY_WRAITHSTONE_WALL);
        WRAITHSTONE_BRICK = block(ImmortalersDelightBlocks.WRAITHSTONE_BRICK);
        WRAITHSTONE_BRICK_STAIRS = block(ImmortalersDelightBlocks.WRAITHSTONE_BRICK_STAIRS);
        WRAITHSTONE_BRICK_SLAB = block(ImmortalersDelightBlocks.WRAITHSTONE_BRICK_SLAB);
        WRAITHSTONE_BRICK_WALL = block(ImmortalersDelightBlocks.WRAITHSTONE_BRICK_WALL);
        CHISELED_WRAITHSTONE = block(ImmortalersDelightBlocks.CHISELED_WRAITHSTONE);

        /*
        地牢工具箱
         */
//        POISONOUS_LONG_SPIKE_TRAP = block(ImmortalersDelightBlocks.POISONOUS_LONG_SPIKE_TRAP);
//        LONG_SPIKE_TRAP = block(ImmortalersDelightBlocks.LONG_SPIKE_TRAP);
//        POISONOUS_SPIKE_TRAP = block(ImmortalersDelightBlocks.POISONOUS_SPIKE_TRAP);
//        SPIKE_TRAP = block(ImmortalersDelightBlocks.SPIKE_TRAP);
//        POISONOUS_METAL_CALTROP = block(ImmortalersDelightBlocks.POISONOUS_METAL_CALTROP);
//        METAL_CALTROP = block(ImmortalersDelightBlocks.METAL_CALTROP);
        SPIKE_BAR_BASE = block(ImmortalersDelightBlocks.SPIKE_BAR_BASE);
        //SPIKE_BAR = block(ImmortalersDelightBlocks.SPIKE_BAR);
        INFESTED_GRAVEL = block(ImmortalersDelightBlocks.INFESTED_GRAVEL);
        INFESTED_SAND = block(ImmortalersDelightBlocks.INFESTED_SAND);
        INFESTED_COAL_BLOCK = block(ImmortalersDelightBlocks.INFESTED_COAL_BLOCK);
        INFESTED_COPPER_BLOCK = block(ImmortalersDelightBlocks.INFESTED_COPPER_BLOCK);
        INFESTED_IRON_BLOCK = block(ImmortalersDelightBlocks.INFESTED_IRON_BLOCK);
        INFESTED_REDSTONE_BLOCK = block(ImmortalersDelightBlocks.INFESTED_REDSTONE_BLOCK);
        INFESTED_LAPIS_BLOCK = block(ImmortalersDelightBlocks.INFESTED_LAPIS_BLOCK);
        INFESTED_GOLD_BLOCK = block(ImmortalersDelightBlocks.INFESTED_GOLD_BLOCK);
        INFESTED_EMERALD_BLOCK = block(ImmortalersDelightBlocks.INFESTED_EMERALD_BLOCK);
        INFESTED_DIAMOND_BLOCK = block(ImmortalersDelightBlocks.INFESTED_DIAMOND_BLOCK);

        /*
        材料类物品
        */

        EVOLUTCORN = registerWithTab("evolutcorn", () ->
                new Item(foodItem(ImmortalersDelightFoodProperties.EVOLUTCORN)));

        ROAST_EVOLUTCORN = registerWithTab("roast_evolutcorn", () ->
                new Item(foodItem(ImmortalersDelightFoodProperties.ROAST_EVOLUTCORN)));

        EVOLUTCORN_GRAINS = registerWithTab("evolutcorn_grains", () ->
                new ItemNameBlockItem(ImmortalersDelightBlocks.EVOLUTCORN.get(), new Item.Properties().food(ImmortalersDelightFoodProperties.EVOLUTCORN_GRAINS)));

        ROAST_EVOLUTCORN_CHOPS = registerWithTab("roast_evolutcorn_chops", () ->
                new Item(foodItem(ImmortalersDelightFoodProperties.ROAST_EVOLUTCORN_CHOPS)));

        PEARLIP = registerWithTab("pearlip", () ->
                new ItemNameBlockItem(ImmortalersDelightBlocks.PEARLIPEARL_BUNDLE.get(), new Item.Properties().food(ImmortalersDelightFoodProperties.PEARLIP)));

        PEARLIPEARL = registerWithTab("pearlipearl", () ->
                new ItemNameBlockItem(ImmortalersDelightBlocks.PEARLIPEARL_STALK.get(), new Item.Properties().food(ImmortalersDelightFoodProperties.PEARLIPEARL)));

        PEARLIP_SHELL = registerWithTab("pearlip_shell", () ->
                new Item(basicItem()));

        CONTAINS_TEA_LEISAMBOO = registerWithTab("contains_tea_leisamboo",()->
                new ItemNameBlockItem(ImmortalersDelightBlocks.LEISAMBOO_CROP.get(),new Item.Properties()));

        HIMEKAIDO_SEED = registerWithTab("himekaido_seed", () ->
                new ItemNameBlockItem(ImmortalersDelightBlocks.HIMEKAIDO_SHRUB.get(), new Item.Properties()));

        ROTTEN_FLESH_CUTS = registerWithTab("rotten_flesh_cuts", () ->
                new Item(new Item.Properties()));

        PITCHER_POD_PETAL = registerWithTab("pitcher_pod_petal",()->
                new Item(new Item.Properties()));

        KWAT_WHEAT_SEEDS =  registerWithTab("kwat_wheat_seeds",()->
                new ItemNameBlockItem(ImmortalersDelightBlocks.KWAT_WHEAT.get(), new Item.Properties()));

        KWAT_WHEAT = registerWithTab("kwat_wheat", () ->
                new GasToxicFoodItem(fantasticFoodItem(ImmortalersDelightFoodProperties.KWAT_WHEAT, Rarity.COMMON, false),true,false));

        ALFALFA_SEEDS = registerWithTab("alfalfa_seeds",()->
                new ItemNameBlockItem(ImmortalersDelightBlocks.ALFALFA.get(),basicItem()));

        ALFALFA = registerWithTab("alfalfa",()-> new Item(basicItem()));

        CUSTARD_TART_PASTRY = registerWithTab("custard_tart_pastry",()-> new Item(basicItem()));

        WARPED_LAUREL_SEEDS = registerWithTab("warped_laurel_seeds",()->
                new TooltipItemNameBlockItem(ImmortalersDelightBlocks.WARPED_LAUREL_CROP.get(), basicItem(),Component.translatable("tooltip.immortalers_delight.warped_laurel_seeds").withStyle(ChatFormatting.GRAY)));

        WARPED_LAUREL = registerWithTab("warped_laurel",()-> new Item(basicItem()));

        TRAVAPLANK = registerWithTab("travaplank",()->new Item(basicItem()));

        TRAVARICE = registerWithTab("travarice",()->new ItemNameBlockItem(ImmortalersDelightBlocks.TRAVASTRUGGLER_SAPLING.get(), basicItem()));
        TRAVA_RICE_FLOUR = registerWithTab("trava_rice_flour",()-> new Item(basicItem()));

        A_BUSH = registerWithTab("a_bush", () -> new TooltipItemNameBlockItem(
                ImmortalersDelightBlocks.A_BUSH_CUTTING.get(), basicItem(),
                Component.translatable("tooltip.immortalers_delight.a_bush").withStyle(ChatFormatting.GRAY)));
        A_BUSH_SEEDS = registerWithTab("a_bush_seeds", () -> new TooltipItemNameBlockItem(
                ImmortalersDelightBlocks.A_BUSH.get(), basicItem(),
                Component.translatable("tooltip.immortalers_delight.a_bush_seeds").withStyle(ChatFormatting.GRAY)));

        AB_ASH = registerWithTab("ab_ash",()-> new Item(basicItem()));
        /*
        玉米系列物品
        */

        CRETACEOUS_ZEA_BALL = registerWithTab("cretaceous_zea_ball", () ->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.CRETACEOUS_ZEA_BALL), ImmortalersDelightFoodProperties.CRETACEOUS_ZEA_BALL_POWERED, true, false));

        COLORFUL_GRILLED_SKEWERS = registerWithTab("colorful_grilled_skewers", () ->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.COLORFUL_GRILLED_SKEWERS), ImmortalersDelightFoodProperties.COLORFUL_GRILLED_SKEWERS_POWERED, true, false));

        POPOLUTCORN = registerWithTab("popolutcorn", () ->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.POPOLUTCORN), ImmortalersDelightFoodProperties.POPOLUTCORN_POWERED, true, false));

        ZEA_PANCAKE = blockFood(ImmortalersDelightBlocks.ZEA_PANCAKE);

        ZEA_PANCAKE_SLICE = registerWithTab("zea_pancake_slice", () ->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.ZEA_PANCAKE_SLICE), true));

        EVOLUTCORN_PIE_CRUST = registerWithTab("evolutcorn_pie_crust",()->
                new Item(new Item.Properties()));

        PEARLIP_PIE = block(ImmortalersDelightBlocks.PEARLIP_PIE);

        PEARLIP_PIE_SLICE = registerWithTab("pearlip_pie_slice", () ->
                new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.PEARLIP_PIE_SLICE), true));

        PEATIC_MUSA_SALAD = registerWithTab("peatic_musa_salad", () ->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.PEATIC_MUSA_SALAD), ImmortalersDelightFoodProperties.PEATIC_MUSA_SALAD_POWERED, true, false));

        EVOLUTCORN_HARD_CANDY = registerWithTab("evolutcorn_hard_candy", () ->
                new ShieldLikeFoodItem(foodItem(ImmortalersDelightFoodProperties.EVOLUTCORN_HARD_CANDY),ImmortalersDelightFoodProperties.EVOLUTCORN_HARD_CANDY_POWERED,
                        ImmortalersDelightFoodProperties.EVOLUTCORN_HARD_CANDY_AHEAD,ImmortalersDelightFoodProperties.EVOLUTCORN_HARD_CANDY_AHEAD_POWERED,
                        true,true,1)
        );

        EVOLUTCORN_PASTE_BUCKET = registerWithTab("evolutcorn_paste_bucket",()-> new Item(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        EVOLUTCORN_PASTE = registerWithTab("evolutcorn_paste",()-> new Item(new Item.Properties().stacksTo(16)));
        EVOLUTCORN_BREAD = foodItem("evolutcorn_bread",ImmortalersDelightFoodProperties.EVOLUTCORN_BREAD);
        EVOLUTCORN_JIAOZI = foodItem("evolutcorn_jiaozi",ImmortalersDelightFoodProperties.EVOLUTCORN_JIAOZI,true);

        /*
        香蕉系列物品
        */

        PEARLIP_MILK_SHAKE = registerWithTab("pearlip_milk_shake", () ->
                new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16).food(ImmortalersDelightFoodProperties.PEARLIP_MILK_SHAKE), true, false));

        PEARLIP_PUMPKIN_PIE = registerWithTab("pearlip_pumpkin_pie", () ->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.PEARLIP_PUMPKIN_PIE),true));

        PEARLIPEARL_EGGSTEAM = registerWithTab("pearlipearl_eggsteam", () ->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.PEARLIPEARL_EGGSTEAM), true));

        PEARLIP_JELLY = registerWithTab("pearlip_jelly", () ->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.PEARLIP_JELLY), true));

        PEARLIPEARL_TART = registerWithTab("pearlipearl_tart", () ->
                new PowerfulAbleFoodItem((foodItem(ImmortalersDelightFoodProperties.PEARLIPEARL_TART)), ImmortalersDelightFoodProperties.PEARLIPEARL_TART_POWERED, true,false));

        ICE_PEARLIP = registerWithTab("ice_pearlip", () ->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.ICE_PEARLIP), true));

        CHOCOLATE_PEARLIP_STICKS = registerWithTab("chocolate_pearlip_sticks", () ->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.CHOCOLATE_PEARLIP_STICKS), true));

        PERFECT_SUMMER_ICE = registerWithTab("perfect_summer_ice",()->
                new ConsumableItem(new Item.Properties().food(ImmortalersDelightFoodProperties.PERFECT_SUMMER_ICE),true));

        TWILIGHT_GELATO = registerWithTab("twilight_gelato",()->
                new ConsumableItem(new Item.Properties().food(ImmortalersDelightFoodProperties.TWILIGHT_GELATO),true));

        PEARLIP_BUBBLE_MILK = registerWithTab("pearlip_bubble_milk",()->
                new DrinkItem(ImmortalersDelightBlocks.PEARLIP_BUBBLE_MILK.get(),drinkItem(ImmortalersDelightFoodProperties.PEARLIP_BUBBLE_MILK),true,true));

        CHOCOREEZE = registerWithTab("chocoreeze",()->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.CHOCOREEZE),true, false));

        TROPICAL_FRUITY_CYCLONE = registerWithTab("tropical_fruity_cyclone",()->
                new PowerfulAbleFoodItem(drinkItem(ImmortalersDelightFoodProperties.TROPICAL_FRUITY_CYCLONE),ImmortalersDelightFoodProperties.TROPICAL_FRUITY_CYCLONE_POWERED,true, false));

        BANANA_BOX_COD = registerWithTab("banana_box_cod",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.BANANA_BOX_COD),ImmortalersDelightFoodProperties.BANANA_BOX_COD_POWERED,true,false));

        BANANA_BOX_SALMON = registerWithTab("banana_box_salmon",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.BANANA_BOX_SALMON),ImmortalersDelightFoodProperties.BANANA_BOX_SALMON_POWERED,true,false));

        PEARLIP_RICE_ROLL_BOAT = blockFood(ImmortalersDelightBlocks.PEARLIP_RICE_ROLL_BOAT);


        /*
         溪竹相关物品
        */
        LEAF_TEA = registerWithTab("leaf_tea",()->
                new DrinkItem(ImmortalersDelightBlocks.LEAF_TEA.get(), drinkItem(ImmortalersDelightFoodProperties.LEAF_TEA),true));

        EMPTY_BAMBOO_CUP = registerWithTab("empty_bamboo_cup", () ->
                new Item(new Item.Properties().stacksTo(16)));

        LEISAMBOO_TEA = registerWithTab("leisamboo_tea", () ->
                new DrinkItem(ImmortalersDelightBlocks.LEISAMBOO_TEA.get(), new Item.Properties().craftRemainder(EMPTY_BAMBOO_CUP.get()).stacksTo(16).food(ImmortalersDelightFoodProperties.LEISAMBOO_TEA)));

        ICED_BLACK_TEA = registerWithTab("iced_black_tea",()->
                new DrinkItem(ImmortalersDelightBlocks.ICED_BLACK_TEA.get(), drinkItem(ImmortalersDelightFoodProperties.ICED_BLACK_TEA),true));

        PEARLIPEARL_MILK_TEA = registerWithTab("pearlipearl_milk_tea",()->
                new DrinkItem(ImmortalersDelightBlocks.PEARLIPEARL_MILK_TEA.get(), drinkItem(ImmortalersDelightFoodProperties.PEARLIPEARL_MILK_TEA),true));

        PEARLIPEARL_MILK_GREEN = registerWithTab("pearlipearl_milk_green",()->
                new DrinkItem(ImmortalersDelightBlocks.PEARLIPEARL_MILK_GREEN.get(), drinkItem(ImmortalersDelightFoodProperties.PEARLIPEARL_MILK_GREEN),true));

        STOVE_BLACK_TEA = registerWithTab("stove_black_tea",() ->
                new DrinkItem(ImmortalersDelightBlocks.STOVE_BLACK_TEA.get(), drinkItem(ImmortalersDelightFoodProperties.STOVE_BLACK_TEA),true));

        LEAF_GREEN_TEA = registerWithTab("leaf_green_tea",() ->
                new DrinkItem(ImmortalersDelightBlocks.LEAF_GREEN_TEA.get(), drinkItem(ImmortalersDelightFoodProperties.LEAF_GREEN_TEA),true));

        BRITISH_YELLOW_TEA = registerWithTab("british_yellow_tea",() ->
                new DrinkItem(ImmortalersDelightBlocks.BRITISH_YELLOW_TEA.get(), drinkItem(ImmortalersDelightFoodProperties.BRITISH_YELLOW_TEA),true));

        CHERRY_PEARLIPEARL_TEA = registerWithTab("cherry_pearlipearl_tea",()->
                new DrinkableItem(drinkItem(ImmortalersDelightFoodProperties.CHERRY_PEARLIPEARL_TEA),true, false));

        GLEEMAN_TEAR = registerWithTab("gleeman_tear",()->
                new DrinkableItem(drinkItem(ImmortalersDelightFoodProperties.GLEEMAN_TEAR),true, false));

        FRUIT_TEA = registerWithTab("fruit_tea",()->
                new DrinkItem(ImmortalersDelightBlocks.FRUIT_TEA.get(),drinkItem(ImmortalersDelightFoodProperties.FRUIT_TEA),true));

        MILLENIAN_BAMBOO = blockFood(ImmortalersDelightBlocks.MILLENIAN_BAMBOO);

        BOWL_OF_MILLENIAN_BAMBOO = registerWithTab("bowl_of_millenian_bamboo", () ->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_OF_MILLENIAN_BAMBOO),ImmortalersDelightFoodProperties.BOWL_OF_MILLENIAN_BAMBOO_POWERED,true, false));

        LEISAMBOO_TEA_CAKE = registerWithTab("leisamboo_tea_cake",()->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.LEISAMBOO_TEA_CAKE),true, false));

        /*
        通天菅
        */
        COOKED_TRAVARICE = registerWithTab("cooked_travarice",()->new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.COOKED_TRAVARICE),true));
        EIGHT_BERRY_TRAVARICE_CAKE = registerWithTab("eight_berry_travarice_cake",()->new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.EIGHT_BERRY_TRAVARICE_CAKE),true));
        TRAVA_CALIFORNIA_ROLL = foodItem("trava_california_roll",ImmortalersDelightFoodProperties.TRAVA_CALIFORNIA_ROLL,true);
        TRAVA_CALIFORNIA_ROLL_SLICE = foodItem("trava_california_roll_slice",ImmortalersDelightFoodProperties.TRAVA_CALIFORNIA_ROLL_SLICE,true);
        TRAVA_CONGEE = registerWithTab("trava_congee",()-> new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.TRAVA_CONGEE),true));
        TRAVA_BAO = foodItem("trava_bao",ImmortalersDelightFoodProperties.TRAVA_BAO,true);
        TRAVARICE_TEA = registerWithTab("travarice_tea",TravariceTeaItem::new);



        /*
        姬海棠系列物品
         */

        MASHED_POTATOES = foodItem("mashed_potatoes",ImmortalersDelightFoodProperties.MASHED_POTATOES);

        MASHED_POISONOUS_POTATO = registerWithTab("mashed_poisonous_potato",()->
                new ConsumableItem(new Item.Properties().food(ImmortalersDelightFoodProperties.MASHED_POISONOUS_POTATO)));

        MASHED_POTATO_WITH_JAM = registerWithTab("mashed_potato_with_jam",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.MASHED_POTATO_WITH_JAM).craftRemainder(Items.BOWL),ImmortalersDelightFoodProperties.MASHED_POTATO_WITH_JAM_POWERED,true,false));

        MASHED_POISONOUS_POTATO_WITH_JAM = registerWithTab("mashed_poisonous_potato_with_jam",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.MASHED_POISONOUS_POTATO_WITH_JAM).craftRemainder(Items.BOWL),ImmortalersDelightFoodProperties.MASHED_POISONOUS_POTATO_WITH_JAM_POWERED,true,false));

        HIMEKAIDO_YOGURT_PIE = block(ImmortalersDelightBlocks.HIMEKAIDO_YOGURT_PIE);

        HIMEKAIDO_YOGURT_PIE_SLICE = registerWithTab("himekaido_yogurt_pie_slice",()->
                new ConsumableItem(new Item.Properties().food(ImmortalersDelightFoodProperties.HIMEKAIDO_YOGURT_PIE_SLICE),true));

        GIANT_TART = block(ImmortalersDelightBlocks.GIANT_TART);
        GIANT_TART_SLICE = foodItem("giant_tart_slice",ImmortalersDelightFoodProperties.GIANT_TART_SLICE,true);
        /*ImmortalersDelightFoodProperties.GIANT_TART_SLICE*/

        SCARLET_GELATO = registerWithTab("scarlet_gelato",()->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.SCARLET_GELATO),true));

        SCARLET_SUNDAE = registerWithTab("scarlet_sundae",()->
                new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.SCARLET_SUNDAE),true));

        HIMEKAIDO_CHAZUKE = registerWithTab("himekaido_chazuke",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.HIMEKAIDO_CHAZUKE),ImmortalersDelightFoodProperties.HIMEKAIDO_CHAZUKE_POWERED,true,false));

        HIMEKAIDO = registerWithTab("himekaido", () ->
                new ConsumableItem(fantasticFoodItem(ImmortalersDelightFoodProperties.HIMEKAIDO, Rarity.COMMON, false), true));

        GOLDEN_HIMEKAIDO = registerWithTab("golden_himekaido", () ->
                new GoldenHimkaidoFoodItem(fantasticFoodItem(ImmortalersDelightFoodProperties.GOLDEN_HIMEKAIDO, Rarity.RARE, false),true, false,false));

        ENCHANTED_GOLDEN_HIMEKAIDO = registerWithTab("enchanted_golden_himekaido", () ->
                new EnchantedGoldenHimekaidoFoodItem((new Item.Properties()).rarity(Rarity.EPIC).food(ImmortalersDelightFoodProperties.ENCHANTED_GOLDEN_HIMEKAIDO),true,false,true,3,1.0));

        HIMEKAIDO_JELLY = registerWithTab("himekaido_jelly", () ->
                new DrinkItem(ImmortalersDelightBlocks.HIMEKAIDO_JELLY.get(),new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)){
                    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
                        ItemStack itemstack = pPlayer.getItemInHand(pUsedHand);
                        if (itemstack.isEdible()) {
                            if (pPlayer.canEat(itemstack.getFoodProperties(pPlayer).canAlwaysEat())) {
                                pPlayer.startUsingItem(pUsedHand);
                                return InteractionResultHolder.consume(itemstack);
                            } else {
                                return InteractionResultHolder.fail(itemstack);
                            }
                        } else {
                            return InteractionResultHolder.pass(pPlayer.getItemInHand(pUsedHand));
                        }
                    }
                });

        HIMEKANDY = registerWithTab("himekandy", () ->
                new ConsumableItem(fantasticFoodItem(ImmortalersDelightFoodProperties.HIMEKANDY, Rarity.COMMON, false), true));

        YOGURT = registerWithTab("yogurt", () ->
                new DrinkItem(ImmortalersDelightBlocks.YOGURT.get(), drinkItem(ImmortalersDelightFoodProperties.YOGURT),true));

        STUFFED_POISONOUS_POTATO = registerWithTab("stuffed_poisonous_potato", () ->
                new PowerfulAbleFoodItem(fantasticFoodItem(ImmortalersDelightFoodProperties.STUFFED_POISONOUS_POTATO, Rarity.COMMON, false),ImmortalersDelightFoodProperties.STUFFED_POISONOUS_POTATO_POWERED, true,false));

        BAKED_POISONOUS_POTATO = registerWithTab("baked_poisonous_potato", () ->
                new ConsumableItem(fantasticFoodItem(ImmortalersDelightFoodProperties.BAKED_POISONOUS_POTATO, Rarity.COMMON, false), true));

        BRAISED_SPIDER_EYES_BLOCK = blockFood(ImmortalersDelightBlocks.BRAISED_SPIDER_EYES_BLOCK);

        BRAISED_SPIDER_EYES_IN_GRAVY = registerWithTab("braised_spider_eyes_in_gravy", () ->
                new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.BRAISED_SPIDER_EYES_IN_GRAVY), true));


        TARTARE_CHICKEN = registerWithTab("tartare_chicken", () ->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.TARTARE_CHICKEN),ImmortalersDelightFoodProperties.TARTARE_CHICKEN_POWERED, true,false));


        DIPPED_ROTTEN_FLESH = registerWithTab("dipped_rotten_flesh", () ->
                new ConsumableItem(fantasticFoodItem(ImmortalersDelightFoodProperties.DIPPED_ROTTEN_FLESH, Rarity.COMMON, false), true));

        CRISPY_YOGURT_ROTTEN_FLESH = registerWithTab("crispy_yogurt_rotten_flesh", () ->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.CRISPY_YOGURT_ROTTEN_FLESH),ImmortalersDelightFoodProperties.CRISPY_YOGURT_ROTTEN_FLESH_POWERED, true,false));

        MEATY_ROTTEN_TOMATO_BROTH = registerWithTab("meaty_rotten_tomato_broth", () ->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.MEATY_ROTTEN_TOMATO_BROTH),ImmortalersDelightFoodProperties.MEATY_ROTTEN_TOMATO_BROTH_POWERED, true,false));

        PUFFERFISH_ROLL = registerWithTab("pufferfish_roll", () ->
                new PowerfulAbleFoodItem(fantasticFoodItem(ImmortalersDelightFoodProperties.PUFFERFISH_ROLL, Rarity.COMMON, false),ImmortalersDelightFoodProperties.PUFFERFISH_ROLL_POWERED, true,false));

        STEWED_ROTTEN_MEAT_POT = blockFood(ImmortalersDelightBlocks.STEWED_ROTTEN_MEAT_POT);

        BOWL_OF_STEWED_ROTTEN_MEAT_IN_CLAY_POT = registerWithTab("bowl_of_stewed_rotten_meat_in_clay_pot", () ->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_OF_STEWED_ROTTEN_MEAT_IN_CLAY_POT), ImmortalersDelightFoodProperties.BOWL_OF_STEWED_ROTTEN_MEAT_IN_CLAY_POT_POWERED, true,false));
        /*
        瓦斯麦相关物品
        */

        KWAT_WHEAT_DOUGH = registerWithTab("kwat_wheat_dough",()->
                new Item(new Item.Properties()));

        KWAT_WHEAT_PASTE = registerWithTab("kwat_wheat_paste",()->
                new Item(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));

        KWAT_WHEAT_TOAST = registerWithTab("kwat_wheat_toast",() ->new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.KWAT_WHEAT_TOAST),ImmortalersDelightFoodProperties.KWAT_WHEAT_TOAST_POWERED,true,false));

        KWAT_WHEAT_TOAST_SLICE = registerWithTab("kwat_wheat_toast_slice",() ->new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.KWAT_WHEAT_TOAST_SLICE),ImmortalersDelightFoodProperties.KWAT_WHEAT_TOAST_SLICE_POWERED,true,false));

        GOLDEN_KWAT_TOAST = registerWithTab("golden_kwat_toast",() ->
                new GoldenToastItem(fantasticFoodItem(ImmortalersDelightFoodProperties.GOLDEN_TOAST,Rarity.RARE,false),ImmortalersDelightFoodProperties.GOLDEN_TOAST_POWERED,true,true,1));

        GOLDEN_KWAT_TOAST_SLICE = registerWithTab("golden_kwat_toast_slice",() ->
                new GoldenToastItem(fantasticFoodItem(ImmortalersDelightFoodProperties.GOLDEN_TOAST_SLICE,Rarity.RARE,false),ImmortalersDelightFoodProperties.GOLDEN_TOAST_SLICE_POWERED,true,true,2));

        NETHER_BREAD_CREAM_SOUP = blockFood(ImmortalersDelightBlocks.NETHER_BREAD_CREAM_SOUP);

        NETHER_CREAM_SOUP = registerWithTab("nether_cream_soup",() ->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.NETHER_CREAM_SOUP),ImmortalersDelightFoodProperties.NETHER_CREAM_SOUP_POWERED,true,false));

        NETHER_CREAM_BREAD = registerWithTab("nether_cream_bread",() ->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.NETHER_CREAM_BREAD),ImmortalersDelightFoodProperties.NETHER_CREAM_BREAD_POWERED,true,false));

        KWAT_WHEAT_DOUFU = registerWithTab("kwat_wheat_doufu",() -> new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.KWAT_WHEAT_DOUFU),true));

        FRY_KWAT_WHEAT_DOUFU = registerWithTab("fry_kwat_wheat_doufu",()->
                new ConsumableItem(new Item.Properties().food(ImmortalersDelightFoodProperties.FRY_KWAT_WHEAT_DOUFU),true,false));

        STINKY_DOUFU = registerWithTab("stinky_doufu",()->
                new ConsumableItem(new Item.Properties().food(ImmortalersDelightFoodProperties.STINKY_DOUFU),true));

        SUTFFED_KWAT_WHEAT_DOUFU = registerWithTab("sutffed_kwat_wheat_doufu",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.SUTFFED_KWAT_WHEAT_DOUFU), ImmortalersDelightFoodProperties.SUTFFED_KWAT_WHEAT_DOUFU_POWERED,true, false));

        MAPO_DOUFU = registerWithTab("mapo_doufu",()->
                new ConsumableItem(new Item.Properties().food(ImmortalersDelightFoodProperties.MAPO_DOUFU).craftRemainder(Items.BOWL).stacksTo(16),true));

        JADE_AND_RUBY_SOUP = registerWithTab("jade_and_ruby_soup",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.JADE_AND_RUBY_SOUP),ImmortalersDelightFoodProperties.JADE_AND_RUBY_SOUP_POWERED,true,false));

        SCARLET_DEVILS_CAKE = registerWithTab("scarlet_devils_cake", () ->
                new EdibleBlockFoodItem(ImmortalersDelightBlocks.SCARLET_DEVILS_CAKE.get(), basicItem().craftRemainder(Items.BOWL)));

        SCARLET_DEVILS_CAKE_SLICE = registerWithTab("scarlet_devils_cake_slice",()->
                new ConsumableItem(new Item.Properties().food(ImmortalersDelightFoodProperties.SCARLET_DEVILS_CAKE_SLICE),true,false));

        RED_STUFFED_BUN = registerWithTab("red_stuffed_bun",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.RED_STUFFED_BUN),ImmortalersDelightFoodProperties.RED_STUFFED_BUN_POWERED,true,false));

        SUPER_KWAT_WHEAT_HAMBURGER = registerWithTab("super_kwat_wheat_hamburger",()->
                new SuperKwatBurgerItem(ImmortalersDelightBlocks.SUPER_KWAT_WHEAT_HAMBURGER.get(),
                        new Item.Properties().food(ImmortalersDelightFoodProperties.SUPER_KWAT_WHEAT_HAMBURGER),
                        PoweredFoodProperties.SUPER_KWAT_WHEAT_HAMBURGER_POWERED,
                        false));

        /*
        冒险相关物品
         */
        GOLDEN_FABRIC = registerWithTab("golden_fabric", () -> new Item(fantasticItem(Rarity.RARE)));

        GOLDEN_FABRIC_VEIL = registerWithTab("golden_fabric_veil", () ->
                new GoldenFabricArmor(ImmortalersArmorMaterials.GOLDEN_FABRIC,ArmorItem.Type.HELMET,fantasticItem(Rarity.RARE)));

        WAKIMAYA_TANTO = registerWithTab("wakimaya_tanto",()-> new WakimayaTantoItem(new Item.Properties()));

        ANTIQUE_BAG = registerWithTab("antique_bag",()-> new AntiqueBagItem(new Item.Properties().stacksTo(1),6));

        ALFALFA_MASS = registerWithTab("alfalfa_mass", AlfalfaMassItem::new);

        RAGGED_PAPER_CLIPS = registerWithTab("ragged_paper_clips", RaggedPaperClipsItem::new);

        NO_BURNING_FIRE = registerWithTab("no_burning_fire", NoBurningFireItem::new);

        RAW_SNIFFER_SLICE = REGISTER.register("raw_sniffer_slice", () ->
                new ConsumableItem(fantasticFoodItem(ImmortalersDelightFoodProperties.RAW_SNIFFER_SLICE, Rarity.COMMON, false), true));

        COOKED_SNIFFER_SLICE = REGISTER.register("cooked_sniffer_slice", () ->
                new ConsumableItem(fantasticFoodItem(ImmortalersDelightFoodProperties.COOKED_SNIFFER_SLICE, Rarity.COMMON, false), true));

//        SNIFFER_ROTATING_ROAST_MEAT = REGISTER.register("sniffer_rotating_roast_meat",()->
//                new ItemNameBlockItem(ImmortalersDelightBlocks.SNIFFER_ROTATING_ROAST_MEAT.get(), new Item.Properties()));

        SNIFFER_FUR = registerWithTab("sniffer_fur", () ->
                new ConsumableItem(fantasticItem(Rarity.COMMON)));

        BRUSH = REGISTER.register("brush",()->
                new SnifferBrushItem((new Item.Properties()).durability(64)));


        SNIFFER_FUR_BRUSH = registerWithTab("sniffer_fur_brush", () ->
                new SnifferBrushItem(fantasticItem(Rarity.UNCOMMON).durability(384)));

        FRAGILE_SOUL_STAKE = registerWithTab("fragile_soul_stake", () -> new SoulStakeItem(new Item.Properties().durability(5), true));
        SOUL_STAKE = registerWithTab("soul_stake", () -> new SoulStakeItem(new Item.Properties().stacksTo(1), false));
        SNIFFER_SADDLE = registerWithTab("sniffer_saddle", () ->
                new SnifferSaddleItem(fantasticItem(Rarity.UNCOMMON).stacksTo(1)));

        SNIFFER_SADDLE_UPGRADE = registerWithTab("sniffer_saddle_upgrade", () ->
                new SnifferSaddleUpgradeItem(fantasticItem(Rarity.RARE).stacksTo(16), false));
        SNIFFER_THREE_SEAT_UPGRADE = registerWithTab("sniffer_three_seat_upgrade", () ->
                new SnifferSaddleUpgradeItem(fantasticItem(Rarity.RARE).stacksTo(16), true));

        SACHETS = registerWithTab("sachets", () ->
                new SachetsItem(fantasticItem(Rarity.UNCOMMON).durability(64),false,true));
        CLIMBING_ROPE = registerWithTab("climbing_rope", () ->
                new ClimbingRopeItem(fantasticItem(Rarity.UNCOMMON).durability(64)));

        //CLIMBING_ROPE = registerWithTab("climbing_rope", () ->
        //        new ClimbingRopeItem(fantasticItem(Rarity.UNCOMMON).durability(64)));

        //隐藏
        DRILL_ROD_WAND = register("drill_rod_wand", () ->
                new DrillRodItem(1,-2.4F, ImmortalersTiers.MAGIC_POWERED, BlockTags.MINEABLE_WITH_PICKAXE,ImmortalersDelightTags.Blocks.MINEABLE_WITH_DRILL_ROD,fantasticItem(Rarity.RARE),4));

        RUSTY_ANCIENT_BLADE = registerWithTab("rusty_ancient_blade", () ->
                new ImmortalersKnifeItem(ImmortalersKnifeItem.ANCIENT_KNIFE_TYPE,ImmortalersTiers.RUSTY_IRON,2,-2.0f,2,0,new Item.Properties()));

        ANCIENT_BLADE = registerWithTab("ancient_blade", () ->
                new ImmortalersKnifeItem(ImmortalersKnifeItem.NEW_ANCIENT_KNIFE_TYPE,ImmortalersTiers.ANCIENT_KNIFE,3.5f,-2.0f,4,0,fantasticItem(Rarity.UNCOMMON)));

        SMOLDERING_SPLIT_AXE = registerWithTab("smoldering_split_axe", () ->
                new SmolderingSplitAxeItem(new Item.Properties().durability(1000)));
        COLUMNAR_GOLD = registerWithTab("columnar_gold", () -> new Item(basicItem()));
        REDGOLD_ORB = registerWithTab("redgold_orb", () -> new RedgoldOrbItem(new Item.Properties().stacksTo(16)));
        COLUMNAR_GOLD_BLADE = registerWithTab("columnar_gold_blade", () ->
                new ColumnarGoldBladeItem(ImmortalersKnifeItem.COLUMNAR_GOLD_BLADE_TYPE, ImmortalersTiers.COLUMNAR_GOLD, 3.0F, -2.2F, new Item.Properties().durability(1561)));
        COLUMNAR_GOLD_PICKAXE = registerWithTab("columnar_gold_pickaxe", () ->
                new ColumnarGoldPickaxeItem(net.minecraft.world.item.Tiers.DIAMOND, 1, -2.8F, new Item.Properties().durability(1561)));

        PILLAGER_KNIFE = registerWithTab("pillager_knife", () ->
                new PillagersKnifeItem(ImmortalersKnifeItem.PILLAGER_KNIFE_TYPE,ImmortalersTiers.PILLAGER_KNIFE,3,-2.0f,2,0,fantasticItem(Rarity.UNCOMMON)));

        BONE_KNIFE = registerWithTab("bone_knife", () ->
                new BoneKnifeItem(ImmortalersKnifeItem.BONE_KNIFE_TYPE,ImmortalersTiers.BONE_KNIFE,0.5f,-2.0f,0.5f,0,new Item.Properties()));

        GRINDSTONE_HAMMER = registerWithTab("grindstone_hammer", () ->
                new GrindstoneHammerItem(ImmortalersTiers.GRINDSTONE_HAMMER,3.5f,-3.55f,new Item.Properties()));

        REPEATING_CROSSBOW = registerWithTab("repeating_crossbow",()->
                new RepeatingCrossbowItem((new Item.Properties()).stacksTo(1).durability(465)));
        SPOON = registerWithTab("spoon",()->
                new SpoonItem(ImmortalersDelightBlocks.UNFINISHED_TANGYUAN.get(), (new Item.Properties()).durability(64)));
        //隐藏3
        SEALED_ANCIENT_RATIONS = register("sealed_ancient_rations",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.SEALED_ANCIENT_RATIONS),ImmortalersDelightFoodProperties.SEALED_ANCIENT_RATIONS_POWERED,true,false));
        ANCIENT_NECTAR_JELLY = register("ancient_nectar_jelly",()->
                new NectarJellyLikeItem((new Item.Properties()).stacksTo(1).durability(465)));
        SOUL_SWORD = register("soul_sword",()->
            new SoulSwordItem((new Item.Properties()).durability(250)));
        HATRED_FIRE_GREATSWORD = register("hatred_fire_greatsword",()->
                new SoulSwordItem((new Item.Properties()).durability(250)));
        HATRED_FIRE_ESTOC = register("hatred_fire_estoc",()->
                new SoulSwordItem((new Item.Properties()).durability(250)));
        HATRED_FIRE_DUAL_TIPPED_SPEAR = register("hatred_fire_dual_tipped_spear",()->
                new SoulSwordItem((new Item.Properties()).durability(250)));
        /*
        火把花相关物品
        */

        TORCHFLOWER_MUSTARD = registerWithTab("torchflower_mustard",()->
                new Item(new Item.Properties()));

        TORCHFLOWER_COOKIE = foodItem("torchflower_cookie",ImmortalersDelightFoodProperties.TORCHFLOWER_COOKIE,true);

        TORCHFLOWER_CAKE = foodItem("torchflower_cake",ImmortalersDelightFoodProperties.TORCHFLOWER_CAKE,true);

        TORCHFLOWER_CURRY_RICE = registerWithTab("torchflower_curry_rice",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.TORCHFLOWER_CURRY_RICE), ImmortalersDelightFoodProperties.TORCHFLOWER_CURRY_RICE_POWERED,true,false));

        EXTRA_SPICY_PASTA = registerWithTab("extra_spicy_pasta",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.EXTRA_SPICY_PASTA),ImmortalersDelightFoodProperties.EXTRA_SPICY_PASTA_POWERED,true,false));

        HOT_HI_SOUP = registerWithTab("hot_hi_soup",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.HOT_HI_SOUP),ImmortalersDelightFoodProperties.HOT_HI_SOUP_POWERED,true,false));

        INCANDESCENCE_SUSHI = registerWithTab("incandescence_sushi",() -> new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.INCANDESCENCE_SUSHI),ImmortalersDelightFoodProperties.INCANDESCENCE_SUSHI_POWERED,true,false));

        ROASTED_MUSHROOM_PIZZA = block(ImmortalersDelightBlocks.ROASTED_MUSHROOM_PIZZA);

        ROASTED_MUSHROOM_PIZZA_SLICE = foodItem("roasted_mushroom_pizza_slice",ImmortalersDelightFoodProperties.ROASTED_MUSHROOM_PIZZA_SLICE,true);

        /*
        瓶子草相关物品
         */
        PITCHER_PLANT_BARBECUE = registerWithTab("pitcher_plant_barbecue",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.PITCHER_PLANT_BARBECUE),ImmortalersDelightFoodProperties.PITCHER_PLANT_BARBECUE_POWERED,true,false));

        POD_SHELL_BURGER_MEAT = blockFood(ImmortalersDelightBlocks.POD_SHELL_BURGER_MEAT);

        POD_SHELL_BURGER_MEAT_CUBE = registerWithTab("pod_shell_burger_meat_cube",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.POD_SHELL_BURGER_MEAT_CUBE), ImmortalersDelightFoodProperties.POD_SHELL_BURGER_MEAT_CUBE_POWERED,true,false));

        AROMATIC_POD_AFFOGATO = registerWithTab("aromatic_pod_affogato",()->
                new DrinkItem(ImmortalersDelightBlocks.AROMATIC_POD_AFFOGATO.get(),drinkItem(ImmortalersDelightFoodProperties.AROMATIC_POD_AFFOGATO),true));

        ALFALFA_PORRIDGE = registerWithTab("alfalfa_porridge",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.ALFALFA_PORRIDGE),ImmortalersDelightFoodProperties.ALFALFA_PORRIDGE_POWERED,true,false));

        PITCHER_PLANT_JIAO_ZI = foodItem("pitcher_plant_jiao_zi",ImmortalersDelightFoodProperties.PITCHER_PLANT_JIAO_ZI,true);
        PITCHER_PLANT_SHAO_MAI = foodItem("pitcher_plant_shao_mai",ImmortalersDelightFoodProperties.PITCHER_PLANT_SHAO_MAI,true);
        CHEESE_MELON_JUICE = blockFood(ImmortalersDelightBlocks.CHEESE_MELON_JUICE);
        BOTTLE_MELON_JUICE = registerWithTab("bottle_melon_juice",()-> new DrinkableItem(drinkItem(ImmortalersDelightFoodProperties.BOTTLE_MELON_JUICE),true));
        PITCHER_PLANT_CLAYPOT_RICE = blockFood(ImmortalersDelightBlocks.PITCHER_PLANT_CLAYPOT_RICE);
        BOWL_PITCHER_PLANT_CLAYPOT_RICE = registerWithTab("bowl_pitcher_plant_claypot_rice",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_PITCHER_PLANT_CLAYPOT_RICE),PoweredFoodProperties.BOWL_PITCHER_PLANT_CLAYPOT_RICE,true,false));

        /*诡怨桂相关物品*/
        LU_CHICKEN_LEGS = registerWithTab("lu_chicken_legs",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.LU_CHICKEN_LEGS),PoweredFoodProperties.LU_CHICKEN_LEGS,true,false));
        NETHER_SOUP = registerWithTab("nether_soup",()-> new InebriatedToxicFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.NETHER_SOUP),true));
        BRAISED_PORK = registerWithTab("braised_pork",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BRAISED_PORK),PoweredFoodProperties.BRAISED_PORK,true,false));
        APOLLYON_CAKE_ROLL = registerWithTab("apollyon_cake_roll",()->
                new PowerfulAbleFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.APOLLYON_CAKE_ROLL),PoweredFoodProperties.APOLLYON_CAKE_ROLL,true,false));
        WARPED_LANTERN = block(ImmortalersDelightBlocks.WARPED_LANTERN);

        /*冰龙果相关物品*/
        GELPITAYA_SEEDS = registerWithTab("gelpitaya_seeds",()->
                new TooltipItemNameBlockItem(ImmortalersDelightBlocks.GELPITAYA_CROP.get(), new Item.Properties(),Component.translatable("tooltip.immortalers_delight.gelpitaya_seeds").withStyle(ChatFormatting.GRAY)));

        GELPITAYA = registerWithTab("gelpitaya",()-> new Item(new Item.Properties()));

        GELPITAYA_FLESH = foodItem("gelpitaya_flesh",ImmortalersDelightFoodProperties.GELPITAYA_FLESH,true);

        GELPITAYA_ICEPOP = foodItem("gelpitaya_icepop",ImmortalersDelightFoodProperties.GELPITAYA_ICEPOP,true);;

        GELPITAYA_TART = foodItem("gelpitaya_tart",ImmortalersDelightFoodProperties.GELPITAYA_TART,true);

        EGG_CONE = registerWithTab("egg_cone",()-> new Item(new Item.Properties()));

        KWAT_SOUP = registerWithTab("kwat_soup",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.KWAT_SOUP),PoweredFoodProperties.KWAT_SOUP,true,false,7));

        ICED_KWAT_SOUP = registerWithTab("iced_kwat_soup",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.ICED_KWAT_SOUP),PoweredFoodProperties.ICED_KWAT_SOUP,true,false,7));

        SOUL_TEA = registerWithTab("soul_tea",()->
                new ConsumableItem(leisambooDrinksItem(ImmortalersDelightFoodProperties.SOUL_TEA),true));

        HAMBURGER_MEAT_SUSHI = foodItem("hamburger_meat_sushi",ImmortalersDelightFoodProperties.HAMBURGER_MEAT_SUSHI,true);;

        HONG_MEI_LING = registerWithTab("hong_mei_ling",()->
                new ConsumableItem(drinkItem(ImmortalersDelightFoodProperties.HONE_MEI_LING),true,true){
                    @Override
                    public UseAnim getUseAnimation(ItemStack stack) {return stack.getOrCreateTag().contains("is_using") ? UseAnim.BOW : UseAnim.DRINK;}
//                    @Override
//                    public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration) {
//                        CompoundTag nbt = pStack.getOrCreateTag();
//                        if (pLevel.isClientSide() && !nbt.contains("is_using") && pRemainingUseDuration + 1 <= this.getUseDuration(pStack) / 2) nbt.putBoolean("is_using",true);
//                    }
//                    @Override
//                    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
//                        if (pEntity instanceof LivingEntity living && !living.isUsingItem() && pStack.getOrCreateTag().contains("is_using")) pStack.getOrCreateTag().remove("is_using");
//                    }
                });

        CARROT_TEA = registerWithTab("carrot_tea",()->
                new ConsumableItem(drinkItem(ImmortalersDelightFoodProperties.CARROT_TEA),true));

        POD_PETAL_CHEESE_STICK = foodItem("pod_petal_cheese_stick",ImmortalersDelightFoodProperties.POD_PETAL_CHEESE_STICK,true);

        PEARLIP_BEER = registerWithTab("pearlip_beer",()->
                new NeedStrawDrinkItem(foodItem(ImmortalersDelightFoodProperties.PEARLIP_BEER),
                        ImmortalersDelightFoodProperties.FILTERED_PEARLIP_BEER,
                        PoweredFoodProperties.PEARLIP_BEER,
                        PoweredFoodProperties.FILTERED_PEARLIP_BEER,
                        true, true));

        LARGE_COLUMN = registerWithTab("large_column",()->
                new PlaceableShieldItem((new Item.Properties()).stacksTo(16),1));

        LARGE_COLUMN_SLICE = foodItem("large_column_slice",ImmortalersDelightFoodProperties.LARGE_COLUMN_SLICE,true);

        KWAT_TOFU_MISO_SOUP = registerWithTab("kwat_tofu_miso_soup",()->
                new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.KWAT_TOFU_MISO_SOUP),true));

        PITCHER_SUSHI = foodItem("pitcher_sushi",ImmortalersDelightFoodProperties.PITCHER_SUSHI,true);

        STONE_POT_KWAT_TOFU_STEW = blockFood(ImmortalersDelightBlocks.STONE_POT_KWAT_TOFU_STEW);;

        BOWL_OF_KWAT_TOFU_STEW = registerWithTab("bowl_of_kwat_tofu_stew",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_OF_KWAT_TOFU_STEW),PoweredFoodProperties.BOWL_OF_KWAT_TOFU_STEW,true,false));

        LEISAMBOO_ICECREAM = foodItem("leisamboo_icecream",ImmortalersDelightFoodProperties.LEISAMBOO_ICECREAM,true);

        HAKO_JIAOZI = foodItem("hako_jiaozi",ImmortalersDelightFoodProperties.HAKO_JIAOZI,true);

        EVOLUTCORN_HONEYCOMB_CAKE = foodItem("evolutcorn_honeycomb_cake",ImmortalersDelightFoodProperties.EVOLUTCORN_HONEYCOMB_CAKE,true);

        KWAT_POCKET_SUSHI = foodItem("kwat_pocket_sushi",ImmortalersDelightFoodProperties.KWAT_POCKET_SUSHI,true);

        EVOLUTCORN_MILLEFEUILLE = foodItem("evolutcorn_millefeuille",ImmortalersDelightFoodProperties.EVOLUTCORN_MILLEFEUILLE,true);

        EVOLUTCORN_POT_STICKERS = foodItem("evolutcorn_pot_stickers",ImmortalersDelightFoodProperties.EVOLUTCORN_POT_STICKERS,true);

        EVOLUTCORN_ICECREAM = foodItem("evolutcorn_icecream",ImmortalersDelightFoodProperties.EVOLUTCORN_ICECREAM,true);

        EVOLUTCORN_JUICE = registerWithTab("evolutcorn_juice",()->
                new ConsumableItem(drinkItem(ImmortalersDelightFoodProperties.EVOLUTCORN_JUICE),true));

        KU_MESH_NON = registerWithTab("ku_mesh_non",()->
                new ShieldLikeFoodItem(foodItem(ImmortalersDelightFoodProperties.KU_MESH_NON),
                        ImmortalersDelightFoodProperties.KU_MESH_NON_POWERED,
                        null,null,true,false,2));

        JENG_NANU = registerWithTab("jeng_nanu",()->
                new PlaceableShieldItem((new Item.Properties()).stacksTo(16),2));

        KU_MESH_NON_SLICE = registerWithTab("ku_mesh_non_slice",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.KU_MESH_NON_SLICE),ImmortalersDelightFoodProperties.KU_MESH_NON_SLICE_POWERED,true,false));

        JENG_NANU_SLICE = registerWithTab("jeng_nanu_slice",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.JENG_NANU_SLICE),PoweredFoodProperties.JENG_NANU_SLICE,true, false));

        SHUTORCH = registerWithTab("shutorch",()-> new ConsumableItem(
                bowlFoodItem(ImmortalersDelightFoodProperties.SHUTORCH),true,false));

        PITCHER_SAUSAGE = foodItem("pitcher_sausage",ImmortalersDelightFoodProperties.PITCHER_SAUSAGE,true);

        BIZARRE_SAUSAGE = registerWithTab("bizarre_sausage",()->
                new ImmortalersDogFoodItem(foodItem(ImmortalersDelightFoodProperties.BIZARRE_SAUSAGE),ImmortalersDelightFoodProperties.BIZARRE_SAUSAGE_FOE_DOG,PoweredFoodProperties.BIZARRE_SAUSAGE_FOE_DOG,true,true));

        LONELY_SPIRIT_WINE = registerWithTab("lonely_spirit_wine",()->
                new ShieldLikeFoodItem(drinkItem(ImmortalersDelightFoodProperties.LONELY_SPIRIT_WINE),PoweredFoodProperties.LONELY_SPIRIT_WINE,ImmortalersDelightFoodProperties.LONELY_SPIRIT_WINE_AHEAD,PoweredFoodProperties.LONELY_SPIRIT_WINE_AHEAD,true,true,3));

        EVOLUTCORN_CHICKEN_BURGER = registerWithTab("evolutcorn_chicken_burger",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.EVOLUTCORN_CHICKEN_BURGER),PoweredFoodProperties.EVOLUTCORN_CHICKEN_BURGER,true,false));

        VARA_JI = registerWithTab("vara_ji",()->
                new NeedStrawDrinkItem(new Item.Properties().food(ImmortalersDelightFoodProperties.VARA_JI).stacksTo(16).craftRemainder(ImmortalersDelightItems.EMPTY_BAMBOO_CUP.get()),
                        ImmortalersDelightFoodProperties.FILTERED_VARA_JI,
                        PoweredFoodProperties.VARA_JI,
                        PoweredFoodProperties.FILTERED_VARA_JI,
                        true, true));

        GLISTERING_WATERMELON_JUICE = registerWithTab("glistering_watermelon_juice",()->
                new PowerfulAbleFoodItem(drinkItem(ImmortalersDelightFoodProperties.GLISTERING_WATERMELON_JUICE),PoweredFoodProperties.GLISTERING_WATERMELON_JUICE,true,false));

        COLD_KWAT_TOFU_SALAD = registerWithTab("cold_kwat_tofu_salad",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.COLD_KWAT_TOFU_SALAD),PoweredFoodProperties.COLD_KWAT_TOFU_SALAD,true,false));
        FROSTY_CROWN_MOUSSE = registerWithTab("frosty_crown_mousse",()->
                new FrostyCrownMousseItem(ImmortalersDelightBlocks.FROSTY_CROWN_MOUSSE.get(),foodItem(ImmortalersDelightFoodProperties.FROSTY_CROWN_MOUSSE),PoweredFoodProperties.FROSTY_CROWN_MOUSSE,false));
        FROSTY_CROWN_MOUSSE_SLICE = registerWithTab("frosty_crown_mousse_slice",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.FROSTY_CROWN_MOUSSE_SLICE),PoweredFoodProperties.FROSTY_CROWN_MOUSSE_SLICE,true,false,12){
            @Override
            public void onUseTick(Level level, LivingEntity livingEntity, ItemStack pStack, int pRemainingUseDuration) {
                livingEntity.setIsInPowderSnow(true);
                if (!level.isClientSide() && !livingEntity.isDeadOrDying()) {livingEntity.setTicksFrozen(Math.min(livingEntity.getTicksRequiredToFreeze(), livingEntity.getTicksFrozen() + 4));}
                super.onUseTick(level, livingEntity, pStack, pRemainingUseDuration);
            }
                });

        ICE_PIZZA = block(ImmortalersDelightBlocks.ICE_PIZZA);
        ICE_PIZZA_SLICE = foodItem("ice_pizza_slice",ImmortalersDelightFoodProperties.ICE_PIZZA);

        FROZEN_MARGARITA_JELLY = registerWithTab("frozen_margarita_jelly",()->
                new NeedStrawDrinkItem(foodItem(ImmortalersDelightFoodProperties.FROZEN_MARGARITA_JELLY),
                        null,
                        PoweredFoodProperties.FROZEN_MARGARITA_JELLY,
                        null,
                        true,false));
        CAUSTIC_ESSENTIAL_OIL = registerWithTab("caustic_essential_oil",()->
                new ThrowableDrinkBlockItem(ImmortalersDelightBlocks.CAUSTIC_ESSENTIAL_OIL.get(), (new Item.Properties()).stacksTo(16),false,true));

        NAN_DOUGH = registerWithTab("nan_dough", () ->
                new BlockItem(ImmortalersDelightBlocks.NAAN_BAKING_PIT.get(), new Item.Properties()){
                    @Override
                    public String getDescriptionId() {return this.getOrCreateDescriptionId();}
                    @Override
                    public void appendHoverText(ItemStack stack, @javax.annotation.Nullable Level level, List<Component> tooltip, TooltipFlag isAdvanced) {
                        MutableComponent textValue = Component.translatable("tooltip." + ImmortalersDelightMod.MODID+ ".nan_dough");
                        tooltip.add(textValue.withStyle(ChatFormatting.GRAY));
                        super.appendHoverText(stack, level, tooltip, isAdvanced);
                    }
                });

        NAAN_BAKING_PIT = register("naan_baking_pit", () ->
                new BlockItem(ImmortalersDelightBlocks.NAAN_BAKING_PIT.get(), new Item.Properties()));
        SUSPICIOUS_ASH_PILE = block(ImmortalersDelightBlocks.SUSPICIOUS_ASH_PILE);
        ANCIENT_ONSEN_TAMAGO = registerWithTab("ancient_onsen_tamago",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.ANCIENT_ONSEN_TAMAGO),PoweredFoodProperties.ANCIENT_ONSEN_TAMAGO,true,false));
        ONSEN_TAMAGO = registerWithTab("onsen_tamago",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.ONSEN_TAMAGO),PoweredFoodProperties.ONSEN_TAMAGO,true,false));

        //烬烟杆物品
        ABC_OOKIE = foodItem("abc_ookie",ImmortalersDelightFoodProperties.ABC_OOKIE);

        ABC_OFFEE = registerWithTab("abc_offee",()-> new DrinkableItem(drinkItem(ImmortalersDelightFoodProperties.ABC_OFFEE),true));
        ABBLUE_BEAUTY_C_OFFEE = registerWithTab("abblue_beauty_c_offee",()-> new DrinkableItem(drinkItem(ImmortalersDelightFoodProperties.ABBLUE_BEAUTY_C_OFFEE),true));
        JVAV_OFFEE = register("jvav_offee",()-> new DrinkableItem(drinkItem(ImmortalersDelightFoodProperties.JVAV_OFFEE),true));

        //既望莲系列物品
        SEXTLOTUS_ROOT = registerWithTab("sextlotus_root",() ->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.SEXTLOTUS_ROOT),true));
        SEXTLOTUS_SEEDS =  registerWithTab("sextlotus_seeds",()->
                new TooltipItemNameBlockItem(ImmortalersDelightBlocks.SEXTLOTUS.get(), new Item.Properties(),Component.translatable("tooltip.immortalers_delight.sextlotus_seeds").withStyle(ChatFormatting.GRAY)));
        SEXTLOTUS_LEAF = registerWithTab("sextlotus_leaf",()->
                new Item(basicItem()));
        SEXTLOTUS_ROOT_CUTS = registerWithTab("sextlotus_root_cuts",()->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.SEXTLOTUS_ROOT_CUTS),true));
        MOON_OIL = registerWithTab("moon_oil",()->
                new ConsumableItem(drinkItem(ImmortalersDelightFoodProperties.MOON_OIL),true));
        SEXTLOTUS_LANTERN = block(ImmortalersDelightBlocks.SEXTLOTUS_LANTERN);
        OLD_BEIJING_CHICKEN_ROLL = registerWithTab("old_beijing_chicken_roll",()->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.OLD_BEIJING_CHICKEN_ROLL),true));
        SMASHED_SEXTLOTUS_ROOT = registerWithTab("smashed_sextlotus_root",()->
                new ConsumableItem(foodItem(ImmortalersDelightFoodProperties.SMASHED_SEXTLOTUS_ROOT),true));
        PICKLED_SEXTLOTUS_ROOT = registerWithTab("pickled_sextlotus_root",()->
                new DrinkItem(ImmortalersDelightBlocks.PICKLED_SEXTLOTUS_ROOT.get(), drinkItem(ImmortalersDelightFoodProperties.PICKLED_SEXTLOTUS_ROOT),true));
        OXYGRAPE = registerWithTab("oxygrape",()->
                new ItemNameBlockItem(ImmortalersDelightBlocks.OXYGRAPE.get(),foodItem(ImmortalersDelightFoodProperties.OXYGRAPE)));
        OXYRAISINS = registerWithTab("oxyraisins",()-> new Item(foodItem(ImmortalersDelightFoodProperties.OXYRAISINS)));
        OXYGRAPE_EVOLUTCORN_MUFFIN = registerWithTab("oxygrape_evolutcorn_muffin",()-> new Item(new Item.Properties().craftRemainder(Items.PAPER).food(ImmortalersDelightFoodProperties.OXYGRAPE_EVOLUTCORN_MUFFIN)));
        SPARKLING_WATER = registerWithTab("sparkling_water",()->
                new DrinkableItem(drinkItem(ImmortalersDelightFoodProperties.SPARKLING_WATER),true));

        /*嗅探兽食物*/
        FRIED_SNIFFER_EGG = foodItem("fried_sniffer_egg",ImmortalersDelightFoodProperties.FRIED_SNIFFER_EGG);
        RAW_SNIFFER_TAIL = foodItem("raw_sniffer_tail",ImmortalersDelightFoodProperties.RAW_SNIFFER_TAIL);
        COOKED_SNIFFER_TAIL = foodItem("cooked_sniffer_tail",ImmortalersDelightFoodProperties.COOKED_SNIFFER_TAIL);
        RAW_SNIFFER_STEAK = foodItem("raw_sniffer_steak", ImmortalersDelightFoodProperties.RAW_SNIFFER_STEAK,true);
        COOKED_SNIFFER_STEAK = foodItem("cooked_sniffer_steak", ImmortalersDelightFoodProperties.COOKED_SNIFFER_STEAK, true);
        SNIFFER_TRAVA_ZONGZI = foodItem("sniffer_trava_zongzi",ImmortalersDelightFoodProperties.SNIFFER_TRAVA_ZONGZI,true);

        //酒品
        DREUMK_WINE = registerWithTab("dreumk_wine",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.DREUMK_WINE.get(), drinkItem(ImmortalersDelightFoodProperties.DREUMK_WINE),true));

        EVOLUTCORN_BEER = registerWithTab("evolutcorn_beer",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.EVOLUTCORN_BEER.get(),drinkItem(ImmortalersDelightFoodProperties.EVOLUTCORN_BEER), true));

        STICKY_BEER = registerWithTab("sticky_beer",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.STICKY_BEER.get(),drinkItem(ImmortalersDelightFoodProperties.STICKY_BEER),true));

        VULCAN_COKTAIL = registerWithTab("vulcan_coktail",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.VULCAN_COKTAIL.get(), drinkItem(ImmortalersDelightFoodProperties.VULCAN_COKTAIL),true));

        CLEAR_WATER_VODKA = registerWithTab("clear_water_vodka", () ->
                new InebriatedToxicFoodItem(drinkItem(ImmortalersDelightFoodProperties.CLEAR_WATER_VODKA),true,false,false,true));

        NETHER_KVASS = registerWithTab("nether_kvass", () ->
                new InebriatedToxicFoodItem(drinkItem(ImmortalersDelightFoodProperties.NETHER_KVASS),true,false));

        PURGATORY_ALE = registerWithTab("purgatory_ale",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.PURGATORY_ALE.get(),drinkItem(ImmortalersDelightFoodProperties.PURGATORY_ALE),true));

        PIGLIN_ODORI_SAKE = registerWithTab("piglin_odori_sake",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.PIGLIN_ODORI_SAKE.get(), (new Item.Properties()).craftRemainder(Items.WITHER_SKELETON_SKULL).stacksTo(16).food(ImmortalersDelightFoodProperties.PIGLIN_ODORI_SAKE),true));

        TRAVEER = registerWithTab("traveer",()-> new InebriatedToxicFoodItem(drinkItem(ImmortalersDelightFoodProperties.TRAVEER),true,false));

        MORNING_FIZZ = registerWithTab("morning_fizz",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.MORNING_FIZZ.get(), drinkItem(ImmortalersDelightFoodProperties.MORNING_FIZZ), true, true));
        GLISTERING_FIZZ = registerWithTab("glistering_fizz",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.GLISTERING_FIZZ.get(), drinkItem(ImmortalersDelightFoodProperties.GLISTERING_FIZZ), true));
        GREEN_TEA_FIZZ = registerWithTab("green_tea_fizz",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.GREEN_TEA_FIZZ.get(), drinkItem(ImmortalersDelightFoodProperties.GREEN_TEA_FIZZ),  true));
        SEXTLOTUS_FIZZ = registerWithTab("sextlotus_fizz",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.SEXTLOTUS_FIZZ.get(), drinkItem(ImmortalersDelightFoodProperties.SEXTLOTUS_FIZZ),  true));
        RAINBOW_FIZZ = register("rainbow_fizz",()->
                new InebriatedToxicDrinkBlockItem(ImmortalersDelightBlocks.RAINBOW_FIZZ.get(), drinkItem(ImmortalersDelightFoodProperties.RAINBOW_FIZZ).rarity(Rarity.RARE),  true));
        SPARROW_WINE = registerWithTab("sparrow_wine",()->
                new InebriatedToxicFoodItem(new Item.Properties().food(ImmortalersDelightFoodProperties.SPARROW_WINE).craftRemainder(ImmortalersDelightItems.EMPTY_BAMBOO_CUP.get()).stacksTo(16),true));
        DRAGON_SLAYING_ART = registerWithTab("dragon_slaying_art",()->
                new InebriatedToxicFoodItem(drinkItem(ImmortalersDelightFoodProperties.DRAGON_SLAYING_ART),true));

        //return (new Item.Properties()).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16).food(foodProperties);


        /*石锅*/
        STONE_POT = block(ImmortalersDelightBlocks.STONE_POT);
        UNIVERSAL_CHICKEN_SOUP = blockFood(ImmortalersDelightBlocks.UNIVERSAL_CHICKEN_SOUP);
        BOWL_OF_UNIVERSAL_CHICKEN_SOUP = registerWithTab("bowl_of_universal_chicken_soup",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_OF_UNIVERSAL_CHICKEN_SOUP),PoweredFoodProperties.BOWL_OF_UNIVERSAL_CHICKEN_SOUP,true,false));
        TENCHIMUYO = blockFood(ImmortalersDelightBlocks.TENCHIMUYO);
        BOWL_OF_TENCHIMUYO = registerWithTab("bowl_of_tenchimuyo",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_OF_TENCHIMUYO),PoweredFoodProperties.BOWL_OF_TENCHIMUYO,true,false));
        THIS_SIDE_DOWN = blockFood(ImmortalersDelightBlocks.THIS_SIDE_DOWN);
        BOWL_OF_THIS_SIDE_DOWN = registerWithTab("bowl_of_this_side_down",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_OF_THIS_SIDE_DOWN),PoweredFoodProperties.BOWL_OF_THIS_SIDE_DOWN,true,false,12));

        //1.0.9fork2
//        EIGHT_BERRY_TRAVARICE_CAKE = registerWithTab("eight_berry_travarice_cake",()->new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.EIGHT_BERRY_TRAVARICE_CAKE),true));
//        TRAVA_CALIFORNIA_ROLL = foodItem("trava_california_roll",ImmortalersDelightFoodProperties.TRAVA_CALIFORNIA_ROLL,true);
//        TRAVA_CALIFORNIA_ROLL_SLICE = foodItem("trava_california_roll_slice",ImmortalersDelightFoodProperties.TRAVA_CALIFORNIA_ROLL_SLICE,true);
//        TRAVA_CONGEE = registerWithTab("trava_congee",()-> new ConsumableItem(bowlFoodItem(ImmortalersDelightFoodProperties.TRAVA_CONGEE),true));
//        TRAVA_BAO = foodItem("trava_bao",ImmortalersDelightFoodProperties.TRAVA_BAO,true);
//        TRAVARICE_TEA = registerWithTab("travarice_tea",TravariceTeaItem::new);
//
//        ICE_PIZZA = block(ImmortalersDelightBlocks.ICE_PIZZA);
//        ICE_PIZZA_SLICE = foodItem("ice_pizza_slice",ImmortalersDelightFoodProperties.ICE_PIZZA);
//
//        SNIFFER_TRAVA_ZONGZI = foodItem("sniffer_trava_zongzi",ImmortalersDelightFoodProperties.SNIFFER_TRAVA_ZONGZI,true);
//
//        TRAVA_RICE_FLOUR = registerWithTab("trava_rice_flour",()-> new Item(basicItem()));


        /*耀石胡桃系列物品*/
        OBSIDIAN_WALNUT = registerWithTab("obsidian_walnut",()-> new ObsidianWalnutItem(ImmortalersDelightBlocks.OBSIDIAN_WALNUT.get(),basicItem()));
        BAKED_OBSIDIAN_WALNUT = registerWithTab("baked_obsidian_walnut",()->
                new BakedObsidianWalnutItem(foodItem(ImmortalersDelightFoodProperties.BAKED_OBSIDIAN_WALNUT),true,false,12));
        BLAZING_OBSIDIAN_WALNUT = registerWithTab("blazing_obsidian_walnut",()->
                new BlazingObsidianWalnutItem(basicItem()));
        OBSIDIAN_KERNELCURD = foodItem("obsidian_kernelcurd",ImmortalersDelightFoodProperties.OBSIDIAN_KERNELCURD, true);
        OBSIDIAN_WALNUT_KERNEL = foodItem("obsidian_walnut_kernel",ImmortalersDelightFoodProperties.OBSIDIAN_WALNUT_KERNEL,true);
        OBSIDIAN_WALNUT_MILK =registerWithTab("obsidian_walnut_milk",()->
                new EnchantAbleFoodItem(drinkItem(ImmortalersDelightFoodProperties.OBSIDIAN_WALNUT_MILK),true,false));
        SYRUP_WITH_KERNELCURD = registerWithTab("syrup_with_kernelcurd",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.SYRUP_WITH_KERNELCURD),PoweredFoodProperties.SYRUP_WITH_KERNELCURD,true,false));
        WALNUT_ICECREAM = foodItem("walnut_icecream",ImmortalersDelightFoodProperties.WALNUT_ICECREAM,true);
        WALNUT_PIE = block(ImmortalersDelightBlocks.WALNUT_PIE);
        WALNUT_PIE_SLICE = foodItem("walnut_pie_slice",ImmortalersDelightFoodProperties.WALNUT_PIE_SLICE, true);

        //1.2.4更新合集
        SOUL_INFUSER = block(ImmortalersDelightBlocks.SOUL_INFUSER);
        ALFALFA_POPSICLE = registerWithTab("alfalfa_popsicle",()->
                new AlfalfaPopsicleItem(foodItem(ImmortalersDelightFoodProperties.ALFALFA_POPSICLE),false,false));
        MOCHA_AOBA = registerWithTab("mocha_aoba",()->
                new MochaAobaItem(drinkItem(ImmortalersDelightFoodProperties.MOCHA_AOBA),false,false,14));
        ANCIENT_OYAKODON = block(ImmortalersDelightBlocks.ANCIENT_OYAKODON);

        BOWL_OF_ANCIENT_OYAKODON = registerWithTab("bowl_of_ancient_oyakodon",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.BOWL_OF_ANCIENT_OYAKODON).stacksTo(16),PoweredFoodProperties.BOWL_OF_ANCIENT_OYAKODON,true,false,14){
                    @Override
                    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
                        if (consumer instanceof Player player && !player.level().isClientSide()) {
                            CompoundTag nbt = player.getPersistentData();
                            nbt.putBoolean(PrehistoricPowersMobEffect.USE_OLD_BUFFER,false); //添加临时强化标记
                        }
                        return super.finishUsingItem(stack,level,consumer);
                    }
                });

        OCEAN_CURRENT_SOBA = block(ImmortalersDelightBlocks.OCEAN_CURRENT_SOBA);

        BOWL_OF_OCEAN_CURRENT_SOBA = registerWithTab("bowl_of_ocean_current_soba",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_OF_OCEAN_CURRENT_SOBA),PoweredFoodProperties.BOWL_OF_OCEAN_CURRENT_SOBA,true,false));

        SOY_PASTE_SCRAMBLED_EGGS = registerWithTab("soy_paste_scrambled_eggs",()->
                new EdibleBlockFoodItem(ImmortalersDelightBlocks.SOY_PASTE_SCRAMBLED_EGGS.get(), bowlFoodItem(ImmortalersDelightFoodProperties.SOY_PASTE_SCRAMBLED_EGGS),PoweredFoodProperties.SOY_PASTE_SCRAMBLED_EGGS,false));

        BOWL_OF_SOY_PASTE_SCRAMBLED_EGGS = registerWithTab("bowl_of_soy_paste_scrambled_eggs",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.BOWL_OF_SOY_PASTE_SCRAMBLED_EGGS),PoweredFoodProperties.BOWL_OF_SOY_PASTE_SCRAMBLED_EGGS,true,false));

        GOLDEN_CAKE = registerWithTab(ImmortalersDelightBlocks.GOLDEN_CAKE.getId().getPath(), () -> new BlockItem(ImmortalersDelightBlocks.GOLDEN_CAKE.get(), new Item.Properties()){
            //标记为猪灵货币物品
            @Override
            public boolean isPiglinCurrency(ItemStack stack) {return true;}
            @Override
            public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> tooltips, TooltipFlag pFlag) {tooltips.add(Component.translatable("tooltip.immortalers_delight." + this).withStyle(ChatFormatting.GRAY));super.appendHoverText(pStack,pLevel,tooltips,pFlag);}
            });

        GOLDEN_CAKE_SLICE = foodItem("golden_cake_slice",ImmortalersDelightFoodProperties.GOLDEN_CAKE_SLICE, true);

        MOONLIGHT_CAKE = block(ImmortalersDelightBlocks.MOONLIGHT_CAKE);

        MOONLIGHT_CAKE_SLICE = foodItem("moonlight_cake_slice",ImmortalersDelightFoodProperties.MOONLIGHT_CAKE_SLICE, true);

        ABC_LAVA_GLACIER = block(ImmortalersDelightBlocks.ABC_LAVA_GLACIER);

        ABC_LAVA_GLACIER_SLICE = registerWithTab("abc_lava_glacier_slice",()->
                new PieBoostFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.ABC_LAVA_GLACIER_SLICE),false,false,14));

        SEXTLOTUS_BASQUE_CHEESECAKE = block(ImmortalersDelightBlocks.SEXTLOTUS_BASQUE_CHEESECAKE);

        SEXTLOTUS_BASQUE_CHEESECAKE_SLICE = registerWithTab("sextlotus_basque_cheesecake_slice",()->
                new PieBoostFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.SEXTLOTUS_BASQUE_CHEESECAKE_SLICE),false,true,14));

        BAKA_SANDWICH = registerWithTab("baka_sandwich",()->
                new BakaArmor(ImmortalersArmorMaterials.BAKA,ArmorItem.Type.HELMET,fantasticItem(Rarity.RARE)));
        GLACIER_FIRES = registerWithTab("glacier_fires",()->
                new GlacierFiresItem(foodItem(ImmortalersDelightFoodProperties.GLACIER_FIRES),PoweredFoodProperties.GLACIER_FIRES,true,false,14));
        ICE_AND_FIRE_CREAM = registerWithTab("ice_and_fire_cream",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.ICE_AND_FIRE_CREAM),PoweredFoodProperties.ICE_AND_FIRE_CREAM,true,false,14){
                    @Override
                    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
                        MobEffectInstance let = consumer.getEffect(ImmortalersDelightMobEffect.LET_IT_FREEZE.get());
                        if (let != null) {
                            consumer.addEffect(new MobEffectInstance(ImmortalersDelightMobEffect.WARM_CURRENT_SURGES.get(), let.getDuration(),let.getAmplifier()));
                            consumer.removeEffect(ImmortalersDelightMobEffect.LET_IT_FREEZE.get());
                        }
                        return super.finishUsingItem(stack,level,consumer);
                    }
                });
        COMPOSITE_FLESHPLATE = foodItem("composite_fleshplate",ImmortalersDelightFoodProperties.COMPOSITE_FLESHPLATE, true);
        FIREBIRD_YAKITORI = registerWithTab("firebird_yakitori",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.FIREBIRD_YAKITORI),PoweredFoodProperties.FIREBIRD_YAKITORI, true,false));
        VULCAN_PASTRY = foodItem("vulcan_pastry",ImmortalersDelightFoodProperties.VULCAN_PASTRY, true);

        KWAT_TTEOK = foodItem("kwat_tteok",ImmortalersDelightFoodProperties.KWAT_TTEOK,true);
        MEATBALL_EGG_VEG_SOUP = registerWithTab("meatball_egg_veg_soup",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.MEATBALL_EGG_VEG_SOUP),PoweredFoodProperties.MEATBALL_EGG_VEG_SOUP,true,false));
        SEXTLOTUS_MOCHI = registerWithTab("sextlotus_mochi",()->
                new PowerfulAbleFoodItem(bowlFoodItem(ImmortalersDelightFoodProperties.SEXTLOTUS_MOCHI),PoweredFoodProperties.SEXTLOTUS_MOCHI,true,false));
        SUGAR_COATED_SEXTLOTUS = foodItem("sugar_coated_sextlotus",ImmortalersDelightFoodProperties.SUGAR_COATED_SEXTLOTUS,true);
        ROUGH_SANDWICH = registerWithTab("rough_sandwich",()->
                new PowerfulAbleFoodItem(foodItem(ImmortalersDelightFoodProperties.ROUGH_SANDWICH).stacksTo(16),PoweredFoodProperties.BOWL_OF_ANCIENT_OYAKODON,true,true,14){
                    @Override
                    public int getUseDuration(ItemStack stack) {return 300;}
                });
        ALFALFA_FLOWER_TEA = registerWithTab("alfalfa_flower_tea",()->
                new DrinkItem(ImmortalersDelightBlocks.ALFALFA_FLOWER_TEA.get(), drinkItem(ImmortalersDelightFoodProperties.ALFALFA_FLOWER_TEA),true,true));
        PEN_DI_LAO = registerWithTab("pen_di_lao",()->
                new DrinkItem(ImmortalersDelightBlocks.PEN_DI_LAO.get(), drinkItem(ImmortalersDelightFoodProperties.PEN_DI_LAO),true,true));
        FIRED_WATER = foodItem("fired_water",ImmortalersDelightFoodProperties.FIRED_WATER,true);


        //隐藏
        SKELVERFISH_AMBUSHER_SPAWN_EGG = register("skelverfish_ambusher_spawn_egg",()->
                new ForgeSpawnEggItem(ImmortalersDelightEntities.SKELVERFISH_AMBUSHER,1645516,6845733,new Item.Properties()));
        SKELVERFISH_BOMBER_SPAWN_EGG = register("skelverfish_bomber_spawn_egg",()->
                new ForgeSpawnEggItem(ImmortalersDelightEntities.SKELVERFISH_BOMBER,1645516,6845733,new Item.Properties()));
        SKELVERFISH_THRASHER_SPAWN_EGG = register("skelverfish_thrasher_spawn_egg",()->
                new ForgeSpawnEggItem(ImmortalersDelightEntities.SKELVERFISH_THRASHER,1645516,6845733,new Item.Properties()));
        STRANGE_ARMOUR_STAND_SPAWN_EGG = register("strange_armour_stand_spawn_egg",()->
                new ForgeSpawnEggItem(ImmortalersDelightEntities.STRANGE_ARMOUR_STAND,1645516,6845733,new Item.Properties()));
        TERRACOTTA_GOLEM_SPAWN_EGG = register("terracotta_golem_spawn_egg",()->
                new ForgeSpawnEggItem(ImmortalersDelightEntities.TERRACOTTA_GOLEM,1645516,6845733,new Item.Properties()));
        SCAVENGER_SPAWN_EGG = registerWithTab("scavenger_spawn_egg",()->
                new ForgeSpawnEggItem(ImmortalersDelightEntities.SCAVENGER,7833753,9127187,new Item.Properties()));
        ANCIENT_MECHANISM_COMMANDER_SPAWN_EGG = registerWithTab("ancient_mechanism_commander_spawn_egg",()->
                new ForgeSpawnEggItem(ImmortalersDelightEntities.ANCIENT_MECHANISM_COMMANDER,0x252525,0x8C1F2D,new Item.Properties()));
        HOT_SPRING_BUCKET = registerWithTab("hot_spring_bucket",()->new ImmortalersBucketItem(ImmortalersDelightFluids.HOT_SPRING,new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        HATRED_FIRE = block(ImmortalersDelightBlocks.HATRED_FIRE);
        TRAVASTRUGGLER_CABINET = block(ImmortalersDelightBlocks.TRAVASTRUGGLER_CABINET);
        SOUL_BRICKS = block(ImmortalersDelightBlocks.SOUL_BRICKS);
        SOUL_TERRACOTTA = block(ImmortalersDelightBlocks.SOUL_TERRACOTTA);

    }

    public static RegistryObject<Item> registerWithTab(String name, Supplier<Item> supplier) {
        RegistryObject<Item> item = REGISTER.register(name, supplier);
//        CREATIVE_TAB_ITEMS.add(item);
        return item;
    }

    public static RegistryObject<Item> register(String name, Supplier<Item> supplier) {
        return REGISTER.register(name, supplier);
    }

    public static Item.Properties basicItem() {
        return new Item.Properties();
    }

    public static Item.Properties foodItem(FoodProperties food) {
        return (new Item.Properties()).food(food);
    }

    public static RegistryObject<Item> foodItem(String name,FoodProperties food) {
        return registerWithTab(name,()->new Item(new Item.Properties().food(food)));
    }

    public static RegistryObject<Item> foodItem(String name,FoodProperties food,boolean hasFoodEffectTooltip) {
        return registerWithTab(name,()->new ConsumableItem(new Item.Properties().food(food),hasFoodEffectTooltip));
    }
    public static RegistryObject<Item> foodItem(String name,FoodProperties food,FoodProperties poweredFood,boolean hasCustomTooltip) {
        return registerWithTab(name,()->new PowerfulAbleFoodItem(new Item.Properties().food(food),poweredFood,true,hasCustomTooltip));
    }

    public static Item.Properties bowlFoodItem(FoodProperties food) {
        return (new Item.Properties()).food(food).craftRemainder(Items.BOWL).stacksTo(16);
    }

    public static Item.Properties drinkItem(FoodProperties foodProperties) {
        return (new Item.Properties()).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16).food(foodProperties);
    }

    public static Item.Properties leisambooDrinksItem(FoodProperties foodProperties) {
        return (new Item.Properties()).craftRemainder(EMPTY_BAMBOO_CUP.get()).stacksTo(16).food(foodProperties);
    }
    private static Item.Properties fantasticItem(Rarity soCool) {
        return (new Item.Properties()).rarity(soCool);
    }


    private static Item.Properties fantasticFoodItem(FoodProperties foodProperties, Rarity soCool, boolean isBowl) {
        if (isBowl) {
            return new Item.Properties().rarity(soCool).food(foodProperties).craftRemainder(Items.BOWL).stacksTo(16);
        }
        return (new Item.Properties().rarity(soCool).food(foodProperties));
    }

    private static RegistryObject<Item> block(RegistryObject<? extends Block> block) {
        return registerWithTab(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static RegistryObject<Item> blockFood(RegistryObject<Block> block) {
        return registerWithTab(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties().stacksTo(1)));
    }

    private static RegistryObject<Item> block(RegistryObject<Block> block,boolean hide) {
        return register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }
}

