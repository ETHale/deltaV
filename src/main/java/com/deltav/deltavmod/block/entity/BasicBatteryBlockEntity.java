package com.deltav.deltavmod.block.entity;

import javax.annotation.Nullable;

import com.deltav.deltavmod.block.energy.batteries.SmartEnergyStorage;
import com.deltav.deltavmod.menu.BasicBatteryMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class BasicBatteryBlockEntity extends BlockEntity implements MenuProvider{
    private SmartEnergyStorage energyStorage;
    public static final int MAX_TRANSFER = 80;
    public static final int CHARGE_SLOT_1 = 0;
    public static final int CHARGE_SLOT_2 = 1;
    public static final int CHARGE_SLOT_3 = 2;
    public static final int CHARGE_SLOT_4 = 3;

    public static final int NUM_CHARGE_SLOTS = 4;


    public BasicBatteryBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.BASIC_BATTERY_BE.get(), pos, blockState);
        Direction[] dirs = new Direction[1];
        dirs[0] = Direction.UP;
        this.energyStorage = new SmartEnergyStorage(1500, MAX_TRANSFER, MAX_TRANSFER, dirs);        
    }



    public EnergyHandler getEnergyStorage(@Nullable Direction side) {
        return energyStorage.getEnergyStorage(side);
    }

    public final ItemStacksResourceHandler itemStackHandler = new ItemStacksResourceHandler(4) {
        @Override
        protected void onContentsChanged(int slot, ItemStack previousContents) {
            setChanged();
        }

        @Override
        public boolean isValid(int slot, ItemResource resource) {
            if (resource.isEmpty()) {
                return true;
            }

            // only allow items that have the Energy capability to go into a charging slot
            // this briefly instantiates the candidate item and checks the capability
            ItemStack candidate = resource.toStack();
            return candidate.getCapability(
                Capabilities.Energy.ITEM,
                ItemAccess.forStack(candidate)
            ) != null;
        }
    };

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new BasicBatteryMenu(id, inv, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.deltav.basic_battery");
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("Energy", energyStorage.getAmountAsInt());
        itemStackHandler.serialize(out);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        energyStorage.set(in.getIntOr("Energy", 0));
        itemStackHandler.deserialize(in);
    }

    public void tick(Level level, BlockPos blockPos, BlockState blockState) {
        BlockPos targetPos = blockPos.relative(Direction.UP);

        EnergyHandler be = level.getCapability(Capabilities.Energy.BLOCK, targetPos, Direction.DOWN);
        EnergyHandlerUtil.move(this.energyStorage, be, MAX_TRANSFER, null);

        for (int i = CHARGE_SLOT_1; i < NUM_CHARGE_SLOTS; i++) {
            // access the item in each charging slot
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(itemStackHandler, i);
            
            // access the item's energy capability
            EnergyHandler itemEnergy = itemAccess.getCapability(Capabilities.Energy.ITEM);

            // move charge from the 
            if (itemEnergy != null) {
                EnergyHandlerUtil.move(this.energyStorage, itemEnergy, MAX_TRANSFER, null);
            }
        }


        level.scheduleTick(blockPos, blockState.getBlock(), 20);
    }

}
