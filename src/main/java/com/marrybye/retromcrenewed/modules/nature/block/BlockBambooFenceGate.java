package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.function.ObjIntConsumer;

import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.marrybye.retromcrenewed.common.block.IPlacedModel;
import com.marrybye.retromcrenewed.common.block.PlacedModelRenderTypes;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFenceGate;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fence gate of bamboo, which has a texture of its own in 26.4. */
public class BlockBambooFenceGate extends BlockModernFenceGate implements IPlacedModel {

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockBambooFenceGate(ModernBlocks.Variant planks) {
        super("bamboo", planks);
    }

    @Override
    public int getRenderType() {
        return PlacedModelRenderTypes.model;
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return isFenceGateOpen(meta) ? "bamboo_fence_gate_open" : "bamboo_fence_gate";
    }

    /** It is lower between walls. */
    @Override
    public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        boolean facesZ = (meta & 1) == 0;
        boolean inWall = facesZ ? isWall(world, x - 1, y, z) || isWall(world, x + 1, y, z)
            : isWall(world, x, y, z - 1) || isWall(world, x, y, z + 1);
        String name = "bamboo_fence_gate" + (inWall ? "_wall" : "") + (isFenceGateOpen(meta) ? "_open" : "");
        models.accept(name, this.getModelRotation(meta));
    }

    private static boolean isWall(IBlockAccess world, int x, int y, int z) {
        return world.getBlock(x, y, z) instanceof BlockWall;
    }

    /** The model of 26.4 faces south, as the metadata 0 does. */
    @Override
    public int getModelRotation(int meta) {
        return (meta & 3) << 2;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.icon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.icon = register.registerIcon("retromcrenewed:bamboo_fence_gate_particle");
    }
}
