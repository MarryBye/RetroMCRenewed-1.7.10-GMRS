package com.marrybye.retromcrenewed.mixins.early.tooltips.client;

import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.IconText;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.Tooltips;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {

    @WrapMethod(method = "drawHoveringText", remap = false)
    private void tooltips$draw(List<String> lines, int x, int y, FontRenderer font, Operation<Void> original) {
        if (Tooltips.replacesOthers() && lines != null && font != null) Tooltips.drawForGame(lines, x, y, font);
        else original.call(tooltips$toWords(lines), x, y, font);
    }

    /** The game itself cannot draw our pictures. Lists of other mods stay the same object. */
    @Unique
    private static List<String> tooltips$toWords(List<String> lines) {
        if (lines == null || lines.stream()
            .noneMatch(IconText::hasIcons)) return lines;
        return lines.stream()
            .map(IconText::toWords)
            .collect(Collectors.toList());
    }
}
