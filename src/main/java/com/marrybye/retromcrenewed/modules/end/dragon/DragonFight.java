package com.marrybye.retromcrenewed.modules.end.dragon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.modules.end.EndConfig;
import com.marrybye.retromcrenewed.modules.end.world.EndGateways;

/** EnderDragonFight of 26.4: the dragon, its podium and gateways, and how crystals bring it back. */
public class DragonFight extends WorldSavedData {

    private static final String NAME = "RMC_DragonFight";
    private static final int ARENA_CHUNKS = 8;
    /** Chunks of the arena that are loaded in one tick. */
    private static final int LOADED_AT_ONCE = 6;
    private static final int PLAYER_INTERVAL = 20;
    private static final int CRYSTAL_INTERVAL = 100;
    private static final int DRAGON_TIMEOUT = 1200;
    private static final double RANGE = 192;
    static final int SPAWN_HEIGHT = 128;
    private static final int GATEWAYS = 20;
    private static final double GATEWAY_DISTANCE = 96;
    private static final int GATEWAY_HEIGHT = 75;
    private static final int LOWEST_PODIUM = 63;
    private static final int RESPAWN_CRYSTAL_DISTANCE = 3;

    private final List<Integer> gateways = new ArrayList<>();
    private final List<UUID> respawnCrystals = new ArrayList<>();
    private boolean scanned;
    private boolean dragonKilled;
    private boolean killedBefore;
    private UUID dragon;
    private ChunkCoordinates podium;
    private DragonRespawnStage stage;
    private int stageTime;

    private WorldServer world;
    private boolean playersNear;
    private boolean arenaLoaded;
    private int ticks;
    private int ticksSinceDragon;
    private int crystals;

    public DragonFight(String name) {
        super(name);
    }

    /** The fight of a world, or null if it has none: another dimension or an End of another mod. */
    public static DragonFight get(World world) {
        if (!EndConfig.modernDragonFight || !(world instanceof WorldServer server)
            || world.provider.dimensionId != 1
            || world.provider.getClass() != WorldProviderEnd.class) return null;
        DragonFight fight = (DragonFight) world.perWorldStorage.loadData(DragonFight.class, NAME);
        if (fight == null) {
            fight = new DragonFight(NAME);
            for (int i = 0; i < GATEWAYS; i++) fight.gateways.add(i);
            Collections.shuffle(fight.gateways, new Random(world.getSeed()));
            world.perWorldStorage.setData(NAME, fight);
        }
        fight.world = server;
        return fight;
    }

    public void tick() {
        if (this.ticks++ % PLAYER_INTERVAL == 0) this.findPlayers();
        if (!this.playersNear || !this.loadArena()) return;
        if (!this.scanned) {
            this.scan();
            this.scanned = true;
            this.markDirty();
        }
        if (this.stage != null) {
            List<EntityEnderCrystal> found = this.findRespawnCrystals();
            if (found.isEmpty()) {
                this.abortRespawn();
                return;
            }
            this.stage.tick(this.world, this, found, this.stageTime++);
            this.markDirty();
        }
        if (this.dragonKilled) return;
        if (this.dragon == null || ++this.ticksSinceDragon >= DRAGON_TIMEOUT) {
            EntityDragon existing = this.findDragon();
            if (existing == null) this.createDragon();
            else this.setDragon(existing);
            this.ticksSinceDragon = 0;
        }
        if (this.ticks % CRYSTAL_INTERVAL == 0) this.updateCrystals();
    }

    private void findPlayers() {
        boolean near = false;
        for (Object player : this.world.playerEntities) {
            near |= ((EntityPlayer) player).isEntityAlive()
                && ((EntityPlayer) player).getDistanceSq(0, SPAWN_HEIGHT, 0) <= RANGE * RANGE;
        }
        if (this.playersNear && !near) this.releaseArena();
        this.playersNear = near;
        this.arenaLoaded = false;
    }

    /** The dragon also flies where no player is near; 26.4 has a ticket for these chunks. */
    private boolean loadArena() {
        if (this.arenaLoaded) return true;
        ChunkProviderServer provider = this.world.theChunkProviderServer;
        int left = LOADED_AT_ONCE;
        for (int x = -ARENA_CHUNKS; x <= ARENA_CHUNKS; x++) {
            for (int z = -ARENA_CHUNKS; z <= ARENA_CHUNKS; z++) {
                if (provider.chunkExists(x, z)) continue;
                if (left-- == 0) return false;
                provider.loadChunk(x, z);
            }
        }
        this.arenaLoaded = true;
        return true;
    }

    private void releaseArena() {
        for (int x = -ARENA_CHUNKS; x <= ARENA_CHUNKS; x++) {
            for (int z = -ARENA_CHUNKS; z <= ARENA_CHUNKS; z++) {
                if (!this.world.getPlayerManager()
                    .func_152621_a(x, z)) this.world.theChunkProviderServer.unloadChunksIfNotNearSpawn(x, z);
            }
        }
    }

