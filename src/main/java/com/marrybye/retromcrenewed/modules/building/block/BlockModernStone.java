package com.marrybye.retromcrenewed.modules.building.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Granite, diorite and andesite with their polished variants. */
public class BlockModernStone extends Block implements IVariantNames {

    private final String[] names;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockModernStone(String[] names) {
        super(Material.rock);
        this.names = names;
        this.setHardness(1.5F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, names[0], CreativeTabs.tabBlock);
    }

    @Override
    public String getVariantName(int meta) {
        return this.names[meta % this.names.length];
    }

    /** The raw ones, which lie in the stone of the overworld. The polished ones have the odd numbers. */
    @Override
    public boolean isReplaceableOreGen(World world, int x, int y, int z, Block target) {
        return (target == Blocks.stone || target == this) && (world.getBlockMetadata(x, y, z) & 1) == 0;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < this.names.length; ++i) {
            if (ModernBlocks.isOwn(this.names[i])) {
                list.add(new ItemStack(item, 1, i));
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta % this.icons.length];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[this.names.length];
        for (int i = 0; i < this.names.length; ++i) {
            this.icons[i] = register.registerIcon(RetroMCRenewed.MODID + ":" + this.names[i]);
        }
    }
}
