package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.util.List;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;

/**
 * NonConflictKeys + KeyModifier dispatch on vanilla {@link KeyBinding}. Replaces single-entry hash dispatch with
 * multi-binding context- and modifier-aware dispatch so compatible bindings sharing a key work side by side.
 */
@Mixin(KeyBinding.class)
public abstract class KeyBindingMixin implements KeyBindingExt.Access {

    @Shadow
    @Final
    private static List<KeyBinding> keybindArray;

    @Shadow
    private boolean pressed;

    @Shadow
    private int pressTime;

    @Override
    public void common$setPressed(boolean pressed) {
        this.pressed = pressed;
    }

    @Override
    public void common$incrementPressTime() {
        this.pressTime++;
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void common$add(CallbackInfo ci) {
        KeyBindingExt.add((KeyBinding) (Object) this);
    }

    @Inject(method = "onTick", at = @At("HEAD"), cancellable = true)
    private static void common$onTick(int keyCode, CallbackInfo ci) {
        if (KeyBindingExt.dispatchTick(keyCode)) ci.cancel();
    }

    @Inject(method = "setKeyBindState", at = @At("HEAD"), cancellable = true)
    private static void common$setKeyBindState(int keyCode, boolean pressed, CallbackInfo ci) {
        if (KeyBindingExt.dispatchState(keyCode, pressed)) ci.cancel();
    }

    @Inject(method = "resetKeyBindingArrayAndHash", at = @At("TAIL"))
    private static void common$rebuildLookup(CallbackInfo ci) {
        KeyBindingExt.rebuildLookup(keybindArray);
    }
}
