package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook.GuiContainerManager;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook.IContainerTooltipHandler;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Lines that plugins add to all items. */
public final class NeiTooltips {

    static void register() {
        MinecraftForge.EVENT_BUS.register(new NeiTooltips());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onTooltip(ItemTooltipEvent event) {
        // The search of EMI reads tooltips in a thread of its own.
        if (GuiContainerManager.tooltipHandlers.isEmpty() || !Minecraft.getMinecraft()
            .func_152345_ab()) return;
        GuiContainer screen = EmiApi.getHandledScreen();
        if (screen == null) return;
        for (IContainerTooltipHandler handler : GuiContainerManager.tooltipHandlers) {
            this.replace(event.toolTip, handler.handleItemDisplayName(screen, event.itemStack, event.toolTip));
            this.replace(
                event.toolTip,
                handler.handleItemTooltip(screen, event.itemStack, Cursors.mouseX(), Cursors.mouseY(), event.toolTip));
        }
    }

    private void replace(List<String> lines, List<String> answer) {
        if (answer == null || answer == lines) return;
        lines.clear();
        lines.addAll(answer);
    }
}
