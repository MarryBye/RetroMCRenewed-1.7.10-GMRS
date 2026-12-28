package com.marrybye.retromcrenewed.mixins.early.emi.client;

import net.minecraft.client.network.NetHandlerPlayClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiReloadManager;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.ProxyRecipeManager;

@Mixin(NetHandlerPlayClient.class)
public abstract class NetHandlerPlayClientMixin {

    @Inject(method = "handleJoinGame", at = @At("RETURN"))
    private void emi$onJoin(CallbackInfo info) {
        if (ProxyRecipeManager.isAvailable()) EmiReloadManager.reload();
    }
}
