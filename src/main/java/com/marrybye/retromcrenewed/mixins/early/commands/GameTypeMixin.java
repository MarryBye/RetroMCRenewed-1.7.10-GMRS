package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.world.WorldSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.entity.GameModes;

@Mixin(WorldSettings.GameType.class)
public class GameTypeMixin {

    @Inject(method = "configurePlayerCapabilities", at = @At("RETURN"))
    private void commands$spectator(PlayerCapabilities capabilities, CallbackInfo ci) {
        if (!GameModes.isSpectator((WorldSettings.GameType) (Object) this)) return;
        capabilities.allowFlying = true;
        capabilities.isFlying = true;
        capabilities.disableDamage = true;
        capabilities.isCreativeMode = false;
        capabilities.allowEdit = false;
    }

    /** The game asks this to know whether blocks are protected from the player. */
    @Inject(method = "isAdventure", at = @At("HEAD"), cancellable = true)
    private void commands$protectBlocks(CallbackInfoReturnable<Boolean> cir) {
        if (GameModes.isSpectator((WorldSettings.GameType) (Object) this)) cir.setReturnValue(true);
    }
}
