package com.marrybye.retromcrenewed.mixins.early.accessories;

import net.minecraft.network.NetHandlerPlayServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;

@Mixin(NetHandlerPlayServer.class)
public class NetHandlerPlayServerMixin {

    /** The creative inventory may also change our slots. */
    @ModifyExpressionValue(
        method = "processCreativeInventoryAction",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;getHotbarSize()I"))
    private int accessories$allowSlots(int size) {
        return size + PlayerAccessories.SIZE;
    }
}
