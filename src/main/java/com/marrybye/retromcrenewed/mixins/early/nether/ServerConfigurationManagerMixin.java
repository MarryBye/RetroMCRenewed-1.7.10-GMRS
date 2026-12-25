package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.nether.AnchorRespawn;

/** Players with a charged respawn anchor come back beside it. */
@Mixin(ServerConfigurationManager.class)
public abstract class ServerConfigurationManagerMixin {

    @Shadow
    private MinecraftServer mcServer;

    /** The anchor and the place beside it, while the player respawns there. */
    @Unique
    private ChunkCoordinates nether$anchor;
    @Unique
    private ChunkCoordinates nether$place;

    @ModifyVariable(method = "respawnPlayer", at = @At("HEAD"), argsOnly = true)
    private int nether$findAnchor(int dimension, @Local(argsOnly = true) EntityPlayerMP player,
        @Local(argsOnly = true) boolean keepsAll) {
        this.nether$anchor = AnchorRespawn.get(player);
        this.nether$place = null;
        if (this.nether$anchor == null) return dimension;
        World nether = this.mcServer.worldServerForDimension(-1);
        if (nether != null) this.nether$place = AnchorRespawn.findPlace(nether, player, this.nether$anchor);
        if (this.nether$place == null) return dimension;
        // Who comes back from the End pays nothing.
        if (!keepsAll) AnchorRespawn.use(nether, this.nether$anchor);
        return -1;
    }

    @WrapOperation(
        method = "respawnPlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldProvider;canRespawnHere()Z"))
    private boolean nether$allow(WorldProvider provider, Operation<Boolean> original) {
        return this.nether$place != null || original.call(provider);
    }

    @WrapOperation(
        method = "respawnPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayerMP;getBedLocation(I)Lnet/minecraft/util/ChunkCoordinates;",
            remap = false))
    private ChunkCoordinates nether$getAnchor(EntityPlayerMP player, int dimension,
        Operation<ChunkCoordinates> original) {
        return this.nether$place != null ? this.nether$anchor : original.call(player, dimension);
    }

    @WrapOperation(
        method = "respawnPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;verifyRespawnCoordinates(Lnet/minecraft/world/World;Lnet/minecraft/util/ChunkCoordinates;Z)Lnet/minecraft/util/ChunkCoordinates;"))
    private ChunkCoordinates nether$getPlace(World world, ChunkCoordinates bed, boolean forced,
        Operation<ChunkCoordinates> original) {
        return this.nether$place != null ? this.nether$place : original.call(world, bed, forced);
    }
}
