package com.marrybye.retromcrenewed.mixins.early.nature.client;

import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.nature.Harvest;

@Mixin(PlayerControllerMP.class)
public class PlayerControllerMPMixin {

    @WrapOperation(
        method = "onPlayerRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;onBlockActivated(Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;IFFF)Z"))
    private boolean nature$harvest(Block block, World world, int x, int y, int z, EntityPlayer player, int side,
        float hitX, float hitY, float hitZ, Operation<Boolean> original) {
        return original.call(block, world, x, y, z, player, side, hitX, hitY, hitZ)
            || Harvest.harvest(world, x, y, z, player);
    }
}
