package com.deltav.deltavmod.recipe.alloyfurnace;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import com.deltav.deltavmod.recipe.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record AlloyFurnaceRecipe(Ingredient inputItem1, Ingredient inputItem2, ItemStackTemplate output, float experience) implements Recipe<AlloyFurnaceRecipeInput> {
    // inputItem & output => read from JSON file
    // AlloyFurnaceRecipeInput => inventory of the block entity

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(inputItem1);
        list.add(inputItem2);
        return list;
    }

    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return output.create();
    }

    @Override
    public ItemStack assemble(AlloyFurnaceRecipeInput alloyFurnaceRecipeInput) {
        return output.create();
    }

    @Override
    public RecipeSerializer<? extends Recipe<AlloyFurnaceRecipeInput>> getSerializer() {
        return ModRecipes.ALLOY_FURNACE_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<AlloyFurnaceRecipeInput>> getType() {
        return ModRecipes.ALLOY_FURNACE_TYPE.get();
    }

    @Override
    public boolean matches(AlloyFurnaceRecipeInput alloyFurnaceRecipeInput, Level level) {
        if (level.isClientSide()) {
            return false;
        }
        return (inputItem1.test(alloyFurnaceRecipeInput.getItem(0))
        && inputItem2.test(alloyFurnaceRecipeInput.getItem(1)))
        || (inputItem1.test(alloyFurnaceRecipeInput.getItem(1))
        && inputItem2.test(alloyFurnaceRecipeInput.getItem(0)));
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.FURNACE_MISC;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    /*  
    JSON codec for the serializer, basically it helps the game translate the recipe
    between json files and the inputs & outputs I've declared.
    We have to do this because it's a custom recipe type so we have to define
    how we're writing the recipe and what it includes (exp as well as items).
    */
    public static final MapCodec<AlloyFurnaceRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
        Ingredient.CODEC.fieldOf("input1").forGetter(AlloyFurnaceRecipe::inputItem1),
        Ingredient.CODEC.fieldOf("input2").forGetter(AlloyFurnaceRecipe::inputItem2),
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(AlloyFurnaceRecipe::output),
        Codec.FLOAT.fieldOf("experience").forGetter(AlloyFurnaceRecipe::experience)
    ).apply(inst, AlloyFurnaceRecipe::new));

    // Network codec for sending the recipes from server to client
    public static final StreamCodec<RegistryFriendlyByteBuf, AlloyFurnaceRecipe> STREAM_CODEC = 
    StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC, AlloyFurnaceRecipe::inputItem1, 
        Ingredient.CONTENTS_STREAM_CODEC, AlloyFurnaceRecipe::inputItem2,
        ItemStackTemplate.STREAM_CODEC, AlloyFurnaceRecipe::output,
        ByteBufCodecs.FLOAT, AlloyFurnaceRecipe::experience,
        AlloyFurnaceRecipe::new);

}
