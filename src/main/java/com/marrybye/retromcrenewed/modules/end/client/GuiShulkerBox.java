package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.entity.player.InventoryPlayer;

import com.marrybye.retromcrenewed.modules.end.ContainerShulkerBox;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;

/** Looks like the screen of a chest, in 26.4 too. */
final class GuiShulkerBox extends GuiChest {

    GuiShulkerBox(InventoryPlayer player, TileEntityShulkerBox box) {
        super(player, box);
        this.inventorySlots = new ContainerShulkerBox(player, box);
    }
}
