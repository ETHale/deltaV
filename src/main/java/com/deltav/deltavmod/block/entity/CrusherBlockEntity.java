package com.deltav.deltavmod.block.entity;

import javax.annotation.Nullable;

import com.deltav.deltavmod.menu.CrusherMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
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
    public static final int OUTPUT_SLOT = 1;
    public static final int NUM_SLOTS = 2;

    public static final int MENU_DATA_COUNT = 2; 
    private int progress = 0;
    private int maxProgress = 72;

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

    public final ItemStacksResourceHandler itemStackHandler = new ItemStacksResourceHandler(2) {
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
            case UP -> BlockEntityHelpers.insertionOnly(itemStackHandler, INPUT_SLOT, INPUT_SLOT+1); // slot 0
            default -> BlockEntityHelpers.extractionOnly(itemStackHandler, OUTPUT_SLOT, OUTPUT_SLOT+1); // slot 1
        };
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
        output.putInt("crusher.progress", progress);
        output.putInt("crusher.max_progress", maxProgress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        itemStackHandler.deserialize(input);
        progress = input.getIntOr("crusher.progress", 0);
        maxProgress = input.getIntOr("crusher.max_progress", maxProgress);
    }


    public void tick(Level level, BlockPos blockPos, BlockState blockState) {
        if (level.isClientSide()) {
            return; // Only run on server side
        }

        if(hasRecipe()) {
            increaseCraftingProgress();
            setChanged();

            if(hasCraftingFinished()) {
                craftItem();
                resetProgress();
            }
        } else {
            resetProgress();
        }
    }

    // checks if the output slot can accept the result of the recipe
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

    private void consumeOne(int slot) {
        ItemStack stack = getStackInSlot(slot);
        if (!stack.isEmpty()) {
            stack.shrink(1);
            setItemStack(slot, stack);
        }
    }

    private void craftItem() {
        ItemStack result = new ItemStack(Items.FLINT, 4);
    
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

        consumeOne(INPUT_SLOT);
    }

    private boolean hasCraftingFinished() {
        return this.progress >= this.maxProgress;
    }

    private void resetProgress() {
        progress = 0;
        maxProgress = 72;
        setChanged();
    }

    private void increaseCraftingProgress() {
        progress++;
    }

    private boolean hasRecipe() {
        ItemStack output = new ItemStack(Items.FLINT, 4);
        return getStackInSlot(INPUT_SLOT).is(Items.GRAVEL) &&
            canInsertAmountIntoOutputSlot(output.getCount()) &&
            canInsertItemIntoOutputSlot(output);
    }

    private boolean canInsertItemIntoOutputSlot(ItemStack output) {
        return getStackInSlot(OUTPUT_SLOT).isEmpty() ||
            getStackInSlot(OUTPUT_SLOT).getItem() == output.getItem();
    }

    private boolean canInsertAmountIntoOutputSlot(int count) {
        int maxCount = getStackInSlot(OUTPUT_SLOT).isEmpty() ? 64 : getStackInSlot(OUTPUT_SLOT).getMaxStackSize();
        int currentCount = getStackInSlot(OUTPUT_SLOT).getCount();

        return maxCount >= currentCount + count;
    }

    private void setItemStack(int slot, ItemStack stack) {
        itemStackHandler.set(slot, ItemResource.of(stack), stack.getCount());
    }

}
