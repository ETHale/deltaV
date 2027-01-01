package com.deltav.deltavmod.recipe.crusher;

import java.util.List;

import com.deltav.deltavmod.recipe.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record CrusherRecipe(Ingredient inputItem, List<CrusherOutput> outputs) implements Recipe<CrusherRecipeInput> {
    // inputItem & output => read from JSON file
    // CrusherRecipeInput => inventory of the block entity

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(inputItem);
        return list;
    }

    // checks all possible outputs against their % chance
    // use it to generate an actual real set of outputs
    public List<ItemStack> rollOutputs(RandomSource random) {
        return outputs.stream()
            .filter(output -> random.nextFloat() < output.chance())
            .map(output -> output.item().create())
            .toList();
    }

    // list all possible outputs regardless of % chance
    // use it to check whether the output slots can hold any potential outcome
    public List<ItemStack> listOutputs() {
        return outputs.stream()
            .map(output -> output.item().create())
            .toList();
    }

    @Override
    public ItemStack assemble(CrusherRecipeInput crusherRecipeInput) {
        return outputs.get(0).item().create();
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
        CrusherOutput.CODEC.codec().listOf().fieldOf("results").forGetter(CrusherRecipe::outputs)
    ).apply(inst, CrusherRecipe::new));

    // Network codec for sending the recipes from server to client
    public static final StreamCodec<RegistryFriendlyByteBuf, CrusherRecipe> STREAM_CODEC = 
    StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC, CrusherRecipe::inputItem, 
        CrusherOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), CrusherRecipe::outputs,
        CrusherRecipe::new);

}
