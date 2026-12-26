package com.marrybye.retromcrenewed.mixins.early.tweaks;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.util.StatCollector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Enchantment.getFullname of 26.4: no number for the only level of an enchantment. */
@Mixin(Enchantment.class)
public abstract class MixinEnchantment {

    @Shadow
    public abstract int getMaxLevel();

    @Shadow
    public abstract String getName();

    @Inject(method = "getTranslatedName", at = @At("HEAD"), cancellable = true)
    private void tweaks$hideOnlyLevel(int level, CallbackInfoReturnable<String> cir) {
        if (level == 1 && getMaxLevel() == 1) cir.setReturnValue(StatCollector.translateToLocal(getName()));
    }
}
