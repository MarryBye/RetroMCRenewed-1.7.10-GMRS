package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.entity.GameModes;

@Mixin(EntityPlayer.class)
public class EntityPlayerMixin {

    /** Spectators pick up nothing and are not hit. */
    @Inject(method = "collideWithPlayer", at = @At("HEAD"), cancellable = true)
    private void commands$passThrough(Entity entity, CallbackInfo ci) {
        if (GameModes.isSpectator(this)) ci.cancel();
    }
}
