package com.marrybye.retromcrenewed.mixins.early.commands.client;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.world.WorldSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.modules.commands.client.GameModeKeys;

@Mixin(PlayerControllerMP.class)
public class PlayerControllerMPMixin {

    @Shadow
    private WorldSettings.GameType currentGameType;

    @WrapMethod(method = "setGameType")
    private void commands$changeMode(WorldSettings.GameType mode, Operation<Void> original) {
        WorldSettings.GameType before = this.currentGameType;
        original.call(mode);
        GameModeKeys.changed(before, mode);
    }
}
