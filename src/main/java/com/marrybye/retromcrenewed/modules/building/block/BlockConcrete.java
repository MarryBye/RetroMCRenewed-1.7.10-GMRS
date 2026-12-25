package com.marrybye.retromcrenewed.modules.building.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.common.util.DyeColors;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Concrete of 26.4. The metadata is the colour. */
public class BlockConcrete extends Block implements IVariantNames {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockConcrete() {
        super(Material.rock);
        this.setHardness(1.8F);
        // 1.8 in 26.4: vanilla multiplies this by three and divides it by five.
        this.setResistance(3);
        this.setHarvestLevel("pickaxe", 0);
        this.setStepSound(soundTypePiston);
        this.setBlockName(RetroMCRenewed.MODID + ".concrete");
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public String getVariantName(int meta) {
        return DyeColors.getName(meta) + "_concrete";
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public MapColor getMapColor(int meta) {
        return MapColor.getMapColorForBlockColored(meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int color = 0; color < DyeColors.COUNT; color++) list.add(new ItemStack(item, 1, color));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[DyeColors.COUNT];
        for (int color = 0; color < this.icons.length; color++)
            this.icons[color] = register.registerIcon(RetroMCRenewed.MODID + ":" + this.getVariantName(color));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta & 15];
    }
}
