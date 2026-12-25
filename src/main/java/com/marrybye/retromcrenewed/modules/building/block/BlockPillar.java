package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A block with an axis, such as a trunk or basalt. The axis is in the metadata as in logs. */
public class BlockPillar extends BlockRotatedPillar {

    private final String side;
    private final String end;
    private final boolean wood;
    @SideOnly(Side.CLIENT)
    private IIcon endIcon;

    /** @param resistance that of 26.4 */
    public BlockPillar(String name, Material material, String side, String end, float hardness, float resistance,
        String tool, SoundType sound) {
        super(material);
        this.side = side;
        this.end = end;
        this.wood = tool.equals("axe");
        this.setHardness(hardness);
        this.setResistance(resistance * 5 / 3);
        this.setHarvestLevel(tool, 0);
        this.setStepSound(sound);
        ModernBlocks.setup(this, name, CreativeTabs.tabBlock);
    }

    @Override
    public boolean isWood(IBlockAccess world, int x, int y, int z) {
        return this.wood;
    }

    @Override
    public boolean canSustainLeaves(IBlockAccess world, int x, int y, int z) {
        return this.wood;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected IIcon getSideIcon(int meta) {
        return this.blockIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected IIcon getTopIcon(int meta) {
        return this.endIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon(RetroMCRenewed.MODID + ":" + this.side);
        this.endIcon = register.registerIcon(RetroMCRenewed.MODID + ":" + this.end);
    }
}