    /** Finds out how far the fight is in an End that is older than this class. */
    private void scan() {
        boolean activePodium = this.findPodium();
        this.killedBefore = activePodium;
        if (!activePodium && this.podium == null) this.placePodium(false);
        EntityDragon existing = this.findDragon();
        if (existing != null && !activePodium) {
            existing.setDead();
            existing = null;
        }
        this.dragon = existing == null ? null : existing.getUniqueID();
        this.dragonKilled = existing == null && this.killedBefore;
    }

    /** @return whether there is a portal; the place of the podium is stored if it is found */
    private boolean findPodium() {
        boolean active = false;
        for (Object tile : this.world.loadedTileEntityList) {
            if (!(tile instanceof TileEntityEndPortal portal) || Math.abs(portal.xCoord >> 4) > ARENA_CHUNKS
                || Math.abs(portal.zCoord >> 4) > ARENA_CHUNKS) continue;
            active = true;
            if (this.podium == null)
                this.podium = EndPodium.findAround(this.world, portal.xCoord, portal.yCoord, portal.zCoord);
        }
        for (int y = this.world.getTopSolidOrLiquidBlock(0, 0); y > 0 && this.podium == null; y--) {
            if (EndPodium.isPodium(this.world, 0, y, 0)) this.podium = new ChunkCoordinates(0, y, 0);
        }
        return active;
    }

    private void placePodium(boolean active) {
        if (this.podium == null) {
            int y = this.world.getTopSolidOrLiquidBlock(0, 0) - 1;
            while (y > LOWEST_PODIUM && this.world.getBlock(0, y, 0) == Blocks.bedrock) y--;
            this.podium = new ChunkCoordinates(0, Math.max(y, 1), 0);
            this.markDirty();
        }
        EndPodium.place(this.world, this.podium, active);
    }

    private EntityDragon findDragon() {
        for (Object entity : this.world.loadedEntityList) {
            if (entity instanceof EntityDragon found && !found.isDead) return found;
        }
        return null;
    }

    private void setDragon(EntityDragon dragon) {
        this.dragon = dragon.getUniqueID();
        this.markDirty();
    }

    private void createDragon() {
        EntityModernDragon created = new EntityModernDragon(this.world);
        created.setPhase(DragonPhase.HOLDING_PATTERN);
        created.setLocationAndAngles(0, SPAWN_HEIGHT, 0, this.world.rand.nextFloat() * 360, 0);
        this.setDragon(created);
        this.world.spawnEntityInWorld(created);
    }

    private void updateCrystals() {
        this.crystals = 0;
        for (EndSpikes.Spike spike : EndSpikes.get(this.world)) this.crystals += spike.findCrystals(this.world)
            .size();
    }

    int countCrystals() {
        return this.crystals;
    }

    boolean isDragon(Entity entity) {
        return entity.getUniqueID()
            .equals(this.dragon);
    }

    boolean wasKilledBefore() {
        return this.killedBefore;
    }

    void onDragonSeen() {
        this.ticksSinceDragon = 0;
    }

    void onDragonKilled() {
        this.placePodium(true);
        this.openGateway();
        if (!this.killedBefore) {
            int x = this.podium.posX;
            int z = this.podium.posZ;
            this.world.setBlock(x, this.world.getTopSolidOrLiquidBlock(x, z), z, Blocks.dragon_egg);
        }
        this.killedBefore = true;
        this.dragonKilled = true;
        this.markDirty();
    }

    private void openGateway() {
        if (this.gateways.isEmpty()) return;
        double angle = 2 * (-Math.PI + Math.PI / GATEWAYS * this.gateways.remove(this.gateways.size() - 1));
        int x = MathHelper.floor_double(GATEWAY_DISTANCE * Math.cos(angle));
        int z = MathHelper.floor_double(GATEWAY_DISTANCE * Math.sin(angle));
        EndGateways.place(this.world, x, GATEWAY_HEIGHT, z, null, false);
        this.world.func_147487_a("hugeexplosion", x + 0.5D, GATEWAY_HEIGHT + 0.5D, z + 0.5D, 1, 0, 0, 0, 0);
        this.world.playSoundEffect(
            x + 0.5D,
            GATEWAY_HEIGHT + 0.5D,
            z + 0.5D,
            "retromcrenewed:block.end_gateway.spawn",
            10,
            (1 + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.2F) * 0.7F);
    }

    /** Level event 3001. */
    static void growl(World world) {
        world.playSoundEffect(
            0.5D,
            SPAWN_HEIGHT + 0.5D,
            0.5D,
            "mob.enderdragon.growl",
            64,
            0.8F + world.rand.nextFloat() * 0.3F);
    }

