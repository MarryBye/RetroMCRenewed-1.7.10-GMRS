package com.marrybye.retromcrenewed.modules.accessories;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;

/** The bundle on the belt puts the next stack into the hand whose last item was placed, thrown or eaten. */
public final class Supplies {

    private final ItemStack kind;
    private final int slot;

    private Supplies(ItemStack kind, int slot) {
        this.kind = kind;
        this.slot = slot;
    }

    /** The game still has to clear the slot, so this waits until the end of the tick. */
    static void ask(EntityPlayer player, ItemStack usedUp, boolean isOffhand) {
        if (!AccessoriesConfig.bundleRefills || player.worldObj.isRemote
            || player.capabilities.isCreativeMode
            || usedUp == null
            || !usedUp.isStackable()) return;
        ItemStack kind = usedUp.copy();
        kind.stackSize = 1;
        PlayerAccessories.get(player).usedUp = new Supplies(
            kind,
            isOffhand ? Offhand.getSlot(player.inventory) : player.inventory.currentItem);
    }

    /** @return whether something has changed */
    boolean refill(EntityPlayer player) {
        if (player.inventory.getStackInSlot(this.slot) != null) return false;
        List<Slot> worn = HeldSlots.getWorn(player);
        for (Slot holder : worn) {
            ItemStack bundle = holder.getStack();
            if (!AccessoryItems.isBundle(bundle)) continue;
            ItemStack next = HeldSlots.take(bundle, this.kind);
            if (next == null) continue;
            holder.putStack(bundle);
            player.inventory.setInventorySlotContents(this.slot, next);
            return true;
        }
        return false;
    }
}
