package com.marrybye.retromcrenewed.mixins.early.inventory.client;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.inventory.client.BagKey;
import com.marrybye.retromcrenewed.modules.inventory.client.InventoryClientModule;
import com.marrybye.retromcrenewed.modules.inventory.client.InventoryMouse;

/** The keys for sorting and for the worn bag. Text fields get their letters before. */
@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin {

    @Inject(
        method = "keyTyped",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;checkHotbarKeys(I)Z"),
        cancellable = true)
    private void inventory$sort(char typed, int key, CallbackInfo ci) {
        if (BagKey.onKey((GuiContainer) (Object) this, key)) {
            ci.cancel();
            return;
        }
        if (InventoryClientModule.isSortKey(key) && InventoryMouse.sortBelowMouse((GuiContainer) (Object) this))
            ci.cancel();
    }
}
