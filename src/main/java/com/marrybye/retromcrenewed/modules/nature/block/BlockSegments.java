package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.Random;
import java.util.function.ObjIntConsumer;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernPlant;
import com.marrybye.retromcrenewed.modules.nature.NatureModule;
import com.marrybye.retromcrenewed.modules.nature.Soils;

/**
 * SegmentableBlock of 26.4: one to four quarters of the ground. The metadata holds the direction in the bits 1 and 2
 * and
 * the number of the quarters less one in the bits 4 and 8.
 */
public abstract class BlockSegments extends BlockModernPlant {

    public static final int MAX = 4;
    private static final int DIRECTION = 3;
    /** Corners in the order in which they are covered when the block faces north. */
    private static final int[][] QUARTERS = { { 0, 0 }, { 0, 1 }, { 1, 1 }, { 1, 0 } };

    private final double height;

    protected BlockSegments(String name, String sound, double height) {
        super(name, new ModernSound(sound), 16, height, 0);
        this.height = height;
    }

    public static int getAmount(int meta) {
        return (meta >> 2) + 1;
    }

    public static int getMeta(int direction, int amount) {
        return direction & DIRECTION | amount - 1 << 2;
    }

    /** Turned by quarters clockwise from north. */
    @Override
    public int getModelRotation(int meta) {
        return (meta & DIRECTION) << 2;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        int minX = 1;
        int minZ = 1;
        int maxX = 0;
        int maxZ = 0;
        for (int i = 0; i < getAmount(meta); i++) {
            // Directions turn clockwise, the quarters are filled against that.
            int[] quarter = QUARTERS[(i - (meta & DIRECTION) + MAX) % MAX];
            minX = Math.min(minX, quarter[0]);
            minZ = Math.min(minZ, quarter[1]);
            maxX = Math.max(maxX, quarter[0]);
            maxZ = Math.max(maxZ, quarter[1]);
        }
        this.setBlockBounds(minX / 2F, 0, minZ / 2F, (maxX + 1) / 2F, (float) this.height / 16, (maxZ + 1) / 2F);
    }

    /** It faces the player. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int direction = MathHelper.floor_double(placer.rotationYaw * 4 / 360 + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, getMeta(direction, 1), 2);
    }

    /** More of the same fills the next quarter. */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        int meta = world.getBlockMetadata(x, y, z);
        if (held == null || held.getItem() != Item.getItemFromBlock(this) || getAmount(meta) == MAX) return false;
        world.setBlockMetadataWithNotify(x, y, z, getMeta(meta, getAmount(meta) + 1), 3);
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            this.stepSound.func_150496_b(),
            (this.stepSound.getVolume() + 1) / 2,
            this.stepSound.getPitch() * 0.8F);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) player.destroyCurrentEquippedItem();
        return true;
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        return getAmount(meta);
    }

    public static class FlowerBed extends BlockSegments implements IGrowable {

        private final String name;

        public FlowerBed(String name) {
            super(name, "pink_petals", 3);
            this.name = name;
        }

        @Override
        protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
            return Soils.supportsPlants(world, x, y, z, ground);
        }

        @Override
        public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
            for (int i = 1; i <= getAmount(meta); i++) models.accept(this.name + "_" + i, this.getModelRotation(meta));
        }

        /** The stems. */
        @Override
        public int getTint(IBlockAccess world, int x, int y, int z, int index) {
            return index == 1 ? Blocks.grass.colorMultiplier(world, x, y, z) : 0xFFFFFF;
        }

        @Override
        public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
            return true;
        }

        @Override
        public boolean func_149852_a(World world, Random random, int x, int y, int z) {
            return true;
        }

        @Override
        public void func_149853_b(World world, Random random, int x, int y, int z) {
            int meta = world.getBlockMetadata(x, y, z);
            if (getAmount(meta) < MAX) world.setBlockMetadataWithNotify(x, y, z, getMeta(meta, getAmount(meta) + 1), 2);
            else this.dropBlockAsItem(world, x, y, z, new ItemStack(this));
        }
    }

    public static class LeafLitter extends BlockSegments {

        public LeafLitter() {
            super("leaf_litter", "leaf_litter", 1);
        }

        @Override
        protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
            return World.doesBlockHaveSolidTopSurface(world, x, y, z);
        }

        @Override
        public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
            return true;
        }

        /** The model of three quarters only has the third one. */
        @Override
        public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
            int amount = getAmount(meta);
            if (amount == 3) models.accept("leaf_litter_2", this.getModelRotation(meta));
            models.accept("leaf_litter_" + amount, this.getModelRotation(meta));
        }

        @Override
        public int getTint(IBlockAccess world, int x, int y, int z, int index) {
            return NatureModule.get()
                .getDryFoliageColor(world, x, z);
        }
    }
}
