package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.server.S0BPacketAnimation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.entity.Offhand;

@Mixin(NetHandlerPlayClient.class)
public class NetHandlerPlayClientMixin {

    @Shadow
    private Minecraft gameController;
    @Shadow
    private WorldClient clientWorldController;

    /** Tells the server which hand does it. */
    @ModifyVariable(method = "addToSendQueue", at = @At("HEAD"), argsOnly = true)
    private Packet offhand$addHand(Packet packet) {
        if (!Offhand.isActive(this.gameController.thePlayer)) return packet;
        if (packet instanceof Offhand.Action action) action.offhand$setOffhand();
        else if (packet instanceof C0APacketAnimation)
            return new C0APacketAnimation(this.gameController.thePlayer, Offhand.SWING);
        return packet;
    }

    @Inject(method = "handleAnimation", at = @At("RETURN"))
    private void offhand$swing(S0BPacketAnimation packet, CallbackInfo ci) {
        if (packet.func_148977_d() == Offhand.SWING_ANIMATION
            && this.clientWorldController.getEntityByID(packet.func_148978_c()) instanceof EntityPlayer player)
            Offhand.run(player, player::swingItem);
    }
}
