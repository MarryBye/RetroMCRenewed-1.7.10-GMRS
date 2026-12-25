package com.marrybye.retromcrenewed.mixins.early.nether.client;

import net.minecraft.util.Vec3;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldProviderHell;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.nether.client.NetherAtmosphere;

@Mixin(WorldProviderHell.class)
public abstract class WorldProviderHellMixin extends WorldProvider {

    @ModifyReturnValue(method = "getFogColor", at = @At("RETURN"))
    private Vec3 nether$getFogColor(Vec3 color) {
        return NetherAtmosphere.getFogColor(this.worldObj, color);
    }
}
