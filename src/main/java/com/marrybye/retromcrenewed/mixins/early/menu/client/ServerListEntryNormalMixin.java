package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.ServerListEntryNormal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(ServerListEntryNormal.class)
public abstract class ServerListEntryNormalMixin {

    /**
     * A server that does not answer blocks its thread for twenty seconds. With the five threads of the game five of
     * them
     * hold up all others. Threads are only started when they are needed.
     */
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "CONSTANT", args = "intValue=5"))
    private static int menu$moreThreads(int threads) {
        return 64;
    }
}
