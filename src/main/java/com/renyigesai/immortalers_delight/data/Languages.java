package com.renyigesai.immortalers_delight.data;

import com.google.gson.JsonObject;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.api.annotation.BlockData;
import com.renyigesai.immortalers_delight.api.annotation.ItemData;
import com.renyigesai.immortalers_delight.compat.init.Ltc2Items;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightBlocks;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.LanguageProvider;
import net.minecraftforge.registries.RegistryObject;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class Languages extends LanguageProvider {

    private final Map<String, String> en_us = new TreeMap<>();
    private final Map<String, String> zh_cn = new TreeMap<>();
    private final PackOutput output;
    private final String modid = ImmortalersDelightMod.MODID;
    private final String locale;

    private static final String ADVANCEMENT = "advancements.immortalers_delight.";
    private static final String CONTAINER = "container.immortalers_delight.";
    private static final String TOOLTIP = "tooltip.immortalers_delight.";
    private static final String IS_COLORFUL = "colorful.";
    private static final String MESSAGE = "message.immortalers_delight.";
    private static final String DOG_FOOD = "dog_food.when_feeding";
    private static final String FARMERSDELIGHT_TOOLTIP = "farmersdelight.tooltip.";
    private static final String FARMERSDELIGHT_TOOLTIP_2 = "tooltip.farmersdelight.";
    private static final String FARMERSDELIGHT_TOOLTIP_REVERSE = "tooltip.farmersdelight.";
    private static final String ENTITY = "entity.immortalers_delight.";
    private static final String KEY_MAPPING = "key.immortalers_delight.";

    public Languages(PackOutput output, String locale) {
        super(output, ImmortalersDelightMod.MODID, locale);
        this.output = output;
        this.locale = locale;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        this.addTranslations();
        if (this.locale.equals("en_us") && !en_us.isEmpty())
            return save(en_us,cache, this.output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(this.modid).resolve("lang").resolve(this.locale + ".json"));
        if (this.locale.equals("zh_cn") && !zh_cn.isEmpty())
            return save(zh_cn,cache, this.output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(this.modid).resolve("lang").resolve(this.locale + ".json"));
        return CompletableFuture.allOf();
    }

    private CompletableFuture<?> save(Map<String,String> data,CachedOutput cache, Path target) {
        JsonObject json = new JsonObject();
        data.forEach(json::addProperty);
        return DataProvider.saveStable(cache, json, target);
    }

    @Override
    protected void addTranslations() {
        add("subtitles.immortalers_delight.fragile_soul_stake_break", "Fragile Soul Stake: Turns to Ash",
                "易碎的天魂桩：化为灰烬");
        add("block.immortalers_delight.spoon_block.tips.1", "You need %s to take a serving.", "你需要用%s盛取。");
        add("item.immortalers_delight.soul_stake.filled", "Filled Soul Stake", "充盈天魂桩");
        add("item.immortalers_delight.fragile_soul_stake.filled", "Filled Fragile Soul Stake", "充盈易碎天魂桩");
        add("tooltip.immortalers_delight.soul_stake.entity", "Stored mob: %s", "收纳生物：%s");
        add("tooltip.immortalers_delight.soul_stake.named", "%s (%s)", "%s（%s）");
        add("tooltip.immortalers_delight.soul_stake.health", "Health: %s", "生命值：%s");
        add("tooltip.immortalers_delight.soul_stake.id", "Entity ID: %s", "实体 ID：%s");
        add("tooltip.immortalers_delight.soul_stake.baby", "Age: Baby", "年龄：幼年");
        add("tooltip.immortalers_delight.soul_stake.adult", "Age: Adult", "年龄：成年");
        add("tooltip.immortalers_delight.soul_stake.details", "Hold Shift for details", "按住 Shift 查看详情");
        add("tooltip.immortalers_delight.soul_stake.effect", "%1$s Lv. %2$s (%3$s)", "%1$s %2$s级（%3$s）");
        try {
            addItems();
            addBlocks();
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        addFluids();
        addLatiao();
        addTooltips();
        addMessages();
        addContainers();
        addEffects();
        addEntitys();
        addAdvancements();
        adds();
        addIngredientInfos();
        addKeys();
    }

    private void addItems() throws IllegalAccessException {
        Class<ImmortalersDelightItems> _class = ImmortalersDelightItems.class;
        for (Field field : _class.getDeclaredFields()) {
            if (field.isAnnotationPresent(ItemData.class)) {
                Object object = field.get(null);
                RegistryObject<Item> deferredItem = null;
                if (object instanceof RegistryObject<?> registryObject) {
                    if (Item.class.isAssignableFrom(registryObject.get().getClass())){
                        deferredItem = (RegistryObject<Item>) registryObject;
                    }
                }
                if (deferredItem != null) {
                    ItemData itemData = field.getAnnotation(ItemData.class);
                    if (itemData != null) {
                        String zh = itemData.zhCn();
                        String en = itemData.enUs();
                        if (itemData.itemType() == ItemData.ItemType.ITEM) {
                            if (en.isEmpty()) {
                                addItem(deferredItem, zh);
                            } else {
                                addItem(deferredItem, en, zh);
                            }
                        }
                    }
                }
            }
        }
    }

    private void addBlocks() throws IllegalAccessException {
        Class<ImmortalersDelightBlocks> _class = ImmortalersDelightBlocks.class;
        for (Field field : _class.getDeclaredFields()) {
            if (field.isAnnotationPresent(BlockData.class)) {
                Object object = field.get(null);
                RegistryObject<Block> deferredBlock = null;
                if (object instanceof RegistryObject<?> registryObject) {
                    if (Block.class.isAssignableFrom(registryObject.get().getClass())){
                        deferredBlock = (RegistryObject<Block>) registryObject;
                    }
                }
                if (deferredBlock != null && hasBlockItem(deferredBlock.get())) {
                    BlockData blockData = field.getAnnotation(BlockData.class);
                    if (blockData != null){
                        String zhCn = blockData.zhCn();
                        if (zhCn.isEmpty()){
                            addBlock(deferredBlock);/*至少生成一个英文的键名*/
                        }else {
                            addBlock(deferredBlock,zhCn);/*有中文就写中文*/
                        }
                    }
                }
            }
        }
        addBlock(ImmortalersDelightBlocks.HOT_SPRING_BLOCK,"Grudge Spring","怨泉");
        addBlock(ImmortalersDelightBlocks.A_BUSH, "Abush Plant", "烬烟杆植株");
        addBlock(ImmortalersDelightBlocks.ALFALFA, "Alfalfa Plant", "古苜蓿植株");
        addBlock(ImmortalersDelightBlocks.EVOLUTCORN, "Evolutcorn Plant", "白垩玉黍植株");
        addBlock(ImmortalersDelightBlocks.GELPITAYA_CROP, "Gelpitaya Plant", "冰蛟果植株");
        addBlock(ImmortalersDelightBlocks.HIMEKAIDO_SHRUB, "Himekaido Shrub", "姬海棠灌木");
        addBlock(ImmortalersDelightBlocks.KWAT_WHEAT, "Kwat Wheat Plant", "瓦斯麦植株");
        addBlock(ImmortalersDelightBlocks.LEISAMBOO_CROP, "Leisamboo Shoot", "溪竹幼苗");
        addBlock(ImmortalersDelightBlocks.OBSIDIAN_WALNUT, "Obsidian Walnut Plant", "曜石胡桃植株");
        addBlock(ImmortalersDelightBlocks.OXYGRAPE, "Oxygrape Plant", "氧葡萄植株");
        addBlock(ImmortalersDelightBlocks.PEARLIPEARL_BUNDLE, "Pearlipearl Bundle", "棱蕉果串");
        addBlock(ImmortalersDelightBlocks.PEARLIPEARL_STALK, "Pearlipearl Stalk", "棱蕉植株");
        addBlock(ImmortalersDelightBlocks.SEXTLOTUS, "Sextlotus Plant", "既望莲植株");
        addBlock(ImmortalersDelightBlocks.TRAVASTRUGGLER_SAPLING, "Travastruggler Sapling", "通天菅幼苗");
        addBlock(ImmortalersDelightBlocks.WARPED_LAUREL_CROP, "Warped Laurel Plant", "诡怨桂植株");
    }

    private boolean hasBlockItem(Block block){
        boolean b = block.asItem() == Items.AIR;
        if (b){
            System.out.println(block + " " + "Execution was successful!");
        }
        return b;
    }

    private void addFluids(){
        add("fluid_type.immortalers_delight.hot_spring","Grudge Spring","怨泉");
    }

    private void addLatiao(){
        addItem(Ltc2Items.EVOLUTCORN_POWDER,"白垩玉黍粉");
        addItem(Ltc2Items.EVOLUTCORN_LATIAO,"白垩玉黍辣条");
        addItem(Ltc2Items.RARE_EVOLUTCORN_LATIAO,"白垩玉黍辣条");
        addItem(Ltc2Items.SUPERIOR_EVOLUTCORN_LATIA,"白垩玉黍辣条");
        addItem(Ltc2Items.DELICACY_EVOLUTCORN_LATIAO,"白垩玉黍辣条");
        addItem(Ltc2Items.TREASURE_EVOLUTCORN_LATIAO,"白垩玉黍辣条");

        addItem(Ltc2Items.KWAT_WHEAT_LATIAO,"瓦斯麦辣条");
        addItem(Ltc2Items.RARE_KWAT_WHEAT_LATIAO,"瓦斯麦辣条");
        addItem(Ltc2Items.SUPERIOR_KWAT_WHEAT_LATIAO,"瓦斯麦辣条");
        addItem(Ltc2Items.DELICACY_KWAT_WHEAT_LATIAO,"瓦斯麦辣条");
        addItem(Ltc2Items.TREASURE_KWAT_WHEAT_LATIAO,"瓦斯麦辣条");

        addItem(Ltc2Items.MASHED_POISONOUS_POTATO_WITH_JAM_LATIAO,"果酱毒薯泥辣条");
        addItem(Ltc2Items.RARE_MASHED_POISONOUS_POTATO_WITH_JAM_LATIAO,"果酱毒薯泥辣条");
        addItem(Ltc2Items.SUPERIOR_MASHED_POISONOUS_POTATO_WITH_JAM_LATIAO,"果酱毒薯泥辣条");
        addItem(Ltc2Items.DELICACY_MASHED_POISONOUS_POTATO_WITH_JAM_LATIAO,"果酱毒薯泥辣条");
        addItem(Ltc2Items.TREASURE_MASHED_POISONOUS_POTATO_WITH_JAM_LATIAO,"果酱毒薯泥辣条");

        addItem(Ltc2Items.IMMORTALERS_LATIAO_LUCKY_BAG,"千古辣条福袋");
        addItem(Ltc2Items.HAKO_LATIAO,"「小盒子」的辣条");
        addItem(Ltc2Items.WINDY_NARRATOR_LATIA,"「Windy Narrator」的辣条");
        addItem(Ltc2Items.MOASWIES_LATIAO,"「Moaswies」的辣条");
        addItem(Ltc2Items.RENYIGESAI_LATIAO,"「人一个噻」的辣条");
        addItem(Ltc2Items.LYZ_DELIGHT_LATIAO,"「LYZ」的辣条");
        addItem(Ltc2Items.XIAOSUHUAJI_LATIAO,"「小苏滑稽」的辣条");
        addItem(Ltc2Items.TELLURIUM_LATIAO,"「Tellurium」的辣条");
        addItem(Ltc2Items.KA_QKO_LATIAO,"「KaQko」的辣条");
        addItem(Ltc2Items.BEI_DOU_LATIAO,"「北斗·神」的辣条");
        addItem(Ltc2Items.DOUGER_LATIAO,"「多格」的辣条");
    }

    private void addTooltips(){
        createTooltip("book_progress","修书进度: %d ‰","Repair progress: %d ‰");
        createTooltip("charged_projectiles","剩余 %d 发","Remaining ammunition: %d .");
        createTooltip("is_immortalers_knives","古制刀","Ancient-style Knife");
        createTooltip("wakimaya_tanto","纳刀后鞘击派生刀气","After sheathing, a scabbard strike unleashes a blade wave.");
        createTooltip("is_immortalers_hammers","松肉锤","Meat Tenderizer");
        createTooltip("hammers_skill_title_1","势大力沉","Powerful and Heavy");
        createTooltip("hammers_skill_1","全力攻击可短暂眩晕目标","A full-powered attack can briefly stun the target.");
        createTooltip("hammers_skill_title_2","松筋嫩肉","Tenderize Meat");
        createTooltip("hammers_skill_2","连续攻击以造成更多伤害","Continuous attacks deal higher damage.");
        createTooltip("is_can_feed","可以喂食以整蛊其他生物","Can be fed to fool other mobs.");
        createTooltip("potion_coating_count","药水附层：%d / %d","Potion Coating：%d / %d");
        createTooltip("power_battle_mode_hint","千古乐事：您已开启§9超凡模式§f，如需更改请在§9immortalers_delight-common.toml§f中修改§9powerBattleMode§f。修改§9powerBattleModeHint§f以禁用该提示。","Immortaler`s Delight:You have enabled §9Power Battle Mode§f，If you need to make any changes, please go to §9immortalers_delight-common.toml§f Modified in the middle §9powerBattleMode§f.Modify§9powerBattleModeHint§fDisable this prompt.");
        createTooltip("super_kwat_burger","不同寻常的分量","Exceptional Mass");
        createTooltip("frosty_crown_mousse","严重冻结食用者——心急吃不了冻豆腐。","Severely Freezes the Consumer — Haste Makes Waste with Frozen Tofu.");
        createTooltip( IS_COLORFUL + "frosty_crown_mousse_slice","冻结食用者","Freezes the Consumer");
        createTooltip(IS_COLORFUL + "kwat_soup","对食用者造成巨量伤害，随后快速回复饱食度。","Inflicts massive damage to the consumer, then rapidly restores saturation.");
        createTooltip(IS_COLORFUL + "iced_kwat_soup","将灼热效果转化为凉爽效果。","Converts Scorching effect into a Cooling effect.");
        createTooltip(IS_COLORFUL + "bowl_of_this_side_down","完全失重状态下你难以施力。","Unable to exert force in full weightlessness.");
        createTooltip("can_place_on_plate","可放置于空盘上","Placeable on empty plates.");
        createTooltip("spoon","将碗放置为空盘子","Place an bowl item with empty plate block.");
        createTooltip("nan_dough","使用岩浆块覆盖以进行烤制","Cover with magma blocks for baking.");
        createTooltip("is_straw","可作为吸管","can be use as a Straw");
        createTooltip("cut_ku_mesh_non","你需要用刀切开它","You need a knife to cut it.");
        createTooltip("cut_large_column","你需要用斧子劈开它","You need an axe to split it.");
        createTooltip("cut_pod_shell_burger_meat","你需要用刀切开它","You need a knife to cut it.");
        createTooltip("warped_laurel_seeds","可被种植在§f灵魂沙§r上，成熟时将周围的§f水转换为怨泉§r。","It can be planted on the §fsoul sand§r. When it matures, it will convert the surrounding §fwater into a grudge spring§r");
        createTooltip("gelpitaya_seeds","可被种植在§f仙人掌§r上。","Can be planted on §fcacti§r.");
        createTooltip("a_bush","可被种植在§f下界岩§r上，成长到最大阶段后放置§f岩浆§r可以被转换为§f烬烟木§r。","It can be planted on §fnetherrack§r and, when fully grown, placed on §flava§r, which can then be transformed into §fa bush log§r.");
        createTooltip("tooltip_item_name_block_item","§o按住Shift查看更多","§oPress Shift to view");
        createTooltip("sniffer_tail_regeneration","剪尾冷却：","Tail Regeneration");
        createTooltip("sniffer_brushing","剪毛冷却：","Sniffer Brushing");
        createTooltip("sextlotus_seeds","在§f暗处§r随§f月相§r生长，生长时令周围的生命向其§c奉献§r\n" +
                "§f成熟后§r可以营造§f益于同类生长§r的环境","Grows with the §fmoon phase§r in §fdark areas§r\n" +
                "Compels surrounding life to §foffer themselves to it§r as it grows.\n" +
                "When §ffully grown§r, it fosters a §ffavorable environment for its own kind§r.");
        createTooltip("blazing_obsidian_walnut","可投掷，在落点处产生爆炸并破碎","Throwable. It explodes and shatters upon impact.");
        createTooltip("blazing_obsidian_walnut_1","[火成]效果的攻击力增益对其生效","Attack damage bonuses from [Ignition Forging] apply to it.");
        createTooltip("blazing_obsidian_walnut_2","[燃起来了]效果将提升爆炸的威力","[Warm Current Surges] increases the explosion's power.");
        createTooltip("smoldering_split_axe","随着攻击温度上升，数次之后发生燃烧","Heat rises with each strike. After several blows, it ignites.");
        createTooltip("columnar_gold","柱状金的纹路似乎像眼睛。长期接触可能导致眼部炎症。","Its markings resemble eyes. Prolonged contact may cause eye inflammation.");
        createTooltip("redgold_orb","投掷出去会碎裂散播结晶，可能会导致某些金制品发生变化以及对生物的损伤","When thrown, it shatters and scatters crystals that may alter certain gold items and harm living creatures.");
        createTooltip("columnar_gold_blade","旋转后攻击散播炎症","Attacking after a spin spreads inflammation.");
        createTooltip("columnar_gold_pickaxe","对坚硬的方块抱有敌意","Harbors a grudge against hard blocks.");
        createTooltip("blazing_obsidian_walnut.persistent","非常稳定，不会在携带时爆炸","Extremely stable; will not explode while carried.");
        createTooltip(IS_COLORFUL + "blazing_obsidian_walnut","它是不是在膨胀？","Is it swelling?");
        createTooltip("blazing_obsidian_walnut.progress","！ %d ！","! %d !");
        createTooltip("baked_obsidian_walnut.persistent","非常稳定，不会在携带时起火","Extremely stable; will not ignite while carried.");
        createTooltip(IS_COLORFUL + "baked_obsidian_walnut","它是不是在变红？","Is it turning red?");
        createTooltip("baked_obsidian_walnut.progress","！ %d ！","! %d !");
        createTooltip("obsidian_walnut","它看起来和火药一样易燃，也许打火石可以点燃它","It seems as flammable as gunpowder. Perhaps a flint can ignite it.");
        createTooltip("obsidian_walnut_1","也许可以利用爆炸打开这坚硬的外壳","An explosion may crack its tough shell open.");
        createTooltip("obsidian_walnut_2","[燃起来了]效果将导致自燃","The [Warm Current Surges] effect causes spontaneous combustion.");
        createTooltip("walnut_pie","易爆品，请勿重压","Explosive. Do not subject to heavy pressure.");
        createTooltip(IS_COLORFUL + "alfalfa_popsicle","如果你咬了一根冰棍，然后他是远古纤维做的，房间里的每个人都会死","If you take a bite of a popsicle made of ancient fibers, everyone in the room will die.");
        createTooltip("alfalfa_popsicle_0","发动斩击对视野内所有生物造成法术伤害，在副手时伤害减半","Unleash a slash dealing magic damage to all creatures in sight. Damage is halved when held in the off‑hand.");
        createTooltip("alfalfa_popsicle_1","具有[补益]效果时冷却极大幅度缩短","Cooldown is drastically reduced while under the [Satiated] effect.");
        createTooltip(IS_COLORFUL + "mocha_aoba","快速吃下你另一只手拿的所有面包类食物，溢出的饱食度将转化为[补益]效果","Consume all bread‑type foods held in your other hand instantly. Excess saturation is converted into the [Satiated] effect.");
        createTooltip("golden_fabric_veil","抵御绯烬尘霾，免疫绯烬烈灼","Protect against the burning dust and haze");
        createTooltip("golden_fabric_veil_n","+2.5 魔咒保护系数", "+2.5 Enchantment Protection Factor");
        createTooltip("golden_fabric_veil_p","+6.5 魔咒保护系数", "+6.5 Enchantment Protection Factor");
        createTooltip("baka_sandwich", "无限夜视，免疫黑暗与失明", "Permanent Night Vision,immune to Darkness and Blindness");
        createTooltip("baka_sandwich_p", "始终具有自然生命回复，并具有无法阻止的自然生命回复", "Always provides natural health regeneration, and another natural health regeneration can‘t be stop");
        createTooltip("golden_cake", "猪灵愿意用最珍贵的物品换取它", "Piglins will trade their most precious goods for it.");
        createTooltip(IS_COLORFUL + "bowl_of_ancient_oyakodon", "令你下一次获得的[洪荒之力]更加强大", "Makes your next gained [Prehistoric Powers] stronger.");
        createTooltip(IS_COLORFUL + "glacier_fires", "再来一包？下次惠顾……", "Another pack? Come back soon...");
        createTooltip(IS_COLORFUL + "ice_and_fire_cream", "将[冻结吧！]效果转换为[燃起来了！]效果", "Change your [Let it Freeze!] effect to [Warm Current Surges]");
        createTooltip(IS_COLORFUL + "rough_sandwich","可以喂食其他生物，令其获得的[洪荒之力]更加强大","Feedable to other mobs, and makes then next gained [Prehistoric Powers] stronger.");
        createTooltip("antique","佩戴时：","When wearing:");
        add("immortalers_delight.tooltip.no_burning_fire","When wearing:Ignore fire, but weak in water.","佩戴时：免疫火焰，但在水中变得迟缓而虚弱");
        add("immortalers_delight.tooltip.alfalfa_mass","When wearing:+20% heal","佩戴时：+20%治疗量");
        createTooltip(IS_COLORFUL + "abc_lava_glacier_slice", "你食用的下一个派或蛋糕的效果时间翻倍", "The pie or cake you next eat will have double time Effects.");
        createTooltip(IS_COLORFUL + "sextlotus_basque_cheesecake_slice", "你食用的下一个派或蛋糕的效果等级+1", "The pie or cake you next eat will have +1 level Effects.");

        createTooltip("bread_jam.toppings", "加料 (%s/%s)：", "Applied Toppings (%s/%s): ");

        createFarmersdelightTooltip("lonely_spirit_wine","Hard to put into words","一言难尽的风味");
        createFarmersdelightTooltip("jeng_nanu","Blocks 4 instances of damage,\n" +
                "and punishes the disrespectful with Nether Flame.","抵挡4次伤害，用下界之焰惩罚不敬者");
        createFarmersdelightTooltip("morning_fizz","Produces the opposite effect to counteract DoT damage.","生成相反的效果对抗持续伤害");
        createFarmersdelightTooltip("large_column","2x Damage Block; Drops edible shards on block.","格挡两次伤害，格挡伤害时产生可食用的碎片");
        createFarmersdelightTooltip("ku_mesh_non","Exceptional Mass","不同寻常的分量");
        createFarmersdelightTooltip("hong_mei_ling","You've gained new insight into using Qi...","你对“用气”有了新的理解……");
        createFarmersdelightTooltip("caustic_essential_oil","Releases a persistent Crimson-Ember Haze upon shattering, whose edge-borne scent can clear a Sniffer's nasal passages.","破裂时产生持久的绯烬尘霾，其边缘处的气味可以为嗅探兽疏通鼻腔。");
        createFarmersdelightTooltip("bizarre_sausage","Your dog wants this.","你的狗狗想要这个.");
        createFarmersdelightTooltip("vara_ji","Perhaps one needs to sip it through a straw.","也许需要一个吸管过滤着喝。");
        createFarmersdelightTooltip("pearlip_beer","Perhaps one needs to sip it through a straw.","也许需要一个吸管过滤着喝。");
        createFarmersdelightTooltip("iced_kwat_soup","Converts Scorching effect into a Cooling effect.","将灼热效果转化为凉爽效果。");

        createFarmersdelightTooltip("elixir_of_immortality","[Unique] It can only be used once in each game. The effect will deteriorate when used again thereafter.","[独一]在每场游戏中仅能发挥一次效果，此后再次使用时效果将劣化。");
        createFarmersdelightTooltip("golden_himekaido","After consumption, immunizes and reverses harmful effects below grade II","食用后，免疫并反转 II 级以下的有害效果");
        createFarmersdelightTooltip("enchanted_golden_himekaido","Within 1 second after consumption, be immune to harmful effects below level V (including instant effects).","食用后 1 秒内，免疫并反转 V 级以下的有害效果(包括瞬时效果)");
        createFarmersdelightTooltip("golden_fabric","Made a veil to protect against the burning dust and haze","制成面纱以抵御绯烬尘霾");
        createFarmersdelightTooltip("leisamboo_tea_cake","Clear all the effects and then apply the night vision effect","清除所有效果，然后给予夜视效果");
        createFarmersdelightTooltip("pearlip_bubble_milk","Remove all effects, then grant this effect:","清除所有效果，然后给予:");
        createFarmersdelightTooltip("sachets","Attract the Sniffer.","吸引嗅探兽");
        createFarmersdelightTooltip("evolutcorn_hard_candy","When you focus on eating this candy, you will ignore a certain amount of damage.","当你专注于吃糖，你将忽略一定的伤害");
        createFarmersdelightTooltip("drill_rod_wand.0","Can be used to break [trap blocks].","可用于破拆[陷阱]方块");
        createFarmersdelightTooltip("drill_rod_wand.1","Counter hard monsters.","克制坚硬的目标");
        createFarmersdelightTooltip("drill_rod_wand.2","Consume the [enchanting fuels] in hand to offset durability reduction.","消耗手上的魔力原料抵消耐久减扣");
        createFarmersdelightTooltip("drill_rod_wand.3","The operation is unstable and using it may cause danger. Please use it with caution.","运行不稳定，使用可能发生危险，请慎用");
        createFarmersdelightTooltip("ancient_wood_boat.ancient_wood","Use 5 logs for repair and 2 sticks to transform into a transport ship","一艘破船……用 5个原木 与 2个木棍 修缮。");
        createFarmersdelightTooltip("ancient_wood_chest_boat.ancient_wood","Use 5 logs for repair and chest to transform into a transport ship","一艘破船……用 5个原木 与 1个箱子 修缮。");
        createFarmersdelightTooltip("golden_kwat_toast","Gift the Piglin Brute to gain the Bastion's allegiance.","赠与猪灵蛮兵以换取堡垒的拥护");
        createFarmersdelightTooltip("golden_kwat_toast_slice","Eat in front of Piglins to make them awe.","在猪灵面前食用以令其敬畏");
        createFarmersdelightTooltip("rusty_ancient_blade","Let your enemies die from sepsis.","让你的敌人死于败血");
        createFarmersdelightTooltip("ancient_blade","Wield dual weapons to unleash greater power.","双持以发挥更强威力");
        createFarmersdelightTooltip("ancient_blade.0"," "," ");
        createFarmersdelightTooltip("ancient_blade.1","Wield dual weapons:","在双持时：");
        createFarmersdelightTooltip("ancient_blade.2"," 10.5 Attack Damage"," 10.5 攻击伤害");
        createFarmersdelightTooltip("ancient_blade.power"," 160% Attack Damage"," 160% 攻击伤害");
        createFarmersdelightTooltip("drink_block_item","Can be placed","可放置");
        createFarmersdelightTooltip("pillager_knife","Apply to the target: ","施加于目标: ");
        createFarmersdelightTooltip("pillager_knife.default_enchantment.1","Looting II","抢夺 II");
        createFarmersdelightTooltip("pillager_knife.default_enchantment.power.1","Looting IV","抢夺 IV");
        createFarmersdelightTooltip("bone_knife","Charge up to deal more damage.","蓄力以造成更多伤害");
        createFarmersdelightTooltip("bone_knife.1","Looting -I","抢夺 -I");
        createFarmersdelightTooltip("rough_sandwich","Special thanks to BaiFanXiaoMiao.","鸣谢：白帆小喵");
        createFarmersdelightTooltip("alfalfa_flower_tea","Special thanks to BaiFanXiaoMiao.","鸣谢：白帆小喵");
        createFarmersdelightTooltip("pen_di_lao","Special thanks to BaiFanXiaoMiao.","鸣谢：白帆小喵");

//        createFarmersdelightTooltip("spoon","You need a %s to eat it.","你需要一个%s以食用它。");

        createFarmersdelightTooltipReverse("vara_ji","Perhaps one would need to drink through a straw.","也许需要一个吸管过滤着喝。");
        createFarmersdelightTooltipReverse("hong_mei_ling","You have gained a new understanding of \"using qi\"","你对“用气”有了新的理解……");
        createFarmersdelightTooltipReverse("pearlip_beer","Perhaps one would need to drink through a straw.","也许需要一个吸管过滤着喝。");
        createFarmersdelightTooltipReverse("sachets","Attract Sniffing Beasts.","吸引嗅探兽。");
        createFarmersdelightTooltipReverse("golden_kwat_toast","Give away the pig spirit barbarian soldiers in exchange for the support of the fortress.","赠与猪灵蛮兵以换取堡垒的拥护。");
        createFarmersdelightTooltipReverse("golden_kwat_toast_slice","Eat it in front of the pig spirit to command its respect and awe.","在猪灵面前食用以令其敬畏。");
        createFarmersdelightTooltip("bizarre_sausage","Your dog wants this.","你的狗狗想要这个。");

    }

    private void addContainers(){
        createContainer("enchantal_cooler","Enchantal Cooler","魔凝机");
        createContainer("hot_spring","Grudge Spring","怨泉");
        createContainer("antique_bag","Antique Bag","古物包");
        createContainer("soul_infuser","Soul Fryer","灵魂炸锅");
        createContainer("large_cabinet","Travastruggler Cabinet","通天橱柜");
        add("emi.category.immortalers_delight.enchantal_cooler", "Enchantal Cooler", "魔凝机");
        add("emi.category.immortalers_delight.hot_spring", "Grudge Spring", "怨泉");
    }


    private void addEffects(){
        createEffect(ImmortalersDelightMobEffect.GAIXIA.get(),"垓下");
        createEffect(ImmortalersDelightMobEffect.INCANDESCENCE.get(),"灼热");
        createEffect(ImmortalersDelightMobEffect.WEAK_POISON.get(),"弱中毒");
        createEffect(ImmortalersDelightMobEffect.WEAK_WITHER.get(),"弱凋零");
        createEffect(ImmortalersDelightMobEffect.RELIEVE_POISON.get(),"解毒");
        createEffect(ImmortalersDelightMobEffect.RESISTANCE_TO_UNDEAD.get(),"尸毒抵抗");
        createEffect(ImmortalersDelightMobEffect.RESISTANCE_TO_ARTHROPOD.get(),"虫毒抵抗");
        createEffect(ImmortalersDelightMobEffect.RESISTANCE_TO_ABYSSAL.get(),"渊毒抵抗");
        createEffect(ImmortalersDelightMobEffect.RESISTANCE_TO_ILLAGER.get(),"厄毒抵抗");
        createEffect(ImmortalersDelightMobEffect.RESISTANCE_TO_SURROUNDINGS.get(),"醇厚");
        createEffect(ImmortalersDelightMobEffect.KEEP_A_FAST.get(),"俭省");
        createEffect(ImmortalersDelightMobEffect.MAGICAL_REVERSE.get(),"奇迹般的转变");
        createEffect(ImmortalersDelightMobEffect.GAS_POISON.get(),"绯烬烈灼");
        createEffect(ImmortalersDelightMobEffect.INEBRIATED.get(),"酩酊");
        createEffect(ImmortalersDelightMobEffect.BURN_THE_BOATS.get(),"破釜");
        createEffect(ImmortalersDelightMobEffect.CULTURAL_LEGACY.get(),"文化底蕴");
        createEffect(ImmortalersDelightMobEffect.VITALITY.get(),"丰茂");
        createEffect(ImmortalersDelightMobEffect.SATIATED.get(),"补益");
        createEffect(ImmortalersDelightMobEffect.WARM_CURRENT_SURGES.get(),"燃起来了");
        createEffect(ImmortalersDelightMobEffect.PREHISTORIC_POWERS.get(),"洪荒之力");
        createEffect(ImmortalersDelightMobEffect.COOL.get(),"凉爽");
        createEffect(ImmortalersDelightMobEffect.DEEPNESS.get(),"渊默");
        createEffect(ImmortalersDelightMobEffect.ESTEEMED_GUEST.get(),"上宾");
        createEffect(ImmortalersDelightMobEffect.LINGERING_INFUSION.get(),"茶韵");
        createEffect(ImmortalersDelightMobEffect.UP_SIDE_DOWN.get(),"拉格朗日");
        createEffect(ImmortalersDelightMobEffect.LET_IT_FREEZE.get(),"冻结吧！");
        createEffect(ImmortalersDelightMobEffect.UNYIELDING.get(),"坚韧");
        createEffect(ImmortalersDelightMobEffect.SMOKE_ABSTINENCE.get(),"破烟");
        createEffect(ImmortalersDelightMobEffect.MOONBRIGHT.get(),"月明");
        createEffect(ImmortalersDelightMobEffect.VULNERABLE.get(),"脆弱");
        createEffect(ImmortalersDelightMobEffect.INFERNAL_FORGING.get(),"火成");
        createEffect(ImmortalersDelightMobEffect.CRISP_FORTITUDE.get(),"内在酥质");
        createEffect(ImmortalersDelightMobEffect.ERYTHROVELITIS.get(),"红帘炎");
        /*药水效果描述*/
        add("effect.immortalers_delight.weak_wither.description","Less harmful decay, less damage and no death. Gives 1 blight damage every 50 ticks, doubles each level, stops damage when health is less than 1, and does not make health less than 1.","更低危害的中毒，伤害更低且不会使得生命值低于50%。每40tick将给予1点魔法伤害，每级伤害值翻倍，在生命不大于生命上限的50%时会停止伤害，且该伤害不会令生命值低于50%。由酩酊效果产生时行为与中毒一致。");
        add("effect.immortalers_delight.weak_poison.description","Dissolves the toxic effects of lower levels, turning lower levels of decay into weak decay.","解除等级更低的中毒效果，将高等级的中毒效果转变为弱中毒，将凋零效果转变为弱凋零。超凡模式下，免疫中毒与弱中毒，凋零效果转变为弱凋零时等级降低，持续时间减少。");
        add("effect.immortalers_delight.resistance_to_undead.description","Reduced damage caused by undead creatures, about 25% per level, not 100%","来自亡灵生物的伤害减至 [效果等级+1] 分之一。超凡模式下，受到亡灵生物伤害时会派生丰茂效果。");
        add("effect.immortalers_delight.resistance_to_arthropod.description","Reduced damage caused by arthropod creatures, the proportion of damage reduction is about 25% per level, not 100%. Corresponding to Arthropod Killer: Damage taken by arthropod creatures spawners a short Speed IV effect.","来自节肢生物的伤害减至 [效果等级+1] 分之一。在受到节肢生物伤害时会派生迅捷IV效果。超凡模式下，受到节肢生物伤害时还会派生解毒IV效果。");
        add("effect.immortalers_delight.resistance_to_abyssal.description","Reduced damage caused by aquatic organisms, the proportion of damage reduction is about 25% per level, not 100%. A short period of underwater breathing is derived when damaged by aquatic organisms.","来自水生生物的伤害减至 [效果等级+1] 分之一。在受到水生生物伤害时会派生舒适、水下呼吸和海豚的恩惠效果。超凡模式下，受到水生生物伤害时派生的效果变为瞬间治疗、潮涌能量和海豚的恩惠。");
        add("effect.immortalers_delight.resistance_to_illager.description","Relief of damage caused by disaster villagers, the proportion of damage reduction of about 25% per level, will not reach 100%.\\nDid you know: the peeved ghost does not belong to the villagers, although it will not be accidentally injured by the villagers","来自灾厄村民的伤害减至 [效果等级+1] 分之一。超凡模式下，受到灾厄村民伤害时会派生抗性提升效果。\n你知道吗：恼鬼不属于灾厄村民，尽管它不会被灾厄村民误伤。");
        add("effect.immortalers_delight.magical_reverse.description","Remove and attempt to reverse negative effects of a lower rank (reverses only apply to original and Farmer's Delight effects). The duration will not be extended.","移除并尝试反转等级更低的负面效果（可通过配置文件自定义）。持续时间不会被延长。");
        add("effect.immortalers_delight.gas_poison.description","Cannot be removed by milk. Every 32tick forces a 6% Max Health reduction, randomly spawns one of the following effects per second: blindness, nausea, weakness, slowness, hunger. The derived effect cannot be reversed by milk. Damage to monsters is limited to 1.2 per attack.","不可被牛奶解除。每32tick强制减扣6%最大生命值并随机派生下列的一项效果：失明、反胃、虚弱、缓慢、饥饿。派生的效果也不可被牛奶解除。");
        add("effect.immortalers_delight.inebriated.description","Cannot be removed by milk. This parameter does not take effect when the duration is less than 3 minutes. Deal true damage of 8% Max health per 64tick, which does not stop damage below 8% health and stops damage when creatures fall below 8% health. All of the following effects: blindness, nausea, weakness, slowness, poisoning. The derived effect cannot be reversed by milk. Damage to monsters is limited to 1.6 per attack.\nDid you know: drinking to get this effect will add up the time of the effect rather than taking the longest, please moderate alcohol consumption.","不可被牛奶解除。在持续时长为3分钟以下时不生效。每64tick造成8%最大生命值的真实伤害并派生下列的所有效果：失明、反胃、虚弱、缓慢、弱中毒。派生的效果也不可被牛奶解除。\n你知道吗：饮酒获得该效果会使得该效果的时间叠加而不是取最长，请节制饮酒。");
        add("effect.immortalers_delight.keep_a_fast.description","When this effect is achieved, the player's hunger is reduced to half of the original value, and the cost of hunger is reduced to one-tenth of [effect level +1] during its duration (similar to Stamina enchantment, does not affect actions such as regenerating health). Restores (doubles) the player's hunger at the end of the effect, and the spilled hunger is reclaimed to immediately restore the player's life, the percentage of the recovery increases with the effect level.","获得该效果时将使得玩家的饥饿值与饱和度被压缩到原有值的一半，且持续期间饥饿值的消耗将降为［效果等级+1］分之一（与耐久附魔相似，不影响回复生命等行为）。在效果结束时使玩家的饥饿值与饱和度复原（翻倍），溢出的饥饿值与饱和度将回收以立即为玩家恢复生命。超凡模式下，会消耗饥饿值与饱和度恢复生命值。");
        add("effect.immortalers_delight.burn_the_boats.description","When health drops below a certain percentage, grants buffs equivalent to Strength III, Swiftness III, Haste III, Jump Boost III, Resistance III.The health bar is partially overlaid by a shield and a blazing sword, with the covered portion marking the health threshold that triggers this effect.In Super Mode, this effect no longer conflicts with the aforementioned equivalent buffs. Additionally, when taking a fatal hit, you may consume this effect to avoid death.","在生命值低于一定比例时，提供相当于力量III、迅捷III、急迫III、跳跃提升III、抗性提升III的增益效果。使得生命条部分被盾牌与燃火的剑覆盖，覆盖的部分标记了触发该效果的生命值。超凡模式下不再与上述等效的效果互斥，且遭受致命攻击时，可以消耗此效果免死一次。");
        add("effect.immortalers_delight.cultural_legacy.description","Increase the Enchantment level of the Enchantment table when near the Enchantment Table, and gain a certain amount of experience at the end of the effect.\nIt must take effect within the detection range of the bookshelf attached to the magic table, and the detection is about once every 4 seconds. A level 1 effect increases the enchantment level by 8 levels, and then each level increases the enchantment level by 4 levels, with a maximum effect of 8 levels, that is, a maximum of 36 enchantment levels.\n\nThis effect also allows the first and second enchantment options of the Enchanted table to reach level 30 (4 effects are required, Level 2 effects only allow the second enchantment to reach level 30), making it possible to consume level 2 or even level 1 for level 30 enchantment.","手持附魔书时，消耗经验值累积进度。消耗1000点进度有几率提升附魔等级，可循环提升至原版最高等级。超凡模式下，附魔的等级上限提升至原版2倍。");
        add("effect.immortalers_delight.warm_current_surges.description","Warm Current Surges.","解除等级更低的缓慢效果。清除脚下的的雪和细雪。攻击时额外造成一次 火焰伤害，若目标处于着火状态，造成的伤害翻倍。超凡模式下，火焰伤害进一步提升。");
        add("effect.immortalers_delight.resistance_to_surroundings.description","Reduce the environmental damage received (such as freezing damage from fine snow, flame damage from fire, cactus damage, drowning damage, fall damage, etc.) to a minimum of 0.","减少所受环境伤害（如细雪的冰冻伤害、着火的火焰伤害、仙人掌伤害、溺水伤害、摔落伤害等），最低减为0。");
        add("effect.immortalers_delight.vitality.description","Restore health points when the health points are insufficient.","生命值不满时恢复生命值。");
        add("effect.immortalers_delight.satiated.description","Every 40 ticks, 1tick of saturation effect is derived. In Extraordinary Mode, every 20 ticks, 1tick of saturation effect is derived. When the hunger value or saturation is greater than or equal to 20, health points are restored","每40tick派生1tick饱和效果。超凡模式下，每20tick派生1tick饱和效果，饥饿值或饱和度大于等于20时，恢复生命值。");
        add("effect.immortalers_delight.lingering_infusion.description","Reduce attack damage. Restore health points when the hunger value is high. In the Extraordinary mode, the recovery amount is further increased.","降低攻击伤害。高饥饿值时恢复生命值。超凡模式下，恢复量进一步提升。");
        add("effect.immortalers_delight.cool.description","The effect of enhancing resistance can be obtained or prolonged when eating. In Extraordinary Mode, gain additional damage reduction. If in a state of fire, the damage reduction effect will be significantly enhanced.","进食时可以获得或延长抗性提升效果。超凡模式下，获得额外减伤，若处于着火状态，减伤效果大幅度提升。");
        add("effect.immortalers_delight.esteemed_guest.description","The Pig spirit and the Pig spirit barbarians will not attack on their own initiative. When your health is low and you are attacked, it will consume the guest effect and summon pig spirits and barbarian soldiers to assist in the battle. The summoned pig spirit barbarian soldiers are immune and zombie-like. In the Extraordinary Mode, the summoned pig spirit barbarian will come with a Lower Realm Alloy Axe and a Lower Realm Alloy sleeve.","猪灵和猪灵蛮兵不会主动攻击。低生命值时受到攻击会消耗上宾效果召唤猪灵蛮兵帮助战斗。召唤的猪灵蛮兵免疫僵尸化。超凡模式下，召唤的猪灵蛮兵会自带下界合金斧、下界合金套。");
        add("effect.immortalers_delight.prehistoric_powers.description","Causes half of the Strength effect to additionally apply based on its pre-combat-update potency, or all of it in Legendary mode.","令一半的力量效果额外按战斗更新前的效果生效，超凡模式下则为全部的力量效果。");
        add("effect.immortalers_delight.deepness.description","Grant the attacker a weakness effect when taking damage. In Extraordinary Mode, gain additional damage reduction and health recovery.","受到伤害时给予攻击者虚弱效果。超凡模式下，获得额外减伤和生命恢复。");
        add("effect.immortalers_delight.gaixia.description","When attacking, a sticky cube is generated under the target creature","攻击时在目标生物下生成黏液方块。");
        add("effect.immortalers_delight.up_side_down.description","When attacking, a sticky cube is generated under the target creature.Adjust extra jump force direction to horizontal when Jump Boost is active.","持续产生漂浮效果，在潜行时则将其变为缓降。在有跳跃提升时将提升跳跃的方向调整为水平方向。");
        add("effect.immortalers_delight.let_it_freeze.description","The attack causes the target to briefly enter a cold state, reducing its speed and continuously subjecting it to frostbite. In non-supernatural mode, the target cannot be completely frozen.","攻击使目标短暂进入寒冷状态，降低速度并持续受到冻伤，非超凡模式下不能完全冻结目标。");
        add("effect.immortalers_delight.unyielding.description","When receiving active damage, you will gain a short period of invincibility. This effect also applies to environmental damage in the extraordinary mode.","受到有源伤害时获得短暂的无敌时间，超凡模式下也对环境伤害生效。");
        add("effect.immortalers_delight.smoke_abstinence.description","Prevents phantom spawns. While in the Nether: grants effects equivalent to Strength II, Haste III, Regeneration, Fire Resistance, and Resistance II. This effect is mutually exclusive with the aforementioned buffs.","阻止幻翼生成，在下界时：提供相当于力量II，急迫III，生命回复、抗火、抗性提升II的效果，与上述效果互斥。");
        add("effect.immortalers_delight.moon_bright","Illuminates nearby entities in the dark.\n" +
                "Firing arrows at lit targets will cause them to be torn apart by Kuuvahki.\n" +
                "After a short duration or when the target dies, it deals area damage to surrounding mobs.\n" +
                "This effect is significantly stronger during a Full Moon.","在黑暗中令周围的实体发光。对发光的目标射出箭矢以令其受到月矩撕扯，在一段时间或目标死亡后对周围生物造成范围伤害。在满月夜这个效果将强得多。");
        add("effect.immortalers_delight.incandescence.description","Strength effects can be obtained or prolonged while eating. In Extraordinary Mode, attacks can set enemies on fire.","进食时可以获得或延长力量效果。超凡模式下，攻击能使敌人着火。");
        add("effect.immortalers_delight.vulnerable","Increases damage taken by 50% per level.","每级令所受伤害提升50%。");
        add("effect.immortalers_delight.infernal_forging","Stack [Heat] on consecutive hits. [Heat] grants attack speed bonus; once attack speed bonus reaches 4, it instead grants fire damage bonus.","连击时叠加[热力]，[热力]提供攻击速度加成，攻击速度达到4后改为提供火焰伤害加成。");
        add("effect.immortalers_delight.crisp_fortitude","After taking damage a set number of times, restore health equal to the total damage taken during this period.","受伤累计到一定次数后，恢复等同期间所受的所有伤害之和的生命。");
        add("effect.immortalers_delight.erythrovelitis.description","Attacks made by affected creatures have a chance to be intercepted. Each level multiplies the chance by 1.5. Accumulating 5 minutes of duration raises the level and changes the effect duration to 1 minute.","受到效果的生物发起攻击时有概率被拦截。每级将概率乘以1.5。效果时长累计到5分钟后提升一级，并将时长改为1分钟。");

    }

    private void addAdvancements(){
        createAdvancement("immortalers_delight",translateText("Immortalers Delight","千古乐事"),translateText("An ancient taste, waiting to be unearthed.","远古之味，静待出土。"));
        createAdvancement("wundor_forbodaeppel",translateText("Wundor Forbodaeppel","乐园禁果"),translateText("Get the miracle seed from the forest.","获得来自森林的奇迹之籽。"));
        createAdvancement("what_s_this_have_a_eat",translateText("What s This Have a Eat","这是什么？吃一下"),translateText("Eat the roasted poisonous potatoes.","吃下烤毒马铃薯。"));
        createAdvancement("treow_meregrot",translateText("Treow Meregrot","木上珍蚌"),translateText("Get a black jewel from the jungle.","获得来自丛林的黑色宝珠。"));
        createAdvancement("the_eternal_flow",translateText("The Eternal Flow","千古一流"),translateText("Get Contains Tea Leisamboo at the Biver.","在河流获得含茶竹节。"));
        createAdvancement("the_ability_to_trigger_miracles",translateText("The Ability to Trigger Miracles","引发奇迹的能力！"),translateText("Get Enchanted Golden Himekaido.","获得金魔法果。"));
        createAdvancement("sniffer_move",translateText("Sniffer Move","嗅探兽,移动！"),translateText("Use Sachets to accelerate the movement of Sniffer.","利用谷物香囊加速嗅探兽移动。"));
        createAdvancement("old_teahouse",translateText("Old Teahouse","老茶馆"),translateText("Placed Leaf Tea.","放置树叶茶。"));
        createAdvancement("it_is_more_unusual_than_unusual_food_s_delight",translateText("Stranger than Unusual food's Delight","这比奇食乐事更懂奇食"),translateText("So immortalers delight is the strangest meaning of delight through the ages?","原来千古乐事是千古以来最奇怪的乐事的意思吗？"));
        createAdvancement("incandescence_and_power",translateText("Angry","红温了"),translateText("Obtain the Strength effect when having the Incandescence effect.","在拥有灼热效果的时候获得力量效果。"));
        createAdvancement("ice_extract",translateText("Ice Extract","冷萃"),translateText("Get Enchantal Cooler.","获得魔凝机。"));
        createAdvancement("get_warped_laurel",translateText("Very Fragrant Wrped Laurel","醇香诡果"),translateText("Plant seeds with a strange fragrance were dug out in Warped forest.","在诡异森林挖出带有奇香的果实种子。"));
        createAdvancement("get_torchflower_seeds",translateText("The earth was in an uproar","天火地起"),translateText("Get Torchflower Seeds.","获得火把花种子。"));
        createAdvancement("get_torchflower_mustard",translateText("Frequent guest of party games","派对游戏常客"),translateText("Get Torchflower Mustard.","获得火花芥末。"));
        createAdvancement("get_stewed_rotten_meat_pot",translateText("Bewaria þīne clǽne","注意卫生"),translateText("Although the patterns are beautiful, when it comes to tableware, cleanliness is of greater importance.","纹饰虽美，但作为餐具，还是洁净更重要。"));
        createAdvancement("get_sniffer_fur",translateText("Fluffy Troubles","毛茸茸的烦恼"),translateText("Continuously use a brush to groom your Sniffer, then clean up the fur shed by your pet.","持续使用刷子为你的嗅探兽梳毛，然后清理你的宠物散落的毛发。"));
        createAdvancement("get_pitcher_pod_petal",translateText("Cheese Cheese？","芝士芝士？"),translateText("Get Pitcher Pod Petal.","获取瓶子草荚果瓣。"));
        createAdvancement("get_pitcher_pod",translateText("Mohe glassware","漠河琉璃"),translateText("Get Pitcher Pod.","获得瓶子草荚果。"));
        createAdvancement("get_perfect_summer_ice",translateText("We are the strongest!","咱是最强的！"),translateText("Crafting a Perfect Summer Ice.","制作一个完美夏冰。"));
        createAdvancement("get_pearlip_rice_roll_boat",translateText("Get Pearlip Rice Roll Boat","黄蕉时代将会再临！"),translateText("Crafting a Pearlip Rice Roll Boat.","制作一个棱蕉寿司船。"));
        createAdvancement("get_leisamboo_tea",translateText("Small can tea, made from large bamboo","小罐茶，大竹做"),translateText("Get Leisamboo Tea.","获得溪竹茶。"));
        createAdvancement("get_himekaido_trees",translateText("Spryt teon tō helpe hīe growan","拔苗助长"),translateText("Fertile land, extra fertilizers —— there is always a sacrifice to be made when pursuing excellence.","肥沃的土地、额外的肥料——追求卓越总要伴随牺牲。"));
        createAdvancement("get_double_ancient_blade",translateText("Death Momoi?!","死亡小桃？！"),translateText("Obtain two [Ancient Blade Newly Whetted], and then cut your enemies to pieces.","获得两把新硎古刀，然后切碎你的敌人。"));
        createAdvancement("get_alfalfa_seeds",translateText("Ordinary as grass","草芥之凡"),translateText("Get Alfalfa Seeds.","获得古苜蓿种子。"));
        createAdvancement("fog_lifting_movement",translateText("Fog Lifting Movement","扬雾运动"),translateText("Touch Kwat Wheat.","触碰瓦斯麦。"));
        createAdvancement("esteemed_guest",translateText("Hearken, wild legions! Your strength is mine!","蛮族精兵，为我所用！"),translateText("Right-click to send golden toast. In any struggle, the key to victory lies in gaining more allies and isolating the adversary.","右键送出金瓦斯麦吐司。记住，在斗争中取胜的关键是——把朋友搞得多多的，把敌人搞得少少的。"));
        createAdvancement("eat_iced_black_tea",translateText("Essential for the exam","考试必备"),translateText("Drink Iced Black Tea.","喝下冰红茶。"));
        createAdvancement("eat_evolutcorn_hard_candy",translateText("Funny Character","搞笑角色"),translateText("Eat Evolutcorn Hard Candy and find that you are less vulnerable to damage while eating.","吃下玉黍硬糖。可以发现在吃糖的过程中更不易受到伤害。"));
        createAdvancement("eat_alfalfa_porridge",translateText("Long Term Vegetarian Diet","长期素食导致的"),translateText("Eat Alfalfa Porridge.","食用一碗苜蓿七草粥。"));
        createAdvancement("crimson_clouds",translateText("Crimson Clouds","绯红烟云"),translateText("Unusual wheat seeds in Crimson Forest.","在绯红森林获得不同寻常的小麦种子。"));
        createAdvancement("all_resistance_effects",translateText("Never Say Die","永不破防"),translateText("Get All Resistance Effect.","获得所有抵抗效果。"));
        createAdvancement("ealdaec_gemhus",translateText("Ealdæc Gemhūs","古炊凡家"),translateText("Get the ancient seeds from the plains.","千秋一粟，在平原获得酷似玉米粒的玉黎粒。"));
        createAdvancement("get_himekaido_trees",translateText("Spryt teon tō helpe hīe growan","拔苗助长"),translateText("Fertile land, extra fertilizers —— there is always a sacrifice to be made when pursuing excellence.","肥沃的土地、额外的肥料——追求卓越总要伴随牺牲。"));
        createAdvancement("get_gelpitaya",translateText("Snowbound Dragon","雪境妖龙"),translateText("Obtain gelpitaya in Ice Spikes.","在冰刺之地获得冰蛟果。"));
        createAdvancement("get_a_bush",translateText("Hardship Ends, Joy Begins","苦尽余华"),translateText("Obtain Abush in the Nether Wastes.","在下界荒地获得烬烟杆。"));
        createAdvancement("get_hot_spring_bucket",translateText("A clear current","一股清流"),translateText("Plant the warped laurel in the soul sand, and then place water around it. When the warped laurel plants naturally mature, the water will be transformed into a grudge spring!","将诡怨桂种在灵魂沙上后，再在周围放置水，当诡怨桂作物自然成熟时，水会被转换为怨泉！"));
        createAdvancement("get_onsen_tamago",translateText("Can be cooked!＼(^◡^)／","泉都可以煮！＼(^◡^)／"),translateText("Place a heat source beneath the grudge spring, and then throw an egg in!","在怨泉底下放置热源，然后丢一个蛋进去！"));
        createAdvancement("level_up_enchantment",translateText("Apply what you have learned","学以致用"),translateText("Under the influence of cultural heritage, enhance the enchanted book in your hand.","在文化底蕴的濡染下，改进你手上的附魔书。"));
        createAdvancement("pass_sniffer_cooldown",translateText("Use the floating sniffing method","应当使用飘闻法"),translateText("At a safe distance, let your sniffer savor the orifice-clearing efficacy of the caustic essential oil.","在安全的距离上，让你的嗅探兽品味炽烈精油的通窍功效。"));
        createAdvancement("get_caustic_essential_oil",translateText("Chloro-Phos Brave","氯磷好汉"),translateText("Obtain the Crimson Gas Potion, prove to your opponents that you have reasons to never lose.","获得绯红瓦斯药水，向对手证明你有不能输的理由。"));
        createAdvancement("get_millenian_bamboo",translateText("the delicacies of Penglai","蓬莱的珍馐"),translateText("Get Millenian Bamboo.","获得千年竹。"));
        createAdvancement("get_rotten_flesh_cuts",translateText("Cut open!","我的腐肉，被剪开了啊！"),translateText("Get Rotten Flesh Cuts.","获得腐肉碎。"));
        createAdvancement("get_sealed_ancient_rations",translateText("Wulilililili!","唔哩哩哩哩哩！"),translateText("Get Sealed Ancient Rations.","获得古代口粮包。"));
        createAdvancement("get_burn_the_boats",translateText("Not finished yet, kid!","还没完！小子！"),translateText("Get Burn the Boats Buff.","触发破釜效果。"));
        createAdvancement("get_iced_kwat_soup",translateText("Get Iced Kwat Soup","参孙消气汤"),translateText("Get Iced Kwat Soup.","获得冰瓦斯麦汤。"));
        createAdvancement("get_apollyon_cake_roll",translateText("Bullet Acceleration!","弹速上升！"),translateText("Get Apollyon Cake Roll.","获得亚波伦蛋卷。"));
        createAdvancement("get_bizarre_sausage",translateText("like meat buns thrown at a dog—gone forever","肉包子打狗"),translateText("Get Bizarre Sausage.","获得诡异香肠。"));
        createAdvancement("get_tropical_fruity_cyclone",translateText("The storm destroyed everything","风暴必须摧毁一切障碍"),translateText("Get Tropical Fruity Cyclone.","获得热带果味风暴。"));
        createAdvancement("get_scarlet_sundae",translateText("Portraying a beautiful and ancient urban fairy tale","描绘着美丽古老的都市童话"),translateText("Get Scarlet Sundae.","获得红楼大圣代。"));
        createAdvancement("get_piglin_odori_sake",translateText("Now it's you who should be afraid!","现在该害怕的是你们！"),translateText("Get Piglin Odori Sake.","获得猪灵踊。"));
        createAdvancement("resist_gas_poisoning",translateText("Wear a mask properly","戴好口罩"),translateText("Use golden fabric veil to resist gas poisoning.","利用绯炵金纱抵御瓦斯毒。"));
        createAdvancement("power_battle_mode",translateText("Activate power battle mode.","过去迟早会追上的"),translateText("Activate power battle mode.","开启超凡模式。"));
        createAdvancement("imm_boat_upgrade",translateText("Bigger! Better! Stronger!","更大！更好！更强！"),translateText("Build a large ship.","制造一艘大船。"));
        createAdvancement("get_sextlotus_seeds",translateText("Lunar soil tide","月壤潮汐"),translateText("Obtain Sextlotus Seeds in Forest.","在森林获得既望莲子。"));
        createAdvancement("get_moon_lantern",translateText("Pseudo Moonlight","赝作月华"),translateText("Use the Moonlight Phantom Lamp to accelerate the growth of Sextlotus.","使用幻月灯促进既望莲的生长。"));
        createAdvancement("get_soul_infuser",translateText("Feast of Aidoneus","埃多纽斯之宴"),translateText("Obtain a Soul Infuser.","获得灵魂炸锅。"));
        createAdvancement("overload_soul_infuser",translateText("Overcooked","胡闹厨房"),translateText("Overload a Soul Infuser.","使灵魂炸锅过载。"));
        createAdvancement("get_wraithstone",translateText("Kaiseki","怀石料理"),translateText("Obtain any Wraithstone block.","获得任意怨灵石系列方块。"));
        createAdvancement("get_fired_water",translateText("The Kids Next Door Are Drooling","隔壁小孩都馋哭了"),translateText("Obtain Fired Water.","获得炸水。"));
        createAdvancement("get_oxygrape",translateText("Tears of the Stonevine","石藤沐泪"),translateText("Obtain Oxygrapes.","获得氧葡萄。"));
        createAdvancement("get_ice_and_fire_cream",translateText("A Dance of Ice and Fire","冰与火之舞"),translateText("Obtain Ice and Fire Cream.","获得冰火淇淋。"));
        createAdvancement("get_alfalfa_popsicle",translateText("Oh No…","哦不……"),translateText("Obtain an Alfalfa Popsicle.","获得宿苜冰棍。"));
        createAdvancement("get_mocha_aoba",translateText("It Tastes Like Camellia!","是山茶花味的！"),translateText("Obtain Mocha Aoba.","获得青叶摩卡。"));
        createAdvancement("glacier_fires_refund",translateText("Keep Munching!","噜起来了！"),translateText("Trigger the Glacier Fires buy-one-get-one offer.","触发冰川薯条的买一送一。"));
        createAdvancement("get_obsidian_walnut_milk",translateText("Stuck Somewhere Strange","卡进了奇怪的地方"),translateText("Obtain Obsidian Walnut Milk.","获得胡桃仁奶。"));
        createAdvancement("get_wakimaya_tanto",translateText("A Cup of Bushido?","要来一杯武士道吗？"),translateText("Obtain the Wakimaya Tanto.","获得若宫太刀。"));
        createAdvancement("coat_pillager_knife",translateText("My Blade Is Deadly Poisonous","我这把刀可是剧毒的"),translateText("Take a potion-coated Pillager Knife from the Enchantal Cooler.","从魔凝机取出涂有药水效果的灾厄匕首。"));
        createAdvancement("throw_blazing_obsidian_walnut",translateText("Explosive Dawn","爆裂黎明"),translateText("Throw a Blazing Obsidian Walnut.","投掷出一个燃曜石胡桃。"));
        createAdvancement("get_baka_sandwich",translateText("What Kind of Sandwich Is This?","这是什么三明治？"),translateText("Obtain a Baka Sandwich.","获得笨蛋三明治。"));
        createAdvancement("get_climbing_rope",translateText("Ancient and Practical","古老实用"),translateText("Obtain a Climbing Rope.","获得攀绳。"));
        createAdvancement("get_antique_bag",translateText("Immortalers Delight Expansion Pack!","千古乐事“拓展”包！"),translateText("Obtain an Antique Bag.","获得古物包。"));
        createAdvancement("get_alfalfa_mass",translateText("Grow, Grow, Grow","生长，生长，生长"),translateText("Obtain an Alfalfa Mass.","获得苜蓿团块。"));
        createAdvancement("get_no_burning_fire",translateText("Let Me Be Your Flame","让我成为你的火焰"),translateText("Obtain No Burning Fire.","获得无灼火。"));
        createAdvancement("get_ragged_paper_clips",translateText("Elegy for Freedom","自由之殇"),translateText("Obtain Ragged Paper Clips.","获得碎镇纸。"));
        createAdvancement("better_piglin_bartering",translateText("A Word in Private","借一步说话"),translateText("Complete an advanced barter with a Piglin.","进行一次高级猪灵交易。"));
    }

    private void addEntitys(){
        createEntity(ImmortalersDelightEntities.SKELVERFISH_AMBUSHER.get(), "匿伏骷蛊");
        createEntity(ImmortalersDelightEntities.SKELVERFISH_BOMBER.get(), "高能骷蛊");
        createEntity(ImmortalersDelightEntities.SKELVERFISH_THRASHER.get(),"重击骷蛊");
        createEntity(ImmortalersDelightEntities.SCAVENGER.get(),"拼凑者");
        createEntity(ImmortalersDelightEntities.ANCIENT_MECHANISM_COMMANDER.get(),"古械统领");
        createEntity(ImmortalersDelightEntities.BASE_EFFECT_CLOUD.get(),"区域效果云");
        createEntity(ImmortalersDelightEntities.CAUSTIC_ESSENTIAL_OIL.get(), "炽烈精油");
        createEntity(ImmortalersDelightEntities.GAS_EFFECT_CLOUD.get(), "绯烬尘霾");
        createEntity(ImmortalersDelightEntities.WARPED_LAUREL_HITBOX.get(), "下界咒焰");
        createEntity(ImmortalersDelightEntities.KI_BLAST.get(),"气功波");
        createEntity(ImmortalersDelightEntities.XIA_PIECES.get(), "[瑕]");
        createEntity(ImmortalersDelightEntities.BLACK_PIECES.get(), "黑子");
        createEntity(ImmortalersDelightEntities.WHITE_PIECES.get(), "白子");
        createEntity(ImmortalersDelightEntities.SOUL_FIREBALL.get(), "魂火束");
        createEntity(ImmortalersDelightEntities.COLLECTIVE_SOUL_BOLT.get(), "魂聚束");
        createEntity(ImmortalersDelightEntities.SOUL_FIRE_HITBOX.get(), "魂火喷涌");
        createEntity(ImmortalersDelightEntities.HATREDFIRE_BOLT.get(), "恨火束");
        createEntity(ImmortalersDelightEntities.HATREDFIRE_HITBOX.get(), "恨火簇");
        createEntity(ImmortalersDelightEntities.HIJACKED_SOUL_INFUSER.get(), "众魂之恶意");
        createEntity(ImmortalersDelightEntities.FOCUSED_SOUL.get(), "聚焦魂灵");
        createEntity(ImmortalersDelightEntities.SHADOW_OF_REVENANT.get(), "魂灵之影");
        createEntity(ImmortalersDelightEntities.EPHEMOCERA.get(), "蜉脂虫");
        createEntity("himekaido","Himekaido Boat","姬海棠木船");
        createEntity("himekaido.chest_boat","Himekaido Boat","姬海棠木运输船");
        createEntity("ancient_wood","Ancient Wood Boat","古木船");
        createEntity("ancient_wood.chest_boat","Ancient Wood Chest Boat","古木运输船");
        createEntity("leisamboo","Leisamboo Boat","溪竹船");
        createEntity("leisamboo.chest_boat","Leisamboo Chest Boat","溪竹运输船");
        createEntity("pearlip_shell","Pearlip Shell Boat","棱蕉船");
        createEntity("pearlip_shell.chest_boat","Pearlip Shell Chest Boat","棱蕉运输船");
        createEntity("ancient_boat","Ancient Boat","古船");
    }
    private void addMessages(){
        createMessage("effect.stun","You're reeling!","你头晕目眩！");
        createMessage("effect.freeze","You're freezing up!","你要冻僵了！");
        createMessage("effect.kuuvahki","The moonlight stings you!","月光刺痛了你！");
        createMessage("blazing_obsidian_walnut_warning", "The Blazing Obsidian Walnut's heat stings you...", "灼燃胡桃的热度刺痛了你……");
        createMessage("soul_infuser.need_filling","You need a soul sand or soul dirt to fill it.","需要填充 灵魂沙 或 灵魂土");
        createMessage("soul_infuser.warming","Warning: Soul Agitation has reached a dangerous threshold!","警告：灵魂躁动达到危险值！");

    }

    private void adds(){
        add("guideme.immortalers_delight.guide_name", "Immortalers Delight Guide", "千古乐事指南");
        add("guideme.immortalers_delight.guide_tooltip", "A field guide to ancient crops, cooking, and exploration.", "古代作物、烹饪与探索指南。");
        add("death.attack.drunk","%1$s Drunk on the asphalt","%1$s 醉倒在柏油路上");
        add("death.attack.drunk.item","%1$s was killed by %2$s using %3$s","%1$ 被 %2$s 杀死 %3$s");
        add("death.attack.drunk.player","%1$ died whilst trying to escap %2$s","%1$ 在试图逃跑时死亡 %2$s");
        add("death.attack.gas","%1$s It was gassed and turned into bacon","%1$s 被瓦斯毒气熏成了腊肉");
        add("death.attack.gas.item","%1$s was killed by %2$s using %3$s","%1$ 被 %2$s 杀死 %3$s");
        add("death.attack.gas.player","%1$s was killed by %2$s using %3$s","%1$ 在试图逃跑时死亡 %2$s");
        add("death.attack.moon_arrow","%1$s It beyond the Roche limit.","%1$s 越过了希洛极限");
        add("death.attack.moon_arrow.item","%1$s was killed by %2$s using %3$s","%1$ 被 %2$s 杀死 %3$s");
        add("death.attack.moon_arrow.player","%1$s was killed by %2$s using %3$s","%1$ 在试图逃跑时死亡 %2$s");
        add("death.attack.black_snake","%1$s burned to death","%1$s 被烧死了");
        add("death.attack.black_snake.item","%1$s was burnt to a crisp whilst fighting %2$s wielding %3$s","%1$s 在与持有 %3$s 的 %2$s 战斗时被烤得酥脆");
        add("death.attack.black_snake.player","%1$s was burnt to a crisp whilst fighting %2$s","%1$s 在与 %2$s 战斗时被烤得酥脆");
        add("potion.potency.4","V","V");
        add("potion.potency.5","VI","VI");
        add("potion.potency.6","VII","VII");
        add("potion.potency.7","VIII","VIII");
        add("potion.potency.8","IX","IX");
        add("potion.potency.9","X","X");
        add("potion.potency.29","XXX","XXX");
        add("potion.potency.99","C","C");
        add("creativetab_immortalers_delight_main_tab","Immortalers Delight Main","千古乐事 主物品");
        add("creativetab_immortalers_delight_decorative_blocks_tab","Immortalers Delight Decorative Blocks","千古乐事 装饰方块");
        add("config.jade.plugin_immortalers_delight.sniffer","Sniffer","嗅探兽");

        add("item.minecraft.potion.effect.gas","Gas Potion","绯烬烈灼药水");
        add("item.minecraft.splash_potion.effect.gas","Splash potion of Gas","喷溅型绯烬烈灼药水");
        add("item.minecraft.lingering_potion.effect.gas","Lingering potion of Gas","滞留型绯烬烈灼药水");
        createTooltip("ancient_nectar_jelly", "恢复未吃完的蛋糕、宴席和派，或按方块转换配方改变方块。", "Restores unfinished cakes, feasts, and pies, or transforms blocks using change-block recipes.");

        add("key." + ImmortalersDelightMod.MODID + "." + ImmortalersDelightMod.MODID,"Immortalers Delight","千古乐事");

//        add("jei.immortalers_delight.info.evolutcorn_grains","It was obtained by the sniffing animals by digging in the plains, snowfields, meadows and sunflower plains.","由嗅探兽在平原、雪原、草甸、向日葵平原挖掘获得。");
    }

    private void addIngredientInfos(){
        for (Field field : ImmortalersDelightItems.class.getDeclaredFields()) {
            boolean isAnnotationPresent = field.isAnnotationPresent(ItemData.class);
            if (isAnnotationPresent){
                try {
                    Object object = field.get(null);
                    RegistryObject<Item> deferredItem = null;
                    if (object instanceof RegistryObject<?> registryObject){
                        if (Item.class.isAssignableFrom(registryObject.get().getClass())){
                            deferredItem = (RegistryObject<Item>) registryObject;
                        }
                        if (deferredItem != null){
                            ItemData annotation = field.getAnnotation(ItemData.class);
                            if (annotation != null){
                                String en = annotation.enInfo();
                                String zh = annotation.zhInfo();
                                if (!en.isEmpty() && !zh.isEmpty()){
                                    Item item = deferredItem.get();
                                    ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
                                    add("jei.immortalers_delight." + key.getPath(),en,zh);
                                }
                            }
                        }
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        // ========== NBT物品名称 ==========
        add("item.immortalers_delight.cursed_gold_sword_t1.name", "§6Tainted Ancient Gold Sword", "§6朽染古剑");
        add("item.immortalers_delight.blazing_gold_sword_t1.name", "§6Molten Gold Flameblade", "§6熔金焰锋");
        add("item.immortalers_delight.blazing_gold_sword_t2.name", "§eFlesh Scorcher", "§e炙肉者");
        add("item.immortalers_delight.crushing_gold_axe.name", "§6Raging Boar Cleaver", "§6蛮猪怒斩");
        add("item.immortalers_delight.executioner_gold_pickaxe.name", "§6Reforged Armor-Piercing Pickaxe", "§6重锻破甲镐");

        // ========== NBT工具提示 ==========
        createTooltip("skill_header",
                "▪ 请勿在铁砧或砂轮操作此物品，以免技能失效 ▪",
                "▪ Do not use this item on an anvil or grindstone, or its abilities will be lost ▪"
        );

        createTooltip("cursed_sword_1",
                "对生命高于自身的敌人造成更高伤害，对 Boss、玩家伤害进一步提升",
                "Deals increased damage to enemies with higher health than the user, with extra damage against bosses and players."
        );
        createTooltip("cursed_sword_2",
                "命中目标时附加凋零 II",
                "Inflicts Wither II on hit."
        );

        createTooltip("blazing_sword_t1_1",
                "对生命高于自身的敌人造成更高伤害，对 Boss、玩家伤害进一步提升",
                "Deals increased damage to enemies with higher health than the user, with extra damage against bosses and players."
        );
        createTooltip("blazing_sword_t1_2",
                "命中目标时附加燃烧效果",
                "Sets targets on fire on hit."
        );

        createTooltip("blazing_sword_t2_1",
                "对生命高于自身的敌人造成更高伤害，对 Boss、玩家伤害进一步提升",
                "Deals increased damage to enemies with higher health than the user, with extra damage against bosses and players."
        );
        createTooltip("blazing_sword_t2_2",
                "命中目标时附加燃烧效果",
                "Sets targets on fire on hit."
        );

        createTooltip("crushing_axe_1",
                "命中目标时附加短暂的 脆弱 状态",
                "Inflicts a brief [Vulnerable] effect on hit."
        );
        createTooltip("crushing_axe_2",
                "大幅提升原木类方块的挖掘速度",
                "Greatly increases mining speed on log-type blocks."
        );

        createTooltip("executioner_pickaxe_1",
                "对无防具的目标伤害提升，对护甲值较高的生物伤害大幅提升",
                "Deals increased damage to unarmored targets, and greatly increased damage to mobs with high armor value."
        );
        createTooltip("executioner_pickaxe_2",
                "对需要挖掘等级的方块挖掘速度翻倍",
                "Doubles mining speed on blocks that require a mining level."
        );
    }

    private void addKeys(){
        createKey("auxiliary","Auxiliary","辅助按键");
        createKey("antique_tool_slot_1","Antique Bag Quick Tool 1","古物包快捷工具1");
        createKey("antique_tool_slot_2","Antique Bag Quick Tool 2","古物包快捷工具2");
        createKey("antique_tool_slot_3","Antique Bag Quick Tool 3","古物包快捷工具3");
    }


    private void createDesc(String key,String en_us,String zh_cn){
        add(ADVANCEMENT + key + ".descr",en_us,zh_cn);
    }

    private void createTitle(String key,String en_us,String zh_cn){
        add(ADVANCEMENT + key + ".title",en_us,zh_cn);
    }

    private void createAdvancement(String name,List<String> title,List<String> desc){
        createTitle(name,title.get(0),title.get(1));
        createDesc(name,desc.get(0),desc.get(1));
    }

    public List<String> translateText(String en_us,String zh_cn){
        List<String> text = new ArrayList<>();
        text.add(en_us);
        text.add(zh_cn);
        return text;
    }

    private void createContainer(String key,String en_us,String zh_cn){
        add(CONTAINER + key,en_us,zh_cn);
    }

    private void createTooltip(String key,String zh_cn,String en_us){
        /*实际写的时候写反了，只能把参数反过来了（）*/
        add(TOOLTIP + key,en_us,zh_cn);
    }

    private void createFarmersdelightTooltip(String key,String en_us,String zh_cn){
        add(FARMERSDELIGHT_TOOLTIP + key,en_us,zh_cn);
        add(FARMERSDELIGHT_TOOLTIP_2 + key,en_us,zh_cn);
    }

    private void createFarmersdelightTooltipReverse(String key,String en_us,String zh_cn){
        add(FARMERSDELIGHT_TOOLTIP_REVERSE + key,en_us,zh_cn);
    }
    private void createMessage(String key,String en_us,String zh_cn){
        add(MESSAGE + key,en_us,zh_cn);
    }

    private void createEntity(EntityType<?> entityType ,String zh_cn){
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).getPath();
        add(entityType.getDescriptionId(),this.getEnglishName(path),zh_cn);
    }

    private void createEntity(String key,String en_us,String zh_cn){
        add(ENTITY + key,en_us,zh_cn);
    }

    private void createKey(String key,String en_us,String zh_cn){
        add(KEY_MAPPING + key,en_us,zh_cn);
    }

    @Override
    public void addItem(Supplier<? extends Item> key, String zh_cn) {
        String path = BuiltInRegistries.ITEM.getKey(key.get()).getPath();
        this.add(key.get().getDescriptionId(), this.getEnglishName(path), zh_cn);
    }

    @Override
    public void addBlock(Supplier<? extends Block> key, String zh_cn) {
        String path = BuiltInRegistries.BLOCK.getKey(key.get()).getPath();
        this.add(key.get().getDescriptionId(),this.getEnglishName(path),zh_cn);
    }
    public void addBlock(Supplier<? extends Block> key) {
        String path = BuiltInRegistries.BLOCK.getKey(key.get()).getPath();
        String descriptionId = key.get().getDescriptionId();
        this.add(descriptionId,this.getEnglishName(path),this.getEnglishName(path));
    }

    protected void addItem(Supplier<? extends Item> key, String en_us, String zh_cn) {
        this.add(key.get().getDescriptionId(), en_us, zh_cn);
    }

    protected void addBlock(Supplier<? extends Block> key, String en_us, String zh_cn) {
        this.add(key.get().getDescriptionId(), en_us, zh_cn);
    }

    protected void add(String key, String en_us, String zh_cn) {
        if (this.locale.equals("en_us") && !this.en_us.containsKey(key)) {
            this.en_us.put(key, en_us);
        } else if (this.locale.equals("zh_cn") && !this.zh_cn.containsKey(key)) {
            this.zh_cn.put(key, zh_cn);
        }
    }

    public void add(MobEffect key, String en_us,String zh_cn) {
        this.add(key.getDescriptionId(), en_us,zh_cn);
    }

    public void createEffect(MobEffect key, String zh_cn) {
        String path = BuiltInRegistries.MOB_EFFECT.getKey(key).getPath();
        this.add(key.getDescriptionId(), getEnglishName(path),zh_cn);
    }

    public void createEffect(MobEffect key, String zh_cn,String description_en_us,String description_zh_cn) {
        this.createEffect(key,zh_cn);
        this.add("effect.immortalers_delight." + key.getDescriptionId() + ".description",description_en_us,description_zh_cn);
    }

    public void createEffect(MobEffect key, String en_us, String zh_cn) {
        this.add(key.getDescriptionId(), en_us,zh_cn);
    }

    private String getEnglishName(String path) {
        String[] words = path.split("_");
        for (int i = 0; i < words.length; i++) {
            String firstLetter = words[i].substring(0, 1);
            String remainingLetters = words[i].substring((1));
            words[i] = firstLetter.toUpperCase() + remainingLetters;
        }

        return String.join(" ", words);
    }

}
