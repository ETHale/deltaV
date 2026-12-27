package com.deltav.deltavmod.item;

import java.util.function.Consumer;

import com.deltav.deltavmod.data.ModDataComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class ZincBatteryItem extends Item {

    public static final int CAPACITY = 300;
    public static final int MAX_TRANSFER = 10;

    public ZincBatteryItem(Properties properties) {
        super(properties.stacksTo(1));
    }


    // custom tooltip - the corresponding entry in the lang file expects the name key + two ints
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay tooltipDisplay,
            Consumer<Component> tooltipAdder, TooltipFlag flag) {

        // get stored charge from the energy data component
        int stored = stack.getOrDefault(ModDataComponents.GENERIC_ENERGY, 0);
        
        tooltipAdder.accept(Component.translatable("tooltip.deltav.zinc_battery.tooltip", stored, CAPACITY));
        
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
     
    }

}
