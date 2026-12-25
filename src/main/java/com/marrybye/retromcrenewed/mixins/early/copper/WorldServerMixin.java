package com.marrybye.retromcrenewed.mixins.early.copper;

import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.copper.Lightning;

@Mixin(WorldServer.class)
public abstract class WorldServerMixin {

    /** Lightning goes to the nearest rod. */
    @WrapOperation(
        method = "func_147456_g",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/world/World;DDD)Lnet/minecraft/entity/effect/EntityLightningBolt;"))
    private EntityLightningBolt copper$aim(World world, double x, double y, double z,
        Operation<EntityLightningBolt> original) {
        int[] rod = Lightning
            .findRod(world, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
        return rod == null ? original.call(world, x, y, z)
            : original.call(world, rod[0] + 0.5D, (double) rod[1], rod[2] + 0.5D);
    }
}
