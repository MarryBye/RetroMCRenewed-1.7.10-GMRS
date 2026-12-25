package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFirework;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.end.Rockets;
import com.marrybye.retromcrenewed.modules.movement.Gliding;

@Mixin(ItemFirework.class)
public abstract class ItemFireworkMixin extends Item {

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void end$keepForGliding(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (Gliding.isGliding(player)) cir.setReturnValue(false);
    }

    /** ItemFirework does not have this method itself. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return Gliding.isGliding(player) ? Rockets.boost(stack, world, player) : stack;
    }
}
