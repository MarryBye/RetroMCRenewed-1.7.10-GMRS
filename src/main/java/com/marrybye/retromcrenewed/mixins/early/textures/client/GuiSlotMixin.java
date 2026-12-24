package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.textures.client.ModernMenu;

@Mixin(GuiSlot.class)
public abstract class GuiSlotMixin {

    @Shadow
    public int top;
    @Shadow
    public int bottom;
    @Shadow
    public int left;
    @Shadow
    public int right;
    @Shadow
    private float amountScrolled;

    @Shadow
    protected abstract int getContentHeight();

    @Shadow
    protected abstract int getScrollBarX();

    @Shadow
    public abstract int func_148135_f();

    @Inject(method = "drawContainerBackground", at = @At("HEAD"), cancellable = true, remap = false)
    private void textures$drawBackground(Tessellator tessellator, CallbackInfo ci) {
        if (!ModernMenu.isActive()) return;
        ModernMenu.drawListBackground(this.left, this.top, this.right, this.bottom, (int) this.amountScrolled);
        ci.cancel();
    }

    @WrapOperation(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiSlot;drawListHeader(IILnet/minecraft/client/renderer/Tessellator;)V"))
    private void textures$clipHeader(GuiSlot list, int x, int y, Tessellator tessellator, Operation<Void> original) {
        if (ModernMenu.isActive()) ModernMenu.startClipping(this.left, this.top, this.right, this.bottom);
        original.call(list, x, y, tessellator);
        if (ModernMenu.isActive()) ModernMenu.stopClipping();
    }

    @WrapOperation(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiSlot;drawSelectionBox(IIII)V"))
    private void textures$clipEntries(GuiSlot list, int x, int y, int mouseX, int mouseY, Operation<Void> original) {
        if (ModernMenu.isActive()) ModernMenu.startClipping(this.left, this.top, this.right, this.bottom);
        original.call(list, x, y, mouseX, mouseY);
        if (ModernMenu.isActive()) ModernMenu.stopClipping();
    }

    @Inject(method = "overlayBackground", at = @At("HEAD"), cancellable = true)
    private void textures$noDirt(CallbackInfo ci) {
        if (ModernMenu.isActive()) ci.cancel();
    }

    /** The shadows at both ends and the old scrollbar. */
    @ModifyArg(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;setColorRGBA_I(II)V"),
        index = 1)
    private int textures$hide(int alpha) {
        return ModernMenu.isActive() ? 0 : alpha;
    }

    @Inject(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiSlot;func_148142_b(II)V"))
    private void textures$drawScrollbar(CallbackInfo ci) {
        if (!ModernMenu.isActive()) return;
        ModernMenu.drawSeparators(this.left, this.top, this.right, this.bottom);
        ModernMenu.drawScrollbar(
            getScrollBarX(),
            this.top,
            this.bottom,
            getContentHeight(),
            func_148135_f(),
            this.amountScrolled);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }
}
