package com.marrybye.retromcrenewed.mixins.early.accessories;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.modules.accessories.Quiver;
import com.marrybye.retromcrenewed.modules.potions.Arrows;

/** The quiver for everything that asks the inventory for arrows, also bows of other mods. */
@Mixin(value = InventoryPlayer.class, priority = 1100)
public class InventoryPlayerMixin {

    @Shadow
    public EntityPlayer player;

    @ModifyReturnValue(method = "hasItem", at = @At("RETURN"))
    private boolean accessories$hasArrow(boolean found, Item item) {
        return found || item == Items.arrow && Quiver.hasPlain(this.player);
    }

    @Inject(method = "consumeInventoryItem", at = @At("HEAD"), cancellable = true)
    private void accessories$takeArrow(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (item == Items.arrow && !Arrows.isInHands(this.player) && Quiver.takePlain(this.player))
            cir.setReturnValue(true);
    }

    @Inject(method = "addItemStackToInventory", at = @At("HEAD"), cancellable = true)
    private void accessories$collectArrows(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!Arrows.isArrow(stack)) return;
        ItemStack quiver = Quiver.getWorn(this.player);
        if (quiver != null && HeldSlots.insertAll(quiver, stack) && stack.stackSize <= 0) cir.setReturnValue(true);
    }
}
