package com.marrybye.retromcrenewed.modules.workstations.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.workstations.PocketStation;

/** A crafting table without a block. What lies in it goes back into the inventory, as in 26.4. */
public class ContainerPocketWorkbench extends ContainerWorkbench {

    public ContainerPocketWorkbench(EntityPlayer player) {
        super(player.inventory, player.worldObj, 0, 0, 0);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return PocketStation.CRAFTING_TABLE.isHadBy(player);
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        for (int i = 0; i < this.craftMatrix.getSizeInventory() && !player.worldObj.isRemote; i++) {
            ItemStack stack = this.craftMatrix.getStackInSlotOnClosing(i);
            if (stack != null && !player.inventory.addItemStackToInventory(stack))
                player.dropPlayerItemWithRandomChoice(stack, false);
        }
        super.onContainerClosed(player);
    }
}
