package com.marrybye.retromcrenewed.modules.caves.entity;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.PlayerAreaSpawner;
import com.marrybye.retromcrenewed.modules.caves.CavesConfig;
import com.marrybye.retromcrenewed.modules.caves.world.CaveBiomes;

/** Axolotls of the lush caves. */
public final class AxolotlSpawner extends PlayerAreaSpawner {

    private static final int PHASE = 10;
    private static final int MAX_NEAR_PLAYER = 5;
    private static final int ATTEMPTS = 48;

    @Override
    protected void spawn(World world, List<EntityPlayer> players, int phase) {
        if (phase == PHASE && CavesConfig.spawnAxolotls) trySpawnAxolotls(world, players);
    }

    /**
     * Axolotls of the lush caves: 26.4 spawns groups of four to six in water above clay and allows five around a
     * player.
     */
    private static void trySpawnAxolotls(World world, List<EntityPlayer> players) {
        Random rand = world.rand;
        for (EntityPlayer player : players) {
            if (world.getEntitiesWithinAABB(EntityAxolotl.class, player.boundingBox.expand(96.0D, 64.0D, 96.0D))
                .size() >= MAX_NEAR_PLAYER) continue;
            int px = MathHelper.floor_double(player.posX);
            int pz = MathHelper.floor_double(player.posZ);
            for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
                double angle = rand.nextDouble() * Math.PI * 2.0D;
                double dist = 24.0D + rand.nextDouble() * 40.0D;
                int sx = px + MathHelper.floor_double(Math.cos(angle) * dist);
                int sz = pz + MathHelper.floor_double(Math.sin(angle) * dist);
                if (!world.blockExists(sx, 64, sz)) continue;
                int sy = findCavePool(world, sx, sz, rand);
                if (sy > 0 && world.getClosestPlayer(sx + 0.5D, sy, sz + 0.5D, 24.0D) == null
                    && spawnAxolotls(world, sx, sy, sz, rand)) break;
            }
        }
    }

    private static boolean isAxolotlWater(World world, int x, int y, int z) {
        return world.blockExists(x, y, z) && world.getBlock(x, y, z) == Blocks.water
            && world.getBlock(x, y - 1, z) == Blocks.clay;
    }

    private static int findCavePool(World world, int x, int z, Random rand) {
        int found = 0;
        int picked = -1;
        for (int y = Math.min(world.getHeightValue(x, z), 200); y > 4; y--) {
            if (isAxolotlWater(world, x, y, z) && CaveBiomes.get(world, x, y, z) == CaveBiomes.Kind.LUSH
                && rand.nextInt(++found) == 0) picked = y;
        }
        return picked;
    }

    private static boolean spawnAxolotls(World world, int sx, int sy, int sz, Random rand) {
        int[] variants = { EntityAxolotl.randomCommonVariant(rand), EntityAxolotl.randomCommonVariant(rand) };
        int wanted = 4 + rand.nextInt(3);
        int spawned = 0;
        for (int i = 0; i < wanted; i++) {
            int x = sx + rand.nextInt(6) - rand.nextInt(6);
            int z = sz + rand.nextInt(6) - rand.nextInt(6);
            if (!isAxolotlWater(world, x, sy, z)) continue;
            EntityAxolotl axolotl = new EntityAxolotl(world);
            axolotl.setVariant(variants[rand.nextInt(2)]);
            // The first two of a group are grown up.
            if (spawned >= 2) axolotl.setGrowingAge(-24000);
            axolotl.setLocationAndAngles(x + 0.5D, sy + 0.1D, z + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
            if (canPlace(world, axolotl) && world.spawnEntityInWorld(axolotl)) spawned++;
        }
        return spawned > 0;
    }
}
