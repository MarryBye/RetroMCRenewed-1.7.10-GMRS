package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.gui.GuiSlot;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.client.gui.Wheel;

@Mixin(GuiSlot.class)
public abstract class GuiSlotMixin implements Wheel.IList {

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
    public int slotHeight;

    @Shadow
    private void bindAmountScrolled() {}

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void retromc$drawn(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        Wheel.drawn(this);
    }

    /** Leaves the events to the screen, see {@link Wheel}. */
    @ModifyExpressionValue(
        method = "drawScreen",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/settings/GameSettings;touchscreen:Z",
            opcode = Opcodes.GETFIELD))
    private boolean retromc$leaveEvents(boolean isTouchscreen) {
        return true;
    }

    @Override
    public boolean scroll(int mouseX, int mouseY, float steps) {
        if (mouseX < this.left || mouseX >= this.right || mouseY < this.top || mouseY >= this.bottom) return false;
        this.amountScrolled -= steps * this.slotHeight / 2.0F;
        bindAmountScrolled();
        return true;
    }
}
