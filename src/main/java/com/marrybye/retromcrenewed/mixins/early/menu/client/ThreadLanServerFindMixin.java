package com.marrybye.retromcrenewed.mixins.early.menu.client;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketAddress;
import java.util.Collections;

import net.minecraft.client.network.LanServerDetector;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LanServerDetector.ThreadLanServerFind.class)
public abstract class ThreadLanServerFindMixin {

    @Shadow
    @Final
    private InetAddress broadcastAddress;

    @Shadow
    @Final
    private MulticastSocket socket;

    /** The game only listens to the first network, which is often one of a VPN or of a virtual machine. */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void menu$listenEverywhere(CallbackInfo ci) throws IOException {
        SocketAddress group = new InetSocketAddress(this.broadcastAddress, 0);
        for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            try {
                if (network.isUp() && network.supportsMulticast()) this.socket.joinGroup(group, network);
            } catch (IOException e) {
                // It is the one that the game has joined, or it has no address for this kind of messages.
            }
        }
    }
}
