package com.marrybye.retromcrenewed.mixins.early.menu.client;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.menu.client.screen.IModernScreen;
import com.marrybye.retromcrenewed.modules.menu.client.screen.ScreenAddon;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin implements IModernScreen {

    @Shadow
    protected List<GuiButton> buttonList;

    @Unique
    private ScreenAddon menu$addon;

    @Shadow
    protected abstract void actionPerformed(GuiButton button);

    @Override
    public ScreenAddon menu$getAddon() {
        return this.menu$addon;
    }

    @Override
    public void menu$setAddon(ScreenAddon addon) {
        this.menu$addon = addon;
    }

    @WrapOperation(
        method = "handleMouseInput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;mouseClicked(III)V"))
    private void menu$click(GuiScreen screen, int mouseX, int mouseY, int button, Operation<Void> original) {
        if (this.menu$addon == null || !this.menu$addon.click(mouseX, mouseY, button)) {
            original.call(screen, mouseX, mouseY, button);
        }
    }

    /** Esc leads one screen back in 26.4, and not to the title screen or into the game. */
    @WrapOperation(
        method = "handleKeyboardInput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;keyTyped(CI)V"))
    private void menu$type(GuiScreen screen, char character, int key, Operation<Void> original) {
        if (this.menu$addon != null) {
            int back = key == 1 ? this.menu$addon.backButton() : -1;
            for (GuiButton button : this.buttonList) {
                if (back < 0 || button.id != back) continue;
                if (!this.menu$addon.press(button)) actionPerformed(button);
                return;
            }
            if (this.menu$addon.type(character, key)) return;
        }
        original.call(screen, character, key);
    }
}
