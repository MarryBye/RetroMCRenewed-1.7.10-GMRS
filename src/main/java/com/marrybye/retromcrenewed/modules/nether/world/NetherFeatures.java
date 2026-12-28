package com.marrybye.retromcrenewed.modules.nether.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenHellLava;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNetherVines;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNylium;
import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;

import cpw.mods.fml.common.IWorldGenerator;

/**
 * What the biomes of 26.4 place in the Nether, with the counts of their files. Springs, fire, glowstone, mushrooms and
 * quartz come from the generator of 1.7.10, which has the same numbers for all biomes.
 */
public class NetherFeatures implements IWorldGenerator {

    private static final int NETHER = -1;
    private static final int TOP = 127;

    /** Veins in netherrack: how many in each chunk, of how many blocks, and where. */
    private enum Vein {

        MAGMA(4, 33, 27, 36),
        GRAVEL(2, 33, 5, 41),
        BLACKSTONE(2, 33, 5, 31),
        SOUL_SAND(12, 12, 1, 31),
        DELTA_QUARTZ(16, 14, 10, TOP - 10),
        GOLD(10, 10, 10, TOP - 10),
        DELTA_GOLD(20, 10, 10, TOP - 10);

        private final int count;
        private final int size;
        private final int min;
        private final int max;

        Vein(int count, int size, int min, int max) {
            this.count = count;
            this.size = size;
            this.min = min;
            this.max = max;
        }

        private Block getBlock() {
            return switch (this) {
                case MAGMA -> OceanBlocks.magmaBlock;
                case GRAVEL -> Blocks.gravel;
                case BLACKSTONE -> NetherBlocks.blackstone;
                case SOUL_SAND -> Blocks.soul_sand;
                case DELTA_QUARTZ -> Blocks.quartz_ore;
                case GOLD, DELTA_GOLD -> NetherBlocks.netherGoldOre;
            };
        }

        private boolean isIn(BiomeGenBase biome) {
            return switch (this) {
                case MAGMA -> true;
                case SOUL_SAND -> biome == NetherBiomes.soulSandValley;
                case DELTA_QUARTZ, DELTA_GOLD -> biome == NetherBiomes.basaltDeltas;
                case GRAVEL, BLACKSTONE, GOLD -> biome != NetherBiomes.basaltDeltas;
            };
        }

        private boolean isGenerated(boolean modern) {
            return this == GOLD ? NetherConfig.generateGold
                : modern && (this != DELTA_GOLD || NetherConfig.generateGold);
        }

        private void generate(Place place) {
            WorldGenMinable vein = new WorldGenMinable(this.getBlock(), 0, this.size, Blocks.netherrack);
            // It adds the 8 blocks that keep it inside of the loaded chunks by itself.
            for (int i = 0; i < this.count; ++i) vein
                .generate(place.world, place.random, place.x() - 8, place.between(this.min, this.max), place.z() - 8);
        }
    }

    private static final int DEBRIS_MIN = 8;
    private static final int DEBRIS_MIDDLE = 16;
    private static final int LARGE_DEBRIS = 3;
    private static final int SMALL_DEBRIS = 2;

    /** What {@link #generateOres} does, for those who show it. */
    public static List<OreDeposit> getDeposits() {
        List<OreDeposit> deposits = new ArrayList<>();
        for (Vein vein : Vein.values()) {
            if (!vein.isGenerated(NetherBiomes.areEnabled())) continue;
            deposits.add(
                OreDeposit.of(vein.getBlock(), vein.min, vein.max)
                    .veins(vein.count, vein.size)
                    .dimensions(NETHER)
                    .biomes(NetherBiomes.areEnabled() && vein != Vein.MAGMA ? vein::isIn : null));
        }
        if (!NetherConfig.generateAncientDebris) return deposits;
        deposits.add(
            OreDeposit.of(NetherBlocks.ancientDebris, DEBRIS_MIN, 2 * DEBRIS_MIDDLE - DEBRIS_MIN)
                .shape(OreDeposit.Shape.PEAK)
                .veins(1, LARGE_DEBRIS)
                .dimensions(NETHER));
        deposits.add(
            OreDeposit.of(NetherBlocks.ancientDebris, DEBRIS_MIN, TOP - DEBRIS_MIN)
                .veins(1, SMALL_DEBRIS)
                .dimensions(NETHER));
        return deposits;
    }

