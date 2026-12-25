package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiKeyBindingList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;
import com.marrybye.retromcrenewed.modules.menu.client.screen.KeyRows;

@Mixin(GuiKeyBindingList.CategoryEntry.class)
public abstract class CategoryEntryMixin {

    @WrapOperation(
        method = "drawEntry",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
    private int menu$drawTitle(FontRenderer font, String title, int x, int y, int color, Operation<Integer> original) {
        if (!MenuConfig.modernScreens) return original.call(font, title, x, y, color);
        return KeyRows.drawCategory(font, title, y);
    }
}
