package com.marrybye.retromcrenewed.mixins.early.offhand;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.entity.Offhand;

@Mixin(Container.class)
public abstract class ContainerMixin {

    @Shadow
    public abstract Slot getSlot(int index);

    /** The key to exchange the hands over a slot: ClickType.SWAP of 26.4. */
    @Inject(method = "slotClick", at = @At("HEAD"), cancellable = true)
    private void offhand$exchange(int index, int button, int type, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (type != 2 || button != Offhand.EXCHANGE_BUTTON) return;
        cir.setReturnValue(null);
        if (index < 0 || player.inventory.getItemStack() != null) return;
        Slot slot = getSlot(index);
        ItemStack offhand = Offhand.getItem(player);
        ItemStack stack = slot.getStack();
        if (stack != null && !slot.canTakeStack(player) || offhand != null && !slot.isItemValid(offhand)) return;
        if (offhand == null) {
            if (stack == null) return;
            Offhand.setItem(player, stack);
            slot.putStack(null);
            slot.onPickupFromSlot(player, stack);
            return;
        }
        int limit = Math.min(slot.getSlotStackLimit(), offhand.getMaxStackSize());
        boolean split = offhand.stackSize > limit;
        slot.putStack(split ? offhand.splitStack(limit) : offhand);
        if (!split) Offhand.setItem(player, stack);
        if (stack == null) return;
        slot.onPickupFromSlot(player, stack);
        if (split && !player.inventory.addItemStackToInventory(stack))
            player.dropPlayerItemWithRandomChoice(stack, true);
    }
}
