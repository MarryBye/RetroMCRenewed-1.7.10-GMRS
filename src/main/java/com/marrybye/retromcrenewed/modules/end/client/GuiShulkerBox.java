package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.entity.player.InventoryPlayer;

import com.marrybye.retromcrenewed.common.client.gui.GuiWideChest;
import com.marrybye.retromcrenewed.modules.end.ContainerShulkerBox;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;

/** Looks like the screen of a chest, in 26.4 too. */
final class GuiShulkerBox extends GuiWideChest {

    GuiShulkerBox(InventoryPlayer player, TileEntityShulkerBox box) {
        super(new ContainerShulkerBox(player, box), player, box);
    }
}
