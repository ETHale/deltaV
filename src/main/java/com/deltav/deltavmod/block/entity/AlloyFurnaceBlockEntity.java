package com.deltav.deltavmod.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.annotation.Nullable;

import com.deltav.deltavmod.block.custom.AlloyFurnaceBlock;
import com.deltav.deltavmod.menu.AlloyFurnaceMenu;
import com.deltav.deltavmod.recipe.AlloyFurnaceRecipe;
import com.deltav.deltavmod.recipe.AlloyFurnaceRecipeInput;
import com.deltav.deltavmod.recipe.ModRecipes;
import com.mojang.serialization.Codec;


public class AlloyFurnaceBlockEntity extends BlockEntity implements MenuProvider {

    public static final int INPUT_SLOT_1 = 0;
    public static final int INPUT_SLOT_2 = 1;
    public static final int FUEL_SLOT = 2;
    public static final int OUTPUT_SLOT = 3;

    public static final int MENU_DATA_COUNT = 4;
    private static final int COOK_TIME_TICKS = 200;
    private int burnTimeTotal = 0;

    private int cookingProgress = 0;
    private int burnTimeRemaining = 0;

    private static final Codec<Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC = 
        Codec.unboundedMap(ResourceKey.codec(Registries.RECIPE), Codec.INT);
    
    private final Map<ResourceKey<Recipe<?>>, Integer> recipesUsed = new HashMap<>();

