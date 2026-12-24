package com.marrybye.retromcrenewed.mixins.late.combat;

import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.combat.CombatConfig;

@Pseudo
@Mixin(targets = "tconstruct.library.tools.Weapon", remap = false)
public abstract class MixinWeapon {

    /**
     * Disables the old sword-style block action on TiC weapons without touching any other right-click action they may
     * expose (bows, special attacks, and so on). This keeps the 1.9+ "swords do not block" rule while staying soft
     * with the rest of Tinkers' Construct.
     */
    @Inject(method = { "getItemUseAction", "func_77661_b" }, at = @At("RETURN"), cancellable = true, remap = false)
    private void combat$getTiCItemUseAction(ItemStack stack, CallbackInfoReturnable<EnumAction> cir) {
        if (CombatConfig.disableSwordBlocking && cir.getReturnValue() == EnumAction.block) {
            cir.setReturnValue(EnumAction.none);
        }
    }
}
