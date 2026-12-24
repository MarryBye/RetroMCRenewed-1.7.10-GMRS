package com.marrybye.retromcrenewed.mixins.early.cursor.client;

import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Container;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.modules.cursor.client.CursorAreas;

@Mixin(GuiContainerCreative.class)
public abstract class GuiContainerCreativeMixin extends InventoryEffectRenderer {

    @Shadow
    private static int selectedTabIndex;
    @Shadow
    private boolean isScrolling;

    private GuiContainerCreativeMixin(Container container) {
        super(container);
    }

    @Shadow
    private boolean needsScrollBars() {
        throw new AssertionError();
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void cursor$request(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        CreativeTabs tab = CreativeTabs.creativeTabArray[selectedTabIndex];
        if (!tab.shouldHidePlayerInventory()
            || !CursorAreas.inside(mouseX, mouseY, this.guiLeft + 175, this.guiTop + 18, 14, 112)) return;
        if (!needsScrollBars()) Cursors.request(CursorType.NOT_ALLOWED);
        else Cursors.request(this.isScrolling ? CursorType.RESIZE_NS : CursorType.POINTING_HAND);
    }

    /** CreativeModeInventoryScreen.checkTabHovering. */
    @Inject(method = "renderCreativeInventoryHoveringText", at = @At("RETURN"))
    private void cursor$requestTab(CreativeTabs tab, int mouseX, int mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) Cursors.request(CursorType.POINTING_HAND);
    }
}
