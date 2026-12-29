package com.marrybye.retromcrenewed.modules.workstations.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.workstations.PocketStation;

/** A stonecutter or sawmill without a block. */
public class ContainerPocketStonecutter extends ContainerStonecutter {

    private final PocketStation station;

    public ContainerPocketStonecutter(EntityPlayer player, PocketStation station, int x, int y, int z) {
        super(player.inventory, player.worldObj, x, y, z, station == PocketStation.SAWMILL);
        this.station = station;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.station.isHadBy(player);
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        for (int i = 0; i < this.inputCount && !player.worldObj.isRemote; i++) {
            ItemStack stack = this.inputSlots.getStackInSlotOnClosing(i);
            if (stack != null && !player.inventory.addItemStackToInventory(stack))
                player.dropPlayerItemWithRandomChoice(stack, false);
        }
        super.onContainerClosed(player);
    }
}
