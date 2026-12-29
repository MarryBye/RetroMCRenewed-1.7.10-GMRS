package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.textures.client.ModernMenu;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {

    @Shadow
    public Minecraft mc;
    @Shadow
    public int width;
    @Shadow
    public int height;

    @Inject(method = "drawWorldBackground", at = @At("HEAD"), cancellable = true)
    private void textures$drawInWorld(int tint, CallbackInfo ci) {
        if (this.mc.theWorld == null) return;
        if (ModernMenu.isInGame((GuiScreen) (Object) this)) {
            ModernMenu.drawBehindWindow();
            return;
        }
        if (!ModernMenu.isActive()) return;
        ModernMenu.drawBackground(this.width, this.height);
        ci.cancel();
    }

    @Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
    private void textures$drawMenu(int tint, CallbackInfo ci) {
        if (!ModernMenu.isActive()) return;
        ModernMenu.drawBackground(this.width, this.height);
        ci.cancel();
    }
}
