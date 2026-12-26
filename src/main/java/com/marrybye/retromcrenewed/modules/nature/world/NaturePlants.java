package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenDesert;
import net.minecraft.world.biome.BiomeGenHills;
import net.minecraft.world.biome.BiomeGenMesa;
import net.minecraft.world.biome.BiomeGenPlains;
import net.minecraft.world.biome.BiomeGenRiver;
import net.minecraft.world.biome.BiomeGenSwamp;

import com.marrybye.retromcrenewed.modules.animals.world.BeeNests;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureConfig;
import com.marrybye.retromcrenewed.modules.nature.block.BlockBamboo;
import com.marrybye.retromcrenewed.modules.nature.block.BlockSegments;

/** The plants of the features in the folder worldgen/placed_feature of 26.4, with their numbers. */
public final class NaturePlants {

    private static final int MUTATED = 128;
    private static final int PODZOL = 2;
    private static final int FLOWER_KINDS = 11;
    private static final int CORNFLOWER_KIND = 9;
    private static final int LILY_KIND = 10;

    @FunctionalInterface
    private interface Placer {

        void place(int x, int y, int z);
    }

    private final World world;
    private final Random random;
    private final int fromX;
    private final int fromZ;

    private NaturePlants(World world, Random random, int chunkX, int chunkZ) {
        this.world = world;
        this.random = random;
        this.fromX = (chunkX << 4) + 8;
        this.fromZ = (chunkZ << 4) + 8;
    }

