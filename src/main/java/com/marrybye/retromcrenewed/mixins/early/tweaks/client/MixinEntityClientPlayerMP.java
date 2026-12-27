package com.marrybye.retromcrenewed.mixins.early.tweaks.client;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.tweaks.client.WorldEntry;

/** LocalPlayer.tick of 26.4 does nothing before the world is loaded. */
@Mixin(EntityClientPlayerMP.class)
public abstract class MixinEntityClientPlayerMP {

    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
    private void tweaks$waitForLand(CallbackInfo ci) {
        if (WorldEntry.holds((Entity) (Object) this)) ci.cancel();
    }
}
