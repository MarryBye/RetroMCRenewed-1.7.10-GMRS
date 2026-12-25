package com.marrybye.retromcrenewed.modules.depths.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks.Variant;

/**
 * Builds the corridors and crossings of 26.4 {@code MineshaftPieces}, which fit into large caves: they stand on trunks
 * or
 * hang from chains there. Their places are those of 1.7.10, where the plan of a mineshaft is the same.
 */
public final class MineshaftBuilder {

    private static final int MAX_PILLAR = 20;
    private static final int MAX_CHAIN = 50;
    private static final int DARK_OAK = 5;

    private final World world;
    private final Random random;
    /** The part of the world that is being populated. */
    private final StructureBoundingBox area;
    private final StructureBoundingBox box;
    private final int direction;
    private final Variant planks;
    private final Variant log;
    private final Variant fence;
    private final Variant chain = ModernBlocks.find("iron_chain");
    private final Variant air = new Variant(Blocks.air, 0);

    /** @param direction that of the piece in 1.7.10, or -1 if its places are those of the world */
    public MineshaftBuilder(World world, Random random, StructureBoundingBox area, StructureBoundingBox box,
        int direction, boolean mesa) {
        this.world = world;
        this.random = random;
        this.area = area;
        this.box = box;
        this.direction = direction;
        this.planks = new Variant(Blocks.planks, mesa ? DARK_OAK : 0);
        this.log = mesa ? new Variant(Blocks.log2, 1) : new Variant(Blocks.log, 0);
        this.fence = mesa ? ModernBlocks.find("dark_oak_fence") : new Variant(Blocks.fence, 0);
    }

    /** {@code MineShaftCorridor.postProcess}; returns whether its spawner exists now. */
    public boolean corridor(int sections, boolean rails, boolean spiders, boolean hasSpawner) {
        int end = sections * 5 - 1;
        fill(0, 0, 0, 2, 1, end, this.air);
        for (int x = 0; x <= 2; x++)
            for (int z = 0; z <= end; z++) if (this.random.nextFloat() <= 0.8F) set(x, 2, z, this.air);
        if (spiders) {
            for (int y = 0; y <= 1; y++) for (int x = 0; x <= 2; x++) for (int z = 0; z <= end; z++)
                if (this.random.nextFloat() <= 0.6F && isInterior(x, y, z)) set(x, y, z, new Variant(Blocks.web, 0));
        }
        for (int section = 0; section < sections; section++) {
            int z = 2 + section * 5;
            support(z);
            for (int x = 0; x <= 2; x += 2) {
                cobweb(0.1F, x, z - 1);
                cobweb(0.1F, x, z + 1);
                cobweb(0.05F, x, z - 2);
                cobweb(0.05F, x, z + 2);
            }
            if (this.random.nextInt(100) == 0) chest(2, z - 1);
            if (this.random.nextInt(100) == 0) chest(0, z + 1);
            if (spiders && !hasSpawner) hasSpawner = spawner(z - 1 + this.random.nextInt(3));
        }
        for (int x = 0; x <= 2; x++) for (int z = 0; z <= end; z++) floor(x, -1, z);
        supportFloor(2);
        if (sections > 1) supportFloor(end - 2);
        if (rails) rails(end);
        return hasSpawner;
    }

    /** {@code MineShaftCrossing.postProcess}. */
    public void crossing(boolean twoFloors) {
        StructureBoundingBox b = this.box;
        if (twoFloors) {
            cross(b.minY, b.minY + 2);
            cross(b.maxY - 2, b.maxY);
            fill(b.minX + 1, b.minY + 3, b.minZ + 1, b.maxX - 1, b.minY + 3, b.maxZ - 1, this.air);
        } else {
            cross(b.minY, b.maxY);
        }
        for (int x = b.minX + 1; x <= b.maxX - 1; x += b.maxX - b.minX - 2) {
            for (int z = b.minZ + 1; z <= b.maxZ - 1; z += b.maxZ - b.minZ - 2) {
                if (get(x, b.maxY + 1, z).getMaterial() != Material.air) fill(x, b.minY, z, x, b.maxY, z, this.planks);
            }
        }
        for (int x = b.minX; x <= b.maxX; x++) for (int z = b.minZ; z <= b.maxZ; z++) floor(x, b.minY - 1, z);
    }

