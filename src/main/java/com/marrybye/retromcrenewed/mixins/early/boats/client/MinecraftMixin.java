package com.marrybye.retromcrenewed.mixins.early.boats.client;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.boats.client.BoatsClientModule;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    /** Attacking and using something. */
    @Inject(method = { "func_147116_af", "func_147121_ag" }, at = @At("HEAD"), cancellable = true)
    private void boats$keepRowing(CallbackInfo ci) {
        if (BoatsClientModule.isRowing()) ci.cancel();
    }
}
