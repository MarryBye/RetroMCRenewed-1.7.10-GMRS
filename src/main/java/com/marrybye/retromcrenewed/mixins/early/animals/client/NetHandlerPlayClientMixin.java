package com.marrybye.retromcrenewed.mixins.early.animals.client;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S1BPacketEntityAttach;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.animals.client.ClientLeashes;

@Mixin(NetHandlerPlayClient.class)
public abstract class NetHandlerPlayClientMixin {

    @Shadow
    private WorldClient clientWorldController;

    @Inject(method = "handleEntityAttach", at = @At("TAIL"))
    private void animals$onLeash(S1BPacketEntityAttach packet, CallbackInfo ci) {
        if (packet.func_149404_c() == 1)
            ClientLeashes.onAttach(this.clientWorldController, packet.func_149403_d(), packet.func_149402_e());
    }
}
