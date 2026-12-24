package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.util.Timer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {

    @Accessor("timer")
    Timer aqua$getTimer();

    @Accessor("defaultResourcePacks")
    List<IResourcePack> retromc$getDefaultResourcePacks();
}
