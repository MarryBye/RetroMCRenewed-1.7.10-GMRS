package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.Timer;

import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    public GuiScreen currentScreen;

    @Shadow
    public GameSettings gameSettings;

    @Shadow
    private Timer timer;

    /**
     * 26.4 has 60 here (FramerateLimitTracker.OUT_OF_LEVEL_MENU_LIMIT). Faster monitors get as many frames as they
     * show,
     * but not more, because the menu would only heat the graphics card.
     */
    @ModifyExpressionValue(method = "getLimitFramerate", at = @At(value = "CONSTANT", args = "intValue=30"))
    private int menu$raiseLimit(int limit) {
        if (!MenuConfig.smoothMenus) return limit;
        int monitor = Display.getDesktopDisplayMode()
            .getFrequency();
        return Math.min(this.gameSettings.limitFramerate, Math.max(60, monitor));
    }

    /** Newer versions handle the mouse and the keyboard in every frame, 1.7.10 only in the 20 ticks of a second. */
    @Inject(
        method = "runGameLoop",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;checkGLError(Ljava/lang/String;)V",
            ordinal = 0))
    private void menu$handleInput(CallbackInfo ci) {
        if (MenuConfig.smoothMenus && this.currentScreen != null && this.timer.elapsedTicks == 0) {
            this.currentScreen.handleInput();
        }
    }
}
