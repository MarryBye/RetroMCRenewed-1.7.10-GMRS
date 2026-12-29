package com.marrybye.retromcrenewed.common.spawn;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.IntSupplier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.ForgeEventFactory;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * NaturalSpawner of 26.4 in place of SpawnerAnimals. The lists of the biomes, the events of Forge and the rules of the
 * mobs themselves stay those of 1.7.10, so mods notice no difference. What changes, as in 26.4:
 * <ul>
 * <li>the caps are checked for every chunk against the mobs around the players, not once for the whole world;</li>
 * <li>a random height lies below the highest block of its column, not of the chunk, so high and flat places get their
 * mobs;</li>
 * <li>mobs only appear in chunks where they are also ticked. The others would never vanish and take all places;</li>
 * <li>groups have the size that the list says;</li>
 * <li>mobs in water and lava come from the same lists, see {@link SpawnRules}.</li>
 * </ul>
 */
public final class NaturalSpawner {

    private static final ModuleLogger LOG = new ModuleLogger("spawner", () -> false);

    private static final int AREA = 8;
    private static final int GROUPS = 3;
    private static final int SPREAD = 6;
    private static final double LEAST_DISTANCE_SQ = 24 * 24;
    /** Blocks around a mob that have to be loaded for it to be ticked: World.updateEntityWithOptionalForce. */
    private static final int TICK_MARGIN = 32;

    /** Mobs that no category of the game counts, by the list of a biome in which they are. */
    private static final Map<Class<?>, EnumCreatureType> LISTED_TYPES = new HashMap<>();
    private static final Map<Class<?>, Constructor<?>> CONSTRUCTORS = new HashMap<>();
    private static final Set<Class<?>> BROKEN = new HashSet<>();

    private static boolean isRunning;

    private final WorldServer world;
    private final Random random;
    private final boolean onlyOwn;
    private final EnumCreatureType[] types = EnumCreatureType.values();
    private final List<SpawnRules.OwnCategory> own = SpawnRules.getCategories();
    private final List<EntityPlayer> players = new ArrayList<>();
    private final PotentialCalculator potential = new PotentialCalculator();
    private MobCounts counts;
    private int spawned;

    private NaturalSpawner(WorldServer world, boolean onlyOwn) {
        this.world = world;
        this.random = world.rand;
        this.onlyOwn = onlyOwn;
    }

    /** Whether mobs appear by themselves right now. Forge sends the same event for blocks that spawn mobs. */
    public static boolean isRunning() {
        return isRunning;
    }

    /** Runs another spawner, which mods can tell from their blocks with {@link #isRunning}. */
    public static int runOther(IntSupplier spawner) {
        isRunning = true;
        try {
            return spawner.getAsInt();
        } finally {
            isRunning = false;
        }
    }

    /**
     * One pass, as SpawnerAnimals.findChunksForSpawning.
     *
     * @param onlyOwn only mobs with a rule of {@link SpawnRules}, because another spawner cares for the others
     */
    public static int run(WorldServer world, boolean hostile, boolean peaceful, boolean animals, boolean onlyOwn) {
        if (!hostile && !peaceful) return 0;
        return runOther(() -> new NaturalSpawner(world, onlyOwn).spawn(hostile, peaceful, animals));
    }

