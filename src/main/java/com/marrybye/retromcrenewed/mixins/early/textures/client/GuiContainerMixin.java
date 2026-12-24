package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;

/** The slot under the mouse, which has a part behind the item and one in front of it. */
@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin {

    @Shadow
    private boolean isMouseOverSlot(Slot slot, int mouseX, int mouseY) {
        throw new AssertionError();
    }

    @WrapOperation(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;func_146977_a(Lnet/minecraft/inventory/Slot;)V"))
    private void textures$drawBack(GuiContainer screen, Slot slot, Operation<Void> original,
        @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
        if (ModernGui.hasWidgets() && slot.func_111238_b() && isMouseOverSlot(slot, mouseX, mouseY)) {
            boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_LIGHTING);
            ModernGui.SLOT_BACK.draw(slot.xDisplayPosition - 4, slot.yDisplayPosition - 4, 24, 24);
            GL11.glDisable(GL11.GL_BLEND);
            if (lighting) GL11.glEnable(GL11.GL_LIGHTING);
        }
        original.call(screen, slot);
    }

    @WrapOperation(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGradientRect(IIIIII)V"))
    private void textures$drawFront(GuiContainer screen, int left, int top, int right, int bottom, int from, int to,
        Operation<Void> original) {
        if (ModernGui.hasWidgets()) {
            ModernGui.SLOT_FRONT.draw(left - 4, top - 4, 24, 24);
            GL11.glDisable(GL11.GL_BLEND);
        } else {
            original.call(screen, left, top, right, bottom, from, to);
        }
    }
}
