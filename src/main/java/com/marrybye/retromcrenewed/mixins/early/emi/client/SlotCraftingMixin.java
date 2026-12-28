package com.marrybye.retromcrenewed.mixins.early.emi.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiSidebars;

@Mixin(SlotCrafting.class)
public abstract class SlotCraftingMixin {

    @Shadow
    @Final
    private IInventory craftMatrix;

    @Shadow
    @Final
    private EntityPlayer thePlayer;

    @Inject(method = "onCrafting(Lnet/minecraft/item/ItemStack;)V", at = @At("HEAD"))
    private void emi$onCrafted(ItemStack stack, CallbackInfo info) {
        if (this.thePlayer.worldObj.isRemote && this.craftMatrix instanceof InventoryCrafting grid)
            EmiSidebars.craft(grid);
    }
}
