package com.deltav.deltavmod.capability;

import com.deltav.deltavmod.DeltaV;
import com.deltav.deltavmod.block.entity.AlloyFurnaceBlockEntity;
import com.deltav.deltavmod.block.entity.FractionatorBlockEntity;
import com.deltav.deltavmod.block.entity.ModBlockEntities;
import com.deltav.deltavmod.data.ModDataComponents;
import com.deltav.deltavmod.item.ModItems;
import com.deltav.deltavmod.item.ZincBatteryItem;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

/**
 * Dedicated class for ModCapabilities. Separated from the DataGenerators class
 * as that class is CLIENT ONLY (value = Dist.CLIENT), whereas capabilities
 * need to be registered on the server too.
 */
@EventBusSubscriber(modid = DeltaV.MODID)
public class ModCapabilities {
    
    @SubscribeEvent 
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.BASIC_BATTERY_BE.get(), 
            (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.COPPER_CABLE_BE.get(), 
            (be, side) -> be.getEnergyHandler()
        );
        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.INSULATED_COPPER_CABLE_BE.get(), 
            (be, side) -> be.getEnergyHandler()
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK, 
            ModBlockEntities.ALLOY_FURNACE_BE.get(), 
            AlloyFurnaceBlockEntity::getItemHandler
        );

        // Register that the Fractionator block entity has a fluid handler capability.
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.FRACTIONATOR_BE.get(),
            (be, side) -> {
                if (be instanceof FractionatorBlockEntity fbe) {
                    return fbe.getFluidHandler(side);
                }
                return null;
            }
        );

        /**
         * Register that the Barrel item has a fluid handler capability. The fluid name is
         * provided by ModDataComponents.GENERIC_FLUID.
         */
        event.registerItem(
            Capabilities.Fluid.ITEM,
            (stack, ctx) -> new FluidStacksResourceHandler(
                1,
                4000
            ), ModItems.BARREL.get()
        );

        /**
         * Register that the Zinc Battery item has an energy handler capability.
         * Also link it to the generic energy data component.
         * Use an ItemAcessEnergyHandler so we can get the values from the item itself,
         * rather than hard coding them here.
         */
        event.registerItem(
            Capabilities.Energy.ITEM,
            (stack, itemAccess) -> new ItemAccessEnergyHandler(
                itemAccess,
                ModDataComponents.GENERIC_ENERGY.get(),
                ZincBatteryItem.CAPACITY,
                ZincBatteryItem.MAX_TRANSFER
            ), ModItems.ZINC_BATTERY.get()
        );
    }
}
