package com.renyigesai.immortalers_delight.util;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Set;

public class StrengthFoodCache {

    // volatile：TagsUpdatedEvent 在客户端/服务端各自线程触发，
    // 渲染线程(HUD读取) 与 重建逻辑可能不是同一线程，保险起见加 volatile
    private static volatile Set<Item> STRENGTH_FOODS = Set.of();

    public static boolean isStrengthFood(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return STRENGTH_FOODS.contains(stack.getItem());
    }

    /**
     * 重新扫描全部已注册物品，自动识别带“力量”效果的食物。
     * 开销：遍历整个物品注册表一次（几千个物品量级），
     * 但只在 Tag 重载时触发（进入世界/切换服务器/reload），
     * 不是每帧调用，性能完全无需担心。
     */
    public static void rebuild() {
        Set<Item> result = new HashSet<>();

        for (Item item : ForgeRegistries.ITEMS) {
            FoodProperties food = item.getFoodProperties();
            if (food == null) continue;

            boolean hasStrength = food.getEffects().stream()
                    .anyMatch(pair -> pair.getFirst().getEffect() == MobEffects.DAMAGE_BOOST);

            if (hasStrength) {
                result.add(item);
            }
        }

        // 手动白名单：补充自动扫描漏掉的（例如力量效果是通过事件/能力动态附加，
        // 而不是写在静态 FoodProperties 里的物品）
        ForgeRegistries.ITEMS.tags()
                .getTag(ImmortalersDelightTags.Items.STRENGTH_FOOD_EXTRA)
                .forEach(result::add);

        // 手动黑名单：排除误判（例如某些模组食物带力量效果但设计上不希望触发你的机制）
        ForgeRegistries.ITEMS.tags()
                .getTag(ImmortalersDelightTags.Items.STRENGTH_FOOD_EXCLUDE)
                .forEach(result::remove);

        STRENGTH_FOODS = Set.copyOf(result);
    }
}
