package com.deltav.deltavmod.data.recipe;

import java.util.List;

import com.deltav.deltavmod.DeltaV;
import com.deltav.deltavmod.recipe.crusher.CrusherOutput;
import com.deltav.deltavmod.recipe.crusher.CrusherRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

/**
 * Adds a recipe builder for our custom Crusher recipe type.
 * Should do this whenever we make a new TYPE of recipe that isn't in Vanilla,
 * as it means we can keep the call in RecipeProvider shorter and
 * similar in structure to the Vanilla recipe builders.
 * Otherwise we'd have to do the Registry code per recipe which looks messy.
 * 
 */
public final class CrusherRecipeBuilder {
    private final Ingredient input;
    private final List<CrusherOutput> results;

    private CrusherRecipeBuilder(Ingredient input, List<CrusherOutput> results) {
        this.input = input;
        this.results = results;
    }

    public static CrusherRecipeBuilder create(
        // this means we can call the method with varargs, so it can take
        // as many results as we provide it
        Ingredient input, CrusherOutput... results
    ) {
        return new CrusherRecipeBuilder(input, List.of(results));
    }

    public void save(RecipeOutput output, String recipeId) {
        ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(
            Registries.RECIPE,
            Identifier.fromNamespaceAndPath(DeltaV.MODID, recipeId)
        );

        output.accept(
            recipeKey,
            new CrusherRecipe(input, results),
            null
        );
    }
}
