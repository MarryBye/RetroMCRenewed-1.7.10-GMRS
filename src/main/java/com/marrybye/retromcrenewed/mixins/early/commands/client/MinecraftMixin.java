package com.marrybye.retromcrenewed.mixins.early.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.marrybye.retromcrenewed.modules.commands.client.ClientSpectators;
import com.marrybye.retromcrenewed.modules.commands.client.GameModeKeys;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    /** Clicks of spectators do nothing. */
    @Inject(method = { "func_147115_a", "func_147116_af", "func_147121_ag" }, at = @At("HEAD"), cancellable = true)
    private void commands$onlyWatch(CallbackInfo ci) {
        if (ClientSpectators.isSpectator()) ci.cancel();
    }

    /** F3 shows its information when it is released, unless it was used with another key. */
    @WrapWithCondition(
        method = "runTick",
        at = @At(
            value = "FIELD",
            opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/client/settings/GameSettings;showDebugInfo:Z"))
    private boolean commands$delayOverlay(GameSettings settings, boolean shown) {
        return !GameModeKeys.delaysOverlay();
    }
}
