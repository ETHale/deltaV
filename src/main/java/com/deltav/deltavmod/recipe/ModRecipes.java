package com.deltav.deltavmod.recipe;

import com.deltav.deltavmod.DeltaV;
import com.deltav.deltavmod.recipe.alloyfurnace.AlloyFurnaceRecipe;
import com.deltav.deltavmod.recipe.crusher.CrusherRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
    // SERIALIZER defines how the game converts recipes to/from json
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = 
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, DeltaV.MODID);
    // TYPES registers the custom recipe type so we can search for those recipes
    // when looking for a match
    public static final DeferredRegister<RecipeType<?>> TYPES = 
        DeferredRegister.create(Registries.RECIPE_TYPE, DeltaV.MODID);
    
    
    // ALLOY FURNACE
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AlloyFurnaceRecipe>> ALLOY_FURNACE_SERIALIZER =
        SERIALIZERS.register("alloy_furnace", () -> new RecipeSerializer<>(
            AlloyFurnaceRecipe.CODEC, AlloyFurnaceRecipe.STREAM_CODEC
        ));
    public static final DeferredHolder<RecipeType<?>, RecipeType<AlloyFurnaceRecipe>> ALLOY_FURNACE_TYPE =
        TYPES.register("alloy_furnace", () -> new RecipeType<AlloyFurnaceRecipe>() {
            @Override
            public String toString() {
                return "alloy_furnace";
            }
        });

    // CRUSHER
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CrusherRecipe>> CRUSHER_SERIALIZER =
        SERIALIZERS.register("crusher", () -> new RecipeSerializer<>(
            CrusherRecipe.CODEC, CrusherRecipe.STREAM_CODEC
        ));
    public static final DeferredHolder<RecipeType<?>, RecipeType<CrusherRecipe>> CRUSHER_TYPE =
        TYPES.register("crusher", () -> new RecipeType<CrusherRecipe>() {
            @Override
            public String toString() {
                return "crusher";
            }
        });

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
