package com.marrybye.retromcrenewed.mixins.early.armorstand;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.armorstand.EntityArmorStand;

/** Dispensers dress armour stands as well. */
@Mixin(targets = "net.minecraft.command.IEntitySelector$ArmoredMob")
public abstract class ArmoredMobMixin {

    @Shadow
    @Final
    private ItemStack field_96567_c;

    @ModifyReturnValue(method = "isEntityApplicable", at = @At("RETURN"))
    private boolean armorstand$isApplicable(boolean applicable, Entity entity) {
        return applicable || entity instanceof EntityArmorStand stand && stand.isEntityAlive()
            && stand.getEquipmentInSlot(net.minecraft.entity.EntityLiving.getArmorPosition(this.field_96567_c)) == null;
    }
}
