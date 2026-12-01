package com.renyigesai.immortalers_delight.event;

import com.renyigesai.immortalers_delight.Config;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.api.ISnifferSaddleData;
import com.renyigesai.immortalers_delight.api.event.SnifferDropSeedEvent;
import com.renyigesai.immortalers_delight.block.brushable.ModBrushableBlock;
import com.renyigesai.immortalers_delight.block.brushable.ModBrushableBlockEntity;
import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightTags;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import com.renyigesai.immortalers_delight.item.SnifferSaddleUpgradeItem;
import com.renyigesai.immortalers_delight.item.SoulStakeItem;
import com.renyigesai.immortalers_delight.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.tag.ModTags;
import vectorwing.farmersdelight.common.utility.ItemUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber
public class SnifferEvent {
    @SubscribeEvent
    public static void onDropSeed(SnifferDropSeedEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            BlockPos pos = event.getBlockPos();
            Holder<Biome> biomeHolder = event.getLevel().getBiome(pos);
            for (Map.Entry<TagKey<Biome>, List<ItemStack>> key : getSeeds(serverLevel,pos).entrySet()) {
                TagKey<Biome> tagKey = key.getKey();
                if (biomeHolder.is(tagKey)){
                    if (Math.random() < Config.mininProbability) {//根据配置文件的概率决定是否替换掉落物
                        HashMap<TagKey<Biome>, List<ItemStack>> seeds = getSeeds(serverLevel, pos);
                        event.setStacks(seeds.get(tagKey));
                    }
                }
            }
        }
    }

    public static void replaceNetherVanillaSeeds(ServerLevel level, BlockPos pos, List<ItemStack> drops) {
        if (!level.dimension().equals(Level.NETHER) || !drops.removeIf(SnifferEvent::isVanillaSnifferSeed)) {
            return;
        }

        Holder<Biome> biome = level.getBiome(pos);
        Map<TagKey<Biome>, List<ItemStack>> seeds = getSeeds(level, pos);
        for (TagKey<Biome> biomeTag : List.of(ImmortalersDelightTags.IS_CRIMSON_FOREST,
                ImmortalersDelightTags.IS_WARPED_FOREST, ImmortalersDelightTags.IS_BASALT_DELTAS,
                ImmortalersDelightTags.IS_NETHER_WASTES)) {
            if (biome.is(biomeTag)) {
                List<ItemStack> replacements = seeds.get(biomeTag).stream()
                        .filter(stack -> !stack.isEmpty() && !isVanillaSnifferSeed(stack))
                        .toList();
                if (!replacements.isEmpty()) {
                    drops.addAll(replacements);
                    return;
                }
            }
        }
        drops.add(new ItemStack(Items.BONE_MEAL));
    }

    private static boolean isVanillaSnifferSeed(ItemStack stack) {
        return stack.is(Items.TORCHFLOWER_SEEDS) || stack.is(Items.PITCHER_POD);
    }

    private static HashMap<TagKey<Biome>, List<ItemStack>> getSeeds(Level level,BlockPos pos){
        HashMap<TagKey<Biome>, List<ItemStack>> itemStackHashMap = new HashMap<>();
        itemStackHashMap.put(BiomeTags.IS_JUNGLE, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_jungle",level),level,pos));
        itemStackHashMap.put(Tags.Biomes.IS_PLAINS, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_plains",level),level,pos));
        itemStackHashMap.put(BiomeTags.IS_FOREST, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_forest",level),level,pos));
        itemStackHashMap.put(BiomeTags.IS_RIVER, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_river",level),level,pos));
        itemStackHashMap.put(ImmortalersDelightTags.IS_CRIMSON_FOREST, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_crimson_forest",level),level,pos));
        itemStackHashMap.put(ImmortalersDelightTags.IS_WARPED_FOREST, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_warped_forest",level),level,pos));
        itemStackHashMap.put(ImmortalersDelightTags.IS_ICE_SPIKES, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_ice_spikes",level),level,pos));
        itemStackHashMap.put(ImmortalersDelightTags.IS_NETHER_WASTES, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_nether_wastes",level),level,pos));
        itemStackHashMap.put(ImmortalersDelightTags.IS_BASALT_DELTAS, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_basalt_deltas",level),level,pos));
        itemStackHashMap.put(BiomeTags.IS_MOUNTAIN, WorldUtils.getFromLootTableItemStack(WorldUtils.getLootTables("immortalers_delight:gameplay/id_sniffer_mountain",level),level,pos));
        return itemStackHashMap;
    }

    public static final String SNIFFER_BRUSHING_COOLDOWN = ImmortalersDelightMod.MODID + "_sniffer_brushing_cooldown";
    public static final String SNIFFER_TAIL_REGENERATION_COOLDOWN = ImmortalersDelightMod.MODID + "_tail_regeneration_cooldown";
    @SubscribeEvent
    public static void snifferPrune(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getEntity() != null && event.getTarget() instanceof Sniffer sniffer){
            if (openSaddleWorkstation(event, sniffer)) {
                return;
            }
            Player player = event.getEntity();
            Level level = player.level();
            int outputNumber = 0;
            CompoundTag tag = sniffer.getPersistentData();
            if (tag.get(SNIFFER_BRUSHING_COOLDOWN) == null){
                tag.putInt(SNIFFER_BRUSHING_COOLDOWN, 0);
            }
            if (tag.get(SNIFFER_TAIL_REGENERATION_COOLDOWN) == null){
                tag.putInt(SNIFFER_TAIL_REGENERATION_COOLDOWN, 0);
            }

            boolean flag = false;
            if ((level instanceof ServerLevel) && (player instanceof ServerPlayer serverPlayer)) {
                ItemStack itemStack = event.getItemStack();
                if (itemStack.getItem() instanceof ShearsItem) {
                    BlockPos pos = player.getOnPos().above();
                    if (tag.getInt(SNIFFER_TAIL_REGENERATION_COOLDOWN) == 0){
                        vectorwing.farmersdelight.common.utility.ItemUtils.spawnItemEntity(level,new ItemStack(ImmortalersDelightItems.RAW_SNIFFER_TAIL.get()),
                                pos.getX() + 0.5,pos.getY() + 0.5,pos.getZ() + 0.5,0.0,0.0,0.0);
                        if (!player.getAbilities().instabuild){
                            tag.putInt(SNIFFER_TAIL_REGENERATION_COOLDOWN, 144000);
                            itemStack.hurtAndBreak(1, serverPlayer, (action) -> action.broadcastBreakEvent(event.getHand()));
                        }
                        flag = true;
                    }
                    if (!itemStack.isEmpty() && tag.getInt(SNIFFER_BRUSHING_COOLDOWN) == 0){
                        outputNumber += 1 + player.getRandom().nextInt(3);
                        if (!player.getAbilities().instabuild) {
                            tag.putInt(SNIFFER_BRUSHING_COOLDOWN, 10140);
                            itemStack.hurtAndBreak(125, serverPlayer, (action) -> action.broadcastBreakEvent(event.getHand()));
                        }
                        if (outputNumber > 0) {
                            vectorwing.farmersdelight.common.utility.ItemUtils.spawnItemEntity(level,new ItemStack(ImmortalersDelightItems.SNIFFER_FUR.get(), outputNumber),
                                    pos.getX() + 0.5,pos.getY() + 0.5,pos.getZ() + 0.5,0.0,0.0,0.0);
                        }
                        flag = true;
                    }
                }
            }
            if (flag){
                level.playSound(null,sniffer.getOnPos(),SoundEvents.SHEEP_SHEAR,SoundSource.BLOCKS);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }

    @SubscribeEvent
    public static void snifferBrushing(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() != null && event.getTarget() instanceof Sniffer sniffer){
            if (openSaddleWorkstation(event, sniffer)) {
                return;
            }
            Player player = event.getEntity();
            Level level = player.level();
            CompoundTag tag = sniffer.getPersistentData();
            if (tag.get(SNIFFER_BRUSHING_COOLDOWN) == null) tag.putInt(SNIFFER_BRUSHING_COOLDOWN, 0);

            // 骑乘逻辑：如果嗅探兽有鞍座且玩家空手右键，则骑乘
            if (player.getItemInHand(event.getHand()).isEmpty()) {
                if (com.renyigesai.immortalers_delight.item.SnifferSaddleItem.hasSaddle(sniffer)) {
                    if (!level.isClientSide) {
                        player.startRiding(sniffer);
                    }
                    event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                    event.setCanceled(true);
                    return;
                }
            }

            if ((level instanceof ServerLevel serverLevel) && (player instanceof ServerPlayer serverPlayer)) {
                if (!tag.contains(SNIFFER_BRUSHING_COOLDOWN, Tag.TAG_INT) || tag.getInt(SNIFFER_BRUSHING_COOLDOWN) <= 0) {
                    ItemStack oldStack = event.getItemStack();
                    if (oldStack.getItem() == Items.BRUSH) {
                        ItemStack newStack = new ItemStack(ImmortalersDelightItems.BRUSH.get(), oldStack.getCount(), getItemStackCapNBT(oldStack));
                        newStack.setPopTime(oldStack.getPopTime());
                        if (oldStack.getTag() != null) {
                            newStack.setTag(oldStack.getTag());
                        }
                        player.setItemInHand(event.getHand(), newStack);
                    }
                }
            }
        }
    }

    private static boolean openSaddleWorkstation(PlayerInteractEvent event, Sniffer sniffer) {
        Player player = event.getEntity();
        var item = event.getItemStack().getItem();
        if (!player.isShiftKeyDown() || item instanceof SnifferSaddleUpgradeItem || item instanceof SoulStakeItem
                || !SnifferSaddleStorage.canUse(sniffer, player, false)) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            ((ISnifferSaddleData) sniffer).immortalersDelight$getSaddleStorage()
                    .open(serverPlayer, SnifferSaddleStorage.Page.CRAFTING, false);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        event.setCanceled(true);
        return true;
    }

    @SubscribeEvent
    public static void onSnifferJoinWorld(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
        // EntityData 会自动同步，不需要手动发送网络包
    }

    @SubscribeEvent
    public static void snifferCooldown(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Sniffer sniffer) {
            CompoundTag tag = sniffer.getPersistentData();
            if (tag.contains(SNIFFER_BRUSHING_COOLDOWN, Tag.TAG_INT) && tag.getInt(SNIFFER_BRUSHING_COOLDOWN) > 0) {
                tag.putInt(SNIFFER_BRUSHING_COOLDOWN, tag.getInt(SNIFFER_BRUSHING_COOLDOWN) - 1);
            }
            if (tag.contains(SNIFFER_TAIL_REGENERATION_COOLDOWN, Tag.TAG_INT) && tag.getInt(SNIFFER_TAIL_REGENERATION_COOLDOWN) > 0) {
                tag.putInt(SNIFFER_TAIL_REGENERATION_COOLDOWN, tag.getInt(SNIFFER_TAIL_REGENERATION_COOLDOWN) - 1);
            }
        }

        if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof Player player) {
            if (player.getUseItemRemainingTicks() <= 0) {
                ItemStack oldStack = new ItemStack(Items.AIR);
                if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() == ImmortalersDelightItems.BRUSH.get()) {
                    oldStack = player.getItemInHand(InteractionHand.OFF_HAND);
                }
                if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ImmortalersDelightItems.BRUSH.get()) {
                    oldStack = player.getItemInHand(InteractionHand.MAIN_HAND);
                }
                if (!oldStack.isEmpty()) {
                    EquipmentSlot equipmentslot = oldStack.equals(player.getItemBySlot(EquipmentSlot.OFFHAND)) ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
                    ItemStack newStack = new ItemStack(Items.BRUSH, oldStack.getCount(), getItemStackCapNBT(oldStack));
                    newStack.setPopTime(oldStack.getPopTime());
                    if (oldStack.getTag() != null) {
                        newStack.setTag(oldStack.getTag());
                    }
                    player.setItemSlot(equipmentslot, newStack);
                }
            }

        }
    }


    @SubscribeEvent
    public static void onModBrushAbleInteraction(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        Block block = state.getBlock();
        if (level instanceof ServerLevel serverLevel && block instanceof ModBrushableBlock) {
            ItemStack oldStack = event.getItemStack();
            if (oldStack.getItem() == Items.BRUSH) {
                ItemStack newStack = new ItemStack(ImmortalersDelightItems.BRUSH.get(), oldStack.getCount(), getItemStackCapNBT(oldStack));
                newStack.setPopTime(oldStack.getPopTime());
                if (oldStack.getTag() != null) {
                    newStack.setTag(oldStack.getTag());
                }
                event.getEntity().setItemInHand(event.getHand(), newStack);
            }
            //event.setCancellationResult(InteractionResult.SUCCESS);
            //event.setCanceled(true);
        }
    }

    private static CompoundTag getItemStackCapNBT(ItemStack itemStack) {
        CompoundTag tag = itemStack.getOrCreateTag();
        try {
            // 获取private字段
            Method method = CapabilityProvider.class.getDeclaredMethod("serializeCaps");
            method.setAccessible(true); // 允许访问private成员

            // 读取值
            CompoundTag value = (CompoundTag) method.invoke(itemStack); // 通过实例访问private字段
            if (value != null) {
                tag = value.copy();
                //System.out.println("获取capNBT字段成功");
            } else System.out.println("我们get到了null值，怎么会这样呢？");
        } catch (InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
            System.out.println("获取capNBT字段失败");
            e.printStackTrace();
        }
        return tag;
    }

//    private static CompoundTag getItemStackCapNBT(ItemStack itemStack) {
//        // 获取父类的private字段
//        Field capNBT = ItemStack.class.getDeclaredField("capNBT");
//        capNBT.setAccessible(true); // 允许访问private成员
//
//        // 读取值
//        CompoundTag value = (CompoundTag) capNBT.get(this); // 通过子类实例访问父类private字段
//        //Sy//stem.out.println("通过反射获取父类private字段值：" + value);
//    }
}
