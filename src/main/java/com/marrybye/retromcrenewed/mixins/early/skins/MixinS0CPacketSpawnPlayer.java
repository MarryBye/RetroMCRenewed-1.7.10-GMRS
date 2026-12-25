package com.marrybye.retromcrenewed.mixins.early.skins;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;

/**
 * The packet is written on a network thread and holds the live profile of the player. A skin that arrives at that
 * moment would change the profile while it is being written, so the packet keeps a copy.
 */
@Mixin(S0CPacketSpawnPlayer.class)
public class MixinS0CPacketSpawnPlayer {

    @Shadow
    private GameProfile field_148955_b;

    @Inject(method = "<init>(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("RETURN"))
    private void skins$copyProfile(EntityPlayer player, CallbackInfo ci) {
        GameProfile copy = new GameProfile(this.field_148955_b.getId(), this.field_148955_b.getName());
        // Not putAll: a dedicated server has loaded Guava twice, and fails when a method of authlib has a type of it.
        for (Property property : this.field_148955_b.getProperties()
            .values()) {
            copy.getProperties()
                .put(property.getName(), property);
        }
        this.field_148955_b = copy;
    }
}
