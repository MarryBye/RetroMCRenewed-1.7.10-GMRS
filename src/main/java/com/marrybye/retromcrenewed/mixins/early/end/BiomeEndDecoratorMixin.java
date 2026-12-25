package com.marrybye.retromcrenewed.mixins.early.end;

import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeEndDecorator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.end.EndConfig;

/** The pillars and the dragon come from the fight now. */
@Mixin(BiomeEndDecorator.class)
public abstract class BiomeEndDecoratorMixin {

    @WrapOperation(
        method = "genDecorations",
        at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 0))
    private int end$skipSpikes(Random random, int bound, Operation<Integer> original) {
        int chance = original.call(random, bound);
        return EndConfig.modernDragonFight ? 1 : chance;
    }

    @WrapOperation(
        method = "genDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean end$skipDragon(World world, Entity dragon, Operation<Boolean> original) {
        return !EndConfig.modernDragonFight && original.call(world, dragon);
    }
}
