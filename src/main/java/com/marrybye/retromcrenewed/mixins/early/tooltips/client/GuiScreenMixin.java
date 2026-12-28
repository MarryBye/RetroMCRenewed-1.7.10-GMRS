package com.marrybye.retromcrenewed.mixins.early.tooltips.client;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.Tooltips;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {

    @WrapMethod(method = "drawHoveringText", remap = false)
    private void tooltips$draw(List<String> lines, int x, int y, FontRenderer font, Operation<Void> original) {
        if (Tooltips.replacesOthers() && lines != null && font != null) Tooltips.drawForGame(lines, x, y, font);
        else original.call(lines, x, y, font);
    }
}
