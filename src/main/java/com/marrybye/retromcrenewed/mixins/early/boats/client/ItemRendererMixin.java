package com.marrybye.retromcrenewed.mixins.early.boats.client;

import net.minecraft.client.renderer.ItemRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.boats.client.BoatsClientModule;

/** Before the one of the combat module, which replaces the method. */
@Mixin(value = ItemRenderer.class, priority = 900)
public abstract class ItemRendererMixin {

    @Shadow
    private float equippedProgress;
    @Shadow
    private float prevEquippedProgress;

    @Inject(method = "updateEquippedItem", at = @At("HEAD"), cancellable = true)
    private void boats$lowerHands(CallbackInfo ci) {
        if (!BoatsClientModule.isRowing()) return;
        this.prevEquippedProgress = this.equippedProgress;
        this.equippedProgress = Math.max(this.equippedProgress - 0.4F, 0);
        ci.cancel();
    }
}
