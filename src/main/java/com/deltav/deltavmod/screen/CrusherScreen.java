package com.deltav.deltavmod.screen;

import com.deltav.deltavmod.DeltaV;
import com.deltav.deltavmod.menu.CrusherMenu;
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
public class CrusherScreen extends AbstractContainerScreen<CrusherMenu>{
    private static final Identifier BG =
        Identifier.fromNamespaceAndPath(DeltaV.MODID, "textures/gui/crusher/crusher_gui.png");
    private static final Identifier ARROW =
        Identifier.fromNamespaceAndPath(DeltaV.MODID, "arrow_progress");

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

        final int arrowProgress = menu.getScaledArrowProgress(24);
        if (arrowProgress > 0) {
            guiGraphics.blitSprite(
                RenderPipelines.GUI_TEXTURED, // This first parameter isn't actually required - include for completeness
                ARROW,
                24, 16,
                0, 0,
                this.leftPos + 73, this.topPos + 34,
                arrowProgress, 16
            );
        }
    }

    public CrusherScreen(CrusherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.CRUSHER_MENU.get(), CrusherScreen::new);
    }

}
