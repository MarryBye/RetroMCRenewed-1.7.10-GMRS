package com.marrybye.retromcrenewed.modules.nether.world.structure;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;
import com.marrybye.retromcrenewed.common.world.structure.Orientation;
import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;
import com.marrybye.retromcrenewed.modules.village.world.TemplateBlock;
import com.marrybye.retromcrenewed.modules.village.world.VillageLoot;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;

/** RuinedPortalStructure and RuinedPortalPiece of 26.4. The portal is built at once in the middle of four chunks. */
final class RuinedPortals {

    private static final int SPACING = 40;
    private static final int SEPARATION = 15;
    private static final int SALT = 34222645;
    /** 15 blocks above the bottom of the world, which lies at -64 in 26.4. */
    private static final int LOWEST = 15;
    private static final int PORTALS = 10;
    private static final int GIANT_PORTALS = 3;
    private static final float[] NETHERRACK_BY_DISTANCE = { 1, 1, 1, 1, 1, 1, 1, 0.9F, 0.9F, 0.8F, 0.7F, 0.6F, 0.4F,
        0.2F };
    private static final ForgeDirection[] SIDES = { ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH,
        ForgeDirection.EAST };
    private static final String[] FACINGS = { "south", "west", "north", "east" };
    private static final TemplateBlock MAGMA = TemplateBlock.parse("minecraft:magma_block");

    private enum Place {
        SURFACE,
        PARTLY_BURIED,
        OCEAN_FLOOR,
        MOUNTAIN,
        UNDERGROUND,
        NETHER
    }

    /** The structures of 26.4; two of them choose between the surface and a place below it. */
    enum Kind {

        STANDARD("ruined_portal", Place.SURFACE, Place.UNDERGROUND, 0.2F, false, true),
        DESERT("ruined_portal_desert", Place.PARTLY_BURIED, null, 0, false, false),
        JUNGLE("ruined_portal_jungle", Place.SURFACE, null, 0.8F, true, false),
        MOUNTAIN("ruined_portal_mountain", Place.SURFACE, Place.MOUNTAIN, 0.2F, false, true),
        NETHER("ruined_portal_nether", Place.NETHER, null, 0, false, false),
        OCEAN("ruined_portal_ocean", Place.OCEAN_FLOOR, null, 0.8F, false, true),
        SWAMP("ruined_portal_swamp", Place.OCEAN_FLOOR, null, 0.5F, true, false);

        final String id;
        private final Place place;
        /** Used half of the time, with air around the portal. */
        private final Place hidden;
        private final float mossiness;
        private final boolean vines;
        private final boolean canBeCold;

        Kind(String id, Place place, Place hidden, float mossiness, boolean vines, boolean canBeCold) {
            this.id = id;
            this.place = place;
            this.hidden = hidden;
            this.mossiness = mossiness;
            this.vines = vines;
            this.canBeCold = canBeCold;
        }

        private static Kind of(World world, int x, int z) {
            if (world.provider.dimensionId == NetherStructures.NETHER) return NETHER;
            BiomeGenBase biome = world.getWorldChunkManager()
                .getBiomeGenAt(x, z);
            if (is(biome, Type.OCEAN)) return OCEAN;
            if (is(biome, Type.RIVER) || is(biome, Type.BEACH)) return STANDARD;
            if (is(biome, Type.SWAMP)) return SWAMP;
            if (is(biome, Type.JUNGLE)) return JUNGLE;
            if (is(biome, Type.MOUNTAIN) || is(biome, Type.MESA)) return MOUNTAIN;
            return is(biome, Type.SANDY) ? DESERT : STANDARD;
        }

        private static boolean is(BiomeGenBase biome, Type type) {
            return BiomeDictionary.isBiomeOfType(biome, type);
        }

        boolean isAt(World world, int chunkX, int chunkZ) {
            return isStart(world, chunkX, chunkZ) && of(world, chunkX * 16 + 16, chunkZ * 16 + 16) == this;
        }
    }

    private final World world;
    private final Random random;
    private final Kind kind;
    private final Place place;
    private final PlacedTemplate portal;
    private final int centerX;
    private final int centerZ;
    private final boolean cold;

