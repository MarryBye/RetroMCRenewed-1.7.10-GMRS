package com.marrybye.retromcrenewed.mixins.early.redstone;

import net.minecraft.tileentity.TileEntityPiston;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.redstone.piston.StickyPistons;

@Mixin(TileEntityPiston.class)
public class TileEntityPistonMixin {

    @Shadow
    private float progress;

    @Inject(method = "updateEntity", at = @At("HEAD"))
    private void redstone$moveEntities(CallbackInfo ci) {
        StickyPistons.moveEntities((TileEntityPiston) (Object) this, this.progress);
    }
}
