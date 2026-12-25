package com.marrybye.retromcrenewed.mixins.early.nature;

import net.minecraft.block.BlockCake;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.nature.block.BlockCandleCake;

@Mixin(BlockCake.class)
public class BlockCakeMixin {

    @Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
    private void nature$addCandle(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (BlockCandleCake.addCandle(world, x, y, z, player)) cir.setReturnValue(true);
    }
}
