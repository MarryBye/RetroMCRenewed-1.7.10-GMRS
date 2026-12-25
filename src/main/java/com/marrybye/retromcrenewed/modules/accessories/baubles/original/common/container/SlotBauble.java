package com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.BaubleType;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.IBauble;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.expanded.BaubleExpandedSlots;

/** For windows of other mods that show the worn items. */
public class SlotBauble extends Slot {

    private final String type;

    public SlotBauble(IInventory inventory, BaubleType type, int slot, int x, int y) {
        this(inventory, BaubleExpandedSlots.getTypeFromBaubleType(type), slot, x, y);
    }

    public SlotBauble(IInventory inventory, String type, int slot, int x, int y) {
        super(inventory, slot, x, y);
        this.type = type == null ? BaubleExpandedSlots.unknownType : type;
    }

    public String getSlotType() {
        return this.type;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        EntityPlayer player = this.inventory instanceof InventoryBaubles baubles ? baubles.player.get() : null;
        return InventoryBaubles.fits(this.type, stack, player);
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        ItemStack stack = getStack();
        return stack != null && (!(stack.getItem() instanceof IBauble bauble) || bauble.canUnequip(stack, player));
    }

    @Override
    public int getSlotStackLimit() {
        return 1;
    }
}
