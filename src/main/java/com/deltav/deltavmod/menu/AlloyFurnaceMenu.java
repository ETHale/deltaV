package com.deltav.deltavmod.menu;

import com.deltav.deltavmod.block.entity.AlloyFurnaceBlockEntity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;


public class AlloyFurnaceMenu extends AbstractContainerMenu {
    private final AlloyFurnaceBlockEntity be;
    private final ContainerData data;

    private final int PLAYER_INV = 0;
    private final int FURNACE_INV = 36;
    private final int FURNACE_INV_SIZE = 4;

    public AlloyFurnaceMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (AlloyFurnaceBlockEntity) inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(AlloyFurnaceBlockEntity.MENU_DATA_COUNT));
    }
    public AlloyFurnaceMenu(int id, Inventory inv, AlloyFurnaceBlockEntity be, ContainerData menuData) {
        super(ModMenus.ALLOY_FURNACE_MENU.get(), id);
        this.be = be;
        this.data = menuData;
        addDataSlots(data);

        // player inv
        addStandardInventorySlots(inv, 8, 84);

        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, AlloyFurnaceBlockEntity.INPUT_SLOT_1, 37, 17)); // INPUT_SLOT_1
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, AlloyFurnaceBlockEntity.INPUT_SLOT_2, 55, 17)); // INPUT_SLOT_2
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, AlloyFurnaceBlockEntity.FUEL_SLOT, 46, 53)); // FUEL_SLOT
        addSlot(new ResourceHandlerSlot(
            be.itemStackHandler,
            be.itemStackHandler::set,
            AlloyFurnaceBlockEntity.OUTPUT_SLOT,
            116,
            35
        ) {
            @Override
            public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                be.awardExperienceForClaimedOutput(player);
            }
        });
    }

    public int getScaledArrowProgress(int arrowWidth) {
        int progress = data.get(0);
        int maxProgress = data.get(1);

        return maxProgress > 0
            ? Math.min(arrowWidth, progress * arrowWidth / maxProgress)
            : 0;
    }

    public int getScaledFlameHeight(int flameHeight) {
        int remaining = data.get(3);
        int total = data.get(2);

        if (total <= 0 || remaining <= 0) {
            return 0;
        }

        return Math.min(
            flameHeight,
            remaining * (flameHeight - 1) / total + 1
        );
    }

    @Override
    public boolean stillValid(Player p) {
        return be.getLevel().getBlockEntity(be.getBlockPos()) == be;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = slots.get(index);
        if (!sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack originalStack = sourceStack.copy();

        if (index < FURNACE_INV) { // Source is player inventory slots
            if (!moveItemStackTo(sourceStack, FURNACE_INV, FURNACE_INV+FURNACE_INV_SIZE-1, false)) { // If not move to furnace slots...
                return ItemStack.EMPTY; // ...then abort
            }
        } else if (index < FURNACE_INV+FURNACE_INV_SIZE) { // Source is furnace slots
            if (!moveItemStackTo(sourceStack, PLAYER_INV, FURNACE_INV, false)) { // If not move to player inventory...
                return ItemStack.EMPTY; // ...then abort
            }
        } else { // If source is anything else (which it shouldn't be)
            return ItemStack.EMPTY; // ...then abort
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }

        sourceSlot.onTake(player, sourceStack);
        return originalStack;
    }

    public AlloyFurnaceBlockEntity getBlockEntity() { return be; }
    
}
