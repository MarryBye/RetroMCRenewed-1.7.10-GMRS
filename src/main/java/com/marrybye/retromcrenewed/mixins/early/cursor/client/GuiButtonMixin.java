package com.marrybye.retromcrenewed.mixins.early.cursor.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.cursor.client.CursorAreas;

import cpw.mods.fml.client.config.GuiButtonExt;

/** Also those that are not in the list of the screen, as in the lists of options. */
@Mixin({ GuiButton.class, GuiButtonExt.class })
public abstract class GuiButtonMixin {

    @Inject(method = "drawButton", at = @At("RETURN"))
    private void cursor$request(Minecraft minecraft, int mouseX, int mouseY, CallbackInfo ci) {
        CursorAreas.button((GuiButton) (Object) this, mouseX, mouseY);
    }
}
