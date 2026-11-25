package com.renyigesai.immortalers_delight.recipe;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ImmortalersDelightRecipeTypes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ImmortalersDelightMod.MODID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPE = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, ImmortalersDelightMod.MODID);
    public static RegistryObject<RecipeSerializer<BreadJamRecipe>> BREAD_JAM_RECIPE;
    public static RegistryObject<RecipeSerializer<BreadJamRecipe>> CONSUME_BUCKET_SHAPELESS;

    @SuppressWarnings("removal")
    @SubscribeEvent
    public static void register(FMLConstructModEvent event) {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        event.enqueueWork(() -> {
            SERIALIZERS.register(bus);
            RECIPE_TYPE.register(bus);
			SERIALIZERS.register(EnchantalCoolerRecipe.Type.ID,() ->EnchantalCoolerRecipe.Serializer.INSTANCE);
			RECIPE_TYPE.register(EnchantalCoolerRecipe.Type.ID,() ->EnchantalCoolerRecipe.Type.INSTANCE);
            SERIALIZERS.register(HotSpringRecipe.Type.ID,() ->HotSpringRecipe.Serializer.INSTANCE);
            RECIPE_TYPE.register(HotSpringRecipe.Type.ID,() ->HotSpringRecipe.Type.INSTANCE);
            SERIALIZERS.register(PillagerKnifeAddPotionRecipe.Type.ID,() ->PillagerKnifeAddPotionRecipe.Serializer.INSTANCE);
            RECIPE_TYPE.register(PillagerKnifeAddPotionRecipe.Type.ID,() ->PillagerKnifeAddPotionRecipe.Type.INSTANCE);
            SERIALIZERS.register(TangyuanRecipe.Type.ID,() ->TangyuanRecipe.Serializer.INSTANCE);
            RECIPE_TYPE.register(TangyuanRecipe.Type.ID,() ->TangyuanRecipe.Type.INSTANCE);
            SERIALIZERS.register(ChangeBlockRecipe.Type.ID,() ->ChangeBlockRecipe.Serializer.INSTANCE);
            RECIPE_TYPE.register(ChangeBlockRecipe.Type.ID,() ->ChangeBlockRecipe.Type.INSTANCE);
            SERIALIZERS.register(SoulInfuserRecipe.Type.ID,() ->SoulInfuserRecipe.Serializer.INSTANCE);
            RECIPE_TYPE.register(SoulInfuserRecipe.Type.ID,() ->SoulInfuserRecipe.Type.INSTANCE);
            BREAD_JAM_RECIPE = SERIALIZERS.register("crafting_special_bread_jam",
                    () -> new SimpleCraftingRecipeSerializer<>(BreadJamRecipe::new));
            SERIALIZERS.register("crafting_shapeless_consume_bucket", ConsumeBucketShapelessRecipe.Serializer::new);
        });
    }
}
