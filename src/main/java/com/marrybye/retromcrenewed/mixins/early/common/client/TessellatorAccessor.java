package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.renderer.Tessellator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Tessellator.class)
public interface TessellatorAccessor {

    @Accessor("isDrawing")
    boolean common$isDrawing();
}
