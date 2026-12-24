package com.marrybye.retromcrenewed.modules.ocean.entity;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.PlayerAreaSpawner;

/** Animals of beaches and swamps. They spawn in daylight or bright light only and in groups of two to five. */
public abstract class ShoreAnimalSpawner extends PlayerAreaSpawner {

    private static final int ATTEMPTS = 48;
    /** One of this many passes looks for a place, so the shores do not refill at once. */
    private static final int RARITY = 6;
    private static final int MIN_LIGHT = 9;

    private final Class<? extends EntityLiving> type;
    private final int maxNearPlayer;
    private final int phase;

    /** @param phase the tick of a cycle in which this spawner works */
    protected ShoreAnimalSpawner(Class<? extends EntityLiving> type, int maxNearPlayer, int phase) {
        this.type = type;
        this.maxNearPlayer = maxNearPlayer;
        this.phase = phase;
    }

    protected abstract boolean isEnabled();

    /** Whether an animal can stand here. The light has already been checked. */
    protected abstract boolean isHome(World world, int x, int y, int z);

    protected abstract EntityLiving create(World world);

    protected void onGroupSpawned(World world, int x, int z, Random rand) {}

    @Override
    protected final void spawn(World world, List<EntityPlayer> players, int phase) {
        if (phase != this.phase || !isEnabled()) return;
        Random rand = world.rand;
        for (EntityPlayer player : players) {
            if (rand.nextInt(RARITY) != 0) continue;
            int wild = 0;
            for (Object animal : world
                .getEntitiesWithinAABB(this.type, player.boundingBox.expand(96.0D, 64.0D, 96.0D))) {
                if (!((EntityLiving) animal).isNoDespawnRequired()) wild++;
            }
            int left = this.maxNearPlayer - wild;
            if (left <= 0) continue;
            int px = MathHelper.floor_double(player.posX);
            int pz = MathHelper.floor_double(player.posZ);
            for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
                double angle = rand.nextDouble() * Math.PI * 2.0D;
                double dist = 24.0D + rand.nextDouble() * 40.0D;
                int x = px + MathHelper.floor_double(Math.cos(angle) * dist);
                int z = pz + MathHelper.floor_double(Math.sin(angle) * dist);
                if (!world.blockExists(x, 64, z)) continue;
                int y = world.getTopSolidOrLiquidBlock(x, z);
                if (!isShore(world, x, y, z) || world.getClosestPlayer(x + 0.5D, y, z + 0.5D, 24.0D) != null) continue;
                if (spawnGroup(world, x, z, left, rand)) break;
            }
        }
    }

    private boolean isShore(World world, int x, int y, int z) {
        return y > 0 && world.getFullBlockLightValue(x, y, z) >= MIN_LIGHT && isHome(world, x, y, z);
    }

    private boolean spawnGroup(World world, int centerX, int centerZ, int left, Random rand) {
        int wanted = Math.min(left, 2 + rand.nextInt(4));
        boolean spawned = false;
        for (int i = 0; i < wanted; i++) {
            int x = centerX + rand.nextInt(6) - rand.nextInt(6);
            int z = centerZ + rand.nextInt(6) - rand.nextInt(6);
            if (!world.blockExists(x, 64, z)) continue;
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (isShore(world, x, y, z)) spawned |= place(world, create(world), x, y, z, rand);
        }
        if (spawned) onGroupSpawned(world, centerX, centerZ, rand);
        return spawned;
    }
}
