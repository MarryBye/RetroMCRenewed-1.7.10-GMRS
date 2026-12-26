package com.marrybye.retromcrenewed.modules.pale.block;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;
import com.marrybye.retromcrenewed.modules.pale.PaleConfig;
import com.marrybye.retromcrenewed.modules.pale.PaleModule;
import com.marrybye.retromcrenewed.modules.pale.entity.EntityCreaking;
import com.marrybye.retromcrenewed.modules.pale.network.PaleNetwork;

/** CreakingHeartBlockEntity of 26.4: calls the creaking, and tells everyone when it is hit. */
public class TileEntityCreakingHeart extends TileEntity {

    private static final double PLAYER_RANGE = 32;
    private static final double MAX_DISTANCE = 34;
    private static final int SPAWN_RANGE = 16;
    private static final int SPAWN_RANGE_Y = 8;
    private static final int SPAWN_ATTEMPTS = 5;
    private static final int UPDATE_TICKS = 20;
    private static final int HURT_TICKS = 100;
    private static final int HURT_PARTICLES = 20;
    private static final int MAX_DEPTH = 2;
    private static final int MAX_LOGS = 64;
    /** So long a loaded heart looks for its creaking. */
    private static final int GRACE_TICKS = 30;

    private boolean natural;
    private EntityCreaking creaking;
    private UUID creakingId;
    private int age;
    private int ticker;
    private int emitter;
    private double[] emitterTarget;
    private int signal;

    /** Whether the heart grew with its tree. */
    public boolean isNatural() {
        return this.natural;
    }

    public void setNatural() {
        this.natural = true;
        this.markDirty();
    }

    int getSignal() {
        return this.signal;
    }