    /** One chunk while it is populated. */
    private static final class Place {

        private final World world;
        private final Random random;
        private final int x;
        private final int z;

        private Place(World world, Random random, int chunkX, int chunkZ) {
            this.world = world;
            this.random = random;
            this.x = chunkX * 16 + 8;
            this.z = chunkZ * 16 + 8;
        }

        private int x() {
            return this.x + this.random.nextInt(16);
        }

        private int z() {
            return this.z + this.random.nextInt(16);
        }

        private int between(int min, int max) {
            return min + this.random.nextInt(max - min + 1);
        }

        /** Other chunks may not be there, and asking for them would generate them. */
        private boolean isInside(int x, int y, int z) {
            return x >= this.x - 8 && x < this.x + 24 && z >= this.z - 8 && z < this.z + 24 && y > 0 && y <= TOP;
        }

        private boolean isAir(int x, int y, int z) {
            return this.isInside(x, y, z) && this.world.isAirBlock(x, y, z);
        }

        private Block get(int x, int y, int z) {
            return this.isInside(x, y, z) ? this.world.getBlock(x, y, z) : Blocks.bedrock;
        }

        private void set(int x, int y, int z, Block block) {
            if (this.isInside(x, y, z)) this.world.setBlock(x, y, z, block, 0, 2);
        }

        private BiomeGenBase biome(int x, int z) {
            return this.world.getBiomeGenForCoords(x, z);
        }
    }

    private interface Feature {

        void place(int x, int y, int z);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        if (world.provider.dimensionId != NETHER) return;
        Place place = new Place(world, random, chunkX, chunkZ);
        boolean modern = world.getWorldChunkManager() instanceof NetherBiomeSource;
        if (modern) {
            this.generateDeltas(place);
            for (int i = 0; i < 10; ++i) this.at(
                place,
                NetherBiomes.soulSandValley,
                1,
                TOP,
                (x, y, z) -> { if (place.isAir(x, y, z) && !place.isAir(x, y + 1, z)) placePillar(place, x, y, z); });
        }
        this.generateOres(place, modern);
        if (modern) this.generatePlants(place);
    }

    /** A feature at a random height, if the place is in the biome; any biome for null. */
    private void at(Place place, BiomeGenBase biome, int min, int max, Feature feature) {
        int x = place.x();
        int y = place.between(min, max);
        int z = place.z();
        if (biome == null || place.biome(x, z) == biome) feature.place(x, y, z);
    }

    /** CountOnEveryLayerPlacement. */
    private void onEveryLayer(Place place, BiomeGenBase biome, int count, Feature feature) {
        boolean found = true;
        for (int layer = 0; found; ++layer) {
            found = false;
            for (int i = 0; i < count; ++i) {
                int x = place.x();
                int z = place.z();
                int y = findFloor(place, x, z, layer);
                if (y < 0) continue;
                found = true;
                if (place.biome(x, z) == biome) feature.place(x, y, z);
            }
        }
    }

    private static int findFloor(Place place, int x, int z, int layer) {
        boolean empty = isEmpty(place.world.getBlock(x, TOP, z));
        for (int y = TOP; y > 0; --y) {
            Block below = place.world.getBlock(x, y - 1, z);
            boolean emptyBelow = isEmpty(below);
            if (empty && !emptyBelow && below != Blocks.bedrock && layer-- == 0) return y;
            empty = emptyBelow;
        }
        return -1;
    }

