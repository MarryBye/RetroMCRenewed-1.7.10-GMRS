package com.marrybye.retromcrenewed.mixins.early.offhand;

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

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.item.IOffhandItem;
import com.marrybye.retromcrenewed.modules.offhand.SlotOffhand;

/** InventoryMenu of 26.4: a slot for the second hand, and the crafting grid further to the right. */
@Mixin(ContainerPlayer.class)
public abstract class ContainerPlayerMixin extends Container {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void offhand$addSlot(InventoryPlayer inventory, boolean local, EntityPlayer player, CallbackInfo ci) {
        offhand$place(0, 154, 28);
        for (int i = 0; i < 4; i++) offhand$place(1 + i, 98 + i % 2 * 18, 18 + i / 2 * 18);
        addSlotToContainer(new SlotOffhand(inventory));
    }

    private void offhand$place(int index, int x, int y) {
        Slot slot = getSlot(index);
        slot.xDisplayPosition = x;
        slot.yDisplayPosition = y;
    }

    @Inject(method = "transferStackInSlot", at = @At("HEAD"), cancellable = true)
    private void offhand$equip(EntityPlayer player, int index, CallbackInfoReturnable<ItemStack> cir) {
        Slot slot = getSlot(index);
        Slot offhand = getSlot(Offhand.SCREEN_SLOT);
        if (index < 9 || slot == offhand
            || offhand.getHasStack()
            || !slot.getHasStack()
            || !(slot.getStack()
                .getItem() instanceof IOffhandItem))
            return;
        offhand.putStack(slot.getStack());
        slot.putStack(null);
        cir.setReturnValue(null);
    }
}
