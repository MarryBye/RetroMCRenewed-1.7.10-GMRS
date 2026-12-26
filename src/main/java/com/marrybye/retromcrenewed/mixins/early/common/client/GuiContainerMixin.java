package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.util.Collections;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;

/** The panels of {@link SlotPanels}. */
@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin extends GuiScreen implements SlotPanels.Screen {

    @Shadow
    protected int guiLeft;
    @Shadow
    protected int guiTop;

    /** The panel has done something with the click of this button, so its release does nothing either. */
    @Unique
    private int common$clicked = -1;

    @Shadow
    private void func_146977_a(Slot slot) {}

    @Shadow
    private Slot getSlotAtPosition(int x, int y) {
        throw new AssertionError();
    }

    @Override
    public void common$drawSlot(Slot slot) {
        func_146977_a(slot);
    }

    @Override
    public void common$drawItemTooltip(ItemStack stack, int x, int y) {
        renderToolTip(stack, x, y);
    }

    @Override
    public void common$drawTextTooltip(String text, int x, int y) {
        drawHoveringText(Collections.singletonList(text), x, y, Minecraft.getMinecraft().fontRenderer);
    }

    @Override
    public int common$getLeft() {
        return this.guiLeft;
    }

    @Override
    public int common$getTop() {
        return this.guiTop;
    }

    @Unique
    private GuiContainer common$self() {
        return (GuiContainer) (Object) this;
    }

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void common$updatePanels(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        SlotPanels.update(common$self(), mouseX - this.guiLeft, mouseY - this.guiTop);
    }

    @Inject(method = "isMouseOverSlot", at = @At("HEAD"), cancellable = true)
    private void common$isOver(Slot slot, int mouseX, int mouseY, CallbackInfoReturnable<Boolean> cir) {
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        if (SlotPanels.covers(common$self(), x, y)) cir.setReturnValue(SlotPanels.isOver(slot, x, y));
    }

    @Inject(method = "func_146977_a", at = @At("HEAD"), cancellable = true)
    private void common$delay(Slot slot, CallbackInfo ci) {
        if (SlotPanels.delays(common$self(), slot)) ci.cancel();
    }

    /** After the lists of Not Enough Items, which it draws right behind the foreground. */
    @Inject(
        method = "drawScreen",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;thePlayer:Lnet/minecraft/client/entity/EntityClientPlayerMP;",
            ordinal = 0))
    private void common$drawPanels(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        SlotPanels.draw(common$self(), mouseX - this.guiLeft, mouseY - this.guiTop);
    }

    @ModifyArg(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;renderToolTip(Lnet/minecraft/item/ItemStack;II)V"),
        index = 2)
    private int common$moveTooltip(int mouseY) {
        return SlotPanels.getTooltipY(common$self(), mouseY);
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void common$drawPanelTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        SlotPanels.drawTooltip(common$self(), mouseX - this.guiLeft, mouseY - this.guiTop);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void common$click(int mouseX, int mouseY, int button, CallbackInfo ci) {
        this.common$clicked = -1;
        if (!SlotPanels.click(common$self(), mouseX - this.guiLeft, mouseY - this.guiTop, button)) return;
        this.common$clicked = button;
        ci.cancel();
    }

    @Inject(method = "mouseMovedOrUp", at = @At("HEAD"), cancellable = true)
    private void common$release(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (button < 0 || button != this.common$clicked) return;
        this.common$clicked = -1;
        ci.cancel();
    }

    /** A click beside the window throws the item away, but not one on a panel that stands out. */
    @ModifyExpressionValue(
        method = { "mouseClicked", "mouseMovedOrUp" },
        at = @At(value = "CONSTANT", args = "intValue=-999", ordinal = 0))
    private int common$keep(int outside, @Local(argsOnly = true, ordinal = 0) int mouseX,
        @Local(argsOnly = true, ordinal = 1) int mouseY) {
        if (!SlotPanels.covers(common$self(), mouseX - this.guiLeft, mouseY - this.guiTop)) return outside;
        Slot slot = getSlotAtPosition(mouseX, mouseY);
        return slot == null ? -1 : slot.slotNumber;
    }
}