    @SuppressWarnings("unchecked")
    private int spawn(boolean hostile, boolean peaceful, boolean animals) {
        for (EntityPlayer player : (List<EntityPlayer>) this.world.playerEntities) {
            if (!GameModes.isSpectator(player)) this.players.add(player);
        }
        if (this.players.isEmpty()) return 0;
        Set<ChunkCoordIntPair> area = findChunks();
        this.counts = count(area.size());
        List<Integer> categories = new ArrayList<>();
        for (int i = 0; i < this.types.length + this.own.size(); i++) {
            boolean isPeaceful = i >= this.types.length || this.types[i].getPeacefulCreature();
            boolean isAnimal = i < this.types.length && this.types[i].getAnimal();
            if ((isPeaceful ? peaceful : hostile) && (animals || !isAnimal) && this.counts.hasRoomInWorld(i))
                categories.add(i);
        }
        if (categories.isEmpty()) return 0;
        List<ChunkCoordIntPair> chunks = new ArrayList<>();
        for (ChunkCoordIntPair chunk : area) {
            if (this.counts.isAnyNear(chunk.chunkXPos, chunk.chunkZPos) && isTicked(chunk.chunkXPos, chunk.chunkZPos))
                chunks.add(chunk);
        }
        Collections.shuffle(chunks, this.random);
        for (ChunkCoordIntPair chunk : chunks) {
            for (int category : categories) {
                if (this.counts.hasRoomAt(category, chunk.chunkXPos, chunk.chunkZPos))
                    spawnInChunk(category, chunk.chunkXPos, chunk.chunkZPos);
            }
        }
        return this.spawned;
    }

    private Set<ChunkCoordIntPair> findChunks() {
        Set<ChunkCoordIntPair> area = new HashSet<>();
        for (EntityPlayer player : this.players) {
            int chunkX = MathHelper.floor_double(player.posX / 16);
            int chunkZ = MathHelper.floor_double(player.posZ / 16);
            for (int x = -AREA; x <= AREA; x++) {
                for (int z = -AREA; z <= AREA; z++) area.add(new ChunkCoordIntPair(chunkX + x, chunkZ + z));
            }
        }
        return area;
    }

    private boolean isTicked(int chunkX, int chunkZ) {
        int x = chunkX * 16;
        int z = chunkZ * 16;
        return this.world
            .checkChunksExist(x - TICK_MARGIN, 0, z - TICK_MARGIN, x + 15 + TICK_MARGIN, 0, z + 15 + TICK_MARGIN);
    }

