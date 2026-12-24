package com.marrybye.retromcrenewed.mixins.early.cursor.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.cursor.client.CursorAreas;

import cpw.mods.fml.client.GuiScrollingList;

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
    protected int left;
    @Shadow
    @Final
    protected int listWidth;
    @Shadow
    private float initialMouseClickY;
    @Shadow
    private float scrollFactor;

    @Shadow
    protected abstract int getContentHeight();

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void cursor$request(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (getContentHeight() <= this.bottom - this.top - 4) return;
        boolean scrolling = this.initialMouseClickY >= 0.0F && this.scrollFactor < 0.0F;
        CursorAreas.scrollbar(mouseX, mouseY, this.left + this.listWidth - 6, this.top, this.bottom, scrolling);
    }
}
