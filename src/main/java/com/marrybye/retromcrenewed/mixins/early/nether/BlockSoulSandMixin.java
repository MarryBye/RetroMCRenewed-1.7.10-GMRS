package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.block.BlockSoulSand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nether.SoulSpeed;

@Mixin(BlockSoulSand.class)
public abstract class BlockSoulSandMixin {

    @Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
    private void nether$keepSpeed(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
        if (entity instanceof EntityLivingBase living && SoulSpeed.getLevel(living) > 0) ci.cancel();
    }
}
