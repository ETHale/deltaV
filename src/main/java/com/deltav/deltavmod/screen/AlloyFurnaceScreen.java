package com.deltav.deltavmod.screen;

import com.deltav.deltavmod.DeltaV;
import com.deltav.deltavmod.menu.AlloyFurnaceMenu;
import com.deltav.deltavmod.menu.ModMenus;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = DeltaV.MODID, value = Dist.CLIENT)
public class AlloyFurnaceScreen extends AbstractContainerScreen<AlloyFurnaceMenu> {
    private static final Identifier BG = Identifier.fromNamespaceAndPath(DeltaV.MODID, "textures/gui/alloy_furnace/alloy_furnace_gui.png");
    private static final Identifier ARROW = Identifier.fromNamespaceAndPath(DeltaV.MODID, "arrow_progress");
    private static final Identifier FLAME = Identifier.fromNamespaceAndPath("minecraft", "container/furnace/lit_progress");

    protected final int imageWidth = 176;
    protected final int imageHeight = 166;

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(
            RenderPipelines.GUI_TEXTURED,
            BG,
            this.leftPos, this.topPos,
            0, 0,
            this.imageWidth, this.imageHeight,
            256, 256
        );

        // Render flame
        int flameHeight = menu.getScaledFlameHeight(14);
        if (flameHeight > 0) {
            guiGraphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                FLAME,
                14, 14,
                0, 14 - flameHeight,
                this.leftPos + 46, this.topPos + 36 + (14 - flameHeight),
                14, flameHeight
            );
        }

        // Render crafting arrow progress
        final int arrowProgress = menu.getScaledArrowProgress(24);
        if (arrowProgress > 0) {
            guiGraphics.blitSprite(
                RenderPipelines.GUI_TEXTURED, // This first parameter isn't actually required - include for completeness
                ARROW,
                24, 16,
                0, 0,
                this.leftPos + 79, this.topPos + 34,
                arrowProgress, 16
            );
        }
    }

    public AlloyFurnaceScreen(AlloyFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ALLOY_FURNACE_MENU.get(), AlloyFurnaceScreen::new);
    }
    
}