    // --- counting
    // ------------------------------------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private MobCounts count(int chunks) {
        int[] caps = new int[this.types.length + this.own.size()];
        for (int i = 0; i < caps.length; i++) {
            caps[i] = i < this.types.length ? this.types[i].getMaxNumberOfCreature()
                : this.own.get(i - this.types.length)
                    .getCap();
        }
        double[][] places = new double[this.players.size()][];
        for (int i = 0; i < places.length; i++) {
            EntityPlayer player = this.players.get(i);
            places[i] = new double[] { player.posX, player.posZ };
        }
        MobCounts found = new MobCounts(caps, places, chunks);
        for (Entity entity : (List<Entity>) this.world.loadedEntityList) {
            if (!(entity instanceof EntityLiving mob) || mob.isDead || isPersistent(mob)) continue;
            int category = findCategory(mob);
            if (category < 0) continue;
            found.add(category, MathHelper.floor_double(mob.posX / 16), MathHelper.floor_double(mob.posZ / 16));
            if (SpawnRules.hasCosts()) addCharge(mob);
        }
        return found;
    }

    private void addCharge(EntityLiving mob) {
        int x = MathHelper.floor_double(mob.posX);
        int z = MathHelper.floor_double(mob.posZ);
        SpawnRules.Cost cost = SpawnRules.getCost(this.world.getBiomeGenForCoords(x, z), mob.getClass());
        if (cost != null) this.potential.addCharge(x, MathHelper.floor_double(mob.posY), z, cost.charge);
    }

    /** Mob.isPersistenceRequired and requiresCustomPersistence: named, equipped by a player, riding or on a lead. */
    private static boolean isPersistent(EntityLiving mob) {
        return mob.isNoDespawnRequired() || mob.ridingEntity != null || mob.getLeashed();
    }

    /** A mob has one category in 26.4. In 1.7.10 it may fit several; monsters come first, or none. */
    private int findCategory(EntityLiving mob) {
        for (int i = 0; i < this.own.size(); i++) {
            if (this.own.get(i)
                .contains(mob)) return this.types.length + i;
        }
        if (mob.isCreatureType(EnumCreatureType.monster, true)) return EnumCreatureType.monster.ordinal();
        for (EnumCreatureType type : this.types) {
            if (mob.isCreatureType(type, true)) return type.ordinal();
        }
        // Some mods list mobs that no category of the game counts. Without this they would have no cap at all.
        EnumCreatureType listed = LISTED_TYPES.containsKey(mob.getClass()) ? LISTED_TYPES.get(mob.getClass())
            : findListedType(mob);
        return listed == null ? -1 : listed.ordinal();
    }

    @SuppressWarnings("unchecked")
    private EnumCreatureType findListedType(EntityLiving mob) {
        EnumCreatureType found = null;
        for (EnumCreatureType type : this.types) {
            // A mob may leave the count of its category on purpose.
            if (mob.isCreatureType(type, false)) return null;
        }
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            for (EnumCreatureType type : this.types) {
                List<BiomeGenBase.SpawnListEntry> list = biome == null || found != null ? null
                    : biome.getSpawnableList(type);
                if (list == null) continue;
                for (BiomeGenBase.SpawnListEntry entry : list) if (entry.entityClass == mob.getClass()) found = type;
            }
        }
        LISTED_TYPES.put(mob.getClass(), found);
        return found;
    }

    // --- spawning
    // ------------------------------------------------------------------------------------------------------

    /** NaturalSpawner.spawnCategoryForChunk and getRandomPosWithin. */
    private void spawnInChunk(int category, int chunkX, int chunkZ) {
        Chunk chunk = this.world.getChunkFromChunkCoords(chunkX, chunkZ);
        int x = this.random.nextInt(16);
        int z = this.random.nextInt(16);
        // The one height leaves out glass, the other one leaves and things without collision.
        int top = Math.max(chunk.getHeightValue(x, z), chunk.getPrecipitationHeight(x, z));
        int y = this.random.nextInt(top + 1);
        if (y < 1) return;
        x += chunkX * 16;
        z += chunkZ * 16;
        if (!this.world.getBlock(x, y, z)
            .isNormalCube()) spawnAt(category, chunkX, chunkZ, x, y, z);
    }

    /** NaturalSpawner.spawnCategoryForPosition. */
    private void spawnAt(int category, int chunkX, int chunkZ, int startX, int y, int startZ) {
        int cluster = 0;
        for (int group = 0; group < GROUPS; group++) {
            int x = startX;
            int z = startZ;
            BiomeGenBase.SpawnListEntry entry = null;
            IEntityLivingData data = null;
            int size = MathHelper.ceiling_float_int(this.random.nextFloat() * 4);
            for (int i = 0; i < size; i++) {
                x += this.random.nextInt(SPREAD) - this.random.nextInt(SPREAD);
                z += this.random.nextInt(SPREAD) - this.random.nextInt(SPREAD);
                if (!isRightPlace(chunkX, chunkZ, x, y, z)) continue;
                if (entry == null) {
                    entry = pick(category, x, y, z);
                    if (entry == null) break;
                    size = entry.minGroupCount
                        + this.random.nextInt(1 + Math.max(0, entry.maxGroupCount - entry.minGroupCount));
                }
                SpawnRules.Rule rule = SpawnRules.getRule(entry.entityClass);
                if (rule == null && this.onlyOwn) break;
                if (!canSpawn(category, entry.entityClass, rule, x, y, z)) continue;
                EntityLiving mob = create(entry);
                if (mob == null) return;
                mob.setLocationAndAngles(x + 0.5, y, z + 0.5, this.random.nextFloat() * 360, 0);
                if (!isAllowed(category, mob, rule, x, y, z) || !this.world.spawnEntityInWorld(mob)) continue;
                if (!ForgeEventFactory.doSpecialSpawn(mob, this.world, x + 0.5F, y, z + 0.5F))
                    data = mob.onSpawnWithEgg(data);
                this.spawned++;
                int counted = findCategory(mob);
                if (counted >= 0) this.counts.add(counted, x >> 4, z >> 4);
                if (SpawnRules.hasCosts()) addCharge(mob);
                if (++cluster >= ForgeEventFactory.getMaxSpawnPackSize(mob)) return;
            }
        }
    }

    /** NaturalSpawner.isRightDistanceToPlayerAndSpawnPoint. */
    private boolean isRightPlace(int chunkX, int chunkZ, int x, int y, int z) {
        if (getPlayerDistanceSq(x + 0.5, y, z + 0.5) <= LEAST_DISTANCE_SQ) return false;
        ChunkCoordinates home = this.world.getSpawnPoint();
        double dx = home.posX - x;
        double dy = home.posY - y;
        double dz = home.posZ - z;
        if (dx * dx + dy * dy + dz * dz < LEAST_DISTANCE_SQ) return false;
        return x >> 4 == chunkX && z >> 4 == chunkZ || isTicked(x >> 4, z >> 4);
    }

    private double getPlayerDistanceSq(double x, double y, double z) {
        double least = Double.MAX_VALUE;
        for (EntityPlayer player : this.players) least = Math.min(least, player.getDistanceSq(x, y, z));
        return least;
    }

    private BiomeGenBase.SpawnListEntry pick(int category, int x, int y, int z) {
        BiomeGenBase.SpawnListEntry entry = category < this.types.length
            ? this.world.spawnRandomCreature(this.types[category], x, y, z)
            : this.own.get(category - this.types.length)
                .pick(this.world, x, y, z, this.random);
        return entry == null || BROKEN.contains(entry.entityClass) ? null : entry;
    }

    /** What 26.4 checks before the mob exists: SpawnPlacements and the costs. */
    private boolean canSpawn(int category, Class<?> mob, SpawnRules.Rule rule, int x, int y, int z) {
        if (rule == null || rule.place == SpawnRules.Place.GROUND) {
            EnumCreatureType type = category < this.types.length ? this.types[category] : EnumCreatureType.creature;
            if (!SpawnerAnimals.canCreatureTypeSpawnAtLocation(type, this.world, x, y, z)) return false;
        }
        if (rule != null
            && (!rule.place.fits(this.world, x, y, z) || !rule.check.test(this.world, x, y, z, this.random)))
            return false;
        SpawnRules.Cost cost = SpawnRules.getCost(this.world.getBiomeGenForCoords(x, z), mob);
        return cost == null || this.potential.getEnergyChange(x, y, z, cost.charge) <= cost.budget;
    }

    private boolean isAllowed(int category, EntityLiving mob, SpawnRules.Rule rule, int x, int y, int z) {
        // Some mods list monsters among the animals or bats. They need room in their own category.
        int counted = findCategory(mob);
        if (counted >= 0 && counted != category && !this.counts.hasRoomAt(counted, x >> 4, z >> 4)) return false;
        Event.Result result = ForgeEventFactory.canEntitySpawn(mob, this.world, x + 0.5F, y, z + 0.5F);
        if (result != Event.Result.DEFAULT) return result == Event.Result.ALLOW;
        return rule == null ? mob.getCanSpawnHere() : hasSpace(this.world, mob);
    }

    private static boolean hasSpace(World world, EntityLiving mob) {
        return world.checkNoEntityCollision(mob.boundingBox) && world.getCollidingBoundingBoxes(mob, mob.boundingBox)
            .isEmpty();
    }

    private EntityLiving create(BiomeGenBase.SpawnListEntry entry) {
        Class<?> type = entry.entityClass;
        try {
            Constructor<?> constructor = CONSTRUCTORS.get(type);
            if (constructor == null) {
                constructor = type.getConstructor(World.class);
                CONSTRUCTORS.put(type, constructor);
            }
            EntityLiving mob = (EntityLiving) constructor.newInstance(this.world);
            if (entry instanceof PreparedSpawn prepared) prepared.prepare(mob);
            return mob;
        } catch (ReflectiveOperationException e) {
            BROKEN.add(type);
            LOG.warn("Mobs of the class {} cannot be created: {}", type.getName(), e.toString());
            return null;
        }
    }
}
