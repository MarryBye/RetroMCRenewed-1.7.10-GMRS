package com.marrybye.retromcrenewed.mixins.early.accessories.client;

import java.util.Collections;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.accessories.client.AccessoryPanel;

/** The panel over the slots for armour. */
@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin extends GuiScreen implements AccessoryPanel.Screen {

    @Shadow
    protected int guiLeft;
    @Shadow
    protected int guiTop;

    /** The click was one on an eye, so its release does nothing either. */
    @Unique
    private boolean accessories$isClicked;

    @Shadow
    private void func_146977_a(Slot slot) {}

    @Shadow
    private Slot getSlotAtPosition(int x, int y) {
        throw new AssertionError();
    }

    @Override
    public void accessories$drawSlot(Slot slot) {
        func_146977_a(slot);
    }

    @Unique
    private GuiContainer accessories$self() {
        return (GuiContainer) (Object) this;
    }

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void accessories$update(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        AccessoryPanel.update(accessories$self(), mouseX - this.guiLeft, mouseY - this.guiTop);
    }

    @Inject(method = "isMouseOverSlot", at = @At("HEAD"), cancellable = true)
    private void accessories$isOver(Slot slot, int mouseX, int mouseY, CallbackInfoReturnable<Boolean> cir) {
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        if (AccessoryPanel.covers(accessories$self(), x, y)) cir.setReturnValue(AccessoryPanel.isOver(slot, x, y));
    }

    @Inject(method = "func_146977_a", at = @At("HEAD"), cancellable = true)
    private void accessories$delay(Slot slot, CallbackInfo ci) {
        if (AccessoryPanel.delays(accessories$self(), slot)) ci.cancel();
    }

    @Inject(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerForegroundLayer(II)V",
            shift = At.Shift.AFTER))
    private void accessories$draw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        AccessoryPanel.draw(accessories$self(), mouseX - this.guiLeft, mouseY - this.guiTop);
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void accessories$drawTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        String text = mc.thePlayer.inventory.getItemStack() != null ? null
            : AccessoryPanel.getTooltip(accessories$self(), mouseX - this.guiLeft, mouseY - this.guiTop);
        if (text != null) drawHoveringText(Collections.singletonList(text), mouseX, mouseY, mc.fontRenderer);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void accessories$click(int mouseX, int mouseY, int button, CallbackInfo ci) {
        this.accessories$isClicked = button == 0
            && AccessoryPanel.click(accessories$self(), mouseX - this.guiLeft, mouseY - this.guiTop);
        if (this.accessories$isClicked) ci.cancel();
    }

    @Inject(method = "mouseMovedOrUp", at = @At("HEAD"), cancellable = true)
    private void accessories$release(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (!this.accessories$isClicked || button != 0) return;
        this.accessories$isClicked = false;
        ci.cancel();
    }

    /** A click beside the window throws the item away, but not one on the panel, which stands out. */
    @ModifyExpressionValue(
        method = { "mouseClicked", "mouseMovedOrUp" },
        at = @At(value = "CONSTANT", args = "intValue=-999", ordinal = 0))
    private int accessories$keep(int outside, @Local(argsOnly = true, ordinal = 0) int mouseX,
        @Local(argsOnly = true, ordinal = 1) int mouseY) {
        if (!AccessoryPanel.covers(accessories$self(), mouseX - this.guiLeft, mouseY - this.guiTop)) return outside;
        Slot slot = getSlotAtPosition(mouseX, mouseY);
        return slot == null ? -1 : slot.slotNumber;
    }
}
