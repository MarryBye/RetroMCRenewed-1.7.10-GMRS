package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.ILantern;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.model.IModelBlock;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Lantern that stands or hangs. */
public class BlockLantern extends Block implements IModelBlock, ILantern {

    private final int hanging;
    private final String name;

    public BlockLantern(String name, int light) {
        this(name, light, 1);
    }

    /** @param hanging the bit of the metadata that says that it hangs */
    protected BlockLantern(String name, int light, int hanging) {
        super(Material.iron);
        this.hanging = hanging;
        this.setHardness(3.5F);
        this.setLightLevel(light / 15.0F);
        this.name = name;
        this.setStepSound(soundTypeMetal);
        ModernBlocks.setup(this, name, CreativeTabs.tabDecorations);
        this.setShape(0);
    }

    protected final boolean isHanging(int meta) {
        return (meta & this.hanging) != 0;
    }

    private void setShape(int meta) {
        float bottom = this.isHanging(meta) ? 0.0625F : 0;
        this.setBlockBounds(0.3125F, bottom, 0.3125F, 0.6875F, bottom + 0.5625F, 0.6875F);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        this.setShape(world.getBlockMetadata(x, y, z));
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    private boolean hasSupport(World world, int x, int y, int z, int meta) {
        boolean hanging = this.isHanging(meta);
        int supportY = hanging ? y + 1 : y - 1;
        Block support = world.getBlock(x, supportY, z);
        return support instanceof BlockFence || support instanceof BlockWall
            || support.isSideSolid(world, x, supportY, z, hanging ? ForgeDirection.DOWN : ForgeDirection.UP)
            || !hanging && support.canPlaceTorchOnTop(world, x, supportY, z);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z)
            && (hasSupport(world, x, y, z, 0) || hasSupport(world, x, y, z, this.hanging));
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        int wanted = side == 0 ? this.hanging : 0;
        return meta | (this.hasSupport(world, x, y, z, wanted) ? wanted : wanted ^ this.hanging);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        int meta = world.getBlockMetadata(x, y, z);
        if (!hasSupport(world, x, y, z, meta)) {
            this.dropBlockAsItem(world, x, y, z, meta, 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public String getModel(int meta) {
        return this.isHanging(meta) ? this.name + "_hanging" : this.name;
    }

    @Override
    public int getModelRotation(int meta) {
        return 0;
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public String getItemIconName() {
        return this.getTextureName();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        BlockModels.load(register, this.name);
        BlockModels.load(register, this.name + "_hanging");
    }
}
