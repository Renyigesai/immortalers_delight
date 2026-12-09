package com.renyigesai.immortalers_delight.item.food.boost_other;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import com.mojang.datafixers.util.Pair;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class StrengthFoodCache {

    // Item -> 该食物自带的“力量”效果模板（duration/amplifier 均来自原始 FoodProperties）
    private static volatile Map<Item, MobEffectInstance> STRENGTH_FOODS = Map.of();

    /** HUD 只需要这个布尔结果 */
    public static boolean isStrengthFood(ItemStack stack) {
        return !stack.isEmpty() && STRENGTH_FOODS.containsKey(stack.getItem());
    }

    /** 效果延长逻辑需要这个模板实例 */
    @Nullable
    public static MobEffectInstance getTemplate(ItemStack stack) {
        return stack.isEmpty() ? null : STRENGTH_FOODS.get(stack.getItem());
    }

    public static void rebuild() {
        Map<Item, MobEffectInstance> result = new HashMap<>();

        // ① 自动扫描：从 FoodProperties 中提取真正的效果模板
        for (Item item : ForgeRegistries.ITEMS) {
            FoodProperties food = item.getFoodProperties();
            if (food == null) continue;

            food.getEffects().stream()
                    .map(Pair::getFirst) // Pair<MobEffectInstance, Float>
                    .filter(inst -> inst.getEffect() == MobEffects.DAMAGE_BOOST)
                    .findFirst()
                    .ifPresent(inst -> result.put(item, inst));
        }

        // ② 手动白名单：没有静态 FoodProperties 模板的特殊物品（例如效果由其他模组事件动态附加），
        //    给一个兜底模板，建议做成配置项而不是硬编码
        ForgeRegistries.ITEMS.tags()
                .getTag(ImmortalersDelightTags.Items.STRENGTH_FOOD_EXTRA)
                .forEach(item -> result.computeIfAbsent(item,
                        i -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0)));

        // ③ 手动黑名单：排除误判
        ForgeRegistries.ITEMS.tags()
                .getTag(ImmortalersDelightTags.Items.STRENGTH_FOOD_EXCLUDE)
                .forEach(result::remove);

        STRENGTH_FOODS = Map.copyOf(result);
    }
}

