package com.renyigesai.immortalers_delight.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;

public class ConsumeBucketShapelessRecipe extends ShapelessRecipe {

    public ConsumeBucketShapelessRecipe(ResourceLocation id, String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients) {
        super(id, group, category, result, ingredients);
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);

        for (int i = 0; i < remaining.size(); ++i) {
            ItemStack item = container.getItem(i);
            // 如果是水桶（或任何你想吞掉的容器），直接跳过，保持为 ItemStack.EMPTY
            if (item.is(Items.WATER_BUCKET)) {
                continue;
            }
            // 其他带有返还物的物品保留原有逻辑
            if (item.hasCraftingRemainingItem()) {
                remaining.set(i, item.getCraftingRemainingItem());
            }
        }
        return remaining;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ImmortalersDelightRecipeTypes.CONSUME_BUCKET_SHAPELESS.get();
    }

    // 序列化器直接复用原版 ShapelessRecipe.Serializer 的解析逻辑
    public static class Serializer implements RecipeSerializer<ConsumeBucketShapelessRecipe> {
        @Override
        public @NotNull ConsumeBucketShapelessRecipe fromJson(@NotNull ResourceLocation recipeId, @NotNull JsonObject json) {
            ShapelessRecipe base = RecipeSerializer.SHAPELESS_RECIPE.fromJson(recipeId, json);
            return new ConsumeBucketShapelessRecipe(
                    base.getId(),
                    base.getGroup(),
                    base.category(),
                    base.getResultItem(null),
                    base.getIngredients()
            );
        }

        @Override
        public ConsumeBucketShapelessRecipe fromNetwork(@NotNull ResourceLocation recipeId, @NotNull FriendlyByteBuf buffer) {
            ShapelessRecipe base = RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(recipeId, buffer);
            if (base == null) return null;
            return new ConsumeBucketShapelessRecipe(
                    base.getId(),
                    base.getGroup(),
                    base.category(),
                    base.getResultItem(null),
                    base.getIngredients()
            );
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull ConsumeBucketShapelessRecipe recipe) {
            RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buffer, recipe);
        }
    }
}