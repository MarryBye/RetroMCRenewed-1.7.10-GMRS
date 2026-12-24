package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldSettings;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.commands.spectator.Spectators;

@Mixin(EntityPlayerMP.class)
public class EntityPlayerMPMixin {

    @WrapMethod(method = "setGameType")
    private void commands$changeMode(WorldSettings.GameType mode, Operation<Void> original) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        boolean before = GameModes.isSpectator(player);
        original.call(mode);
        boolean after = GameModes.isSpectator(player);
        if (before != after) Spectators.changed(player, after);
    }
}