    public void onCrystalDestroyed(EntityEnderCrystal crystal, DamageSource source) {
        if (this.stage != null && this.respawnCrystals.contains(crystal.getUniqueID())) {
            this.abortRespawn();
            return;
        }
        this.updateCrystals();
        for (Object entity : this.world.loadedEntityList) {
            if (entity instanceof EntityModernDragon found && this.isDragon(found))
                found.onCrystalDestroyed(crystal, source);
        }
    }

    /** Called when somebody places a crystal: one at each side of the podium brings the dragon back. */
    public void tryRespawn() {
        if (!this.scanned || !this.dragonKilled || this.stage != null) return;
        if (this.podium == null) {
            this.findPodium();
            if (this.podium == null) this.placePodium(true);
        }
        List<UUID> found = new ArrayList<>();
        for (int side = 0; side < 4; side++) {
            int x = this.podium.posX + (side == 0 ? 1 : side == 1 ? -1 : 0) * RESPAWN_CRYSTAL_DISTANCE;
            int z = this.podium.posZ + (side == 2 ? 1 : side == 3 ? -1 : 0) * RESPAWN_CRYSTAL_DISTANCE;
            int y = this.podium.posY + 1;
            List<?> here = this.world.selectEntitiesWithinAABB(
                EntityEnderCrystal.class,
                AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1),
                IEntitySelector.selectAnything);
            if (here.isEmpty()) return;
            for (Object crystal : here) found.add(((Entity) crystal).getUniqueID());
        }
        EndPodium.remove(this.world, this.podium);
        this.stage = DragonRespawnStage.START;
        this.stageTime = 0;
        this.placePodium(false);
        this.respawnCrystals.clear();
        this.respawnCrystals.addAll(found);
        this.markDirty();
    }

    void setStage(DragonRespawnStage next) {
        this.stageTime = 0;
        this.stage = next;
        if (next == null) {
            this.dragonKilled = false;
            this.createDragon();
        }
        this.markDirty();
    }

    private List<EntityEnderCrystal> findRespawnCrystals() {
        List<EntityEnderCrystal> found = new ArrayList<>();
        for (Object entity : this.world.loadedEntityList) {
            if (entity instanceof EntityEnderCrystal crystal && !crystal.isDead
                && this.respawnCrystals.contains(crystal.getUniqueID())) found.add(crystal);
        }
        return found;
    }

    private void abortRespawn() {
        this.stage = null;
        this.stageTime = 0;
        this.releaseCrystals();
        this.placePodium(true);
        this.markDirty();
    }

    /** From now on the crystals of the pillars can be destroyed. */
    void releaseCrystals() {
        for (EndSpikes.Spike spike : EndSpikes.get(this.world)) {
            for (Object crystal : spike.findCrystals(this.world)) {
                ((IModernCrystal) crystal).setProtected(false);
                ((IModernCrystal) crystal).setBeamTarget(null);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.scanned = tag.getBoolean("Scanned");
        this.dragonKilled = tag.getBoolean("DragonKilled");
        this.killedBefore = tag.getBoolean("PreviouslyKilled");
        this.dragon = tag.hasKey("Dragon") ? UUID.fromString(tag.getString("Dragon")) : null;
        int[] place = tag.getIntArray("ExitPortalLocation");
        this.podium = place.length == 3 ? new ChunkCoordinates(place[0], place[1], place[2]) : null;
        this.stage = tag.hasKey("RespawnStage")
            ? DragonRespawnStage.values()[MathHelper
                .clamp_int(tag.getInteger("RespawnStage"), 0, DragonRespawnStage.values().length - 1)]
            : null;
        this.stageTime = tag.getInteger("RespawnTime");
        this.gateways.clear();
        for (int gateway : tag.getIntArray("Gateways")) this.gateways.add(gateway);
        this.respawnCrystals.clear();
        NBTTagList list = tag.getTagList("RespawnCrystals", Constants.NBT.TAG_STRING);
        for (int i = 0; i < list.tagCount(); i++) this.respawnCrystals.add(UUID.fromString(list.getStringTagAt(i)));
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setBoolean("Scanned", this.scanned);
        tag.setBoolean("DragonKilled", this.dragonKilled);
        tag.setBoolean("PreviouslyKilled", this.killedBefore);
        if (this.dragon != null) tag.setString("Dragon", this.dragon.toString());
        if (this.podium != null) {
            tag.setIntArray("ExitPortalLocation", new int[] { this.podium.posX, this.podium.posY, this.podium.posZ });
        }
        if (this.stage != null) tag.setInteger("RespawnStage", this.stage.ordinal());
        tag.setInteger("RespawnTime", this.stageTime);
        tag.setIntArray(
            "Gateways",
            this.gateways.stream()
                .mapToInt(Integer::intValue)
                .toArray());
        NBTTagList list = new NBTTagList();
        for (UUID crystal : this.respawnCrystals) list.appendTag(new NBTTagString(crystal.toString()));
        tag.setTag("RespawnCrystals", list);
    }
}
