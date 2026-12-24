package com.marrybye.retromcrenewed.mixins.early.commands.client;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.commands.client.ClientSpectators;

@Mixin(EntityPlayer.class)
public class ClientEntityPlayerMixin {

    /** Spectators see each other and players with an invisibility potion as shadows. */
    @ModifyReturnValue(method = "isInvisibleToPlayer", at = @At("RETURN"))
    private boolean commands$seeInvisible(boolean invisible) {
        return invisible && !ClientSpectators.isSpectator();
    }
}
