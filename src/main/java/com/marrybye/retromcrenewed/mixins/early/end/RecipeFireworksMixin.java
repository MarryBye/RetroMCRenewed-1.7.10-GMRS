package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.RecipeFireworks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.end.EndConfig;
import com.marrybye.retromcrenewed.modules.end.Rockets;
import com.marrybye.retromcrenewed.modules.end.item.ItemMobHead;

@Mixin(RecipeFireworks.class)
public abstract class RecipeFireworksMixin {

    @Shadow
    private ItemStack field_92102_a;

    /** Every head gives a star the shape of a creeper. */
    @WrapOperation(
        method = "matches",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/inventory/InventoryCrafting;getStackInSlot(I)Lnet/minecraft/item/ItemStack;"))
    private ItemStack end$modernHeads(InventoryCrafting grid, int slot, Operation<ItemStack> original) {
        ItemStack stack = original.call(grid, slot);
        return stack != null && stack.getItem() instanceof ItemMobHead ? new ItemStack(Items.skull) : stack;
    }

    /** 1.7.10 makes one rocket and forgets the gunpowder of those without a star. */
    @Inject(method = "matches", at = @At("RETURN"))
    private void end$modernRockets(InventoryCrafting grid, World world, CallbackInfoReturnable<Boolean> cir) {
        if (!EndConfig.modernFireworks || !cir.getReturnValueZ() || this.field_92102_a.getItem() != Items.fireworks)
            return;
        byte gunpowder = 0;
        for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack != null && stack.getItem() == Items.gunpowder) gunpowder++;
        }
        Rockets.setFlight(this.field_92102_a, gunpowder);
        this.field_92102_a.stackSize = 3;
    }
}
