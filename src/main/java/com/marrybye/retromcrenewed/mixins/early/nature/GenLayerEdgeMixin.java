package com.marrybye.retromcrenewed.mixins.early.nature;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerEdge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.nature.NatureConfig;
import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;

/** Jungles, mega taigas and mesas are not thousands of blocks apart. */
@Mixin(GenLayerEdge.class)
public class GenLayerEdgeMixin {

    @ModifyExpressionValue(method = "getIntsSpecial", at = @At(value = "CONSTANT", args = "intValue=13"))
    private int nature$shareZones(int zones) {
        return NatureBiomes.getRareZones(zones);
    }

    /** The last step before zones become biomes, so nothing joins the cold ones again. */
    @WrapOperation(
        method = "getIntsSpecial",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/gen/layer/GenLayer;getInts(IIII)[I"))
    private int[] nature$breakCold(GenLayer parent, int x, int z, int width, int depth, Operation<int[]> original) {
        if (!NatureConfig.evenBiomes) return original.call(parent, x, z, width, depth);
        return NatureBiomes.breakCold(original.call(parent, x - 1, z - 1, width + 2, depth + 1), width, depth);
    }
}