    private RuinedPortals(World world, Random random, int chunkX, int chunkZ) {
        this.world = world;
        this.random = random;
        this.centerX = chunkX * 16 + 16;
        this.centerZ = chunkZ * 16 + 16;
        this.kind = Kind.of(world, this.centerX, this.centerZ);
        this.place = this.kind.hidden != null && random.nextBoolean() ? this.kind.hidden : this.kind.place;
        String name = random.nextFloat() < 0.05F ? "giant_portal_" + (1 + random.nextInt(GIANT_PORTALS))
            : "portal_" + (1 + random.nextInt(PORTALS));
        int rotation = random.nextInt(4);
        int mirror = random.nextBoolean() ? Orientation.MIRROR_NONE : Orientation.MIRROR_FRONT_BACK;
        this.portal = new PlacedTemplate("ruined_portal/" + name, mirror, rotation);
        this.portal.minX = this.centerX - this.portal.sizeX / 2;
        this.portal.minZ = this.centerZ - this.portal.sizeZ / 2;
        this.portal.minY = this.findHeight();
        this.cold = this.kind.canBeCold && world.getBiomeGenForCoords(this.centerX, this.centerZ)
            .getFloatTemperature(this.centerX, this.portal.minY, this.centerZ) < 0.15F;
    }

    private static boolean isStart(World world, int chunkX, int chunkZ) {
        return StructurePlaces.isRegionStart(world, chunkX, chunkZ, SPACING, SEPARATION, SALT, false);
    }

    static void generate(World world, Random random, int chunkX, int chunkZ) {
        if (isStart(world, chunkX, chunkZ)) new RuinedPortals(world, random, chunkX, chunkZ).build();
    }

    // Place

    private int between(int min, int max) {
        return min < max ? min + this.random.nextInt(max - min + 1) : max;
    }

    private int findHeight() {
        int surface = this.getSurface(this.centerX, this.centerZ);
        int highest = surface - this.portal.sizeY;
        int y = switch (this.place) {
            case NETHER -> this.random.nextBoolean() ? this.between(27, 29) : this.between(29, 100);
            case MOUNTAIN -> this.between(70, highest);
            case UNDERGROUND -> this.between(LOWEST, highest);
            case PARTLY_BURIED -> highest + this.between(2, 8);
            default -> surface;
        };
        // Down until three corners stand on something.
        for (; y > LOWEST; --y) {
            int corners = 0;
            for (int x : new int[] { this.portal.minX, this.portal.maxX() }) {
                for (int z : new int[] { this.portal.minZ, this.portal.maxZ() }) {
                    if (this.isGround(this.world.getBlock(x, y, z))) ++corners;
                }
            }
            if (corners >= 3) break;
        }
        return y;
    }

    private boolean isGround(Block block) {
        Material material = block.getMaterial();
        return this.place == Place.OCEAN_FLOOR ? material.blocksMovement() : material != Material.air;
    }

    /** The topmost block of the terrain. Trees of other chunks may already stand there. */
    private int getSurface(int x, int z) {
        int y = this.world.getHeightValue(x, z);
        // The height map leaves water out only where it is deep, so start above it.
        while (y < 255 && !this.world.isAirBlock(x, y, z)) ++y;
        while (y > 0 && !this.isTerrain(this.world.getBlock(x, y, z))) --y;
        return y;
    }

    private boolean isTerrain(Block block) {
        Material material = block.getMaterial();
        if (material.isLiquid()) return this.place != Place.OCEAN_FLOOR;
        return material.blocksMovement() && material != Material.leaves && material != Material.wood;
    }

    // Building

