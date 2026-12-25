package com.marrybye.retromcrenewed.mixins.early.signs;

import net.minecraft.network.NetHandlerPlayServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Since 1.8 the width of the board limits the text of a sign, and not the number of letters. */
@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerPlayServerMixin {

    @ModifyExpressionValue(method = "processUpdateSign", at = @At(value = "CONSTANT", args = "intValue=15"))
    private int signs$longerLines(int limit) {
        return 384;
    }
}
