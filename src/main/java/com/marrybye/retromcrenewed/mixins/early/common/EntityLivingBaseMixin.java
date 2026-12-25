package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.entity.EntitySeat;
import com.marrybye.retromcrenewed.common.entity.ISeatVehicle;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {

    @Inject(method = "dismountEntity", at = @At("HEAD"), cancellable = true)
    private void common$dismount(Entity vehicle, CallbackInfo ci) {
        if (vehicle instanceof EntitySeat seat) vehicle = seat.getVehicle();
        if (!(vehicle instanceof ISeatVehicle seats)) return;
        seats.dismount((EntityLivingBase) (Object) this);
        ci.cancel();
    }
}
