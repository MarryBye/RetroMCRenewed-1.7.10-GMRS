package com.marrybye.retromcrenewed.mixins.early.building;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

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
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.building.block.BlockStrawBed;

/** Beds of straw: they are lower, last for one night and are no place to respawn. */
@Mixin(EntityPlayer.class)
public abstract class EntityPlayerMixin {

    /** Height of the bed of 1.7.10. */
    @Unique
    private static final float BUILDING$BED = 0.5625F;

    @Shadow
    public ChunkCoordinates playerLocation;

    @Unique
    private static boolean building$isStraw(World world, ChunkCoordinates place) {
        return place != null && world.getBlock(place.posX, place.posY, place.posZ) instanceof BlockStrawBed;
    }

    @ModifyConstant(method = "sleepInBedAt", constant = @Constant(floatValue = 0.9375F))
    private float building$lieLower(float height, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
        World world = ((EntityPlayer) (Object) this).worldObj;
        return world.getBlock(x, y, z) instanceof BlockStrawBed ? height - BUILDING$BED + BlockStrawBed.HEIGHT : height;
    }

    @WrapOperation(
        method = "wakeUpPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;setSpawnChunk(Lnet/minecraft/util/ChunkCoordinates;Z)V"))
    private void building$keepSpawn(EntityPlayer player, ChunkCoordinates place, boolean forced,
        Operation<Void> original) {
        if (!building$isStraw(player.worldObj, place)) original.call(player, place, forced);
    }

    @Inject(method = "wakeUpPlayer", at = @At("TAIL"))
    private void building$leaveStraw(boolean immediately, boolean updateWorld, boolean setSpawn, CallbackInfo ci) {
        World world = ((EntityPlayer) (Object) this).worldObj;
        ChunkCoordinates place = this.playerLocation;
        if (!world.isRemote && building$isStraw(world, place))
            BlockStrawBed.fallApart(world, place.posX, place.posY, place.posZ);
    }
}
