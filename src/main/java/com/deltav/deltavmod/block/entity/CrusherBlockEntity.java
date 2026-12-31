package com.deltav.deltavmod.block.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import com.deltav.deltavmod.menu.CrusherMenu;
import com.deltav.deltavmod.recipe.ModRecipes;
import com.deltav.deltavmod.recipe.crusher.CrusherRecipe;
import com.deltav.deltavmod.recipe.crusher.CrusherRecipeInput;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class CrusherBlockEntity extends BlockEntity implements MenuProvider {

    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT_2 = 2;
    public static final int OUTPUT_SLOT_3 = 3;
    public static final int OUTPUT_SLOT_4 = 4;
    public static final int OUTPUT_SLOT_5 = 5;
    public static final int OUTPUT_SLOT_6 = 6;
    public static final int OUTPUT_SLOT_7 = 7;
    public static final int OUTPUT_SLOT_8 = 8;
    public static final int OUTPUT_SLOT_9 = 9;
    public static final int NUM_SLOTS = 10;

    public static final int MENU_DATA_COUNT = 2; 
    private int progress = 0;
    private int maxProgress = 72;

    @Nullable
    private ResourceKey<Recipe<?>> activeRecipeKey = null;

    // need to persist the active recipe so we don't lose progress
    // when reloading the block/world
    private static final Codec<ResourceKey<Recipe<?>>> RECIPE_KEY_CODEC =
        ResourceKey.codec(Registries.RECIPE);

    public CrusherBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.CRUSHER_BE.get(), pos, blockState);
    }

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch(i) {
                case 0 -> progress;
                case 1 -> maxProgress;
                default -> 0;
            };
        }

        @Override
        public void set(int i, int value) {
            switch(i) {
                case 0: progress = value; break;
                case 1: maxProgress = value; break;
                default: break;
            }
        }

        @Override
        public int getCount() {
            return MENU_DATA_COUNT;
        }
    };

    public final ItemStacksResourceHandler itemStackHandler = new ItemStacksResourceHandler(NUM_SLOTS) {
        @Override
        protected void onContentsChanged(int slot, ItemStack previousContents) {
            setChanged();
        }

        @Override
        public boolean isValid(int slot, ItemResource resource) {
            return switch(slot) {
                case INPUT_SLOT -> true; // Any item can be input
                default -> false; // Invalid slot index
            };
        }
    };

    @Override
    @Nullable
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CrusherMenu(id, inventory, this, data);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.deltav.crusher");
    }

    private ItemStack getStackInSlot(int slot) {
        int count = itemStackHandler.getAmountAsInt(slot);
        return count > 0 ? itemStackHandler.getResource(slot).toStack(count) : ItemStack.EMPTY;
    }

    @Nullable
    public ResourceHandler<ItemResource> getItemHandler(@Nullable Direction side) {
        if (side == null) {
            return null;
        }
        // choose which sides & slots hoppers interact with
        return switch (side) {
            case DOWN -> BlockEntityHelpers.extractionOnly(itemStackHandler, OUTPUT_SLOT_1, OUTPUT_SLOT_9+1); // slots 1-10
            default -> BlockEntityHelpers.insertionOnly(itemStackHandler, INPUT_SLOT, INPUT_SLOT+1); // slot 0
        };
    }
    
    private void setItemStack(int slot, ItemStack stack) {
        itemStackHandler.set(slot, ItemResource.of(stack), stack.getCount());
    }

    /**
     * Handle block removal, drop all items from internal inventory
     *
     * @param pos   position the block is placed
     * @param state state of the block
     */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (!(level instanceof ServerLevel serverLevel)) { return; }
        // Drop items from internal ItemHandler
        for (int i = 0; i < NUM_SLOTS; i++) {
            ItemStack stack = getStackInSlot(i);
            if (!stack.isEmpty()) {
                Block.popResource(serverLevel, pos, stack);
            }
        }
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        itemStackHandler.serialize(output);
        output.putInt("crusher_progress", progress);
        output.putInt("crusher_max_progress", maxProgress);
        if (activeRecipeKey != null) {
            output.store("crusher_active_recipe", RECIPE_KEY_CODEC, activeRecipeKey);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        itemStackHandler.deserialize(input);
        progress = input.getIntOr("crusher_progress", 0);
        maxProgress = input.getIntOr("crusher_max_progress", maxProgress);
        activeRecipeKey = input.read("crusher_active_recipe", RECIPE_KEY_CODEC)
            .orElse(null);
    }

    // checks if a valid recipe exists for the current input item
    private Optional<RecipeHolder<CrusherRecipe>> findRecipe() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }

        CrusherRecipeInput recipeInput = new CrusherRecipeInput(
            getStackInSlot(INPUT_SLOT)
        );

        return serverLevel.recipeAccess().getRecipeFor(
            ModRecipes.CRUSHER_TYPE.get(), recipeInput, serverLevel
        );
    }

    // checks if the output slots can accept the results of the recipe
    private boolean canAcceptOutput(List<ItemStack> results) {

        // clone the current output slots so we can simulate adding items
        List<ItemStack> outputSlots = new ArrayList<>(9);

        for (int slot = OUTPUT_SLOT_1; slot <= OUTPUT_SLOT_9; slot++) {
            outputSlots.add(getStackInSlot(slot));
        }

        outer:
        for (int i = 0; i < results.size(); i++) {
            ItemStack result = results.get(i);

            int remaining = result.getCount();
            
            for (int slot = 0; slot < outputSlots.size(); slot++) {
                ItemStack currentOutput = outputSlots.get(slot);

                if (currentOutput.isEmpty()) {
                    ItemStack portion = result.copy();
                    portion.setCount(remaining);
                    outputSlots.set(slot, portion);
                    continue outer;
                }
                
                // if target slot is same item type, move as many as possible
                if (ItemStack.isSameItemSameComponents(currentOutput, result)) {
                    int moved = Math.min(
                        remaining,
                        currentOutput.getMaxStackSize() - currentOutput.getCount()
                    );

                    if (moved > 0) {
                        currentOutput.grow(moved);
                        outputSlots.set(slot, currentOutput);
                        remaining -= moved;
                    }
                }
                if (remaining <= 0) {
                    // once we've assigned all of one item, move to the next item, not just the next slot
                    continue outer;
                }
            }

            // if we check all slots and one of the items can't go, fail the whole check
            return false;
        }

        // if we make it through all items without failing, we must pass
        return true;
    }

    private void distributeResult(List<ItemStack> results) {
        outer:
        for (int i = 0; i < results.size(); i++) {

            ItemStack result = results.get(i);

            int remaining = result.getCount();

            for (int slot = OUTPUT_SLOT_1; slot <= OUTPUT_SLOT_9; slot++) {
                ItemStack currentOutput = getStackInSlot(slot);

                // if target slot is empty, fill it
                if (currentOutput.isEmpty()) {
                    ItemStack portion = result.copy();
                    portion.setCount(remaining);
                    setItemStack(slot, portion);
                    continue outer;
                }
                
                // if target slot is same item type, move as many as possible
                if (ItemStack.isSameItemSameComponents(currentOutput, result)) {
                    int moved = Math.min(
                        remaining,
                        currentOutput.getMaxStackSize() - currentOutput.getCount()
                    );

                    if (moved > 0) {
                        currentOutput.grow(moved);
                        setItemStack(slot, currentOutput);
                        remaining -= moved;
                    }
                }

                if (remaining <= 0) {
                    continue outer;
                }
            }
        }
    }

    private void consumeOne(int slot) {
        ItemStack stack = getStackInSlot(slot);
        if (!stack.isEmpty()) {
            stack.shrink(1);
            setItemStack(slot, stack);
        }
    }

    private void craftRecipe(RecipeHolder<CrusherRecipe> recipeHolder, ServerLevel serverLevel) {
        CrusherRecipe recipe = recipeHolder.value();

        // use the server's inbuilt randomiser to roll % chance outputs
        List<ItemStack> results = recipe.rollOutputs(serverLevel.getRandom());

        if (!canAcceptOutput(results)) {
            return;
        }

        distributeResult(results);

        consumeOne(INPUT_SLOT);
    }

    public void serverTick(ServerLevel serverLevel) {
        Optional<RecipeHolder<CrusherRecipe>> recipeHolder = findRecipe();
        boolean canCrush = false;
        // check if the recipe exists and if the output slot can accept the result
        if (recipeHolder.isPresent()) {
            CrusherRecipe recipe = recipeHolder.get().value();

            canCrush = canAcceptOutput(recipe.listOutputs());
        }

        if (!canCrush) {
            activeRecipeKey = null;
            progress = 0;
        } else {
            /** 
             * before progressing, check that the found recipe (based on what's
             * currently in the input slot) is the same as the recipe from
             * the last tick. If not, reset progress and assign new active recipe.
            */ 
            if (!recipeHolder.get().id().equals(activeRecipeKey)) {
                activeRecipeKey = recipeHolder.get().id();
                progress = 0;
            }
            progress++;
            if (progress >= maxProgress) {
                craftRecipe(recipeHolder.get(), serverLevel);
                activeRecipeKey = null;
                progress = 0;
            }
        }

        setChanged();
    }

}
