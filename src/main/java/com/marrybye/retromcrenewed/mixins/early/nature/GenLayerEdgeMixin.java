package com.marrybye.retromcrenewed.mixins.early.nature;

import net.minecraft.world.gen.layer.GenLayerEdge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;

/** Jungles, mega taigas and mesas are not thousands of blocks apart. */
@Mixin(GenLayerEdge.class)
public class GenLayerEdgeMixin {

    @ModifyExpressionValue(method = "getIntsSpecial", at = @At(value = "CONSTANT", args = "intValue=13"))
    private int nature$shareZones(int zones) {
        return NatureBiomes.getRareZones(zones);
    }
}
