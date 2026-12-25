package com.marrybye.retromcrenewed.mixins.early.common;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.slots.HeldSlots;

@Mixin(Container.class)
public abstract class ContainerMixin {

    @Shadow
    public List<Slot> inventorySlots;

    /** Bundles and quivers do something else with some of the clicks. */
    @Inject(method = "slotClick", at = @At("HEAD"), cancellable = true)
    private void common$useHolder(int slotId, int button, int mode, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (mode != 0 || slotId < 0 || slotId >= this.inventorySlots.size()) return;
        Slot slot = this.inventorySlots.get(slotId);
        if (slot == null) return;
        // The server compares this with the result of the client.
        ItemStack before = ItemStack.copyItemStack(slot.getStack());
        if (HeldSlots.clickWithItem(player, slot, button)) cir.setReturnValue(before);
    }
}
