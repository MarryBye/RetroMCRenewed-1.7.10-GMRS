package com.marrybye.retromcrenewed.mixins.early.commands.client;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.world.WorldSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerControllerMP.class)
public interface PlayerControllerAccessor {

    @Accessor("currentGameType")
    WorldSettings.GameType commands$getMode();
}
