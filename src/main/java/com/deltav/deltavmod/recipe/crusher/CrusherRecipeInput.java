package com.deltav.deltavmod.recipe.crusher;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record CrusherRecipeInput(ItemStack input) implements RecipeInput{

    @Override
    public ItemStack getItem(int i) {
        return switch (i) {
            case 0 -> input;
            default -> throw new IndexOutOfBoundsException("Invalid index for CrusherRecipeInput: " + i);
        };
    }

    @Override
    public int size() {
        return 1;
    }

}
