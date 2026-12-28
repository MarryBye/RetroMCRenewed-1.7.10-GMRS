package com.marrybye.retromcrenewed.mixins.early.nature.client;

import net.minecraft.entity.player.InventoryPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nature.client.Scope;

/**
 * What turns the hotbar, the wheel or a button of the gamepad, turns the spyglass while the player looks through it.
 */
@Mixin(InventoryPlayer.class)
public class InventoryPlayerMixin {

    @Inject(method = "changeCurrentItem", at = @At("HEAD"), cancellable = true)
    private void nature$zoom(int direction, CallbackInfo ci) {
        if (!Scope.isActive()) return;
        Scope.zoom(direction);
        ci.cancel();
    }
}
