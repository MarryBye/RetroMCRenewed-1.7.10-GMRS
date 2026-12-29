package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.common.client.gui.DrawnAreas;
import com.marrybye.retromcrenewed.common.client.gui.SelfDrawnScreens;
import com.marrybye.retromcrenewed.common.client.gui.Wheel;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.Tooltips;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {

    @WrapWithCondition(
        method = "handleInput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;handleMouseInput()V"))
    private boolean retromc$scroll(GuiScreen screen) {
        return !Tooltips.handleWheel() && !Wheel.handle(screen) && !SelfDrawnScreens.handleMouse(screen);
    }

    @WrapWithCondition(
        method = "handleInput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;handleKeyboardInput()V"))
    private boolean common$type(GuiScreen screen) {
        return !SelfDrawnScreens.handleKey(screen);
    }

    /** A tooltip is no part of the screen that EMI has to make room for. */
    @WrapMethod(method = "drawHoveringText", remap = false)
    private void common$pauseAreas(List<?> lines, int x, int y, FontRenderer font, Operation<Void> original) {
        DrawnAreas.pause(() -> original.call(lines, x, y, font));
    }
}
