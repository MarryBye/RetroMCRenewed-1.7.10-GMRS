package com.marrybye.retromcrenewed.mixins.early.commands;

import java.util.List;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(NBTTagList.class)
public interface NbtListAccessor {

    @Accessor("tagList")
    List<NBTBase> commands$getTags();

    @Accessor("tagType")
    void commands$setType(byte type);
}
