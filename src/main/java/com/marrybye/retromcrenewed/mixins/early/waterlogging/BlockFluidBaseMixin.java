package com.marrybye.retromcrenewed.mixins.early.waterlogging;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.waterlogging.IWaterCellBlock;

/** Fluids of other mods do not wash away what grows in water or rises in it, as vanilla water does not. */
@Mixin(value = BlockFluidBase.class, remap = false)
public abstract class BlockFluidBaseMixin {

    @Inject(method = "canDisplace", at = @At("HEAD"), cancellable = true)
    private void waterlogging$keepPlants(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (waterlogging$isWaterCell(world.getBlock(x, y, z))) cir.setReturnValue(false);
    }

    @Inject(method = "displaceIfPossible", at = @At("HEAD"), cancellable = true)
    private void waterlogging$keepPlants(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (waterlogging$isWaterCell(world.getBlock(x, y, z))) cir.setReturnValue(false);
    }

    @Unique
    private static boolean waterlogging$isWaterCell(Block block) {
        return block instanceof IWaterCellBlock && block.getMaterial() == Material.water;
    }
}
