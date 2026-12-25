package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.function.ObjIntConsumer;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.marrybye.retromcrenewed.common.block.IPlacedModel;
import com.marrybye.retromcrenewed.common.block.PlacedModelRenderTypes;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFence;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fence of bamboo, which has a texture of its own in 26.4. */
public class BlockBambooFence extends BlockModernFence implements IPlacedModel {

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockBambooFence(ModernBlocks.Variant planks) {
        super("bamboo", planks);
    }

    @Override
    public int getRenderType() {
        return PlacedModelRenderTypes.model;
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return world == null ? "bamboo_fence_inventory" : "bamboo_fence_post";
    }

    @Override
    public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        models.accept("bamboo_fence_post", 0);
        if (this.canConnectFenceTo(world, x, y, z - 1)) models.accept("bamboo_fence_side_north", 0);
        if (this.canConnectFenceTo(world, x + 1, y, z)) models.accept("bamboo_fence_side_east", 0);
        if (this.canConnectFenceTo(world, x, y, z + 1)) models.accept("bamboo_fence_side_south", 0);
        if (this.canConnectFenceTo(world, x - 1, y, z)) models.accept("bamboo_fence_side_west", 0);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.icon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.icon = register.registerIcon("retromcrenewed:bamboo_fence_particle");
    }
}
