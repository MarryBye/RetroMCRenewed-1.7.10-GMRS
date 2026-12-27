package com.marrybye.retromcrenewed.mixins.early.workstations;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.modules.workstations.anvil.IAnvil;
import com.marrybye.retromcrenewed.modules.workstations.anvil.ItemRepairKit;

/** The slot of the anvil for the result. The game takes everything out of the second slot, but a kit stays. */
@Mixin(targets = "net.minecraft.inventory.ContainerRepair$2")
public abstract class AnvilOutputSlotMixin {

    @WrapMethod(method = "onPickupFromSlot")
    private void workstations$keepKit(EntityPlayer player, ItemStack taken, Operation<Void> original) {
        Container container = player.openContainer;
        ItemStack kit = null;
        int points = 0;
        if (container instanceof ContainerRepair && container instanceof IAnvil anvil) {
            points = anvil.workstations$getWork().points;
            ItemStack right = ((Slot) container.inventorySlots.get(1)).getStack();
            if (points > 0 && ItemRepairKit.getKit(right) != null) kit = right.copy();
        }
        original.call(player, taken);
        if (kit == null) return;
        ((IAnvil) container).workstations$choosePoints(0);
        ((Slot) container.inventorySlots.get(1)).putStack(ItemRepairKit.use(kit, points));
    }
}
