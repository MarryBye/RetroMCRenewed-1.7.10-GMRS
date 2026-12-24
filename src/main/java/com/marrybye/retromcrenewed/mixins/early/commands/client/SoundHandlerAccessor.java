package com.marrybye.retromcrenewed.mixins.early.commands.client;

import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundRegistry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SoundHandler.class)
public interface SoundHandlerAccessor {

    @Accessor("sndRegistry")
    SoundRegistry commands$getSounds();
}
