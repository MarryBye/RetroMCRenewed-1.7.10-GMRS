package com.marrybye.retromcrenewed.mixins.early.ocean;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;

import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;

/** Water of newer versions takes one level of light per block instead of three. */
@Mixin(BlockLiquid.class)
public abstract class BlockLiquidMixin extends Block {

    private BlockLiquidMixin(Material material) {
        super(material);
    }

    @Override
    public int getLightOpacity(IBlockAccess world, int x, int y, int z) {
        if (OceanConfig.brighterWater && this.getMaterial() == Material.water) return 1;
        return super.getLightOpacity(world, x, y, z);
    }
}
