package com.marrybye.retromcrenewed.mixins.early.movement;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.movement.Gliding;

@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerPlayServerMixin {

    @Shadow
    public EntityPlayerMP playerEntity;

    /** Nobody is kicked for gliding long. */
    @ModifyExpressionValue(
        method = "processPlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;isFlightAllowed()Z"))
    private boolean movement$allowGliding(boolean allowed) {
        return allowed || Gliding.isGliding(this.playerEntity);
    }
}
