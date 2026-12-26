package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;

/**
 * Not Enough Items throws the held item away, or deletes it, when its lists beside the window are clicked. A panel with
 * slots that covers them comes first.
 */
@Pseudo
@Mixin(targets = "codechicken.nei.guihook.GuiContainerManager", remap = false)
public abstract class GuiContainerManagerMixin {

    @Shadow
    public GuiContainer window;

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void common$leaveToPanel(int mouseX, int mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        SlotPanels.Screen screen = (SlotPanels.Screen) this.window;
        if (SlotPanels.covers(this.window, mouseX - screen.common$getLeft(), mouseY - screen.common$getTop()))
            cir.setReturnValue(false);
    }
}
