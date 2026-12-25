package com.marrybye.retromcrenewed.mixins.early.accessories;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.SlotAccessory;

/** After the slot of the second hand, so the numbers of all others stay. */
@Mixin(value = ContainerPlayer.class, priority = 1100)
public abstract class ContainerPlayerMixin extends Container {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void accessories$addSlots(InventoryPlayer inventory, boolean local, EntityPlayer player, CallbackInfo ci) {
        for (int place = 0; place < PlayerAccessories.SIZE; place++)
            addSlotToContainer(new SlotAccessory(player, place));
    }

    /** A click with shift puts accessories on, but nothing that is only cosmetic. */
    @Inject(method = "transferStackInSlot", at = @At("HEAD"), cancellable = true)
    private void accessories$wear(EntityPlayer player, int index, CallbackInfoReturnable<ItemStack> cir) {
        Slot from = getSlot(index);
        if (index < 9 || from instanceof SlotAccessory || !from.getHasStack()) return;
        ItemStack stack = from.getStack();
        for (Object slot : this.inventorySlots) {
            if (!(slot instanceof SlotAccessory to) || to.isCosmetic() || to.getHasStack() || !to.isItemValid(stack))
                continue;
            to.putStack(stack.splitStack(1));
            from.putStack(stack.stackSize == 0 ? null : stack);
            cir.setReturnValue(null);
            return;
        }
    }
}
