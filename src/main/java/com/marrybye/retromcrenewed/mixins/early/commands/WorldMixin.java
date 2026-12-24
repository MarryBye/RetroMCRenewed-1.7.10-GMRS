package com.marrybye.retromcrenewed.mixins.early.commands;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.commands.spectator.Spectators;

@Mixin(World.class)
public class WorldMixin {

    @Shadow
    public List<EntityPlayer> playerEntities;

    /** Mobs, spawners and experience do not notice spectators. */
    @ModifyReturnValue(method = "getClosestPlayer", at = @At("RETURN"))
    private EntityPlayer commands$skipSpectators(EntityPlayer closest, double x, double y, double z, double distance) {
        return GameModes.isSpectator(closest) ? Spectators.getClosest(this.playerEntities, x, y, z, distance) : closest;
    }
}
