package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyModifier;

/**
 * Supports binding {@link KeyModifier} combinations ({@code CTRL + F}, {@code SHIFT + X}, {@code ALT + R}) as well as
 * standalone modifier keys (e.g. {@code LSHIFT} for Sneak) inside {@link GuiControls}.
 */
@Mixin(GuiControls.class)
public abstract class GuiControlsMixin {

    @Shadow
    public KeyBinding buttonId;

    @Shadow
    public long field_152177_g;

    @Shadow
    private GameSettings options;

    @Unique
    private int menu$pendingModifierKey;

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void menu$keyTypedWithModifier(char typedChar, int keyCode, CallbackInfo ci) {
        if (this.buttonId == null) {
            this.menu$pendingModifierKey = 0;
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            KeyBindingExt.setModifier(this.buttonId, KeyModifier.NONE);
            this.options.setOptionKeyBinding(this.buttonId, 0);
            this.buttonId = null;
            this.menu$pendingModifierKey = 0;
            this.field_152177_g = Minecraft.getSystemTime();
            KeyBinding.resetKeyBindingArrayAndHash();
            ci.cancel();
            return;
        }
        if (KeyModifier.isModifierKey(keyCode)) {
            // Remember the modifier key; if released alone (checked in tick) or pressed twice, bind it standalone.
            if (this.menu$pendingModifierKey == keyCode) {
                finishBind(KeyModifier.NONE, keyCode);
            } else {
                this.menu$pendingModifierKey = keyCode;
            }
            ci.cancel();
            return;
        }
        KeyModifier mod = KeyModifier.activeModifier();
        if (mod == KeyModifier.NONE && this.menu$pendingModifierKey != 0) {
            mod = KeyModifier.fromKeyCode(this.menu$pendingModifierKey);
        }
        finishBind(mod, keyCode);
        ci.cancel();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void menu$mouseClickedWithModifier(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (this.buttonId == null) return;
        KeyModifier mod = KeyModifier.activeModifier();
        finishBind(mod, -100 + mouseButton);
        ci.cancel();
    }

    @Inject(method = "actionPerformed", at = @At("TAIL"))
    private void menu$resetAllModifiers(GuiButton button, CallbackInfo ci) {
        if (button != null && button.id == 201) {
            KeyBindingExt.clearAllModifiers();
        }
    }

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void menu$commitReleasedModifier(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (this.buttonId == null) {
            this.menu$pendingModifierKey = 0;
            return;
        }
        if (this.menu$pendingModifierKey != 0 && Keyboard.isCreated()
            && !Keyboard.isKeyDown(this.menu$pendingModifierKey)) {
            finishBind(KeyModifier.NONE, this.menu$pendingModifierKey);
        }
    }

    @Unique
    private void finishBind(KeyModifier modifier, int keyCode) {
        KeyBindingExt.setModifier(this.buttonId, modifier);
        this.options.setOptionKeyBinding(this.buttonId, keyCode);
        this.buttonId = null;
        this.menu$pendingModifierKey = 0;
        this.field_152177_g = Minecraft.getSystemTime();
        KeyBinding.resetKeyBindingArrayAndHash();
    }
}
