package com.marrybye.retromcrenewed.mixins.early.cursor.client;

import net.minecraft.client.gui.GuiSlot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.cursor.client.CursorAreas;

@Mixin(GuiSlot.class)
public abstract class GuiSlotMixin {

    @Shadow
    public int top;
    @Shadow
    public int bottom;
    @Shadow
    private float initialClickY;
    @Shadow
    private float scrollMultiplier;

    @Shadow
    protected abstract int getScrollBarX();

    @Shadow
    public abstract int func_148135_f();

    /** The factor is negative only while the scrollbar is dragged and not the list. */
    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void cursor$request(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (func_148135_f() <= 0) return;
        boolean scrolling = this.initialClickY >= 0.0F && this.scrollMultiplier < 0.0F;
        CursorAreas.scrollbar(mouseX, mouseY, getScrollBarX(), this.top, this.bottom, scrolling);
    }
}
