package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.Random;
import java.util.function.ObjIntConsumer;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.IPlacedModel;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.Soils;

/**
 * BambooStalkBlock of 26.4. The metadata holds: 1 for a thick stalk, the leaves in the bits 2 and 4, and 8 when it does
 * not grow any more.
 */
public class BlockBamboo extends BlockPlacedModel implements IGrowable {

    public static final int THICK = 1;
    public static final int SMALL_LEAVES = 2;
    public static final int LARGE_LEAVES = 4;
    public static final int GROWN = 8;
    private static final int LEAVES = SMALL_LEAVES | LARGE_LEAVES;
    private static final int MAX_HEIGHT = 16;
    private static final int LIGHT = 9;
    private static final double COLLISION = 1.5D / 16;
    private static final int MODELS = 4;

    public BlockBamboo() {
        super(Material.wood, "bamboo_stalk", "bamboo");
        this.setHardness(1);
        this.setStepSound(new ModernSound("bamboo"));
        this.setTickRandomly(true);
        ModernBlocks.setup(this, "bamboo", CreativeTabs.tabDecorations);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        long seed = IPlacedModel.offsetSeed(x, z) + y * 31L;
        return "bamboo" + (Math.floorMod(seed ^ seed >> 7, MODELS) + 1) + "_age" + (meta & THICK);
    }

