package com.marrybye.retromcrenewed.mixins.early.textures.client;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.textures.client.ModernMenu;

import cpw.mods.fml.client.GuiScrollingList;

/** The list of Forge, which many mods use. */
@Mixin(value = GuiScrollingList.class, remap = false)
public abstract class GuiScrollingListMixin {

    @Shadow
    @Final
    protected int top;
    @Shadow
    @Final
    protected int bottom;
    @Shadow
    @Final
    private int right;
    @Shadow
    @Final
    protected int left;
    @Shadow
    @Final
    protected int listWidth;
    @Shadow
    private float scrollDistance;

    @Shadow
    protected abstract int getContentHeight();

    @Inject(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/client/GuiScrollingList;applyScrollLimits()V",
            shift = At.Shift.AFTER))
    private void textures$drawBackground(CallbackInfo ci) {
        if (!ModernMenu.isActive()) return;
        ModernMenu.drawListBackground(this.left, this.top, this.right, this.bottom, (int) this.scrollDistance);
    }

    /** The background in a world. */
    @WrapOperation(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lcpw/mods/fml/client/GuiScrollingList;drawGradientRect(IIIIII)V"))
    private void textures$noGradient(GuiScrollingList list, int left, int top, int right, int bottom, int from, int to,
        Operation<Void> original) {
        if (!ModernMenu.isActive()) original.call(list, left, top, right, bottom, from, to);
    }

    /** The background without a world. It cannot be left out, so it is empty. */
    @WrapOperation(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/Tessellator;addVertexWithUV(DDDDD)V",
            remap = true),
        slice = @org.spongepowered.asm.mixin.injection.Slice(
            to = @At(
                value = "INVOKE",
                target = "Lcpw/mods/fml/client/GuiScrollingList;func_27260_a(IILnet/minecraft/client/renderer/Tessellator;)V")))
    private void textures$noDirt(net.minecraft.client.renderer.Tessellator tessellator, double x, double y, double z,
        double u, double v, Operation<Void> original) {
        if (ModernMenu.isActive()) original.call(tessellator, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
        else original.call(tessellator, x, y, z, u, v);
    }

    @Inject(method = "drawScreen", at = @At(value = "CONSTANT", args = "intValue=2929"))
    private void textures$endOfEntries(CallbackInfo ci) {
        if (ModernMenu.isActive()) ModernMenu.stopClipping();
    }

    @Inject(
        method = "drawScreen",
        at = @At(value = "FIELD", target = "Lcpw/mods/fml/client/GuiScrollingList;field_27262_q:Z"))
    private void textures$startOfEntries(CallbackInfo ci) {
        if (ModernMenu.isActive()) ModernMenu.startClipping(this.left, this.top, this.right, this.bottom);
    }

    @Inject(method = "overlayBackground", at = @At("HEAD"), cancellable = true)
    private void textures$noOverlay(CallbackInfo ci) {
        if (ModernMenu.isActive()) ci.cancel();
    }

    /** The shadows at both ends and the old scrollbar. */
    @ModifyArg(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/Tessellator;setColorRGBA_I(II)V",
            remap = true),
        index = 1)
    private int textures$hide(int alpha) {
        return ModernMenu.isActive() ? 0 : alpha;
    }

    @Inject(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lcpw/mods/fml/client/GuiScrollingList;func_27257_b(II)V"))
    private void textures$drawScrollbar(CallbackInfo ci) {
        if (!ModernMenu.isActive()) return;
        ModernMenu.drawSeparators(this.left, this.top, this.right, this.bottom);
        ModernMenu.drawScrollbar(
            this.left + this.listWidth - 6,
            this.top,
            this.bottom,
            getContentHeight(),
            getContentHeight() - (this.bottom - this.top - 4),
            this.scrollDistance);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }
}
