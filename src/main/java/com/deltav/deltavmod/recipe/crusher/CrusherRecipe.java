package com.deltav.deltavmod.recipe.crusher;

import com.deltav.deltavmod.recipe.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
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

public record CrusherRecipe(Ingredient inputItem, ItemStackTemplate output) implements Recipe<CrusherRecipeInput> {
    // inputItem & output => read from JSON file
    // CrusherRecipeInput => inventory of the block entity

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(inputItem);
        return list;
    }

    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return output.create();
    }

    @Override
    public ItemStack assemble(CrusherRecipeInput crusherRecipeInput) {
        return output.create();
    }

    @Override
    public RecipeSerializer<? extends Recipe<CrusherRecipeInput>> getSerializer() {
        return ModRecipes.CRUSHER_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<CrusherRecipeInput>> getType() {
        return ModRecipes.CRUSHER_TYPE.get();
    }

    @Override
    public boolean matches(CrusherRecipeInput crusherRecipeInput, Level level) {
        if (level.isClientSide()) {
            return false;
        }
        return (inputItem.test(crusherRecipeInput.getItem(0)));
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(getIngredients());
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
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
    public static final MapCodec<CrusherRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
        Ingredient.CODEC.fieldOf("input").forGetter(CrusherRecipe::inputItem),
        ItemStackTemplate.CODEC.fieldOf("result").forGetter(CrusherRecipe::output)
    ).apply(inst, CrusherRecipe::new));

    // Network codec for sending the recipes from server to client
    public static final StreamCodec<RegistryFriendlyByteBuf, CrusherRecipe> STREAM_CODEC = 
    StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC, CrusherRecipe::inputItem, 
        ItemStackTemplate.STREAM_CODEC, CrusherRecipe::output,
        CrusherRecipe::new);

}
