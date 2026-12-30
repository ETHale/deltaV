package com.deltav.deltavmod.data.recipe;

import com.deltav.deltavmod.DeltaV;
import com.deltav.deltavmod.recipe.crusher.CrusherRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

/**
 * Adds a recipe builder for our custom Alloy Furnace recipe type.
 * Should do this whenever we make a new TYPE of recipe that isn't in Vanilla,
 * as it means we can keep the call in RecipeProvider shorter and
 * similar in structure to the Vanilla recipe builders.
 * Otherwise we'd have to do the Registry code per recipe which looks messy.
 * 
 */
public final class CrusherRecipeBuilder {
    private final Ingredient input;
    private final ItemStackTemplate result;

    private CrusherRecipeBuilder(Ingredient input, ItemStackTemplate result) {
        this.input = input;
        this.result = result;
    }

    public static CrusherRecipeBuilder create(
        Ingredient input, ItemStackTemplate result
    ) {
        return new CrusherRecipeBuilder(input, result);
    }

    public void save(RecipeOutput output, String recipeId) {
        ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(
            Registries.RECIPE,
            Identifier.fromNamespaceAndPath(DeltaV.MODID, recipeId)
        );

        output.accept(
            recipeKey,
            new CrusherRecipe(input, result),
            null
        );
    }
}