    @Override
    public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y,
        int z) {
        return oldBlock != newBlock;
    }

    @Override
    public void updateEntity() {
        World world = this.worldObj;
        if (world.isRemote) return;
        int meta = this.getBlockMetadata();
        if ((meta & BlockCreakingHeart.STATE) == BlockCreakingHeart.UPROOTED) return;
        this.age++;
        int newSignal = this.computeSignal();
        if (newSignal != this.signal) {
            this.signal = newSignal;
            world.func_147453_f(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
        }
        if (this.emitter > 0) this.emit();
        if (this.ticker-- >= 0) return;
        this.ticker = UPDATE_TICKS + world.rand.nextInt(5);

        boolean isRooted = this.creakingId != null
            || BlockCreakingHeart.hasRequiredLogs(world, this.xCoord, this.yCoord, this.zCoord, meta);
        int state = isRooted ? BlockCreakingHeart.getActiveState(world) : BlockCreakingHeart.UPROOTED;
        int newMeta = meta & ~BlockCreakingHeart.STATE | state;
        if (newMeta != meta) world.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, newMeta, 3);
        if (state == BlockCreakingHeart.UPROOTED) return;
        if (this.creakingId == null) {
            if (state == BlockCreakingHeart.AWAKE) this.callProtector();
            return;
        }
        EntityCreaking protector = this.getProtector();
        if (protector != null && (!PaleModule.isNight(world) && !protector.isNoDespawnRequired()
            || this.getDistance(protector) > MAX_DISTANCE
            || protector.isPlayerStuck())) this.removeProtector(null);
    }

    private double getDistance(EntityCreaking protector) {
        return protector.getDistance(this.xCoord + 0.5D, this.yCoord, this.zCoord + 0.5D);
    }

    private int computeSignal() {
        EntityCreaking protector = this.getProtector();
        if (protector == null) return 0;
        return 15 - (int) Math.floor(Math.min(this.getDistance(protector), PLAYER_RANGE) / PLAYER_RANGE * 15);
    }

    private void callProtector() {
        World world = this.worldObj;
        if (!PaleConfig.spawnCreakings || world.difficultySetting == EnumDifficulty.PEACEFUL
            || !world.getGameRules()
                .getGameRuleBooleanValue("doMobSpawning")
            || !this.isPlayerNear()) return;
        EntityCreaking spawned = this.spawn();
        if (spawned == null) return;
        this.creaking = spawned;
        this.creakingId = spawned.getUniqueID();
        this.markDirty();
        spawned.makeSound("spawn");
        this.playSound("spawn", this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, 1);
    }

    private boolean isPlayerNear() {
        for (Object entity : this.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) entity;
            if (!GameModes.isSpectator(player) && player.isEntityAlive()
                && player.getDistanceSq(this.xCoord, this.yCoord, this.zCoord) < PLAYER_RANGE * PLAYER_RANGE)
                return true;
        }
        return false;
    }

    /** SpawnUtil.trySpawnMob on top of blocks that are no leaves. */
    private EntityCreaking spawn() {
        World world = this.worldObj;
        EntityCreaking mob = new EntityCreaking(world);
        for (int i = 0; i < SPAWN_ATTEMPTS; i++) {
            int x = this.xCoord - SPAWN_RANGE + world.rand.nextInt(2 * SPAWN_RANGE + 1);
            int z = this.zCoord - SPAWN_RANGE + world.rand.nextInt(2 * SPAWN_RANGE + 1);
            for (int y = this.yCoord + SPAWN_RANGE_Y; y >= this.yCoord - SPAWN_RANGE_Y; y--) {
                if (!World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) || world.getBlock(x, y - 1, z)
                    .isLeaves(world, x, y - 1, z)) continue;
                mob.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360, 0);
                if (!world.getCollidingBoundingBoxes(mob, mob.boundingBox)
                    .isEmpty() || world.isAnyLiquid(mob.boundingBox)) continue;
                mob.onSpawnWithEgg(null);
                mob.setHeart(this.xCoord, this.yCoord, this.zCoord);
                world.spawnEntityInWorld(mob);
                mob.spawnExplosionParticle();
                return mob;
            }
        }
        return null;
    }

    private EntityCreaking getProtector() {
        if (this.creakingId == null) return null;
        if (this.creaking != null) {
            if (!this.creaking.isGone()) return this.creaking;
            this.creaking = null;
            this.age = 0;
        }
        for (Object entity : this.worldObj.loadedEntityList) {
            if (entity instanceof EntityCreaking found && !found.isGone()
                && found.getUniqueID()
                    .equals(this.creakingId)) {
                this.creaking = found;
                return found;
            }
        }
        if (this.age >= GRACE_TICKS) this.forget();
        return null;
    }

    private void forget() {
        this.creaking = null;
        this.creakingId = null;
        this.markDirty();
    }

    public boolean isProtector(EntityCreaking other) {
        return this.getProtector() == other;
    }

    /** @param source null lets the creaking fall apart at once */
    void removeProtector(DamageSource source) {
        EntityCreaking protector = this.getProtector();
        if (protector == null) return;
        if (source == null) protector.tearDown();
        else protector.dieWithHeart(source);
        this.forget();
    }

    /** The creaking was hit. */
    public void onCreakingHurt() {
        EntityCreaking protector = this.getProtector();
        if (protector == null || this.emitter > 0) return;
        this.showTrails(protector, HURT_PARTICLES, false);
        if ((this.getBlockMetadata() & BlockCreakingHeart.STATE) == BlockCreakingHeart.AWAKE)
            for (int i = 2 + this.worldObj.rand.nextInt(2); i > 0; i--) this.spreadResin();
        this.emitter = HURT_TICKS;
        this.emitterTarget = getCenter(protector);
    }

    private static double[] getCenter(Entity entity) {
        return new double[] { entity.posX, entity.boundingBox.minY + entity.height / 2, entity.posZ };
    }

    private void emit() {
        EntityCreaking protector = this.getProtector();
        if (protector != null && this.emitter > HURT_TICKS / 2) {
            this.showTrails(protector, 1, true);
            this.showTrails(protector, 1, false);
        }
        if (this.emitter % 10 == 0 && this.emitterTarget != null) {
            // The sound goes from the creaking to the heart.
            if (protector != null) this.emitterTarget = getCenter(protector);
            double progress = 0.2D + 0.8D * (HURT_TICKS - this.emitter) / HURT_TICKS;
            double[] from = this.emitterTarget;
            this.playSound(
                "hurt",
                from[0] + (this.xCoord + 0.5D - from[0]) * progress,
                from[1] + (this.yCoord + 0.5D - from[1]) * progress,
                from[2] + (this.zCoord + 0.5D - from[2]) * progress,
                this.emitter / 2F / HURT_TICKS + 0.5F);
        }
        this.emitter--;
    }

    private void playSound(String event, double x, double y, double z, float volume) {
        this.worldObj.playSoundEffect(x, y, z, RetroMCRenewed.MODID + ":block.creaking_heart." + event, volume, 1);
    }

    private void showTrails(EntityCreaking protector, int count, boolean isTowardsCreaking) {
        Random random = this.worldObj.rand;
        AxisAlignedBB box = protector.boundingBox;
        for (int i = 0; i < count; i++) {
            double x = box.minX + random.nextDouble() * (box.maxX - box.minX);
            double y = box.minY + random.nextDouble() * (box.maxY - box.minY);
            double z = box.minZ + random.nextDouble() * (box.maxZ - box.minZ);
            double heartX = this.xCoord + random.nextDouble();
            double heartY = this.yCoord + random.nextDouble();
            double heartZ = this.zCoord + random.nextDouble();
            int ticks = 10 + random.nextInt(40);
            if (isTowardsCreaking)
                PaleNetwork.showTrail(this.worldObj, heartX, heartY, heartZ, x, y, z, PaleModule.ORANGE, ticks);
            else PaleNetwork.showTrail(this.worldObj, x, y, z, heartX, heartY, heartZ, PaleModule.GRAY, ticks);
        }
    }

    private static List<ForgeDirection> getShuffledSides(Random random) {
        List<ForgeDirection> sides = Arrays.asList(ForgeDirection.VALID_DIRECTIONS.clone());
        Collections.shuffle(sides, random);
        return sides;
    }

    /** One clump on the nearest log that has room for it. */
    private void spreadResin() {
        World world = this.worldObj;
        Set<ChunkCoordinates> seen = new HashSet<>();
        Deque<ChunkCoordinates> open = new ArrayDeque<>();
        Deque<Integer> depths = new ArrayDeque<>();
        ChunkCoordinates heart = new ChunkCoordinates(this.xCoord, this.yCoord, this.zCoord);
        open.add(heart);
        depths.add(0);
        seen.add(heart);
        for (int count = 0; count < MAX_LOGS && !open.isEmpty(); count++) {
            ChunkCoordinates log = open.remove();
            int depth = depths.remove();
            List<ForgeDirection> sides = getShuffledSides(world.rand);
            if (log != heart) for (ForgeDirection side : sides) {
                int x = log.posX + side.offsetX;
                int y = log.posY + side.offsetY;
                int z = log.posZ + side.offsetZ;
                Block there = world.getBlock(x, y, z);
                if (!there.isAir(world, x, y, z) && there != PaleBlocks.resinClump
                    || !PaleBlocks.resinClump.addFace(world, x, y, z, side.getOpposite())) continue;
                world.playSoundEffect(
                    x + 0.5D,
                    y + 0.5D,
                    z + 0.5D,
                    PaleBlocks.resinClump.stepSound.func_150496_b(),
                    1,
                    1);
                return;
            }
            if (depth >= MAX_DEPTH) continue;
            for (ForgeDirection side : sides) {
                ChunkCoordinates next = new ChunkCoordinates(
                    log.posX + side.offsetX,
                    log.posY + side.offsetY,
                    log.posZ + side.offsetZ);
                if (world.getBlock(next.posX, next.posY, next.posZ) != PaleBlocks.log || !seen.add(next)) continue;
                open.add(next);
                depths.add(depth + 1);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.natural = tag.getBoolean("natural");
        this.creakingId = tag.hasKey("creaking") ? UUID.fromString(tag.getString("creaking")) : null;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("natural", this.natural);
        if (this.creakingId != null) tag.setString("creaking", this.creakingId.toString());
    }
}
