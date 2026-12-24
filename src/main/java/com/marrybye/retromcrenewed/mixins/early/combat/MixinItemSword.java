package com.marrybye.retromcrenewed.mixins.early.combat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.combat.CombatConfig;

@Mixin(ItemSword.class)
public abstract class MixinItemSword {

    @Inject(method = "getItemUseAction", at = @At("RETURN"), cancellable = true)
    private void combat$getItemUseAction(ItemStack stack, CallbackInfoReturnable<EnumAction> cir) {
        if (CombatConfig.disableSwordBlocking && cir.getReturnValue() == EnumAction.block) {
            cir.setReturnValue(EnumAction.none);
        }
    }

    @Inject(method = "getMaxItemUseDuration", at = @At("HEAD"), cancellable = true)
    private void combat$getMaxItemUseDuration(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!CombatConfig.disableSwordBlocking || stack == null || !(stack.getItem() instanceof ItemSword)) {
            return;
        }
        Item item = stack.getItem();
        if (usesVanillaSwordUse(item)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void combat$onItemRightClick(ItemStack stack, World world, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (!CombatConfig.disableSwordBlocking || stack == null || !(stack.getItem() instanceof ItemSword)) {
            return;
        }
        Item item = stack.getItem();
        if (usesVanillaSwordUse(item) || item.getItemUseAction(stack) == EnumAction.block
            || item.getClass() == ItemSword.class) {
            cir.setReturnValue(stack);
        }
    }

    private static boolean usesVanillaSwordUse(Item item) {
        if (item.getClass() == ItemSword.class) {
            return true;
        }
        try {
            return item.getClass()
                .getMethod("onItemRightClick", ItemStack.class, World.class, EntityPlayer.class)
                .getDeclaringClass() == ItemSword.class;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
