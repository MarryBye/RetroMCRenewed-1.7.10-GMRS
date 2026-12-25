package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiVideoSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.marrybye.retromcrenewed.modules.menu.client.screen.IModernScreen;

/** All titles are at the same height in 26.4. OptiFine has a screen of its own for the graphics. */
@Mixin({ GuiControls.class, GuiMultiplayer.class, GuiOptions.class, GuiVideoSettings.class })
public abstract class ScreenTitleMixin {

    @ModifyConstant(
        method = "drawScreen",
        constant = { @Constant(intValue = 5), @Constant(intValue = 8), @Constant(intValue = 15),
            @Constant(intValue = 20) },
        require = 0)
    private int menu$moveTitle(int y) {
        return ((IModernScreen) this).menu$getAddon() == null ? y : 12;
    }
}
