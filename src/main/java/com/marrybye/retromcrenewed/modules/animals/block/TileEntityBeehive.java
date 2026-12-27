package com.marrybye.retromcrenewed.modules.animals.block;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;

/** BeehiveBlockEntity of 26.4: up to three bees and their honey. */
public class TileEntityBeehive extends TileEntity {

    public static final int MAX_HONEY = 5;

    public interface ISmoke {

        boolean isAt(World world, int x, int y, int z);
    }

    private static final int MAX_BEES = 3;
    private static final int STAY_WITH_NECTAR = 2400;
    private static final int STAY = 600;
    private static final int STAY_OUTSIDE = 400;
    private static final String BEES = "bees";
    private static final String HONEY = "honey_level";
    private static final String FLOWER = "flower_pos";
    private static final String BEE = "entity_data";
    private static final String TIME = "ticks_in_hive";
    private static final String MIN_TIME = "min_ticks_in_hive";
    /** Bees above a campfire are calm. */
    private static ISmoke smoke = (world, x, y, z) -> false;
    private static final String[] IGNORED = { "Air", "Equipment", "DropChances", "CanPickUpLoot", "DeathTime",
        "FallDistance", "Fire", "HurtTime", "HurtByTimestamp", "Motion", "OnGround", "PortalCooldown", "Pos",
        "Rotation", "CannotEnterHiveTicks", "TicksSincePollination", "CropsGrownSincePollination", "hive_pos", "Leash",
        "Leashed", "UUIDMost", "UUIDLeast", "Dimension" };

    private enum Release {
        HONEY_DELIVERED,
        RELEASED,
        EMERGENCY
    }

    private final List<NBTTagCompound> bees = new ArrayList<>();
    private int[] flower;
    private int honey;

    /** At night and in the rain bees stay at home. */
    public static boolean isTimeToStay(World world) {
        return !world.isDaytime() || world.isRaining();
    }

    /** All hives in a distance from an entity. */
    public static List<TileEntityBeehive> findAround(Entity entity, int range) {
        List<TileEntityBeehive> found = new ArrayList<>();
        World world = entity.worldObj;
        int fromX = MathHelper.floor_double(entity.posX - range) >> 4;
        int toX = MathHelper.floor_double(entity.posX + range) >> 4;
        int fromZ = MathHelper.floor_double(entity.posZ - range) >> 4;
        int toZ = MathHelper.floor_double(entity.posZ + range) >> 4;
        for (int x = fromX; x <= toX; x++) for (int z = fromZ; z <= toZ; z++) {
            if (!world.blockExists(x << 4, 0, z << 4)) continue;
            for (Object tile : world.getChunkFromChunkCoords(x, z).chunkTileEntityMap.values())
                if (tile instanceof TileEntityBeehive hive
                    && hive.getDistanceFrom(entity.posX, entity.posY, entity.posZ) <= range * range) found.add(hive);
        }
        return found;
    }

    public int getHoney() {
        return this.honey;
    }

    /** The block shows only whether it is full. */
    private void setHoney(int honey) {
        this.honey = honey;
        int meta = this.getBlockMetadata();
        int shown = honey >= MAX_HONEY ? meta | BlockBeehive.FULL : meta & ~BlockBeehive.FULL;
        if (shown != meta) this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, shown, 3);
        this.markDirty();
        this.worldObj.func_147453_f(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
    }

    public boolean isEmpty() {
        return this.bees.isEmpty();
    }

    public boolean isFull() {
        return this.bees.size() >= MAX_BEES;
    }

