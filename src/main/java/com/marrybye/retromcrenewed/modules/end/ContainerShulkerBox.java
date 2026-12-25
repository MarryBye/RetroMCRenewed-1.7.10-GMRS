package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;

/** The container of a chest that takes no other shulker boxes. */
public class ContainerShulkerBox extends ContainerChest {

    private final TileEntityShulkerBox box;

    @SuppressWarnings("unchecked")
    public ContainerShulkerBox(InventoryPlayer player, TileEntityShulkerBox box) {
        super(player, box);
        this.box = box;
        for (int i = 0; i < TileEntityShulkerBox.SIZE; i++) {
            Slot old = (Slot) this.inventorySlots.get(i);
            Slot slot = new Slot(box, i, old.xDisplayPosition, old.yDisplayPosition) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return this.inventory.isItemValidForSlot(this.getSlotIndex(), stack);
                }
            };
            slot.slotNumber = i;
            this.inventorySlots.set(i, slot);
        }
        box.open(player.player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        boolean goesIn = index >= TileEntityShulkerBox.SIZE;
        if (goesIn && BlockShulkerBox.isBox(((Slot) this.inventorySlots.get(index)).getStack())) return null;
        return super.transferStackInSlot(player, index);
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        this.box.close(player);
    }
}
