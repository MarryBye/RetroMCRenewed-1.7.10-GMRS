package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemGlassBottle;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.end.dragon.DragonBreath;

@Mixin(ItemGlassBottle.class)
public abstract class ItemGlassBottleMixin {

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void end$collectBreath(ItemStack stack, World world, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (!world.isRemote && DragonBreath.collect(stack, player)) cir.setReturnValue(stack);
    }
}
