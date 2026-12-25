package com.marrybye.retromcrenewed.modules.village.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import com.marrybye.retromcrenewed.modules.village.VillageConfig;
import com.marrybye.retromcrenewed.modules.village.entity.EntityWanderingTrader;

/** WanderingTraderSpawner of 26.4: once a day there is a chance for a visit, and it grows until one happens. */
public class WanderingTraderSpawner extends WorldSavedData {

    private static final String NAME = "retromcrenewed_wandering_trader";
    private static final int TICK_DELAY = 1200;
    private static final int SPAWN_DELAY = 24000;
    private static final int MIN_CHANCE = 25;
    private static final int MAX_CHANCE = 75;
    private static final int CHANCE_INCREASE = 25;
    private static final int ONE_IN = 10;
    private static final int ATTEMPTS = 10;
    private static final int RADIUS = 48;
    private static final int STAY_TICKS = 48000;

    private int spawnDelay = SPAWN_DELAY;
    private int spawnChance = MIN_CHANCE;

    public WanderingTraderSpawner(String name) {
        super(name);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.spawnDelay = tag.getInteger("spawn_delay");
        this.spawnChance = tag.getInteger("spawn_chance");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger("spawn_delay", this.spawnDelay);
        tag.setInteger("spawn_chance", this.spawnChance);
    }

    public static void tick(World world) {
        if (!VillageConfig.enableWanderingTraders || world.provider.dimensionId != 0
            || world.getTotalWorldTime() % TICK_DELAY != 0) return;
        WanderingTraderSpawner data = (WanderingTraderSpawner) world.perWorldStorage
            .loadData(WanderingTraderSpawner.class, NAME);
        if (data == null) world.perWorldStorage.setData(NAME, data = new WanderingTraderSpawner(NAME));
        data.count(world);
    }

    private void count(World world) {
        this.spawnDelay -= TICK_DELAY;
        if (this.spawnDelay <= 0) {
            this.spawnDelay = SPAWN_DELAY;
            int chance = this.spawnChance;
            this.spawnChance = MathHelper.clamp_int(chance + CHANCE_INCREASE, MIN_CHANCE, MAX_CHANCE);
            if (world.rand.nextInt(100) <= chance && spawn(world, world.rand)) this.spawnChance = MIN_CHANCE;
        }
        this.markDirty();
    }

    private static boolean spawn(World world, Random random) {
        if (world.playerEntities.isEmpty()) return true;
        if (random.nextInt(ONE_IN) != 0) return false;
        return visit(world, (EntityPlayer) world.playerEntities.get(random.nextInt(world.playerEntities.size())));
    }

    /** Lets a trader come to the village near a player, or to the player. */
    public static boolean visit(World world, EntityPlayer player) {
        ChunkCoordinates place = new ChunkCoordinates(
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(player.boundingBox.minY),
            MathHelper.floor_double(player.posZ));
        Village village = world.villageCollectionObj == null ? null
            : world.villageCollectionObj.findNearestVillage(place.posX, place.posY, place.posZ, RADIUS);
        if (village != null) place = village.getCenter();
        ChunkCoordinates start = findStart(world, place, world.rand);
        if (start == null || !hasSpace(world, start)) return false;
        EntityWanderingTrader trader = EntityWanderingTrader.createVisitor(world, place, STAY_TICKS);
        trader.setLocationAndAngles(start.posX + 0.5D, start.posY, start.posZ + 0.5D, world.rand.nextFloat() * 360, 0);
        return world.spawnEntityInWorld(trader);
    }

    private static ChunkCoordinates findStart(World world, ChunkCoordinates place, Random random) {
        for (int i = 0; i < ATTEMPTS; i++) {
            int x = place.posX + random.nextInt(RADIUS * 2) - RADIUS;
            int z = place.posZ + random.nextInt(RADIUS * 2) - RADIUS;
            if (!world.blockExists(x, 0, z)) continue;
            int y = world.getTopSolidOrLiquidBlock(x, z);
            if (World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && isFree(world, x, y, z)
                && isFree(world, x, y + 1, z)) return new ChunkCoordinates(x, y, z);
        }
        return null;
    }

    private static boolean isFree(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return !block.getMaterial()
            .isLiquid() && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null;
    }

    private static boolean hasSpace(World world, ChunkCoordinates place) {
        for (int x = 0; x <= 1; x++) for (int y = 0; y <= 2; y++) for (int z = 0; z <= 1; z++)
            if (!isFree(world, place.posX + x, place.posY + y, place.posZ + z)) return false;
        return true;
    }
}