    private void cross(int bottom, int top) {
        StructureBoundingBox b = this.box;
        fill(b.minX + 1, bottom, b.minZ, b.maxX - 1, top, b.maxZ, this.air);
        fill(b.minX, bottom, b.minZ + 1, b.maxX, top, b.maxZ - 1, this.air);
    }

    /** Two posts and a beam, only where a ceiling rests on them. */
    private void support(int z) {
        for (int x = 0; x <= 2; x++) if (get(x, 3, z).getMaterial() == Material.air) return;
        fill(0, 0, z, 0, 1, z, this.fence);
        fill(2, 0, z, 2, 1, z, this.fence);
        if (this.random.nextInt(4) == 0) {
            set(0, 2, z, this.planks);
            set(2, 2, z, this.planks);
            return;
        }
        fill(0, 2, z, 2, 2, z, this.planks);
        // The torch finds the beam by itself.
        if (this.random.nextFloat() < 0.05F) set(1, 2, z - 1, new Variant(Blocks.torch, 0));
        if (this.random.nextFloat() < 0.05F) set(1, 2, z + 1, new Variant(Blocks.torch, 0));
    }

    private void cobweb(float chance, int x, int z) {
        if (!isInterior(x, 2, z) || this.random.nextFloat() >= chance) return;
        int px = worldX(x, z);
        int py = worldY(2);
        int pz = worldZ(x, z);
        int walls = 0;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            int nx = px + side.offsetX;
            int ny = py + side.offsetY;
            int nz = pz + side.offsetZ;
            if (this.area.isVecInside(nx, ny, nz) && this.world.isSideSolid(nx, ny, nz, side.getOpposite())) walls++;
        }
        if (walls >= 2) set(x, 2, z, new Variant(Blocks.web, 0));
    }

    private void chest(int x, int z) {
        int px = worldX(x, z);
        int py = worldY(0);
        int pz = worldZ(x, z);
        if (!this.area.isVecInside(px, py, pz) || !this.world.isAirBlock(px, py, pz)
            || this.world.isAirBlock(px, py - 1, pz)) return;
        this.world.setBlock(px, py, pz, Blocks.rail, this.random.nextInt(2), 2);
        EntityMinecartChest cart = new EntityMinecartChest(this.world, px + 0.5D, py + 0.5D, pz + 0.5D);
        ChestGenHooks loot = ChestGenHooks.getInfo(ChestGenHooks.MINESHAFT_CORRIDOR);
        WeightedRandomChestContent
            .generateChestContents(this.random, loot.getItems(this.random), cart, loot.getCount(this.random));
        this.world.spawnEntityInWorld(cart);
    }

    private boolean spawner(int z) {
        int px = worldX(1, z);
        int py = worldY(0);
        int pz = worldZ(1, z);
        if (!isInterior(1, 0, z)) return false;
        this.world.setBlock(px, py, pz, Blocks.mob_spawner, 0, 2);
        if (this.world.getTileEntity(px, py, pz) instanceof TileEntityMobSpawner spawner) {
            spawner.func_145881_a()
                .setEntityName("CaveSpider");
        }
        return true;
    }

    private void rails(int end) {
        int meta = this.direction == 0 || this.direction == 2 ? 0 : 1;
        for (int z = 0; z <= end; z++) {
            if (get(1, -1, z).func_149730_j() && this.random.nextFloat() < (isInterior(1, 0, z) ? 0.7F : 0.9F))
                set(1, 0, z, new Variant(Blocks.rail, meta));
        }
    }

    private void floor(int x, int y, int z) {
        if (isInterior(x, y, z) && !isSturdy(worldX(x, z), worldY(y), worldZ(x, z), ForgeDirection.UP))
            place(worldX(x, z), worldY(y), worldZ(x, z), this.planks);
    }

    private void supportFloor(int z) {
        for (int x = 0; x <= 2; x += 2) {
            int px = worldX(x, z);
            int py = worldY(-1);
            int pz = worldZ(x, z);
            if (this.area.isVecInside(px, py, pz) && this.world.getBlock(px, py, pz) == this.planks.block)
                pillarOrChain(px, py, pz);
        }
    }

    /** {@code fillPillarDownOrChainUp}: whichever is nearer, the ground or the ceiling. */
    private void pillarOrChain(int x, int y, int z) {
        boolean below = true;
        boolean above = true;
        for (int distance = 1; below || above; distance++) {
            if (below) {
                Block block = this.world.getBlock(x, y - distance, z);
                boolean empty = isEmpty(block) && block.getMaterial() != Material.lava;
                if (!empty && isSturdy(x, y - distance, z, ForgeDirection.UP)) {
                    for (int py = y - distance + 1; py < y; py++) place(x, py, z, this.log);
                    return;
                }
                below = distance <= MAX_PILLAR && empty && y - distance > 1;
            }
            if (above) {
                Block block = this.world.getBlock(x, y + distance, z);
                boolean empty = isEmpty(block);
                if (!empty && !(block instanceof BlockFalling) && isSturdy(x, y + distance, z, ForgeDirection.DOWN)) {
                    place(x, y + 1, z, this.fence);
                    for (int py = y + 2; py < y + distance; py++) place(x, py, z, this.chain);
                    return;
                }
                above = distance <= MAX_CHAIN && empty && y + distance < this.world.getActualHeight() - 1;
            }
        }
    }

    private static boolean isEmpty(Block block) {
        return block.getMaterial() == Material.air || block.getMaterial()
            .isLiquid();
    }

    private boolean isSturdy(int x, int y, int z, ForgeDirection side) {
        return this.world.isSideSolid(x, y, z, side);
    }

    /** Whether there is something above. The height map of 1.7.10 also counts leaves and water. */
    private boolean isInterior(int x, int y, int z) {
        int px = worldX(x, z);
        int py = worldY(y) + 1;
        int pz = worldZ(x, z);
        return this.area.isVecInside(px, py, pz) && py < this.world.getHeightValue(px, pz);
    }

    private void fill(int x0, int y0, int z0, int x1, int y1, int z1, Variant block) {
        for (int y = y0; y <= y1; y++)
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) set(x, y, z, block);
    }

    private Block get(int x, int y, int z) {
        int px = worldX(x, z);
        int py = worldY(y);
        int pz = worldZ(x, z);
        return this.area.isVecInside(px, py, pz) ? this.world.getBlock(px, py, pz) : Blocks.air;
    }

    /** Parts of the mineshaft that exist already are not cut away by the next piece. */
    private void set(int x, int y, int z, Variant block) {
        int px = worldX(x, z);
        int py = worldY(y);
        int pz = worldZ(x, z);
        if (!this.area.isVecInside(px, py, pz)) return;
        Block old = this.world.getBlock(px, py, pz);
        if (old == this.planks.block || old == this.log.block || old == this.fence.block || old == this.chain.block)
            return;
        place(px, py, pz, block);
    }

    private void place(int x, int y, int z, Variant block) {
        this.world.setBlock(x, y, z, block.block, block.meta, 2);
        block.finish(this.world, x, y, z);
    }

    private int worldX(int x, int z) {
        return switch (this.direction) {
            case 0, 2 -> this.box.minX + x;
            case 1 -> this.box.maxX - z;
            case 3 -> this.box.minX + z;
            default -> x;
        };
    }

    private int worldY(int y) {
        return this.direction < 0 ? y : this.box.minY + y;
    }

    private int worldZ(int x, int z) {
        return switch (this.direction) {
            case 0 -> this.box.minZ + z;
            case 2 -> this.box.maxZ - z;
            case 1, 3 -> this.box.minZ + x;
            default -> z;
        };
    }
}
