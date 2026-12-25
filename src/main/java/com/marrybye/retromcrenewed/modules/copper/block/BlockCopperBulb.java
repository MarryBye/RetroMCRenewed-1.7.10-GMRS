package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** CopperBulbBlock of 26.4: every new signal switches it. Bits: the age, 4 lit, 8 powered. */
public class BlockCopperBulb extends BlockCopper {

    private static final int LIT = 4;
    private static final int POWERED = 8;
    private static final int[] LIGHT = { 15, 12, 8, 4 };
    private static final String[] LOOKS = { "", "_lit", "_powered", "_lit_powered" };

    private final int wax;

    public BlockCopperBulb(boolean waxed) {
        super("copper_bulb", "copper_bulb");
        this.wax = waxed ? CopperFamily.WAXED : 0;
        this.setTickRandomly(!waxed);
        this.setCreativeTab(CreativeTabs.tabRedstone);
    }

    @Override
    public String getVariantName(int meta) {
        return CopperFamily.getName(this.kind, meta & 3 | this.wax);
    }

    @Override
    public int damageDropped(int meta) {
        return meta & 3;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        return (meta & LIT) != 0 ? LIGHT[meta & 3] : 0;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        this.update(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        this.update(world, x, y, z);
    }

    private void update(World world, int x, int y, int z) {
        if (world.isRemote) return;
        int meta = world.getBlockMetadata(x, y, z);
        boolean signal = world.isBlockIndirectlyGettingPowered(x, y, z);
        if (signal == ((meta & POWERED) != 0)) return;
        if (signal) {
            meta ^= LIT;
            String event = (meta & LIT) != 0 ? "turn_on" : "turn_off";
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "retromcrenewed:block.copper_bulb." + event, 1, 1);
        }
        world.setBlockMetadataWithNotify(x, y, z, meta ^ POWERED, 3);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return (world.getBlockMetadata(x, y, z) & LIT) != 0 ? 15 : 0;
    }

    /** It does not pass signals on. */
    @Override
    public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return true;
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

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[16];
        for (int i = 0; i < 16; i++) this.icons[i] = register
            .registerIcon("retromcrenewed:" + CopperFamily.getTexture(this.kind, i & 3) + LOOKS[i >> 2]);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta];
    }
}
