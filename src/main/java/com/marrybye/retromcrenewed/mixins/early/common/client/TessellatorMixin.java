package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.renderer.Tessellator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.client.gui.DrawnAreas;

@Mixin(Tessellator.class)
public abstract class TessellatorMixin {

    @Shadow
    private int[] rawBuffer;
    @Shadow
    private int vertexCount;
    @Shadow
    private int drawMode;
    @Shadow
    private boolean hasTexture;

    @Inject(method = "draw", at = @At("HEAD"))
    private void common$findAreas(CallbackInfoReturnable<Integer> cir) {
        if (DrawnAreas.isRecording() && this.drawMode == 7 && this.rawBuffer != null) {
            DrawnAreas.drawn(this.rawBuffer, this.vertexCount, this.hasTexture);
        }
    }
}
