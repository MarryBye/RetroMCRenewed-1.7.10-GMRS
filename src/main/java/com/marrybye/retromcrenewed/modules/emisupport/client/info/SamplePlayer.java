package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

import com.mojang.authlib.GameProfile;

/** Somebody who kills mobs and trades with them, only to see what they give. */
final class SamplePlayer extends EntityPlayer {

    SamplePlayer(World world) {
        super(world, new GameProfile(new java.util.UUID(0, 0), "sample"));
    }

    @Override
    public void addChatMessage(IChatComponent message) {}

    @Override
    public boolean canCommandSenderUseCommand(int level, String command) {
        return false;
    }

    @Override
    public ChunkCoordinates getPlayerCoordinates() {
        return new ChunkCoordinates(0, 0, 0);
    }
}