    public final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> cookingProgress;
                case 1 -> COOK_TIME_TICKS;
                case 2 -> burnTimeTotal;
                case 3 -> burnTimeRemaining;
                default -> 0; // This should never be reached
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                cookingProgress = value;
            } else if (index == 2) {
                burnTimeTotal = value;
            } else if (index == 3) {
                burnTimeRemaining = value;
            }
        }

        @Override
        public int getCount() {
            return MENU_DATA_COUNT;
        }
    };

    public final ItemStacksResourceHandler itemStackHandler = new ItemStacksResourceHandler(4) {
        @Override
        protected void onContentsChanged(int slot, ItemStack previousContents) {
            setChanged();
        }   

        @Override
        public boolean isValid(int slot, ItemResource resource) {
            return switch(slot) {
                case INPUT_SLOT_1, INPUT_SLOT_2 -> true; // Any item can be input
                case FUEL_SLOT -> 
                    level != null && level.fuelValues().isFuel(resource.toStack()); // Only fuel items can be placed in the fuel slot
                default -> false; // Invalid slot index
            };
        }
    };

    private ItemStack getStackInSlot(int slot) {
        int count = itemStackHandler.getAmountAsInt(slot);
        return count > 0 ? itemStackHandler.getResource(slot).toStack(count) : ItemStack.EMPTY;
    }

    private Optional<RecipeHolder<AlloyFurnaceRecipe>> findRecipe() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }

        AlloyFurnaceRecipeInput recipeInput = new AlloyFurnaceRecipeInput(
            getStackInSlot(INPUT_SLOT_1),
            getStackInSlot(INPUT_SLOT_2)
        );

        return serverLevel.recipeAccess().getRecipeFor(
            ModRecipes.ALLOY_FURNACE_TYPE.get(), recipeInput, serverLevel
        );
    }

    private boolean canAcceptOutput(ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }
        
        ItemStack currentOutput = getStackInSlot(OUTPUT_SLOT);
        if (currentOutput.isEmpty()) {
            return result.getCount() <= result.getMaxStackSize();
        }

        return ItemStack.isSameItemSameComponents(currentOutput, result)
            && currentOutput.getCount() + result.getCount()
            <= currentOutput.getMaxStackSize();
    }

    private void setItemStack(int slot, ItemStack stack) {
        itemStackHandler.set(slot, ItemResource.of(stack), stack.getCount());
    }

    private void consumeOne(int slot) {
        ItemStack stack = getStackInSlot(slot);
        if (!stack.isEmpty()) {
            stack.shrink(1);
            setItemStack(slot, stack);
        }
    }

    private void craftRecipe(RecipeHolder<AlloyFurnaceRecipe> recipeHolder) {
        AlloyFurnaceRecipe recipe = recipeHolder.value();
        AlloyFurnaceRecipeInput recipeInput = new AlloyFurnaceRecipeInput(
            getStackInSlot(INPUT_SLOT_1),
            getStackInSlot(INPUT_SLOT_2)
        );
        ItemStack result = recipe.assemble(recipeInput);

        if (!canAcceptOutput(result)) {
            return;
        }

        ItemStack output = getStackInSlot(OUTPUT_SLOT);
        if (output.isEmpty()) {
            setItemStack(OUTPUT_SLOT, result);
        } else {
            output.grow(result.getCount());
            setItemStack(OUTPUT_SLOT, output);
        }

        recipesUsed.merge(recipeHolder.id(), 1, Integer::sum);
        consumeOne(INPUT_SLOT_1);
        consumeOne(INPUT_SLOT_2);
    }

    private boolean startBurning(ServerLevel serverLevel) {
        ItemStack fuelStack = getStackInSlot(FUEL_SLOT);
        int burnDuration = fuelStack.getBurnTime(
            ModRecipes.ALLOY_FURNACE_TYPE.get(), 
            serverLevel.fuelValues()
        );

        if (burnDuration <= 0) {
            return false;
        }

        burnTimeRemaining = burnDuration;
        burnTimeTotal = burnDuration;

        ItemStackTemplate remainderTemplate = fuelStack.getCraftingRemainder();
        ItemStack remainder = remainderTemplate == null
            ? ItemStack.EMPTY
            : remainderTemplate.create();
        fuelStack.shrink(1);

        if (fuelStack.isEmpty() && !remainder.isEmpty()) {
            fuelStack = remainder;
        }
        setItemStack(FUEL_SLOT, fuelStack);
        return true;
    }

    public void serverTick(ServerLevel serverLevel) {
        boolean wasBurning = burnTimeRemaining > 0;

        if (burnTimeRemaining > 0) {
            burnTimeRemaining--;
        }

        Optional<RecipeHolder<AlloyFurnaceRecipe>> recipeHolder = findRecipe();
        boolean canCook = false;

        if (recipeHolder.isPresent()) {
            AlloyFurnaceRecipe recipe = recipeHolder.get().value();
            AlloyFurnaceRecipeInput recipeInput = new AlloyFurnaceRecipeInput(
                getStackInSlot(INPUT_SLOT_1),
                getStackInSlot(INPUT_SLOT_2)
            );
            canCook = canAcceptOutput(recipe.assemble(recipeInput));
        }

        if (!canCook) {
            cookingProgress = 0;
        } else {
            if (burnTimeRemaining == 0) {
                startBurning(serverLevel);
            }
            if (burnTimeRemaining > 0) {
                cookingProgress++;
                if (cookingProgress >= COOK_TIME_TICKS) {
                    craftRecipe(recipeHolder.get());
                    cookingProgress = 0;
                }
            } else {
                cookingProgress = 0;
            }
        }

        boolean isBurning = burnTimeRemaining > 0;
        if (wasBurning != isBurning) {
            serverLevel.setBlock(
                worldPosition,
                getBlockState().setValue(AlloyFurnaceBlock.LIT, isBurning),
                3
            );
        }

        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        itemStackHandler.serialize(output);
        output.putInt("alloy_furnace_cooking_progress", cookingProgress);
        output.putInt("alloy_furnace_burn_time", burnTimeRemaining);
        output.putInt("alloy_furnace_burn_time_total", burnTimeTotal);
        output.store("alloy_furnace_recipes_used", RECIPES_USED_CODEC, recipesUsed);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        itemStackHandler.deserialize(input);
        cookingProgress = input.getIntOr("alloy_furnace_cooking_progress", 0);
        burnTimeRemaining = input.getIntOr("alloy_furnace_burn_time", 0);
        burnTimeTotal = input.getIntOr("alloy_furnace_burn_time_total", 0);
        input.read("alloy_furnace_recipes_used", RECIPES_USED_CODEC).ifPresent(loaded -> {
            recipesUsed.clear();
            recipesUsed.putAll(loaded);
        });
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = getStackInSlot(slot);
            if (!stack.isEmpty()) {
                Block.popResource(serverLevel, pos, stack);
            }
        }

        int xpToDrop = 0;
        for (Map.Entry<ResourceKey<Recipe<?>>, Integer> entry : recipesUsed.entrySet()) {
            Optional<RecipeHolder<?>> holder =
                serverLevel.recipeAccess().byKey(entry.getKey());
            if (holder.isEmpty() || !(holder.get().value() instanceof AlloyFurnaceRecipe recipe)) {
                continue;
            }
        
            int usesClaimed = entry.getValue();
            if (usesClaimed > 0) {
                float recipeXp = recipe.experience() * usesClaimed;

                int wholeXp = (int) recipeXp;
                if (serverLevel.getRandom().nextFloat() < recipeXp - wholeXp) {
                    wholeXp++;
                }
                xpToDrop += wholeXp;
            }
            
        }
        
        recipesUsed.clear();

        if (xpToDrop > 0) {
            ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), xpToDrop);
        }

        setChanged();
    }

    public void awardExperienceForClaimedOutput(Player player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        ItemStack remainingOutput = getStackInSlot(OUTPUT_SLOT);
        int remainingItemsToKeep = remainingOutput.getCount();

        Map<ResourceKey<Recipe<?>>, Integer> retainedRecipes = new HashMap<>();
        int xpToDrop = 0;

        for (Map.Entry<ResourceKey<Recipe<?>>, Integer> entry : recipesUsed.entrySet()) {
            Optional<RecipeHolder<?>> holder =
                serverLevel.recipeAccess().byKey(entry.getKey());
            
            if (holder.isEmpty() || !(holder.get().value() instanceof AlloyFurnaceRecipe recipe)) {
                retainedRecipes.put(entry.getKey(), entry.getValue());
                continue;
            }

            int usesToKeep = 0;
            ItemStack recipeOutput = recipe.output().create();

            if (!remainingOutput.isEmpty()
                    && ItemStack.isSameItemSameComponents(recipeOutput, remainingOutput)
                    && remainingItemsToKeep > 0) {
                usesToKeep = Math.min(entry.getValue(), remainingItemsToKeep);
                remainingItemsToKeep -= usesToKeep;
            }

            int usesClaimed = entry.getValue() - usesToKeep;
            if (usesClaimed > 0) {
                float recipeXp = recipe.experience() * usesClaimed;

                int wholeXp = (int) recipeXp;
                if (serverLevel.getRandom().nextFloat() < recipeXp - wholeXp) {
                    wholeXp++;
                }
                xpToDrop += wholeXp;
            }

            if (usesToKeep > 0) {
                retainedRecipes.put(entry.getKey(), usesToKeep);
            }
        }

        recipesUsed.clear();
        recipesUsed.putAll(retainedRecipes);

        if (xpToDrop > 0) {
            ExperienceOrb.award(serverLevel, player.position(), xpToDrop);
        }

        setChanged();
    }

    @Nullable
    public ResourceHandler<ItemResource> getItemHandler(@Nullable Direction side) {
        if (side == null) {
            return null;
        }

        return switch (side) {
            case UP -> insertionOnly(INPUT_SLOT_1, FUEL_SLOT); // slots 0 & 1
            case DOWN -> extractionOnly(OUTPUT_SLOT, OUTPUT_SLOT + 1); // just slot 3
            default -> insertionOnly(FUEL_SLOT, OUTPUT_SLOT); // just slot 2
        };
    }

    private ResourceHandler<ItemResource> insertionOnly(int start, int end) {
        return new DelegatingResourceHandler<>(
            RangedResourceHandler.of(itemStackHandler, start, end)) {
        @Override
        public int extract(
            int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public int extract(
            ItemResource resource, int amount, TransactionContext transaction) {
                return 0;
            }
        };
    }

    private ResourceHandler<ItemResource> extractionOnly(int start, int end) {
        return new DelegatingResourceHandler<>(
            RangedResourceHandler.of(itemStackHandler, start, end)) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return false;
        }

        @Override
        public int insert(
            int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public int insert(
            ItemResource resource, int amount, TransactionContext transaction) {
                return 0;
            }
        };
    }    
        
    public AlloyFurnaceBlockEntity(BlockPos pos, BlockState blockState) {
            super(ModBlockEntities.ALLOY_FURNACE_BE.get(), pos, blockState);
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("container.alloy_furnace");
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return new AlloyFurnaceMenu(id, inventory, this, menuData);
        }
}
