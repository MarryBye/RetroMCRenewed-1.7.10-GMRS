package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.offhand.client.OffhandClientModule;

@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin {

    @Shadow
    private Slot theSlot;

    @Shadow
    protected abstract void handleMouseClick(Slot slot, int slotId, int button, int type);

    /** Not Enough Items has the same key for its favourites, and asks for it before the keys of the hotbar. */
    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void offhand$exchangeFirst(char typed, int key, CallbackInfo ci) {
        if (offhand$exchange(key)) ci.cancel();
    }

    /** The key may be a button of the mouse. */
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void offhand$exchangeByMouse(int x, int y, int button, CallbackInfo ci) {
        if (offhand$exchange(button - 100)) ci.cancel();
    }

    /** The search of the creative inventory only asks this. */
    @Inject(method = "checkHotbarKeys", at = @At("HEAD"), cancellable = true)
    private void offhand$exchange(int key, CallbackInfoReturnable<Boolean> cir) {
        if (offhand$exchange(key)) cir.setReturnValue(true);
    }

    @Unique
    private boolean offhand$exchange(int key) {
        if (!KeyBindingExt.matches(OffhandClientModule.EXCHANGE, key) || this.theSlot == null
            || Minecraft.getMinecraft().thePlayer.inventory.getItemStack() != null) return false;
        handleMouseClick(this.theSlot, this.theSlot.slotNumber, Offhand.EXCHANGE_BUTTON, 2);
        return true;
    }
}
