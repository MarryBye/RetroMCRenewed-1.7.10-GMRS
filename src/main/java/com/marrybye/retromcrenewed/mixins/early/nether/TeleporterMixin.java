package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;
import com.marrybye.retromcrenewed.modules.nether.ReturnPortals;

@Mixin(Teleporter.class)
public class TeleporterMixin {

    /** PortalForcer of 26.4 looks this far in the Nether; elsewhere it is the same as in 1.7.10. */
    @Unique
    private static final int nether$RADIUS = 16;

    @Shadow
    @Final
    private WorldServer worldServerInstance;
    @Shadow
    @Final
    private LongHashMap destinationCoordinateCache;

    @ModifyConstant(method = "placeInExistingPortal", constant = @Constant(intValue = 128))
    private int nether$searchNearby(int radius) {
        return NetherConfig.linkPortals && this.worldServerInstance.provider.dimensionId == -1 ? nether$RADIUS : radius;
    }

    /** The place of the known portal is what the search has found for this one time. */
    @WrapOperation(
        method = "placeInPortal",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/Teleporter;placeInExistingPortal(Lnet/minecraft/entity/Entity;DDDF)Z"))
    private boolean nether$goBack(Teleporter teleporter, Entity entity, double x, double y, double z, float yaw,
        Operation<Boolean> original) {
        ChunkCoordinates known = NetherConfig.linkPortals && entity instanceof EntityPlayer player
            ? ReturnPortals.find(player, this.worldServerInstance)
            : null;
        if (known == null) return original.call(teleporter, entity, x, y, z, yaw);
        long key = ChunkCoordIntPair
            .chunkXZ2Int(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posZ));
        Object found = this.destinationCoordinateCache.remove(key);
        this.destinationCoordinateCache.add(
            key,
            teleporter.new PortalPosition(known.posX, known.posY, known.posZ,
                this.worldServerInstance.getTotalWorldTime()));
        boolean isPlaced = original.call(teleporter, entity, x, y, z, yaw);
        this.destinationCoordinateCache.remove(key);
        if (found != null) this.destinationCoordinateCache.add(key, found);
        return isPlaced;
    }

    @Inject(method = "placeInPortal", at = @At("RETURN"))
    private void nether$remember(Entity entity, double x, double y, double z, float yaw, CallbackInfo ci) {
        if (NetherConfig.linkPortals && entity instanceof EntityPlayer player)
            ReturnPortals.remember(player, this.worldServerInstance);
    }
}
