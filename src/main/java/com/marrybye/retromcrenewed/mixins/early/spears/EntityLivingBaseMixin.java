package com.marrybye.retromcrenewed.mixins.early.spears;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.spears.ItemSpear;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {

    private static final int SWING_TICKS = 6;

    @Shadow
    public abstract ItemStack getHeldItem();

    /** The attack animation of a spear takes as long as its attack. */
    @ModifyReturnValue(method = "getArmSwingAnimationEnd", at = @At("RETURN"))
    private int spears$getSwingTicks(int ticks) {
        ItemSpear spear = ItemSpear.of(this.getHeldItem());
        return spear == null || Offhand.isSwinging((EntityLivingBase) (Object) this) ? ticks
            : Math.max(1, ticks - SWING_TICKS + spear.stats.getSwingTicks());
    }
}
