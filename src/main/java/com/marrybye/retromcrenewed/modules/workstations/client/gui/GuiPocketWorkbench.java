package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.modules.workstations.container.ContainerPocketWorkbench;

/** The screen of the crafting table, so that other mods know it. */
public class GuiPocketWorkbench extends GuiCrafting {

    public GuiPocketWorkbench(EntityPlayer player) {
        super(player.inventory, player.worldObj, 0, 0, 0);
        this.inventorySlots = new ContainerPocketWorkbench(player);
    }
}
