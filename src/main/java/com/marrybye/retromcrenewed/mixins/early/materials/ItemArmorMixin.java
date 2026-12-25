package com.marrybye.retromcrenewed.mixins.early.materials;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.materials.MaterialsConfig;

/** 26.4 {@code Equippable.swapWithEquipmentSlot}. An empty slot is filled by the game itself. */
@Mixin(ItemArmor.class)
public abstract class ItemArmorMixin {

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void materials$swap(ItemStack stack, World world, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        int slot = EntityLiving.getArmorPosition(stack);
        ItemStack worn = slot == 0 ? null : player.getEquipmentInSlot(slot);
        if (!MaterialsConfig.swapArmor || worn == null
            || stack.stackSize != 1
            || ItemStack.areItemStacksEqual(stack, worn)) return;
        player.setCurrentItemOrArmor(slot, stack.copy());
        cir.setReturnValue(worn);
    }
}
