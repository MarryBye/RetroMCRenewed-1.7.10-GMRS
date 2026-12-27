package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiKeyBindingList;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyModifier;
import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;
import com.marrybye.retromcrenewed.modules.menu.client.screen.KeyRows;

@Mixin(GuiKeyBindingList.KeyEntry.class)
public abstract class KeyEntryMixin {

    @Shadow
    @Final
    private KeyBinding field_148282_b;
    @Shadow
    @Final
    private String field_148283_c;
    @Shadow
    @Final
    private GuiButton btnChangeKeyBinding;
    @Shadow
    @Final
    private GuiButton btnReset;

    @Inject(method = "drawEntry", at = @At("HEAD"), cancellable = true)
    private void menu$draw(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX,
        int mouseY, boolean hovered, CallbackInfo ci) {
        if (!MenuConfig.modernScreens) return;
        KeyRows.draw(
            this.field_148282_b,
            this.field_148283_c,
            this.btnChangeKeyBinding,
            this.btnReset,
            x,
            y,
            mouseX,
            mouseY);
        ci.cancel();
    }

    @Inject(method = "mousePressed", at = @At("HEAD"))
    private void menu$resetModifier(int slotIndex, int x, int y, int mouseEvent, int relativeX, int relativeY,
        org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        if (this.btnReset != null && this.btnReset.mousePressed(net.minecraft.client.Minecraft.getMinecraft(), x, y)) {
            KeyBindingExt.setModifier(this.field_148282_b, KeyModifier.NONE);
        }
    }
}
