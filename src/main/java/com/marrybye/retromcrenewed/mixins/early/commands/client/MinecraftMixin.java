package com.marrybye.retromcrenewed.mixins.early.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.commands.client.ClientSpectators;
import com.marrybye.retromcrenewed.modules.commands.client.GameModeKeys;
import com.marrybye.retromcrenewed.modules.commands.client.SpectatorHud;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Shadow
    private int rightClickDelayTimer;

    @Inject(method = "func_147115_a", at = @At("HEAD"), cancellable = true)
    private void commands$digNothing(CallbackInfo ci) {
        if (ClientSpectators.isSpectator()) ci.cancel();
    }

    @Inject(method = "func_147116_af", at = @At("HEAD"), cancellable = true)
    private void commands$watch(CallbackInfo ci) {
        if (!ClientSpectators.isSpectator()) return;
        ClientSpectators.attack();
        ci.cancel();
    }

    @Inject(method = "func_147121_ag", at = @At("HEAD"), cancellable = true)
    private void commands$look(CallbackInfo ci) {
        if (!ClientSpectators.isSpectator()) return;
        this.rightClickDelayTimer = 4;
        ClientSpectators.use();
        ci.cancel();
    }

    @Inject(method = "func_147112_ai", at = @At("HEAD"), cancellable = true)
    private void commands$pick(CallbackInfo ci) {
        if (!ClientSpectators.isSpectator()) return;
        SpectatorHud.act();
        ci.cancel();
    }

    @ModifyExpressionValue(
        method = "runTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/settings/KeyBinding;isPressed()Z", ordinal = 0))
    private boolean commands$selectInMenu(boolean pressed, @Local(ordinal = 0) int slot) {
        if (!pressed || !ClientSpectators.isSpectator()) return pressed;
        SpectatorHud.select(slot);
        return false;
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