    private void build() {
        this.portal.forEach((x, y, z, entry) -> {
            boolean pocket = this.place == this.kind.hidden;
            if (entry.block.isMarker() || entry.block.isVoid() || entry.block.isAir() && !pocket) return;
            Block current = this.world.getBlock(x, y, z);
            if (isProtected(current)) return;
            TemplateBlock block = this.age(this.replace(entry.block));
            if (current.getMaterial() == Material.lava && !isFull(block)) return;
            if (this.place == Place.NETHER) block = toBlackstone(block);
            boolean inWater = current.getMaterial() == Material.water;
            if (block.isAir()) this.world.setBlock(x, y, z, Blocks.air, 0, 2);
            else this.portal.place(this.world, x, y, z, block);
            if (inWater && !isFull(block) && !block.isAir())
                FluidlogManager.setWaterloggedWorldgen(this.world, x, y, z);
            if (this.world.getTileEntity(x, y, z) instanceof IInventory chest)
                VillageLoot.fillFrom(chest, this.random, "chests/ruined_portal");
        });
        this.spreadNetherrack();
        for (int x = this.portal.minX + 1; x < this.portal.maxX(); ++x) {
            for (int z = this.portal.minZ + 1; z < this.portal.maxZ(); ++z) {
                if (this.world.getBlock(x, this.portal.minY, z) == Blocks.netherrack)
                    this.addColumn(x, this.portal.minY - 1, z);
            }
        }
        if (!this.kind.vines) return;
        for (int y = this.portal.minY; y <= this.portal.maxY(); ++y) {
            for (int z = this.portal.minZ; z <= this.portal.maxZ(); ++z) {
                for (int x = this.portal.minX; x <= this.portal.maxX(); ++x) {
                    this.addVine(x, y, z);
                    if (this.kind == Kind.JUNGLE) this.addLeaves(x, y, z);
                }
            }
        }
    }

    /** The tag features_cannot_replace. */
    private static boolean isProtected(Block block) {
        return block == Blocks.bedrock || block == Blocks.mob_spawner
            || block == Blocks.chest
            || block == Blocks.end_portal_frame;
    }

    private static boolean isFull(TemplateBlock block) {
        String name = block.name;
        return !(block.isAir() || name.endsWith("_stairs")
            || name.endsWith("_slab")
            || name.endsWith("_wall")
            || name.equals("iron_bars")
            || name.equals("chest"));
    }

    private TemplateBlock replace(TemplateBlock block) {
        switch (block.name) {
            case "gold_block":
                return this.random.nextFloat() < 0.3F ? TemplateBlock.parse("minecraft:air") : block;
            case "lava":
                if (this.place == Place.OCEAN_FLOOR) return MAGMA;
                if (this.cold) return TemplateBlock.parse("minecraft:netherrack");
                return this.random.nextFloat() < 0.2F ? MAGMA : block;
            case "netherrack":
                return !this.cold && this.random.nextFloat() < 0.07F ? MAGMA : block;
            default:
                return block;
        }
    }

    /** BlockAgeProcessor. */
    private TemplateBlock age(TemplateBlock block) {
        String name = block.name;
        if (name.equals("stone_bricks") || name.equals("stone") || name.equals("chiseled_stone_bricks")) {
            if (this.random.nextBoolean()) return block;
            boolean mossy = this.random.nextFloat() < this.kind.mossiness;
            if (this.random.nextBoolean())
                return TemplateBlock.parse(mossy ? "minecraft:mossy_stone_bricks" : "minecraft:cracked_stone_bricks");
            Map<String, String> state = new HashMap<>();
            state.put("facing", FACINGS[this.random.nextInt(4)]);
            state.put("half", this.random.nextBoolean() ? "top" : "bottom");
            return TemplateBlock
                .create(mossy ? "minecraft:mossy_stone_brick_stairs" : "minecraft:stone_brick_stairs", state);
        }
        if (name.endsWith("_stairs")) {
            if (this.random.nextBoolean()) return block;
            boolean first = this.random.nextBoolean();
            if (this.random.nextFloat() < this.kind.mossiness) return first ? block.rename("mossy_stone_brick_stairs")
                : TemplateBlock.parse("minecraft:mossy_stone_brick_slab");
            return TemplateBlock.parse(first ? "minecraft:stone_slab" : "minecraft:stone_brick_slab");
        }
        if (name.endsWith("_slab"))
            return this.random.nextFloat() < this.kind.mossiness ? block.rename("mossy_stone_brick_slab") : block;
        if (name.endsWith("_wall"))
            return this.random.nextFloat() < this.kind.mossiness ? block.rename("mossy_stone_brick_wall") : block;
        if (name.equals("obsidian") && this.random.nextFloat() < 0.15F)
            return TemplateBlock.create("minecraft:crying_obsidian", Collections.emptyMap());
        return block;
    }

