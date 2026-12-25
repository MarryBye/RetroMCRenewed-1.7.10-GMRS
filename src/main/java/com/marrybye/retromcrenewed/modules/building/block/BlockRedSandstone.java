package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Red sandstone, chiseled and cut. Only the plain one has another texture below than above. */
public class BlockRedSandstone extends BlockModernStone {

    public static final String[] NAMES = { "red_sandstone", "chiseled_red_sandstone", "cut_red_sandstone" };

    @SideOnly(Side.CLIENT)
    private IIcon top;
    @SideOnly(Side.CLIENT)
    private IIcon bottom;

    public BlockRedSandstone() {
        super(NAMES);
        this.setHardness(0.8F);
        this.setResistance(1.3F);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return side == 1 || side == 0 && meta > 0 ? this.top : side == 0 ? this.bottom : super.getIcon(side, meta);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        this.top = register.registerIcon(RetroMCRenewed.MODID + ":red_sandstone_top");
        this.bottom = register.registerIcon(RetroMCRenewed.MODID + ":red_sandstone_bottom");
    }
}
