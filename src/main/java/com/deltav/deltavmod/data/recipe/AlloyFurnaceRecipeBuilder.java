package com.deltav.deltavmod.data.recipe;

import com.deltav.deltavmod.DeltaV;
import com.deltav.deltavmod.recipe.alloyfurnace.AlloyFurnaceRecipe;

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
public final class AlloyFurnaceRecipeBuilder {
    private final Ingredient input1;
    private final Ingredient input2;
    private final ItemStackTemplate result;
    private final float experience;

    private AlloyFurnaceRecipeBuilder(Ingredient input1, Ingredient input2, ItemStackTemplate result, float experience) {
        this.input1 = input1;
        this.input2 = input2;
        this.result = result;
        this.experience = experience;
    }

    public static AlloyFurnaceRecipeBuilder create(
        Ingredient input1, Ingredient input2, ItemStackTemplate result, float experience
    ) {
        return new AlloyFurnaceRecipeBuilder(input1, input2, result, experience);
    }

    public void save(RecipeOutput output, String recipeId) {
        ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(
            Registries.RECIPE,
            Identifier.fromNamespaceAndPath(DeltaV.MODID, recipeId)
        );

        output.accept(
            recipeKey,
            new AlloyFurnaceRecipe(input1, input2, result, experience),
            null
        );
    }
}
