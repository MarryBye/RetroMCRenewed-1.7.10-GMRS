package com.marrybye.retromcrenewed.modules.end.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.marrybye.retromcrenewed.modules.end.EndBlocks;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityEndGateway;

/** Builds gateways and finds the place on the outer islands where they lead: TheEndGatewayBlockEntity of 26.4. */
public final class EndGateways {

    private static final int DISTANCE = 1024;
    private static final int CHUNK_LIMIT = 16;
    private static final int HEIGHT_ABOVE_GROUND = 10;
    private static final int ISLAND_HEIGHT = 75;
    private static final int LOWEST_GROUND = 30;
    private static final int TOP = 255;

    private EndGateways() {}

    /**
     * EndGatewayFeature.
     *
     * @param exit null if it is looked for when somebody enters
     */
    public static void place(World world, int x, int y, int z, ChunkCoordinates exit, boolean exact) {
        for (int atX = -1; atX <= 1; atX++) {
            for (int atY = -2; atY <= 2; atY++) {
                for (int atZ = -1; atZ <= 1; atZ++) {
                    boolean middle = atX == 0 && atZ == 0;
                    boolean end = Math.abs(atY) == 2;
                    boolean bedrock = atY != 0 && (end ? middle : atX == 0 || atZ == 0);
                    Block block = middle && atY == 0 ? EndBlocks.endGateway : bedrock ? Blocks.bedrock : Blocks.air;
                    world.setBlock(x + atX, y + atY, z + atZ, block, 0, 3);
                }
            }
        }
        if (exit != null && world.getTileEntity(x, y, z) instanceof TileEntityEndGateway gateway)
            gateway.setExit(exit, exact);
    }

    /** Looks for ground on the outer islands, builds the gateway back and returns its place. */
    public static ChunkCoordinates createExit(World world, int x, int y, int z) {
        double length = Math.sqrt((double) x * x + (double) z * z);
        double wayX = length == 0 ? 0 : x / length;
        double wayZ = length == 0 ? 0 : z / length;
        double atX = wayX * DISTANCE;
        double atZ = wayZ * DISTANCE;
        for (int i = CHUNK_LIMIT; i > 0 && !isEmpty(world, atX, atZ); i--) {
            atX -= wayX * 16;
            atZ -= wayZ * 16;
        }
        for (int i = CHUNK_LIMIT; i > 0 && isEmpty(world, atX, atZ); i--) {
            atX += wayX * 16;
            atZ += wayZ * 16;
        }
        ChunkCoordinates ground = findGround(getChunk(world, atX, atZ));
        if (ground == null) {
            ground = new ChunkCoordinates(
                MathHelper.floor_double(atX + 0.5D),
                ISLAND_HEIGHT,
                MathHelper.floor_double(atZ + 0.5D));
            Random random = new Random(ground.posX * 341873128712L + ground.posZ * 132897987541L);
            EndFeatures.placeIsland(world, random, ground.posX, ground.posY, ground.posZ);
        }
        ChunkCoordinates exit = findHighest(world, ground, CHUNK_LIMIT, true);
        exit.posY += HEIGHT_ABOVE_GROUND;
        place(world, exit.posX, exit.posY, exit.posZ, new ChunkCoordinates(x, y, z), false);
        return exit;
    }

    /** Where somebody comes out of a gateway: on the highest block near it. */
    public static ChunkCoordinates findLanding(World world, ChunkCoordinates exit) {
        ChunkCoordinates highest = findHighest(
            world,
            new ChunkCoordinates(exit.posX, exit.posY + 2, exit.posZ),
            5,
            false);
        highest.posY++;
        return highest;
    }

    private static ChunkCoordinates findHighest(World world, ChunkCoordinates around, int distance, boolean bedrock) {
        ChunkCoordinates highest = null;
        for (int x = around.posX - distance; x <= around.posX + distance; x++) {
            for (int z = around.posZ - distance; z <= around.posZ + distance; z++) {
                if (!bedrock && x == around.posX && z == around.posZ) continue;
                Chunk chunk = world.getChunkFromBlockCoords(x, z);
                int top = Math.min(chunk.getTopFilledSegment() + 15, TOP);
                for (int y = top; y > (highest == null ? 0 : highest.posY); y--) {
                    Block block = chunk.getBlock(x & 15, y, z & 15);
                    if (!block.isNormalCube() || !bedrock && block == Blocks.bedrock) continue;
                    highest = new ChunkCoordinates(x, y, z);
                    break;
                }
            }
        }
        return highest != null ? highest : new ChunkCoordinates(around);
    }

    private static Chunk getChunk(World world, double x, double z) {
        return world.getChunkFromBlockCoords(MathHelper.floor_double(x), MathHelper.floor_double(z));
    }

    private static boolean isEmpty(World world, double x, double z) {
        return getChunk(world, x, z).getAreLevelsEmpty(0, TOP);
    }

    /** The end stone with room above that is next to the middle of the world. */
    private static ChunkCoordinates findGround(Chunk chunk) {
        ChunkCoordinates best = null;
        double bestDistance = 0;
        int top = Math.min(chunk.getTopFilledSegment() + 15, TOP - 2);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = LOWEST_GROUND; y <= top; y++) {
                    if (chunk.getBlock(x, y, z) != Blocks.end_stone || chunk.getBlock(x, y + 1, z)
                        .isNormalCube()
                        || chunk.getBlock(x, y + 2, z)
                            .isNormalCube())
                        continue;
                    double atX = chunk.xPosition * 16 + x + 0.5D;
                    double atZ = chunk.zPosition * 16 + z + 0.5D;
                    double distance = atX * atX + (y + 0.5D) * (y + 0.5D) + atZ * atZ;
                    if (best != null && distance >= bestDistance) continue;
                    best = new ChunkCoordinates(chunk.xPosition * 16 + x, y, chunk.zPosition * 16 + z);
                    bestDistance = distance;
                }
            }
        }
        return best;
    }
}
