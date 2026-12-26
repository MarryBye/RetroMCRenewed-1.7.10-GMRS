package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernPlant;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureModule;
import com.marrybye.retromcrenewed.modules.nature.Soils;

/** Flowers and small plants of 26.4. */
public class BlockNaturePlant extends BlockModernPlant {

    protected static final double OFFSET = 0.25D;

    public BlockNaturePlant(String name, SoundType sound, double width, double height, double offset) {
        super(name, sound, width, height, offset);
    }

    protected BlockNaturePlant(String name, String texture, SoundType sound, double width, double height,
        double offset) {
        super(name, texture, sound, width, height, offset);
    }

    /** A flower as those of 1.7.10. */
    public BlockNaturePlant(String name) {
        this(name, soundTypeGrass, 6, 10, OFFSET);
    }

    @Override
    protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
        return Soils.supportsPlants(world, x, y, z, ground);
    }

    public static class WitherRose extends BlockNaturePlant {

        private static final int EFFECT_TICKS = 40;

        public WitherRose() {
            super("wither_rose");
        }

        @Override
        protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
            return Soils.supportsWitherRose(world, x, y, z, ground);
        }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            if (!world.isRemote && world.difficultySetting != EnumDifficulty.PEACEFUL
                && entity instanceof EntityLivingBase living
                && !(living instanceof EntityPlayer player && player.capabilities.disableDamage))
                living.addPotionEffect(new PotionEffect(Potion.wither.id, EFFECT_TICKS));
        }

        @Override
        public void randomDisplayTick(World world, int x, int y, int z, Random random) {
            for (int i = 0; i < 3; i++) if (random.nextBoolean()) world.spawnParticle(
                "smoke",
                x + 0.5D + this.getOffsetX(x, z) + random.nextDouble() / 5,
                y + 0.5D - random.nextDouble(),
                z + 0.5D + this.getOffsetZ(x, z) + random.nextDouble() / 5,
                0,
                0,
                0);
        }
    }

    /** The flower on top of a cactus. */
    public static class CactusFlower extends BlockNaturePlant {

        public CactusFlower() {
            super("cactus_flower", new ModernSound("cactus_flower"), 14, 12, 0);
        }

        @Override
        protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
            return ground == Blocks.cactus || ground == Blocks.farmland
                || World.doesBlockHaveSolidTopSurface(world, x, y, z);
        }
    }

    /** Bone meal lets it spread to a place next to it. */
    public static class Spreading extends BlockNaturePlant implements IGrowable {

        private static final int[][] SIDES = { { 0, -1 }, { 0, 1 }, { -1, 0 }, { 1, 0 } };

        protected Spreading(String name, SoundType sound, double width, double height) {
            super(name, sound, width, height, 0);
        }

        protected Block getSpread() {
            return this;
        }

        private boolean canSpread(World world, int x, int y, int z) {
            return world.isAirBlock(x, y, z) && this.getSpread()
                .canBlockStay(world, x, y, z);
        }

        @Override
        public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
            for (int[] side : SIDES) if (this.canSpread(world, x + side[0], y, z + side[1])) return true;
            return false;
        }

        @Override
        public boolean func_149852_a(World world, Random random, int x, int y, int z) {
            return true;
        }

        @Override
        public void func_149853_b(World world, Random random, int x, int y, int z) {
            int first = random.nextInt(SIDES.length);
            for (int i = 0; i < SIDES.length; i++) {
                int[] side = SIDES[(first + i) % SIDES.length];
                if (!this.canSpread(world, x + side[0], y, z + side[1])) continue;
                world.setBlock(x + side[0], y, z + side[1], this.getSpread(), 0, 3);
                return;
            }
        }
    }

    public static class FireflyBush extends Spreading {

        private static final int MAX_LIGHT = 13;
        private static final int SOUNDS_FROM = 12600;
        private static final int SOUNDS_TO = 23401;

        public FireflyBush() {
            super("firefly_bush", new ModernSound("sweet_berry_bush"), 16, 16);
            this.setLightLevel(2 / 15F);
        }

        @Override
        public void randomDisplayTick(World world, int x, int y, int z, Random random) {
            long time = world.getWorldTime() % 24000;
            if (random.nextInt(30) == 0 && time >= SOUNDS_FROM
                && time <= SOUNDS_TO
                && world.getPrecipitationHeight(x, z) <= y + 1)
                world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, "retromcrenewed:block.firefly_bush.idle", 1, 1, false);
            if (getLight(world, x, y, z) <= MAX_LIGHT && random.nextDouble() <= 0.7D) NatureModule.get()
                .showFirefly(
                    world,
                    x + random.nextDouble() * 10 - 5,
                    y + random.nextDouble() * 5,
                    z + random.nextDouble() * 10 - 5);
        }

        /** The world of the client does not know in 1.7.10 how dark the sky is. */
        private static int getLight(World world, int x, int y, int z) {
            int sky = world.getSavedLightValue(EnumSkyBlock.Sky, x, y, z) - world.calculateSkylightSubtracted(1);
            return Math.max(sky, world.getSavedLightValue(EnumSkyBlock.Block, x, y, z));
        }
    }

    /** Plants that only shears pick up and that make way for blocks. */
    public static class Sheared extends Spreading implements IShearable {

        public Sheared(String name, double width, double height) {
            super(name, soundTypeGrass, width, height);
        }

        @Override
        public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
            return true;
        }

        @Override
        public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
            return new ArrayList<>();
        }

        @Override
        protected boolean canSilkHarvest() {
            return true;
        }

        @Override
        public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
            return true;
        }

        @Override
        public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
            ArrayList<ItemStack> drops = new ArrayList<>();
            drops.add(new ItemStack(this));
            return drops;
        }

        @Override
        public boolean canHarvestBlock(EntityPlayer player, int meta) {
            return player.getHeldItem() != null && player.getHeldItem()
                .getItem() == Items.shears || super.canHarvestBlock(player, meta);
        }
    }

    /** Any tool picks it up, unlike the bush. */
    public static class RedShrub extends Spreading {

        public RedShrub() {
            // 26.4 only has sounds for breaking and placing it.
            super("red_shrub", new ModernSound("red_shrub", soundTypeGrass), 16, 13);
        }

        @Override
        public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
            return true;
        }
    }

    public static class Bush extends Sheared {

        public Bush() {
            super("bush", 16, 13);
        }

        @Override
        public int getTint(IBlockAccess world, int x, int y, int z, int index) {
            return Blocks.grass.colorMultiplier(world, x, y, z);
        }

        @Override
        public int getRenderColor(int meta) {
            return Blocks.grass.getRenderColor(0);
        }
    }

    /** Bone meal makes the short one tall, and the tall one drop short ones around it. */
    public static class DryGrass extends Sheared {

        private final boolean tall;

        public DryGrass(boolean tall) {
            super(tall ? "tall_dry_grass" : "short_dry_grass", tall ? 14 : 12, tall ? 16 : 10);
            this.tall = tall;
        }

        @Override
        public double getMaxOffset() {
            return OFFSET;
        }

        @Override
        protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
            return Soils.supportsDryPlants(world, x, y, z, ground);
        }

        @Override
        protected Block getSpread() {
            return NatureBlocks.shortDryGrass;
        }

        @Override
        public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
            return !this.tall || super.func_149851_a(world, x, y, z, isRemote);
        }

        @Override
        public void func_149853_b(World world, Random random, int x, int y, int z) {
            if (this.tall) super.func_149853_b(world, random, x, y, z);
            else world.setBlock(x, y, z, NatureBlocks.tallDryGrass, 0, 3);
        }
    }
}