    private static boolean isEmpty(Block block) {
        return block.getMaterial() == Material.air || block.getMaterial()
            .isLiquid();
    }

    // Ores

    private void generateOres(Place place, boolean modern) {
        BiomeGenBase biome = modern ? place.biome(place.x + 8, place.z + 8) : BiomeGenBase.hell;
        for (Vein vein : Vein.values()) if (vein.isGenerated(modern) && vein.isIn(biome)) vein.generate(place);
        if (!NetherConfig.generateAncientDebris) return;
        int half = DEBRIS_MIDDLE - DEBRIS_MIN + 1;
        int large = DEBRIS_MIN + place.random.nextInt(half) + place.random.nextInt(half);
        scatter(place, place.x(), large, place.z(), LARGE_DEBRIS);
        scatter(place, place.x(), place.between(DEBRIS_MIN, TOP - DEBRIS_MIN), place.z(), SMALL_DEBRIS);
    }

    /** ScatteredOreFeature: single blocks near each other, and only where no air touches them. */
    private static void scatter(Place place, int x, int y, int z, int size) {
        int tries = place.random.nextInt(size + 1);
        for (int distance = 0; distance < tries; ++distance) {
            int atX = x + offset(place.random, distance);
            int atY = y + offset(place.random, distance);
            int atZ = z + offset(place.random, distance);
            Block block = place.get(atX, atY, atZ);
            boolean stone = block == Blocks.netherrack || block == NetherBlocks.basalt
                || block == NetherBlocks.blackstone;
            if (stone && !touchesAir(place, atX, atY, atZ)) place.set(atX, atY, atZ, NetherBlocks.ancientDebris);
        }
    }

    private static int offset(Random random, int distance) {
        return Math.round((random.nextFloat() - random.nextFloat()) * distance);
    }

