package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovementInput;
import net.minecraft.util.MovementInputFromOptions;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadState;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;

/** Applies smooth analog left-stick movement while in gamepad mode. */
@Mixin(MovementInputFromOptions.class)
public abstract class MovementInputMixin extends MovementInput {

    @Inject(method = "updatePlayerMoveState", at = @At("TAIL"))
    private void common$applyGamepadStick(CallbackInfo ci) {
        if (!InputModeManager.isGamepadMode() || Minecraft.getMinecraft().currentScreen != null) return;
        GamepadState state = InputModeManager.state();
        if (state.leftX != 0.0F || state.leftY != 0.0F) {
            this.moveStrafe = -state.leftX;
            this.moveForward = -state.leftY;
            if (this.sneak) {
                this.moveStrafe *= 0.3F;
                this.moveForward *= 0.3F;
            }
        }
    }
}
