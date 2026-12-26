package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockCopperBars extends BlockPane implements IVariantNames {

    public static final String KIND = "copper_bars";

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    /** The metadata is the state. */
    public BlockCopperBars() {
        super(texture(0), texture(0), Material.iron, true);
        this.setHardness(5);
        this.setResistance(10);
        this.setHarvestLevel("pickaxe", 0);
        this.setStepSound(new ModernSound("copper"));
        this.setTickRandomly(true);
        ModernBlocks.setup(this, KIND, CreativeTabs.tabDecorations);
        this.setBlockTextureName(texture(0));
    }

    private static String texture(int state) {
        return "retromcrenewed:" + CopperFamily.getTexture(KIND, state);
    }

    @Override
    public String getVariantName(int meta) {
        return CopperFamily.getName(KIND, meta & CopperFamily.STATES - 1);
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int state = 0; state < CopperFamily.STATES; state++) list.add(new ItemStack(item, 1, state));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        this.icons = new IIcon[CopperFamily.OXIDIZED + 1];
        for (int age = 0; age < this.icons.length; age++) this.icons[age] = register.registerIcon(texture(age));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta & CopperFamily.OXIDIZED];
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }
}
