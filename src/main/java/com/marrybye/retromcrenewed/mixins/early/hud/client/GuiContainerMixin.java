package com.marrybye.retromcrenewed.mixins.early.hud.client;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.hud.client.HudConfig;
import com.marrybye.retromcrenewed.modules.hud.client.InventoryEffects;

@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin extends GuiScreen {

    @Shadow
    protected int guiLeft;

    @Shadow
    protected int guiTop;

    /** Below the items on the mouse and their descriptions. */
    @Inject(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiScreen;drawScreen(IIF)V",
            shift = At.Shift.AFTER))
    private void hud$drawEffects(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (HudConfig.compactInventoryEffects && (Object) this instanceof InventoryEffectRenderer) {
            InventoryEffects.render(this, this.guiLeft, this.guiTop, mouseX, mouseY);
        }
    }
}
