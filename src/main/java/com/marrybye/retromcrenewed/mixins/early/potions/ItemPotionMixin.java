package com.marrybye.retromcrenewed.mixins.early.potions;

import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.potions.PotionNames;
import com.marrybye.retromcrenewed.modules.potions.PotionType;

/** Name of the potions that 1.7.10 does not have. */
@Mixin(ItemPotion.class)
public abstract class ItemPotionMixin {

    @Inject(method = "getItemStackDisplayName", at = @At("HEAD"), cancellable = true)
    private void potions$name(ItemStack stack, CallbackInfoReturnable<String> cir) {
        if (stack.getItem() == Items.potionitem && PotionType.of(stack) != null)
            cir.setReturnValue(PotionNames.getName(PotionType.isSplash(stack) ? "splash_potion" : "potion", stack));
    }
}
