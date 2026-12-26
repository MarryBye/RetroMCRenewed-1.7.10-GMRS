package com.marrybye.retromcrenewed.mixins.early.common.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.gui.Wheel;

import cpw.mods.fml.client.GuiScrollingList;

/** The lists of Forge, such as that of the mods. */
@Mixin(value = GuiScrollingList.class, remap = false)
public abstract class GuiScrollingListMixin implements Wheel.IList {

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
    @Final
    protected int slotHeight;
    @Shadow
    private float scrollDistance;

    @Shadow
    private void applyScrollLimits() {}

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void retromc$drawn(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        Wheel.drawn(this);
    }

    /** Leaves the events to the screen. The list would swallow clicks on buttons as well. */
    @WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;next()Z"))
    private boolean retromc$leaveEvents(Operation<Boolean> original) {
        return false;
    }

    @Override
    public boolean scroll(int mouseX, int mouseY, float steps) {
        if (mouseX < this.left || mouseX >= this.left + this.listWidth || mouseY < this.top || mouseY >= this.bottom)
            return false;
        this.scrollDistance -= steps * this.slotHeight / 2.0F;
        applyScrollLimits();
        return true;
    }
}
