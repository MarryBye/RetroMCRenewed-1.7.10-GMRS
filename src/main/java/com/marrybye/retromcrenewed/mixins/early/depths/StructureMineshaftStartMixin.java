package com.marrybye.retromcrenewed.mixins.early.depths;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureMineshaftStart;
import net.minecraft.world.gen.structure.StructureStart;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.depths.DepthsConfig;
import com.marrybye.retromcrenewed.modules.depths.world.Mineshafts;

@Mixin(StructureMineshaftStart.class)
public abstract class StructureMineshaftStartMixin extends StructureStart {

    @Inject(method = "<init>(Lnet/minecraft/world/World;Ljava/util/Random;II)V", at = @At("TAIL"))
    private void depths$adjust(World world, Random random, int chunkX, int chunkZ, CallbackInfo ci) {
        if (DepthsConfig.modernMineshafts) Mineshafts.adjust(world, random, this, chunkX, chunkZ);
    }
}
