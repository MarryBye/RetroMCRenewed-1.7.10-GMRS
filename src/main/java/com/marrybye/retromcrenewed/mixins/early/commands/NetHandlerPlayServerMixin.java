package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.commands.spectator.Cameras;

/** Spectators change nothing in the world and in their inventory. */
@Mixin(NetHandlerPlayServer.class)
public class NetHandlerPlayServerMixin {

    @Shadow
    public EntityPlayerMP playerEntity;

    @Inject(
        method = { "processPlayerDigging", "processPlayerBlockPlacement", "processUseEntity" },
        at = @At("HEAD"),
        cancellable = true)
    private void commands$onlyWatch(CallbackInfo ci) {
        if (GameModes.isSpectator(this.playerEntity)) ci.cancel();
    }

    /** The place of a spectator is that of the watched entity. */
    @Inject(method = "processPlayer", at = @At("HEAD"), cancellable = true)
    private void commands$stayWithCamera(CallbackInfo ci) {
        if (Cameras.isWatching(this.playerEntity)) ci.cancel();
    }

    @Inject(
        method = { "processClickWindow", "processCreativeInventoryAction", "processEnchantItem" },
        at = @At("HEAD"),
        cancellable = true)
    private void commands$keepItems(CallbackInfo ci) {
        if (!GameModes.isSpectator(this.playerEntity)) return;
        this.playerEntity.sendContainerToPlayer(this.playerEntity.openContainer);
        ci.cancel();
    }
}
