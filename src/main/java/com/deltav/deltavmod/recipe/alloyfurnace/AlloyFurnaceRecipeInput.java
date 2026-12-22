package com.deltav.deltavmod.recipe.alloyfurnace;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record AlloyFurnaceRecipeInput(ItemStack input1, ItemStack input2) implements RecipeInput {

    @Override
    public ItemStack getItem(int i) {
        return switch (i) {
            case 0 -> input1;
            case 1 -> input2;
            default -> throw new IndexOutOfBoundsException("Invalid index for AlloyFurnaceRecipeInput: " + i);
        };
    }

    @Override
    public int size() {
        return 2;
    }

}