    /** Bamboo takes its place before the trees do. */
    public static void generateBamboo(World world, Random random, int chunkX, int chunkZ) {
        NaturePlants plants = new NaturePlants(world, random, chunkX, chunkZ);
        plants.growBamboo(world.getBiomeGenForCoords(plants.fromX + 8, plants.fromZ + 8));
    }

    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        NaturePlants plants = new NaturePlants(world, random, chunkX, chunkZ);
        BiomeGenBase biome = world.getBiomeGenForCoords(plants.fromX + 8, plants.fromZ + 8);
        if (biome == NatureBiomes.cherryGrove) plants.growPetals();
        if (biome == NatureBiomes.dappledForest) plants.growShrubs();
        if (NatureConfig.generatePlants) plants.growPlants(biome);
    }

    /** Between -range and range, mostly near 0. */
    static int spread(Random random, int range) {
        return random.nextInt(range + 1) - random.nextInt(range + 1);
    }

    private int nextX() {
        return this.fromX + this.random.nextInt(16);
    }

    private int nextZ() {
        return this.fromZ + this.random.nextInt(16);
    }

    private static double noise(double x, double z) {
        return BiomeGenCherryGrove.getPlantNoise(x, z);
    }

    /** The height before the trees grew, which some features of 26.4 use: they run before the trees or ignore them. */
    private int getGround(int x, int z) {
        int y = this.world.getHeightValue(x, z);
        while (y > 1) {
            Block block = this.world.getBlock(x, y - 1, z);
            if (block.isOpaqueCube() && !block.isWood(this.world, x, y - 1, z)
                && !block.isLeaves(this.world, x, y - 1, z)
                || block.getMaterial()
                    .isLiquid())
                break;
            y--;
        }
        return y;
    }

    private void patch(int tries, int range, int rangeY, Placer placer) {
        int x = this.nextX();
        int z = this.nextZ();
        this.patch(x, this.world.getHeightValue(x, z), z, tries, range, rangeY, placer);
    }

    private void patchGround(int tries, int range, int rangeY, Placer placer) {
        int x = this.nextX();
        int z = this.nextZ();
        this.patch(x, this.getGround(x, z), z, tries, range, rangeY, placer);
    }

    private void patch(int x, int y, int z, int tries, int range, int rangeY, Placer placer) {
        for (int i = 0; i < tries; i++) {
            int plantX = x + spread(this.random, range);
            int plantY = y + spread(this.random, rangeY);
            int plantZ = z + spread(this.random, range);
            if (this.world.isAirBlock(plantX, plantY, plantZ)) placer.place(plantX, plantY, plantZ);
        }
    }

    private Placer plant(Block block) {
        return (x, y, z) -> this.set(block, 0, x, y, z);
    }

    private Placer segments(Block block, int maxAmount) {
        return (x, y, z) -> this
            .set(block, BlockSegments.getMeta(this.random.nextInt(4), 1 + this.random.nextInt(maxAmount)), x, y, z);
    }

    private static void placeLitter(World world, Random random, int x, int y, int z, int maxAmount) {
        int meta = BlockSegments.getMeta(random.nextInt(4), 1 + random.nextInt(maxAmount));
        if (NatureBlocks.leafLitter.canBlockStay(world, x, y, z))
            world.setBlock(x, y, z, NatureBlocks.leafLitter, meta, 2);
    }

    private void set(Block block, int meta, int x, int y, int z) {
        if (block.canBlockStay(this.world, x, y, z)) this.world.setBlock(x, y, z, block, meta, 2);
    }

    private void growBamboo(BiomeGenBase biome) {
        if (biome == NatureBiomes.bambooJungle) {
            int count = (int) Math.ceil((noise(this.fromX / 80D, this.fromZ / 80D) + 0.3D) * 160);
            for (int i = 0; i < count; i++) this.growBamboo(0.2F);
        } else if (biome == BiomeGenBase.jungle || biome == BiomeGenBase.jungleHills) {
            if (this.random.nextInt(4) == 0) this.growBamboo(0);
        }
    }

    /** BambooFeature. */
    private void growBamboo(float podzolChance) {
        int x = this.nextX();
        int z = this.nextZ();
        int y = this.world.getHeightValue(x, z);
        if (!canGrowBamboo(this.world, x, y, z)) return;
        if (this.random.nextFloat() < podzolChance) this.spreadPodzol(x, z, 1 + this.random.nextInt(4));
        growBamboo(this.world, this.random, x, y, z);
    }

    private static boolean canGrowBamboo(World world, int x, int y, int z) {
        return world.isAirBlock(x, y, z) && NatureBlocks.bamboo.canBlockStay(world, x, y, z);
    }

    public static void growBamboo(World world, Random random, int x, int y, int z) {
        if (!canGrowBamboo(world, x, y, z)) return;
        int height = 5 + random.nextInt(12);
        int top = y;
        while (top < y + height && world.isAirBlock(x, top, z)) setBamboo(world, x, top++, z, 0);
        if (top - y < 3) return;
        if (world.isAirBlock(x, top, z)) setBamboo(world, x, top, z, BlockBamboo.LARGE_LEAVES | BlockBamboo.GROWN);
        setBamboo(world, x, top - 1, z, BlockBamboo.LARGE_LEAVES);
        setBamboo(world, x, top - 2, z, BlockBamboo.SMALL_LEAVES);
    }

    private static void setBamboo(World world, int x, int y, int z, int meta) {
        world.setBlock(x, y, z, NatureBlocks.bamboo, meta | BlockBamboo.THICK, 2);
    }

    private void spreadPodzol(int x, int z, int radius) {
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            if (dx * dx + dz * dz > radius * radius) continue;
            int y = this.world.getHeightValue(x + dx, z + dz) - 1;
            Block ground = this.world.getBlock(x + dx, y, z + dz);
            if (ground == Blocks.grass || ground == Blocks.dirt)
                this.world.setBlock(x + dx, y, z + dz, Blocks.dirt, PODZOL, 2);
        }
    }

    /** brown_mushroom_dappled_forest and patch_red_shrub. */
    private void growShrubs() {
        if (this.random.nextInt(2) == 0) this.patch(96, 7, 3, this.plant(Blocks.brown_mushroom));
        this.patchGround(8, 7, 3, this.plant(NatureBlocks.redShrub));
    }

    private void growPetals() {
        int count = noise(this.fromX / 200D, this.fromZ / 200D) < -0.8D ? 5 : 10;
        for (int i = 0; i < count; i++) this.patchGround(96, 6, 2, this.segments(NatureBlocks.pinkPetals, 4));
    }

    private void growPlants(BiomeGenBase biome) {
        boolean plains = biome instanceof BiomeGenPlains;
        boolean flowerForest = biome.biomeID == BiomeGenBase.forest.biomeID + MUTATED;
        boolean darkForest = isKind(biome, BiomeGenBase.roofedForest);
        boolean birch = isKind(biome, BiomeGenBase.birchForest) || isKind(biome, BiomeGenBase.birchForestHills);
        boolean forest = biome == BiomeGenBase.forest || biome == BiomeGenBase.forestHills;
        boolean hills = biome instanceof BiomeGenHills;
        boolean swamp = biome instanceof BiomeGenSwamp;

        if (forest) this.coverForest();
        if (darkForest) for (int i = 0; i < 2; i++) this.patch(
            32,
            7,
            3,
            (x, y, z) -> {
                if (this.world.getBlock(x, y - 1, z) == Blocks.grass) this.segments(NatureBlocks.leafLitter, 3)
                    .place(x, y, z);
            });
        if (birch) for (int i = 0; i < 3; i++)
            if (this.random.nextInt(2) == 0) this.patchGround(64, 6, 2, this.segments(NatureBlocks.wildflowers, 4));
        if ((plains || forest || birch || hills || biome instanceof BiomeGenRiver) && this.random.nextInt(4) == 0)
            this.patch(24, 5, 3, this.plant(NatureBlocks.bush));
        int dryGrass = biome instanceof BiomeGenDesert ? 3 : biome instanceof BiomeGenMesa ? 6 : 0;
        if (dryGrass > 0 && this.random.nextInt(dryGrass) == 0) this.patch(
            64,
            7,
            3,
            (x, y, z) -> this
                .set(this.random.nextBoolean() ? NatureBlocks.shortDryGrass : NatureBlocks.tallDryGrass, 0, x, y, z));
        if (biome instanceof BiomeGenDesert) this.crownCacti();
        if (plains) this.growPlainFlowers();
        if (forest || birch || darkForest || flowerForest) this.growLilies(flowerForest);
        if (flowerForest) this.growForestFlowers();
        if (swamp && this.random.nextInt(8) == 0) this.patch(20, 4, 3, this.plant(NatureBlocks.fireflyBush));
        if (biome != NatureBiomes.cherryGrove) this.growBushesNearWater(swamp ? 3 : 2);
    }

    private void coverDarkForest() {
        Placer litter = this.segments(NatureBlocks.leafLitter, 3);
        this.patchGround(
            32,
            7,
            3,
            (plantX, plantY, plantZ) -> {
                if (this.world.getBlock(plantX, plantY - 1, plantZ) == Blocks.grass)
                    litter.place(plantX, plantY, plantZ);
            });
    }

    private static boolean isKind(BiomeGenBase biome, BiomeGenBase kind) {
        return biome == kind || biome.biomeID == kind.biomeID + MUTATED;
    }

    /** The trees with leaf litter: PlaceOnGroundDecorator around every oak and birch. */
    private void coverForest() {
        for (int x = this.fromX; x < this.fromX + 16; x++) for (int z = this.fromZ; z < this.fromZ + 16; z++) {
            int y = BeeNests.findTrunk(this.world, x, z);
            if (y < 0) continue;
            coverGround(this.world, this.random, x, y, z, 96, 4, 3);
            coverGround(this.world, this.random, x, y, z, 150, 2, 4);
        }
    }

    static void coverGround(World world, Random random, int x, int y, int z, int tries, int radius, int maxAmount) {
        for (int i = 0; i < tries; i++) {
            int groundX = x - radius + random.nextInt(2 * radius + 1);
            int groundY = y - 2 + random.nextInt(5);
            int groundZ = z - radius + random.nextInt(2 * radius + 1);
            if (world.isAirBlock(groundX, groundY + 1, groundZ) && world.getBlock(groundX, groundY, groundZ)
                .isOpaqueCube() && isBelowLeavesOnly(world, groundX, groundY + 1, groundZ))
                placeLitter(world, random, groundX, groundY + 1, groundZ, maxAmount);
        }
    }

    private static boolean isBelowLeavesOnly(World world, int x, int y, int z) {
        for (int top = world.getHeightValue(x, z); y < top; y++) {
            Block block = world.getBlock(x, y, z);
            if (block.getMaterial()
                .blocksMovement() && !block.isLeaves(world, x, y, z)) return false;
        }
        return true;
    }

    private void crownCacti() {
        for (int x = this.fromX; x < this.fromX + 16; x++) for (int z = this.fromZ; z < this.fromZ + 16; z++) {
            int y = this.world.getHeightValue(x, z) + 3;
            for (int end = y - 6; y > end; y--) {
                if (this.world.getBlock(x, y - 1, z) != Blocks.cactus) continue;
                if (this.random.nextInt(4) == 0 && this.world.isAirBlock(x, y, z))
                    this.world.setBlock(x, y, z, NatureBlocks.cactusFlower, 0, 2);
                break;
            }
        }
    }

    /** The other flowers of flower_plain are those that 1.7.10 has there already. */
    private void growPlainFlowers() {
        for (int i = 0; i < 4; i++) if (this.random.nextInt(32) == 0) this.patch(64, 6, 2, (x, y, z) -> {
            if (noise(x * 0.005D, z * 0.005D) >= -0.8D && this.random.nextInt(12) == 0)
                this.set(NatureBlocks.cornflower, 0, x, y, z);
        });
    }

    /** The feature forest_flowers; the tall flowers of it are in 1.7.10. */
    private void growLilies(boolean flowerForest) {
        int count = flowerForest ? this.random.nextInt(5) - 1 : this.random.nextInt(5) - 3;
        if (this.random.nextInt(7) != 0) return;
        for (; count > 0; count--)
            if (this.random.nextInt(4) == 0) this.patchGround(96, 7, 3, this.plant(NatureBlocks.lilyOfTheValley));
    }

    private void growForestFlowers() {
        for (int i = 0; i < 3; i++) if (this.random.nextInt(2) == 0) this.patch(96, 6, 2, (x, y, z) -> {
            double value = Math.min(Math.max((1 + noise(x / 48D, z / 48D)) / 2, 0), 0.9999D);
            int kind = (int) (value * FLOWER_KINDS);
            if (kind == CORNFLOWER_KIND) this.set(NatureBlocks.cornflower, 0, x, y, z);
            else if (kind == LILY_KIND) this.set(NatureBlocks.lilyOfTheValley, 0, x, y, z);
        });
    }

    private void growBushesNearWater(int count) {
        for (int i = 0; i < count; i++) {
            int x = this.nextX();
            int z = this.nextZ();
            int y = this.world.getHeightValue(x, z);
            while (y > 1 && (this.world.isAirBlock(x, y - 1, z) || this.world.getBlock(x, y - 1, z)
                .isLeaves(this.world, x, y - 1, z))) y--;
            if (this.world.isAirBlock(x, y, z) && NatureBlocks.fireflyBush.canBlockStay(this.world, x, y, z)
                && (this.isWater(x + 1, y - 1, z) || this.isWater(x - 1, y - 1, z)
                    || this.isWater(x, y - 1, z + 1)
                    || this.isWater(x, y - 1, z - 1)))
                this.patch(x, y, z, 20, 4, 3, this.plant(NatureBlocks.fireflyBush));
        }
    }

    private boolean isWater(int x, int y, int z) {
        return this.world.getBlock(x, y, z) == Blocks.water;
    }
}
