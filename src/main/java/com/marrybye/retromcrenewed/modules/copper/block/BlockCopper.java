package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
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

/** Full copper blocks. The metadata is the state of {@link CopperFamily}. */
public class BlockCopper extends Block implements IVariantNames {

    protected final String kind;

    @SideOnly(Side.CLIENT)
    protected IIcon[] icons;

    public BlockCopper(String kind, String sound) {
        super(Material.iron);
        this.kind = kind;
        this.setHardness(3);
        this.setResistance(10);
        this.setHarvestLevel("pickaxe", 1);
        this.setStepSound(new ModernSound(sound));
        this.setTickRandomly(true);
        ModernBlocks.setup(this, CopperFamily.getName(kind, 0), CreativeTabs.tabBlock);
    }

    @Override
    public String getVariantName(int meta) {
        return CopperFamily.getName(this.kind, meta & 7);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }

    @Override
    public int damageDropped(int meta) {
        return meta & 7;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < CopperFamily.STATES; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[4];
        for (int i = 0; i < 4; i++)
            this.icons[i] = register.registerIcon("retromcrenewed:" + CopperFamily.getTexture(this.kind, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta & 3];
    }
}
