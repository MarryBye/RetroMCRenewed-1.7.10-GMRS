package com.marrybye.retromcrenewed.modules.redstone.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.IBouncyBlock;
import com.marrybye.retromcrenewed.common.block.IPistonBlock;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.model.IModelBlock;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** SlimeBlock of 26.4. {@code BouncyBeds} makes it throw back who falls on it. */
public class BlockSlime extends Block implements IModelBlock, IPistonBlock, IBouncyBlock {

    /** Mined by hand. */
    private static final Material SLIME = new Material(MapColor.grassColor);

    public BlockSlime() {
        super(SLIME);
        this.setHardness(0);
        this.slipperiness = 0.8F;
        this.setStepSound(new ModernSound("slime_block"));
        this.setLightOpacity(1);
        this.setBlockName("retromcrenewed.slime_block");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public double getRestitution() {
        return 1.0D;
    }

    @Override
    public boolean isSticky() {
        return true;
    }

    @Override
    public float getFallReduction() {
        return 1.0F;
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
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return world.getBlock(x, y, z) != this && super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public String getModel(int meta) {
        return "slime_block";
    }

    @Override
    public int getModelRotation(int meta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("retromcrenewed:slime_block");
        BlockModels.load(register, "slime_block");
    }

    @Override
    public Kind getPistonKind() {
        return Kind.STICKY;
    }
}
