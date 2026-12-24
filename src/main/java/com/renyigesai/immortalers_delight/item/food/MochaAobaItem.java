package com.renyigesai.immortalers_delight.item.food;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.item.PowerfulAbleFoodItem;
import com.mojang.datafixers.util.Pair;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import com.renyigesai.immortalers_delight.item.EnchantAbleFoodItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MochaAobaItem extends EnchantAbleFoodItem {

    /** 防止某个模组的 Finish 监听器反向再触发食用，导致无限递归 */
    private static final ThreadLocal<Boolean> BULK_EATING = ThreadLocal.withInitial(() -> false);

    public MochaAobaItem(Properties properties, boolean hasFoodEffectTooltip, boolean hasCustomTooltip, int color) {
        super(properties, hasFoodEffectTooltip, hasCustomTooltip, color);
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity consumer) {
        InteractionHand foodHand = consumer.getMainHandItem().is(stack.getItem())
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack food = consumer.getItemInHand(foodHand);

        ItemStack remaining = eatAllInHand(food, consumer);
        consumer.setItemInHand(foodHand, remaining);   // 无条件写回，避免容器物品丢失

        return super.finishUsingItem(stack, level, consumer);
    }

    /** 手上一组食物是否可被“整组吃掉”。HUD 也调这个方法。 */
    public ItemStack eatAllInHand(ItemStack stack, LivingEntity entity) {
        if (!BulkEatUtil.canBulkEat(stack)) return stack;
        return eatAll(stack, entity);
    }

    public ItemStack eatAll(ItemStack stack, LivingEntity eater) {
        if (BULK_EATING.get()) return stack;
        BULK_EATING.set(true);
        try {
            return doEatAll(stack, eater);
        } finally {
            BULK_EATING.set(false);
        }
    }

    private ItemStack doEatAll(ItemStack stack, LivingEntity eater) {
        Level level = eater.level();
        int count = BulkEatUtil.determineCount(stack);
        if (count <= 0) return stack;

        boolean server = !level.isClientSide;

        // ① 溢出补益时长必须在进食前算
        FoodProperties food = stack.getFoodProperties(eater);
        int satTime = (server && food != null)
                ? BulkEatUtil.computeOverflowSatTime(food, eater, count)
                : 0;

        // ② 逐份食用：营养、概率效果、容器返还、Finish 事件全部按原版语义发生
        ItemStack container = ItemStack.EMPTY;
        for (int i = 0; i < count; i++) {
            ItemStack unit = stack.copy();
            unit.setCount(1);

            ItemStack after = BulkEatUtil.consumeOne(unit, eater);
            if (after != null && !after.isEmpty() && after != unit && container.isEmpty()) {
                container = after;
            }
        }

        // ③ 只补“逐份食用拿不到”的部分
        if (server) {
            BulkEatUtil.applyStackedBonuses(stack, eater, count, satTime);
        }

        // ④ 显式记账：不再依赖 finishUsingItem 顺带 shrink
        boolean instabuild = eater instanceof Player player && player.getAbilities().instabuild;
        if (server && !instabuild) {
            stack.setCount(stack.getCount() - count);
        }
        if (stack.getCount() > 0) {
            return stack;
        }
        return container.isEmpty() ? stack : container;
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
        if (DifficultyModeUtil.isPowerBattleMode()) {
            List<Component> tooltips = new ArrayList<>();
            tooltips.add(Component.translatable("tooltip.immortalers_delight." + this + "_0").withStyle(ChatFormatting.YELLOW));
            tooltips.add(Component.translatable("tooltip.immortalers_delight." + this + "_1").withStyle(ChatFormatting.GRAY));
            pTooltip.addAll(tooltips);
        } else {
            super.appendHoverText(pStack, pLevel, pTooltip, pFlag);
        }
    }


    public static class BreadTags {

        public static final TagKey<Item> BREAD =
                TagKey.create(Registries.ITEM, new ResourceLocation("forge", "bread"));
        public static final TagKey<Item> BREAD_SLICES =
                TagKey.create(Registries.ITEM, new ResourceLocation("forge", "bread_slices"));

        /**
         * HUD 每帧调用这个。若你实现了 BreadFoodCache（tag 缺失时的回退），
         * 把内部实现换成 BreadFoodCache.isBreadLike(stack) 即可，调用点不用动。
         */
        public static boolean isBreadLike(ItemStack stack) {
            return !stack.isEmpty() && (stack.is(BREAD) || stack.is(BREAD_SLICES));
        }

        private BreadTags() {}
    }


    public static class BulkEatUtil {

        /** HUD 与食用逻辑共用的唯一判定入口 */
        public static boolean canBulkEat(ItemStack stack) {
            return !stack.isEmpty()
                    && stack.getCount() > 1
                    && !(stack.getItem() instanceof MochaAobaItem)
                    && BreadTags.isBreadLike(stack);
        }

        /** 本次实际会消耗的份数（强力食物有上限） */
        public static int determineCount(ItemStack stack) {
            int count = stack.getCount();
            if (stack.getItem() instanceof PowerfulAbleFoodItem) {
                int max = stack.getMaxStackSize() >= 64
                        ? stack.getMaxStackSize() / 4
                        : stack.getMaxStackSize() / 2;
                count = Math.min(count, max);
            }
            return Math.max(count, 0);
        }

        /**
         * 吃“一份”：走完原版 finishUsingItem + 派发 Finish 事件。
         * 传进来的 unit 必须是 count=1 的副本，绝不触碰真实手上的 stack。
         */
        public static ItemStack consumeOne(ItemStack unit, LivingEntity eater) {
            Level level = eater.level();
            ItemStack result = unit;

            if (unit.getItem().isEdible()) {
                result = unit.getItem().finishUsingItem(unit, level, eater);
            }
            if (!level.isClientSide) {
                // 与 LivingEntity#completeUsingItem 走的同一条 Forge 路径，
                // 这样所有监听 Finish 的模组（含力量食物延长逻辑）都能收到
                result = ForgeEventFactory.onItemUseFinish(eater, unit, 0, result);
            }
            return result;
        }

        /**
         * 营养溢出的额外补益时长。必须在真正吃东西【之前】算，
         * 因为吃完之后 foodLevel 已经变了。
         */
        public static int computeOverflowSatTime(FoodProperties food, LivingEntity eater, int count) {
            int h = food.getNutrition() * count;
            float s = h * 2 * food.getSaturationModifier();
            if (eater instanceof Player player) {
                h -= 20 - player.getFoodData().getFoodLevel();
                s -= 20 - player.getFoodData().getSaturationLevel();
            }
            return Math.max((int) ((s + h) * 20f), 0);
        }

        /**
         * 只处理“原版逐份食用无法自然得到”的部分：
         *  - 伤害吸收：叠等级而不是叠时间
         *  - 饱食补益：把溢出营养换算成额外时长
         * 普通效果交给每一份的 finishUsingItem 自己去摇概率，这里不再复刻，避免重复施加。
         *
         * @param satTime computeOverflowSatTime 的返回值
         */
        public static void applyStackedBonuses(ItemStack foodStack, LivingEntity eater, int count, int satTime) {
            if (eater.level().isClientSide || count <= 0) return;

            FoodProperties food = foodStack.getFoodProperties(eater);
            if (food == null) return;

            // ① 伤害吸收：同等级叠时长意义不大，改为叠等级
            food.getEffects().stream()
                    .map(Pair::getFirst)
                    .filter(Objects::nonNull)
                    .filter(inst -> inst.getEffect() == MobEffects.ABSORPTION)
                    .findFirst()
                    .ifPresent(base -> {
                        if (count <= 1) return;
                        int level = base.getAmplifier() + (count - 1);
                        eater.addEffect(new MobEffectInstance(
                                MobEffects.ABSORPTION,
                                base.getDuration(),
                                level,
                                base.isAmbient(),
                                base.isVisible(),
                                base.showIcon()));
                    });

            // ② 饱食补益：追加时长，而不是新开一个同类效果
            if (satTime <= 0) return;
            MobEffectInstance existing = eater.getEffect(ImmortalersDelightMobEffect.SATIATED.get());
            if (existing != null) {
                int lv = existing.getAmplifier();
                int extra = satTime >> lv;
                int total = existing.getDuration() + extra;
                eater.removeEffect(ImmortalersDelightMobEffect.SATIATED.get());
                eater.addEffect(new MobEffectInstance(
                        ImmortalersDelightMobEffect.SATIATED.get(),
                        total,
                        lv,
                        existing.isAmbient(),
                        existing.isVisible(),
                        existing.showIcon()));
            } else {
                eater.addEffect(new MobEffectInstance(ImmortalersDelightMobEffect.SATIATED.get(), satTime));
            }
        }

        private BulkEatUtil() {}
    }
}

