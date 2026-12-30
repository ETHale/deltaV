package com.deltav.deltavmod.menu;

import com.deltav.deltavmod.block.entity.CrusherBlockEntity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class CrusherMenu extends AbstractContainerMenu {
    public final CrusherBlockEntity be;
    private final ContainerData data;

    private final int PLAYER_INV = 0;
    private final int CRUSHER_INV = 36;
    private final int CRUSHER_INV_SIZE = 10;

    public CrusherMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (CrusherBlockEntity) inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(CrusherBlockEntity.MENU_DATA_COUNT));
    }

    public CrusherMenu(int id, Inventory inv, CrusherBlockEntity be, ContainerData data) {
        super(ModMenus.CRUSHER_MENU.get(), id);
        this.be = be;
        this.data = data;

        addStandardInventorySlots(inv, 8, 84);

        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.INPUT_SLOT, 54, 34));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_1, 100, 16));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_2, 118, 16));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_3, 136, 16));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_4, 100, 34));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_5, 118, 34));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_6, 136, 34));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_7, 100, 52));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_8, 118, 52));
        addSlot(new ResourceHandlerSlot(be.itemStackHandler, be.itemStackHandler::set, CrusherBlockEntity.OUTPUT_SLOT_9, 136, 52));


        addDataSlots(data);
    }

    public int getScaledArrowProgress(int arrowWidth) {
        int progress = data.get(0);
        int maxProgress = data.get(1);

        return maxProgress > 0
            ? Math.min(arrowWidth, progress * arrowWidth / maxProgress)
            : 0;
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

        if (index < CRUSHER_INV) { // Source is player inventory slots
            if (!moveItemStackTo(sourceStack, CRUSHER_INV, CRUSHER_INV+1, false)) { // If not move to crusher slots...
                return ItemStack.EMPTY; // ...then abort
            }
        } else if (index < CRUSHER_INV+CRUSHER_INV_SIZE) { // Source is crusher slots
            if (!moveItemStackTo(sourceStack, PLAYER_INV, CRUSHER_INV, false)) { // If not move to player inventory...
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

}
