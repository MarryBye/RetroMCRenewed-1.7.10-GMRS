package com.marrybye.retromcrenewed.mixins.early.tweaks;

import net.minecraft.entity.player.EntityPlayerMP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksConfig;

/** The game sends five chunks in a tick, however many are ready. */
@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP {

    @ModifyExpressionValue(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/play/server/S26PacketMapChunkBulk;func_149258_c()I"))
    private int tweaks$sendMoreChunks(int original) {
        return Math.max(original, TweaksConfig.getChunksPerTick());
    }
}
