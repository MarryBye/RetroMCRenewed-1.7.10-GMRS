package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.awt.Point;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;

/**
 * Not Enough Items throws the held item away, or deletes it, when its lists beside the window are clicked, and
 * describes what is in them. A panel with slots that covers them comes first.
 */
@Pseudo
@Mixin(targets = "codechicken.nei.guihook.GuiContainerManager", remap = false)
public abstract class GuiContainerManagerMixin {

    @Shadow
    public GuiContainer window;

    @Unique
    private static boolean common$isCovered(GuiContainer gui, int mouseX, int mouseY) {
        SlotPanels.Screen screen = (SlotPanels.Screen) gui;
        return SlotPanels.covers(gui, mouseX - screen.common$getLeft(), mouseY - screen.common$getTop());
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void common$leaveToPanel(int mouseX, int mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (common$isCovered(this.window, mouseX, mouseY)) cir.setReturnValue(false);
    }

    /** The first loop asks the lists for their tooltips. */
    @ModifyExpressionValue(
        method = "renderToolTips",
        at = @At(value = "INVOKE", target = "Ljava/util/Iterator;hasNext()Z", ordinal = 0))
    private boolean common$hideTooltips(boolean hasNext, @Local(argsOnly = true, ordinal = 0) int mouseX,
        @Local(argsOnly = true, ordinal = 1) int mouseY) {
        return hasNext && !common$isCovered(this.window, mouseX, mouseY);
    }

    /** Asks the lists first, then the slots of the window. */
    @ModifyExpressionValue(
        method = "getStackMouseOver",
        at = @At(value = "INVOKE", target = "Ljava/util/Iterator;hasNext()Z", ordinal = 0))
    private static boolean common$hideItems(boolean hasNext, @Local(argsOnly = true) GuiContainer gui,
        @Local Point mouse) {
        return hasNext && !common$isCovered(gui, mouse.x, mouse.y);
    }
}