    @Override
    public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        models.accept(this.getModel(world, x, y, z, meta), 0);
        int leaves = meta & LEAVES;
        if (leaves != 0) models.accept(leaves == SMALL_LEAVES ? "bamboo_small_leaves" : "bamboo_large_leaves", 0);
    }

    @Override
    public double getMaxOffset() {
        return 0.25D;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float half = (world.getBlockMetadata(x, y, z) & LEAVES) == LARGE_LEAVES ? 5F / 16 : 3F / 16;
        float middleX = 0.5F + (float) this.getOffsetX(x, z);
        float middleZ = 0.5F + (float) this.getOffsetZ(x, z);
        this.setBlockBounds(middleX - half, 0, middleZ - half, middleX + half, 1, middleZ + half);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        double middleX = x + 0.5D + this.getOffsetX(x, z);
        double middleZ = z + 0.5D + this.getOffsetZ(x, z);
        return AxisAlignedBB.getBoundingBox(
            middleX - COLLISION,
            y,
            middleZ - COLLISION,
            middleX + COLLISION,
            y + 1,
            middleZ + COLLISION);
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return false;
    }

    /** Swords cut it at once. */
    @Override
    public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
        ItemStack held = player.getHeldItem();
        return held != null && held.getItem() instanceof ItemSword ? 1
            : super.getPlayerRelativeBlockHardness(player, world, x, y, z);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return Soils.supportsBamboo(world, x, y - 1, z, world.getBlock(x, y - 1, z));
    }

    /** What the item places: a shoot on the ground, and a stalk as thick as the one that it continues. */
    public static void place(World world, int x, int y, int z) {
        Block below = world.getBlock(x, y - 1, z);
        if (below == NatureBlocks.bamboo) {
            world.setBlock(x, y, z, NatureBlocks.bamboo, world.getBlockMetadata(x, y - 1, z) & THICK, 3);
        } else if (below == NatureBlocks.bambooSapling) {
            world.setBlock(x, y, z, NatureBlocks.bamboo, 0, 3);
        } else if (world.getBlock(x, y + 1, z) == NatureBlocks.bamboo) {
            world.setBlock(x, y, z, NatureBlocks.bamboo, world.getBlockMetadata(x, y + 1, z) & THICK, 3);
        } else world.setBlock(x, y, z, NatureBlocks.bambooSapling, 0, 3);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!this.canBlockStay(world, x, y, z)) {
            world.scheduleBlockUpdate(x, y, z, this, 1);
            return;
        }
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & THICK) == 0 && world.getBlock(x, y + 1, z) == this
            && (world.getBlockMetadata(x, y + 1, z) & THICK) != 0)
            world.setBlockMetadataWithNotify(x, y, z, meta | THICK, 3);
    }

    /** Stalks fall one after the other. */
    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (!this.canBlockStay(world, x, y, z)) {
            world.func_147480_a(x, y, z, true);
            return;
        }
        if ((world.getBlockMetadata(x, y, z) & GROWN) != 0 || random.nextInt(3) != 0
            || !world.isAirBlock(x, y + 1, z)
            || world.getBlockLightValue(x, y + 1, z) < LIGHT) return;
        int height = this.countBelow(world, x, y, z) + 1;
        if (height < MAX_HEIGHT) this.grow(world, x, y, z, random, height);
    }

    private void grow(World world, int x, int y, int z, Random random, int height) {
        int leaves = 0;
        boolean onBamboo = world.getBlock(x, y - 1, z) == this;
        boolean onTwo = world.getBlock(x, y - 2, z) == this;
        if (height >= 1) {
            int below = world.getBlockMetadata(x, y - 1, z);
            if (!onBamboo || (below & LEAVES) == 0) leaves = SMALL_LEAVES;
            else {
                leaves = LARGE_LEAVES;
                if (onTwo) {
                    world.setBlockMetadataWithNotify(x, y - 1, z, below & ~LEAVES | SMALL_LEAVES, 3);
                    world.setBlockMetadataWithNotify(x, y - 2, z, world.getBlockMetadata(x, y - 2, z) & ~LEAVES, 3);
                }
            }
        }
        int thick = (world.getBlockMetadata(x, y, z) & THICK) != 0 || onTwo ? THICK : 0;
        boolean grown = height >= 11 && random.nextFloat() < 0.25F || height == MAX_HEIGHT - 1;
        world.setBlock(x, y + 1, z, this, thick | leaves | (grown ? GROWN : 0), 3);
    }

    private int countBelow(World world, int x, int y, int z) {
        int count = 0;
        while (count < MAX_HEIGHT && world.getBlock(x, y - count - 1, z) == this) count++;
        return count;
    }

    private int countAbove(World world, int x, int y, int z) {
        int count = 0;
        while (count < MAX_HEIGHT && world.getBlock(x, y + count + 1, z) == this) count++;
        return count;
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
        int above = this.countAbove(world, x, y, z);
        return above + this.countBelow(world, x, y, z) + 1 < MAX_HEIGHT
            && (world.getBlockMetadata(x, y + above, z) & GROWN) == 0
            && world.isAirBlock(x, y + above + 1, z);
    }

    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        for (int i = 1 + random.nextInt(2); i > 0 && this.func_149851_a(world, x, y, z, false); i--) {
            int top = y + this.countAbove(world, x, y, z);
            this.grow(world, x, top, z, random, this.countBelow(world, x, top, z) + 1);
        }
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    /** BambooSaplingBlock: becomes a stalk as soon as one grows on it. */
    public static class Shoot extends BlockNaturePlant implements IGrowable {

        public Shoot() {
            super("bamboo_sapling", "bamboo_stage0", new ModernSound("bamboo_sapling"), 8, 12, OFFSET);
            this.setHardness(1);
            this.setTickRandomly(true);
            this.setCreativeTab(null);
        }

        @Override
        protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
            return Soils.supportsBamboo(world, x, y, z, ground);
        }

        @Override
        public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
            return NatureBlocks.bamboo.getPlayerRelativeBlockHardness(player, world, x, y, z);
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
            super.onNeighborBlockChange(world, x, y, z, neighbor);
            if (world.getBlock(x, y, z) == this && world.getBlock(x, y + 1, z) == NatureBlocks.bamboo)
                world.setBlock(x, y, z, NatureBlocks.bamboo, 0, 3);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (random.nextInt(3) == 0 && world.isAirBlock(x, y + 1, z)
                && world.getBlockLightValue(x, y + 1, z) >= LIGHT) this.func_149853_b(world, random, x, y, z);
        }

        @Override
        public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
            return world.isAirBlock(x, y + 1, z);
        }

        @Override
        public boolean func_149852_a(World world, Random random, int x, int y, int z) {
            return true;
        }

        @Override
        public void func_149853_b(World world, Random random, int x, int y, int z) {
            world.setBlock(x, y + 1, z, NatureBlocks.bamboo, SMALL_LEAVES, 3);
        }

        @Override
        public Item getItemDropped(int meta, Random random, int fortune) {
            return Item.getItemFromBlock(NatureBlocks.bamboo);
        }

        @Override
        public Item getItem(World world, int x, int y, int z) {
            return Item.getItemFromBlock(NatureBlocks.bamboo);
        }
    }
}
