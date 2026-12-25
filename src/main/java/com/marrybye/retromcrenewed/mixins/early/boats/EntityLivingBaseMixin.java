package com.marrybye.retromcrenewed.mixins.early.boats;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.boats.entity.EntityBoatSeat;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {

    @Inject(method = "dismountEntity", at = @At("HEAD"), cancellable = true)
    private void boats$dismount(Entity vehicle, CallbackInfo ci) {
        EntityModernBoat boat = vehicle instanceof EntityBoatSeat seat ? seat.getBoat()
            : vehicle instanceof EntityModernBoat ? (EntityModernBoat) vehicle : null;
        if (boat == null) return;
        boat.dismount((EntityLivingBase) (Object) this);
        ci.cancel();
    }
}