    public boolean isFireNearby() {
        for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++)
            if (this.worldObj.getBlock(this.xCoord + x, this.yCoord + y, this.zCoord + z) == Blocks.fire) return true;
        return false;
    }

    public void add(EntityBee bee) {
        if (this.isFull()) return;
        bee.mountEntity(null);
        if (bee.getLeashed()) bee.clearLeashed(true, true);
        NBTTagCompound tag = new NBTTagCompound();
        bee.writeToNBT(tag);
        for (String ignored : IGNORED) tag.removeTag(ignored);
        this.store(tag, 0, bee.hasNectar() ? STAY_WITH_NECTAR : STAY);
        if (bee.getFlower() != null && (this.flower == null || this.worldObj.rand.nextBoolean()))
            this.flower = bee.getFlower();
        this.playSound("enter");
        bee.setDead();
        this.markDirty();
    }

    /** A bee of a new nest. */
    public void addNew(int ticks) {
        this.store(new NBTTagCompound(), ticks, STAY);
    }

    private void store(NBTTagCompound bee, int ticks, int minTicks) {
        NBTTagCompound occupant = new NBTTagCompound();
        occupant.setTag(BEE, bee);
        occupant.setInteger(TIME, ticks);
        occupant.setInteger(MIN_TIME, minTicks);
        this.bees.add(occupant);
    }

    private void playSound(String event) {
        this.worldObj.playSoundEffect(
            this.xCoord + 0.5D,
            this.yCoord + 0.5D,
            this.zCoord + 0.5D,
            "retromcrenewed:block.beehive." + event,
            1,
            1);
    }

    public static void setSmoke(ISmoke found) {
        smoke = found;
    }

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote || this.bees.isEmpty()) return;
        boolean changed = false;
        for (Iterator<NBTTagCompound> bees = this.bees.iterator(); bees.hasNext();) {
            NBTTagCompound occupant = bees.next();
            int ticks = occupant.getInteger(TIME);
            occupant.setInteger(TIME, ticks + 1);
            if (ticks <= occupant.getInteger(MIN_TIME)) continue;
            Release reason = occupant.getCompoundTag(BEE)
                .getBoolean("HasNectar") ? Release.HONEY_DELIVERED : Release.RELEASED;
            if (this.release(occupant, reason) == null) continue;
            bees.remove();
            changed = true;
        }
        if (changed) this.markDirty();
        if (!this.bees.isEmpty() && this.worldObj.rand.nextDouble() < 0.005D) this.playSound("work");
        if (this.worldObj.getTotalWorldTime() % 20 == 0 && this.isFireNearby()) this.releaseAll(null);
    }

    /** Lets all bees out. Those near the player attack, unless smoke calms them. */
    public void releaseAll(EntityPlayer player) {
        boolean calm = smoke.isAt(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
        for (NBTTagCompound occupant : this.bees) {
            EntityBee bee = this.release(occupant, Release.EMERGENCY);
            if (bee == null || player == null || player.getDistanceSqToEntity(bee) > 16) continue;
            if (calm) bee.setStayOutside(STAY_OUTSIDE);
            else bee.attack(player);
        }
        this.bees.clear();
        this.markDirty();
    }

    private EntityBee release(NBTTagCompound occupant, Release reason) {
        World world = this.worldObj;
        if (reason != Release.EMERGENCY && isTimeToStay(world)) return null;
        ForgeDirection front = BlockBeehive.getFront(this.getBlockMetadata());
        int frontX = this.xCoord + front.offsetX;
        int frontZ = this.zCoord + front.offsetZ;
        Block block = world.getBlock(frontX, this.yCoord, frontZ);
        boolean blocked = block.getCollisionBoundingBoxFromPool(world, frontX, this.yCoord, frontZ) != null;
        if (blocked && reason != Release.EMERGENCY) return null;
        EntityBee bee = new EntityBee(world);
        NBTTagCompound tag = occupant.getCompoundTag(BEE);
        if (!tag.hasNoTags()) bee.readEntityFromNBT(tag);
        this.updateAge(bee, occupant.getInteger(TIME));
        bee.setHive(this.xCoord, this.yCoord, this.zCoord);
        if (this.flower != null && bee.getFlower() == null && world.rand.nextFloat() < 0.9F) bee.setFlower(this.flower);
        if (reason == Release.HONEY_DELIVERED) {
            bee.deliverNectar();
            if (this.honey < MAX_HONEY)
                this.setHoney(Math.min(MAX_HONEY, this.honey + (world.rand.nextInt(100) == 0 ? 2 : 1)));
        }
        double distance = blocked ? 0 : 0.55D + bee.width / 2;
        bee.setLocationAndAngles(
            this.xCoord + 0.5D + distance * front.offsetX,
            this.yCoord + 0.5D - bee.height / 2,
            this.zCoord + 0.5D + distance * front.offsetZ,
            0,
            0);
        this.playSound("exit");
        return world.spawnEntityInWorld(bee) ? bee : null;
    }

    /** Bees grow up in the hive too. */
    private void updateAge(EntityBee bee, int ticks) {
        int age = bee.getGrowingAge();
        if (age < 0) bee.setGrowingAge(Math.min(0, age + ticks));
        else if (age > 0) bee.setGrowingAge(Math.max(0, age - ticks));
    }

    /** Takes the honey out. Without smoke the bees do not like it. */
    void harvest(EntityPlayer player) {
        this.setHoney(0);
        if (smoke.isAt(this.worldObj, this.xCoord, this.yCoord, this.zCoord)) return;
        if (!this.isEmpty()) BlockBeehive.angerBees(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
        this.releaseAll(player);
    }

    /** What an item keeps of the hive. */
    NBTTagCompound writeContent(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (NBTTagCompound bee : this.bees) list.appendTag(bee.copy());
        tag.setTag(BEES, list);
        tag.setInteger(HONEY, this.honey);
        return tag;
    }

    void readContent(NBTTagCompound tag) {
        this.bees.clear();
        NBTTagList list = tag.getTagList(BEES, 10);
        for (int i = 0; i < list.tagCount(); i++) this.bees.add(
            (NBTTagCompound) list.getCompoundTagAt(i)
                .copy());
        this.honey = tag.getInteger(HONEY);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        this.writeContent(tag);
        if (this.flower != null) tag.setIntArray(FLOWER, this.flower);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.readContent(tag);
        this.flower = EntityBee.readPosition(tag, FLOWER);
    }

    @Override
    public boolean shouldRefresh(Block before, Block after, int oldMeta, int newMeta, World world, int x, int y,
        int z) {
        return before != after;
    }
}