    private static boolean touchesAir(Place place, int x, int y, int z) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (place.isAir(x + side.offsetX, y + side.offsetY, z + side.offsetZ)) return true;
        }
        return false;
    }

    // Basalt deltas

    private void generateDeltas(Place place) {
        BiomeGenBase deltas = NetherBiomes.basaltDeltas;
        this.onEveryLayer(place, deltas, 40, (x, y, z) -> placeDelta(place, x, y, z));
        this.onEveryLayer(place, deltas, 4, (x, y, z) -> placeColumns(place, x, y, z, 1, 1, 1, 4));
        this.onEveryLayer(place, deltas, 2, (x, y, z) -> placeColumns(place, x, y, z, 2, 3, 5, 10));
        for (int i = 0; i < 75; ++i)
            this.at(place, deltas, 1, TOP, (x, y, z) -> placeBlob(place, x, y, z, NetherBlocks.basalt));
        for (int i = 0; i < 25; ++i)
            this.at(place, deltas, 1, TOP, (x, y, z) -> placeBlob(place, x, y, z, NetherBlocks.blackstone));
        for (int i = 0; i < 16; ++i) this.at(
            place,
            deltas,
            10,
            TOP - 10,
            (x, y, z) -> new WorldGenHellLava(Blocks.flowing_lava, true).generate(place.world, place.random, x, y, z));
    }

    /** DeltaFeature: a pool of lava with a rim of magma. */
    private static void placeDelta(Place place, int x, int y, int z) {
        // The feature starts in the air, but only whole ground becomes lava.
        boolean mayHaveRim = place.random.nextDouble() < 0.9D;
        int rimX = mayHaveRim ? place.random.nextInt(3) : 0;
        int rimZ = mayHaveRim ? place.random.nextInt(3) : 0;
        boolean hasRim = rimX != 0 && rimZ != 0;
        int radiusX = place.between(3, 7);
        int radiusZ = place.between(3, 7);
        int limit = Math.max(radiusX, radiusZ);
        for (int dx = -radiusX; dx <= radiusX; ++dx) {
            for (int dz = -radiusZ; dz <= radiusZ; ++dz) {
                if (Math.abs(dx) + Math.abs(dz) > limit || !isClear(place, x + dx, y, z + dz)) continue;
                if (hasRim) place.set(x + dx, y, z + dz, OceanBlocks.magmaBlock);
                if (isClear(place, x + dx + rimX, y, z + dz + rimZ))
                    place.set(x + dx + rimX, y, z + dz + rimZ, Blocks.lava);
            }
        }
    }

    private static boolean isClear(Place place, int x, int y, int z) {
        Block block = place.get(x, y, z);
        if (block == Blocks.lava || block == Blocks.bedrock
            || block == Blocks.nether_brick
            || block == Blocks.nether_brick_fence
            || block == Blocks.nether_brick_stairs
            || block == Blocks.nether_wart
            || block == Blocks.chest
            || block == Blocks.mob_spawner) return false;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (place.isAir(x + side.offsetX, y + side.offsetY, z + side.offsetZ) != (side == ForgeDirection.UP))
                return false;
        }
        return true;
    }

    /** SteppedColumnClusterFeature. */
    private static void placeColumns(Place place, int x, int y, int z, int minReach, int maxReach, int minHeight,
        int maxHeight) {
        if (!canStandAt(place, x, y, z)) return;
        int height = place.between(minHeight, maxHeight);
        boolean dense = place.random.nextInt(10) != 0;
        int cluster = Math.min(height, dense ? 5 : 8);
        for (int i = dense ? 50 : 15; i > 0; --i) {
            int dx = place.between(-cluster, cluster);
            int dz = place.between(-cluster, cluster);
            int left = height - Math.abs(dx) - Math.abs(dz);
            if (left >= 0) placeColumn(place, x + dx, y, z + dz, left, place.between(minReach, maxReach));
        }
    }

    private static void placeColumn(Place place, int x, int y, int z, int height, int reach) {
        for (int dx = -reach; dx <= reach; ++dx) {
            for (int dz = -reach; dz <= reach; ++dz) {
                int steps = Math.abs(dx) + Math.abs(dz);
                int atY = canFill(place, x + dx, y, z + dz) ? findSurface(place, x + dx, y, z + dz, steps)
                    : findAir(place, x + dx, y, z + dz, steps);
                if (atY < 0) continue;
                for (int left = height - steps / 2; left >= 0; --left, ++atY) {
                    if (canFill(place, x + dx, atY, z + dz)) place.set(x + dx, atY, z + dz, NetherBlocks.basalt);
                    else if (place.get(x + dx, atY, z + dz) != NetherBlocks.basalt) break;
                }
            }
        }
    }

    private static boolean canFill(Place place, int x, int y, int z) {
        return place.isAir(x, y, z) || y <= 32 && place.get(x, y, z)
            .getMaterial() == Material.lava;
    }

    private static boolean canStandAt(Place place, int x, int y, int z) {
        return canFill(place, x, y, z) && !place.isAir(x, y - 1, z) && !isForbidden(place.get(x, y - 1, z));
    }

    /** The tag cannot_place_basalt_pillar_on. */
    private static boolean isForbidden(Block block) {
        return block.getMaterial() == Material.lava || block == Blocks.bedrock
            || block == OceanBlocks.magmaBlock
            || block == Blocks.soul_sand
            || block == Blocks.nether_brick
            || block == Blocks.nether_brick_fence
            || block == Blocks.nether_brick_stairs
            || block == Blocks.nether_wart
            || block == Blocks.chest
            || block == Blocks.mob_spawner;
    }

    private static int findSurface(Place place, int x, int y, int z, int limit) {
        for (; y > 1 && limit > 0; --limit, --y) {
            if (canStandAt(place, x, y, z)) return y;
        }
        return -1;
    }

    private static int findAir(Place place, int x, int y, int z, int limit) {
        for (; y <= TOP && limit > 0; --limit, ++y) {
            if (isForbidden(place.get(x, y, z))) return -1;
            if (place.isAir(x, y, z)) return y;
        }
        return -1;
    }

    /** ReplaceBlobsFeature: the next netherrack below and what is around it. */
    private static void placeBlob(Place place, int x, int y, int z, Block block) {
        while (y > 1 && place.get(x, y, z) != Blocks.netherrack) --y;
        if (y <= 1) return;
        int radiusX = place.between(3, 7);
        int radiusY = place.between(3, 7);
        int radiusZ = place.between(3, 7);
        int limit = Math.max(radiusX, Math.max(radiusY, radiusZ));
        for (int dx = -radiusX; dx <= radiusX; ++dx) {
            for (int dy = -radiusY; dy <= radiusY; ++dy) {
                for (int dz = -radiusZ; dz <= radiusZ; ++dz) {
                    if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= limit
                        && place.get(x + dx, y + dy, z + dz) == Blocks.netherrack)
                        place.set(x + dx, y + dy, z + dz, block);
                }
            }
        }
    }

    // Soul sand valley

    /** basalt_pillar: from the ceiling to the ground, with ragged sides and a foot. */
    private static void placePillar(Place place, int x, int y, int z) {
        Random random = place.random;
        boolean[] sides = { true, true, true, true };
        for (; place.isAir(x, y, z); --y) {
            place.set(x, y, z, NetherBlocks.basalt);
            for (int side = 0; side < 4; ++side) {
                ForgeDirection direction = ForgeDirection.VALID_DIRECTIONS[side + 2];
                sides[side] = sides[side] && place.isAir(x + direction.offsetX, y, z + direction.offsetZ)
                    && random.nextFloat() < 0.9F;
                if (sides[side]) place.set(x + direction.offsetX, y, z + direction.offsetZ, NetherBlocks.basalt);
            }
        }
        ++y;
        for (int side = 2; side < 6; ++side) {
            ForgeDirection direction = ForgeDirection.VALID_DIRECTIONS[side];
            if (random.nextBoolean()) place.set(x + direction.offsetX, y, z + direction.offsetZ, NetherBlocks.basalt);
        }
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                if (random.nextInt(10) >= 10 - Math.abs(dx) * Math.abs(dz)) continue;
                int atY = y;
                for (int drop = 0; drop < 3 && place.isAir(x + dx, atY - 1, z + dz); ++drop) --atY;
                if (!place.isAir(x + dx, atY - 1, z + dz)) place.set(x + dx, atY, z + dz, NetherBlocks.basalt);
            }
        }
    }

    // Plants

    private void generatePlants(Place place) {
        World world = place.world;
        Random random = place.random;
        for (int i = random.nextInt(6); i > 0; --i) this
            .at(place, null, 4, TOP - 4, (x, y, z) -> scatterPlant(place, x, y, z, 96, () -> NetherBlocks.soulFire));
        this.at(
            place,
            NetherBiomes.soulSandValley,
            1,
            TOP,
            (x, y, z) -> scatterPlant(place, x, y, z, 96, () -> NetherBlocks.crimsonRoots));

        BiomeGenBase crimson = NetherBiomes.crimsonForest;
        for (int i = 0; i < 10; ++i) this.at(place, crimson, 1, TOP, (x, y, z) -> placeWeepingVines(place, x, y, z));
        HugeFungus crimsonFungus = NetherBlocks.getHugeFungus(true, false);
        this.onEveryLayer(place, crimson, 8, (x, y, z) -> crimsonFungus.generate(world, random, x, y, z));
        this.onEveryLayer(place, crimson, 6, (x, y, z) -> {
            if (BlockNylium.is(place.get(x, y - 1, z)))
                scatterPlant(place, x, y, z, 64, () -> NetherVegetation.crimson(random));
        });

        BiomeGenBase warped = NetherBiomes.warpedForest;
        HugeFungus warpedFungus = NetherBlocks.getHugeFungus(false, false);
        this.onEveryLayer(place, warped, 8, (x, y, z) -> warpedFungus.generate(world, random, x, y, z));
        this.onEveryLayer(
            place,
            warped,
            5,
            (x, y, z) -> {
                if (BlockNylium.is(place.get(x, y - 1, z)))
                    scatterPlant(place, x, y, z, 64, () -> NetherVegetation.warped(random));
            });
        this.onEveryLayer(
            place,
            warped,
            4,
            (x, y, z) -> {
                if (BlockNylium.is(place.get(x, y - 1, z)))
                    scatterPlant(place, x, y, z, 64, () -> NetherBlocks.netherSprouts);
            });
        for (int i = 0; i < 10; ++i) this.at(
            place,
            warped,
            1,
            TOP,
            (x, y, z) -> NetherVegetation.growTwistingVines(world, random, x, y, z, 64, 7, 4));
    }

    private static void scatterPlant(Place place, int x, int y, int z, int tries, Supplier<Block> plants) {
        for (int i = 0; i < tries; ++i) {
            Block plant = plants.get();
            int atX = x + NetherVegetation.spread(place.random, 7);
            int atY = y + NetherVegetation.spread(place.random, 3);
            int atZ = z + NetherVegetation.spread(place.random, 7);
            if (!place.isAir(atX, atY, atZ)) continue;
            // The fire of 26.4 is only placed on soul soil here.
            boolean stays = plant == NetherBlocks.soulFire ? place.get(atX, atY - 1, atZ) == NetherBlocks.soulSoil
                : plant.canBlockStay(place.world, atX, atY, atZ);
            if (stays) place.set(atX, atY, atZ, plant);
        }
    }

    private static boolean canHangFrom(Block block) {
        return block == Blocks.netherrack || block == NetherBlocks.netherWartBlock;
    }

    /** weeping_vines: wart blocks at the ceiling and vines below them. */
    private static void placeWeepingVines(Place place, int x, int y, int z) {
        if (!place.isAir(x, y, z) || !canHangFrom(place.get(x, y + 1, z))) return;
        Random random = place.random;
        place.set(x, y, z, NetherBlocks.netherWartBlock);
        for (int i = 0; i < 200; ++i) {
            int atX = x + NetherVegetation.spread(random, 5);
            int atY = y + spreadDown(random);
            int atZ = z + NetherVegetation.spread(random, 5);
            if (!place.isAir(atX, atY, atZ)) continue;
            int neighbours = 0;
            for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
                if (canHangFrom(place.get(atX + side.offsetX, atY + side.offsetY, atZ + side.offsetZ))) ++neighbours;
            }
            if (neighbours == 1) place.set(atX, atY, atZ, NetherBlocks.netherWartBlock);
        }
        for (int i = 0; i < 100; ++i) {
            int atX = x + NetherVegetation.spread(random, 7);
            int atY = y + spreadDown(random);
            int atZ = z + NetherVegetation.spread(random, 7);
            if (!place.isAir(atX, atY, atZ) || !canHangFrom(place.get(atX, atY + 1, atZ))) continue;
            int weight = random.nextInt(15);
            int length = weight < 10 ? place.between(1, 8) : weight < 12 ? place.between(2, 17) : 1;
            for (; length >= 0; --length, --atY) {
                boolean last = length == 0 || !place.isAir(atX, atY - 1, atZ);
                place.world.setBlock(
                    atX,
                    atY,
                    atZ,
                    last ? NetherBlocks.weepingVines : NetherBlocks.weepingVinesPlant,
                    last ? BlockNetherVines.getMeta(place.between(17, 25)) : 0,
                    2);
                if (last) break;
            }
        }
    }

    /** A trapezoid from -4 to 1 with a plateau of 3. */
    private static int spreadDown(Random random) {
        return -4 + random.nextInt(5) + random.nextInt(2);
    }
}
