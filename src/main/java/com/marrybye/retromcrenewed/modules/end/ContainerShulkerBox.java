package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;

import com.marrybye.retromcrenewed.common.inventory.ContainerWideChest;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;

/** The container of a chest. The box itself refuses other shulker boxes. */
public class ContainerShulkerBox extends ContainerWideChest {

    private final TileEntityShulkerBox box;

    public ContainerShulkerBox(InventoryPlayer player, TileEntityShulkerBox box) {
        super(player, box);
        this.box = box;
        box.open(player.player);
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        this.box.close(player);
    }
}
