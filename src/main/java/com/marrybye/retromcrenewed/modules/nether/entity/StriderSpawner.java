package com.marrybye.retromcrenewed.modules.nether.entity;

import java.util.List;
import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.PlayerAreaSpawner;

/** Striders in the lava seas: weight 60 of the category creature in every biome of the Nether, one or two at once. */
public final class StriderSpawner extends PlayerAreaSpawner {

    private static final int NETHER = -1;
    private static final int PHASE = 50;
    private static final int MAX_NEAR_PLAYER = 10;
    private static final int ATTEMPTS = 12;
    private static final double AREA = 96;

    @Override
    protected int getDimension() {
        return NETHER;
    }

    @Override
    protected void spawn(World world, List<EntityPlayer> players, int phase) {
        if (phase != PHASE) return;
        Random random = world.rand;
        for (EntityPlayer player : players) {
            if (world.getEntitiesWithinAABB(EntityStrider.class, player.boundingBox.expand(AREA, AREA, AREA))
                .size() >= MAX_NEAR_PLAYER) continue;
            for (int i = 0; i < ATTEMPTS; ++i) {
                double angle = random.nextDouble() * Math.PI * 2;
                double distance = 24 + random.nextDouble() * 40;
                int x = MathHelper.floor_double(player.posX + Math.cos(angle) * distance);
                int z = MathHelper.floor_double(player.posZ + Math.sin(angle) * distance);
                if (!world.blockExists(x, 64, z)) continue;
                int y = findLava(world, x, random.nextInt(100) + 5, z);
                if (y > 0 && spawnGroup(world, x, y, z, random)) break;
            }
        }
    }

    /** The surface of the lava that a random height is in or above. */
    private static int findLava(World world, int x, int y, int z) {
        while (y > 1 && world.isAirBlock(x, y, z)) --y;
        while (y < 120 && isLava(world, x, y + 1, z)) ++y;
        return isLava(world, x, y, z) && world.isAirBlock(x, y + 1, z) ? y : -1;
    }

    private static boolean isLava(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial() == Material.lava;
    }

    private static boolean spawnGroup(World world, int x, int y, int z, Random random) {
        boolean spawned = false;
        for (int i = 1 + random.nextInt(2); i > 0; --i) {
            int atX = x + random.nextInt(6) - random.nextInt(6);
            int atZ = z + random.nextInt(6) - random.nextInt(6);
            if (!isLava(world, atX, y, atZ) || !world.isAirBlock(atX, y + 1, atZ)) continue;
            EntityStrider strider = new EntityStrider(world);
            strider.setLocationAndAngles(atX + 0.5D, y + 0.5D, atZ + 0.5D, random.nextFloat() * 360, 0);
            if (!canPlace(world, strider)) continue;
            strider.onSpawnWithEgg(null);
            spawned |= world.spawnEntityInWorld(strider);
        }
        return spawned;
    }
}