    /** BlackstoneReplaceProcessor for the blocks that portals have. */
    private static TemplateBlock toBlackstone(TemplateBlock block) {
        String name = block.name;
        if (name.startsWith("mossy_")) name = name.substring("mossy_".length());
        switch (name) {
            case "stone":
                return block.rename("polished_blackstone");
            case "stone_bricks":
                return block.rename("polished_blackstone_bricks");
            case "cracked_stone_bricks":
                return block.rename("cracked_polished_blackstone_bricks");
            case "chiseled_stone_bricks":
                return block.rename("chiseled_polished_blackstone");
            case "iron_bars":
                return block.rename("iron_chain");
            case "smooth_stone_slab":
            case "stone_slab":
                return block.rename("polished_blackstone_slab");
            case "stone_brick_stairs":
            case "stone_brick_slab":
            case "stone_brick_wall":
                return block.rename("polished_blackstone" + name.substring("stone".length()));
            default:
                return block;
        }
    }

    // The ground around it

    private void spreadNetherrack() {
        boolean followsGround = this.place == Place.SURFACE || this.place == Place.OCEAN_FLOOR;
        int reach = NETHERRACK_BY_DISTANCE.length;
        int width = (this.portal.sizeX + this.portal.sizeZ) / 2;
        int less = this.random.nextInt(Math.max(1, 8 - width / 2));
        for (int x = this.centerX - reach; x <= this.centerX + reach; ++x) {
            for (int z = this.centerZ - reach; z <= this.centerZ + reach; ++z) {
                int distance = Math.abs(x - this.centerX) + Math.abs(z - this.centerZ) + less;
                if (distance >= reach || this.random.nextDouble() >= NETHERRACK_BY_DISTANCE[distance]) continue;
                int surface = this.getSurface(x, z);
                int y = followsGround ? surface : Math.min(this.portal.minY, surface);
                if (Math.abs(y - this.portal.minY) > 3 || !this.canBecomeNetherrack(x, y, z)) continue;
                this.placeNetherrack(x, y, z);
                if (this.kind == Kind.JUNGLE) this.addLeaves(x, y, z);
                this.addColumn(x, y - 1, z);
            }
        }
    }

    private void addColumn(int x, int y, int z) {
        this.placeNetherrack(x, y, z);
        for (int left = 8; left > 0 && this.random.nextBoolean(); --left) this.placeNetherrack(x, --y, z);
    }

    private boolean canBecomeNetherrack(int x, int y, int z) {
        Block block = this.world.getBlock(x, y, z);
        return y > 0 && block.getMaterial() != Material.air
            && block != Blocks.obsidian
            && !isProtected(block)
            && (this.place == Place.NETHER || block.getMaterial() != Material.lava);
    }

    private void placeNetherrack(int x, int y, int z) {
        if (!this.canBecomeNetherrack(x, y, z)) return;
        boolean magma = !this.cold && this.random.nextFloat() < 0.07F;
        this.world.setBlock(x, y, z, magma ? OceanBlocks.magmaBlock : Blocks.netherrack, 0, 2);
    }

    private void addVine(int x, int y, int z) {
        Block block = this.world.getBlock(x, y, z);
        if (block.getMaterial() == Material.air || block == Blocks.vine) return;
        int direction = this.random.nextInt(4);
        ForgeDirection side = SIDES[direction];
        if (this.world.isAirBlock(x + side.offsetX, y, z + side.offsetZ)
            && block.isSideSolid(this.world, x, y, z, side))
            this.world.setBlock(x + side.offsetX, y, z + side.offsetZ, Blocks.vine, 1 << (direction + 2 & 3), 2);
    }

    private void addLeaves(int x, int y, int z) {
        if (this.random.nextBoolean() && this.world.getBlock(x, y, z) == Blocks.netherrack
            && this.world.isAirBlock(x, y + 1, z)) this.world.setBlock(x, y + 1, z, Blocks.leaves, 3 | 4, 2);
    }
}
