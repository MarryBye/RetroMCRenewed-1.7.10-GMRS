package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.IGrowingTip;
import com.marrybye.retromcrenewed.common.block.ModernSound;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Weeping and twisting vines: GrowingPlantHeadBlock and GrowingPlantBodyBlock of 26.4. The age of the tip goes to 25
 * there and only to 15 here, so it passes more slowly and the vines become as long.
 */
public class BlockNetherVines extends BlockPlacedModel implements IGrowable, IGrowingTip {

    private static final int OLD = 15;
    private static final int MODERN_OLD = 25;
    private static final double GROWTH = 0.1D;
    private static final double BONEMEAL_DECREASE = 0.826D;
    private static final float[] DROP_CHANCES = { 0.33F, 0.55F, 0.77F, 1 };

    private final String model;
    private final int growth;
    private final boolean tip;
    private BlockNetherVines other;

    /** @param growth 1 up, -1 down */
    public BlockNetherVines(String name, int growth, boolean tip) {
        super(Material.plants, name + (tip ? "" : "_plant"), name);
        this.model = name + (tip ? "" : "_plant");
        this.growth = growth;
        this.tip = tip;
        this.setBlockName(RetroMCRenewed.MODID + "." + name);
        this.setStepSound(new ModernSound("weeping_vines"));
        this.setTickRandomly(tip);
        if (tip) {
            this.setCreativeTab(CreativeTabs.tabDecorations);
            this.setPixelBounds(8, growth > 0 ? 0 : 9, growth > 0 ? 15 : 16);
        } else this.setPixelBounds(14, 0, 16);
    }

    public static void link(BlockNetherVines tip, BlockNetherVines body) {
        tip.other = body;
        body.other = tip;
    }

    private Block getTip() {
        return this.tip ? this : this.other;
    }

    private Block getBody() {
        return this.tip ? this.other : this;
    }

    private boolean isVine(Block block) {
        return block == this || block == this.other;
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return this.model;
    }

    /** Metadata of the tip for an age of 26.4. */
    public static int getMeta(int age) {
        return age * OLD / MODERN_OLD;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return world.rand.nextInt(OLD);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        Block support = world.getBlock(x, y - this.growth, z);
        return this.isVine(support) || support
            .isSideSolid(world, x, y - this.growth, z, this.growth > 0 ? ForgeDirection.UP : ForgeDirection.DOWN);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!this.canBlockStay(world, x, y, z)) {
            this.dropBlockAsItem(world, x, y, z, 0, 0);
            world.setBlockToAir(x, y, z);
            return;
        }
        boolean last = !this.isVine(world.getBlock(x, y + this.growth, z));
        if (this.tip && !last) world.setBlock(x, y, z, this.getBody(), 0, 3);
        else if (!this.tip && last) world.setBlock(x, y, z, this.getTip(), world.rand.nextInt(OLD), 3);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        this.onNeighborBlockChange(world, x, y, z, this);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        int age = world.getBlockMetadata(x, y, z);
        if (world.isRemote || !this.tip || age >= OLD || random.nextDouble() >= GROWTH) return;
        if (!world.isAirBlock(x, y + this.growth, z)) return;
        if (random.nextInt(MODERN_OLD) < OLD) ++age;
        world.setBlock(x, y + this.growth, z, this, age, 3);
    }

    @Override
    public boolean cutTip(World world, int x, int y, int z) {
        if (!this.tip || world.getBlockMetadata(x, y, z) >= OLD) return false;
        return world.setBlockMetadataWithNotify(x, y, z, OLD, 3);
    }

    @Override
    public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
        return true;
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() == Items.shears || EnchantmentHelper.getSilkTouchModifier(player)) {
            player.addExhaustion(0.025F);
            this.dropBlockAsItem(world, x, y, z, new ItemStack(this.getTip()));
        } else super.harvestBlock(world, player, x, y, z, meta);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        if (world.rand.nextFloat() < DROP_CHANCES[Math.min(fortune, Enchantment.fortune.getMaxLevel())])
            drops.add(new ItemStack(this.getTip()));
        return drops;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(this.getTip());
    }

    private int findTip(World world, int x, int y, int z) {
        while (world.getBlock(x, y, z) == this.getBody()) y += this.growth;
        return y;
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
        int end = this.findTip(world, x, y, z);
        return world.getBlock(x, end, z) == this.getTip() && world.isAirBlock(x, end + this.growth, z);
    }

    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        int end = this.findTip(world, x, y, z);
        int age = world.getBlockMetadata(x, end, z);
        for (double chance = 1; random.nextDouble() < chance; chance *= BONEMEAL_DECREASE) {
            end += this.growth;
            if (!world.isAirBlock(x, end, z)) return;
            age = Math.min(age + 1, OLD);
            world.setBlock(x, end, z, this.getTip(), age, 3);
        }
    }
}
