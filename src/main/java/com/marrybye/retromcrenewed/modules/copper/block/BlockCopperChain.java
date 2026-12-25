package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.List;
import java.util.Random;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.building.block.BlockChain;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The age, and the axis as in logs. */
public class BlockCopperChain extends BlockChain implements IVariantNames {

    public static final String KIND = "copper_chain";

    private final int wax;

    public BlockCopperChain(boolean waxed) {
        super(KIND);
        this.wax = waxed ? CopperFamily.WAXED : 0;
        this.setTickRandomly(!waxed);
    }

    @Override
    public String getVariantName(int meta) {
        return CopperFamily.getName(KIND, meta & 3 | this.wax);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return CopperFamily.getTexture(KIND, meta & 3);
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return super.onBlockPlaced(world, x, y, z, side, hitX, hitY, hitZ, meta) | meta & 3;
    }

    @Override
    public int damageDropped(int meta) {
        return meta & 3;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < 4; i++) list.add(new ItemStack(item, 1, i));
    }
}
