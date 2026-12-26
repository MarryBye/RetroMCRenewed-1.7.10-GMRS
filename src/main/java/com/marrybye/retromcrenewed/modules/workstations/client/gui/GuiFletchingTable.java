package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotOutline;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerFletchingTable;

/** The outlines in the empty slots show what belongs there, as at the smithing table. */
public class GuiFletchingTable extends GuiStationContainer {

    private static final Item[][] EXAMPLES = { { Items.flint, Items.glowstone_dust }, { Items.stick },
        { Items.feather } };
    private static final long EXAMPLE_TIME = 1500;

    public GuiFletchingTable(ContainerFletchingTable table) {
        super(
            table,
            new ResourceLocation(RetroMCRenewed.MODID, "textures/gui/container/fletching_table.png"),
            "container.retromcrenewed.fletching_table");
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
        for (int i = 0; i < EXAMPLES.length; ++i) {
            Slot slot = this.inventorySlots.getSlot(i);
            if (slot.getHasStack()) continue;
            Item[] examples = EXAMPLES[i];
            Item example = examples[(int) (Minecraft.getSystemTime() / EXAMPLE_TIME % examples.length)];
            SlotOutline.draw(
                new ItemStack(example),
                this.guiLeft + slot.xDisplayPosition,
                this.guiTop + slot.yDisplayPosition);
        }
    }
}
