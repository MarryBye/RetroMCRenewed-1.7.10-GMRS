package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraftforge.client.event.GuiScreenEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = GuiScreenEvent.DrawScreenEvent.class, remap = false)
public interface DrawScreenEventAccessor {

    @Mutable
    @Accessor("mouseX")
    void retromc$setMouseX(int mouseX);
}
