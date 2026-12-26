package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerHorseInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.mount.ContainerMount;
import com.marrybye.retromcrenewed.common.mount.MountChest;
import com.marrybye.retromcrenewed.modules.animals.entity.IBaggedHorse;

/** Slots for saddlebags and what is in them, behind all others so that their numbers stay. */
@Mixin(ContainerHorseInventory.class)
public abstract class ContainerHorseInventoryMixin extends Container {

    @Unique
    private static final int animals$GEAR = 2;
    @Unique
    private static final int animals$COLUMNS = 3;
    @Unique
    private static final int animals$SLOTS = 9;

    /** Null if the horse has no place for bags. */
    @Unique
    private MountChest animals$bags;
    /** The slot of the bags themselves. */
    @Unique
    private int animals$first;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void animals$addBags(IInventory player, IInventory chest, EntityHorse horse, CallbackInfo ci) {
        this.animals$bags = ((IBaggedHorse) horse).animals$getBags();
        if (this.animals$bags == null) return;
        this.animals$first = this.inventorySlots.size();
        this.addSlotToContainer(new ContainerMount.ChestSlot(this.animals$bags, 8, 54));
        for (int i = 0; i < animals$SLOTS; i++) this.addSlotToContainer(
            new ContainerMount.ItemSlot(
                this.animals$bags,
                1 + i,
                80 + i % animals$COLUMNS * 18,
                18 + i / animals$COLUMNS * 18));
    }

    /** The game looks for room up to the last slot, whatever that takes. */
    @Inject(method = "transferStackInSlot", at = @At("HEAD"), cancellable = true)
    private void animals$transfer(EntityPlayer player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (this.animals$bags == null) return;
        Slot slot = this.getSlot(index);
        ItemStack stack = slot.getStack();
        boolean isOwn = index >= animals$GEAR && index < this.animals$first;
        if (stack == null || isOwn && this.animals$isWorn(stack)) return;
        cir.setReturnValue(null);
        if (!slot.canTakeStack(player)) return;
        ItemStack before = stack.copy();
        Slot bags = this.getSlot(this.animals$first);
        if (!isOwn) {
            if (!this.mergeItemStack(stack, animals$GEAR, this.animals$first, true)) return;
        } else if (!bags.getHasStack() && bags.isItemValid(stack)) bags.putStack(stack.splitStack(1));
        else {
            int slots = this.animals$bags.getSlots();
            int from = this.animals$first + 1;
            if (slots == 0 || !this.mergeItemStack(stack, from, from + slots, false)) return;
        }
        slot.putStack(stack.stackSize == 0 ? null : stack);
        cir.setReturnValue(before);
    }

    /** The game itself puts a saddle or armour on. */
    @Unique
    private boolean animals$isWorn(ItemStack stack) {
        for (int i = 0; i < animals$GEAR; i++) {
            Slot gear = this.getSlot(i);
            if (!gear.getHasStack() && gear.isItemValid(stack)) return true;
        }
        return false;
    }
}
