package com.marrybye.retromcrenewed.mixins.early.weather.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.weather.client.IGuiContainerBounds;
import com.marrybye.retromcrenewed.modules.weather.client.IGuiContainerSlots;
import com.marrybye.retromcrenewed.modules.weather.client.SnowGuiElements;

/** Exposes the panel bounds and slots of every container screen, and draws the snow caps above slots before items. */
@Mixin(GuiContainer.class)
public class MixinGuiContainer implements IGuiContainerBounds, IGuiContainerSlots {

    @Shadow
    protected int guiLeft;
    @Shadow
    protected int guiTop;
    @Shadow
    protected int xSize;
    @Shadow
    protected int ySize;
    @Shadow
    public Container inventorySlots;

    @Unique
    private boolean weather$inForegroundLayer;

    @Override
    public int weather$guiLeft() {
        return guiLeft;
    }

    @Override
    public int weather$guiTop() {
        return guiTop;
    }

    @Override
    public int weather$guiWidth() {
        return xSize;
    }

    @Override
    public int weather$guiHeight() {
        return ySize;
    }

    @Override
    public boolean weather$inForegroundLayer() {
        return weather$inForegroundLayer;
    }

    @Override
    public List<Slot> weather$slots() {
        return inventorySlots == null ? null : inventorySlots.inventorySlots;
    }

    @Inject(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerBackgroundLayer(FII)V",
            shift = At.Shift.AFTER))
    private void weather$drawSlotCaps(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        SnowGuiElements.renderSlotCaps((GuiScreen) (Object) this, guiLeft, guiTop);
    }

    @Inject(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerForegroundLayer(II)V",
            shift = At.Shift.BEFORE))
    private void weather$enterForegroundLayer(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        weather$inForegroundLayer = true;
    }

    @Inject(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerForegroundLayer(II)V",
            shift = At.Shift.AFTER))
    private void weather$leaveForegroundLayer(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        weather$inForegroundLayer = false;
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void weather$protectHeldStack(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        weather$inForegroundLayer = false;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null
            && mc.thePlayer.inventory != null
            && mc.thePlayer.inventory.getItemStack() != null) {
            SnowGuiElements.addOccludingRect(mouseX - 8, mouseY - 8, 16, 16);
        }
    }
}
