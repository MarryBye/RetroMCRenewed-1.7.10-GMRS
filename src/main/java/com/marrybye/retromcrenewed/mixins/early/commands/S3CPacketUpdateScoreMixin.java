package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.network.play.server.S3CPacketUpdateScore;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Entities have their unique id as name on the scoreboard, which is longer than the names of players. */
@Mixin(S3CPacketUpdateScore.class)
public class S3CPacketUpdateScoreMixin {

    @ModifyConstant(method = "readPacketData", constant = @Constant(intValue = 16))
    private int commands$longNames(int length) {
        return 40;
    }
}
