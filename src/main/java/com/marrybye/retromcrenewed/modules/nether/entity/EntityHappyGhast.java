package com.marrybye.retromcrenewed.modules.nether.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.entity.EntitySeat;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.entity.ISeatVehicle;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.common.leash.FourLeashes;
import com.marrybye.retromcrenewed.common.leash.ILeashable;
import com.marrybye.retromcrenewed.common.leash.Leashes;
import com.marrybye.retromcrenewed.common.mount.IChestMount;
import com.marrybye.retromcrenewed.common.mount.MountChest;
import com.marrybye.retromcrenewed.common.mount.MountGuis;
import com.marrybye.retromcrenewed.mixins.early.common.EntityLivingBaseAccessor;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;

/**
 * HappyGhast of 26.4: the adult carries four players in its harness and can be stood on, the ghastling follows whoever
 * is near. As with all mounts of 1.7.10 the server moves it.
 */
public class EntityHappyGhast extends EntityAnimal implements ISeatVehicle, ILeashable, IChestMount {

    private static final int DATA_HARNESS = 16;
    private static final int DATA_STILL = 17;
    private static final int DATA_HOLDS_LEASH = 18;
    private static final int DATA_CHEST = 19;
    private static final int SEATS = 4;
    private static final float BABY_SCALE = 0.2375F;
    private static final double FLYING_SPEED = 0.05D;
    /** Distance of each rider from the middle, to the left and to the front. */
    private static final double[][] PLACES = { { 0, 1.7D }, { -1.7D, 0 }, { 0, -1.7D }, { 1.7D, 0 } };
    /** What 26.4 has a player sink into a vehicle, less what 1.7.10 takes off by itself. */
    private static final double PLAYER_OFFSET = -0.1D;
    private static final int STILL_TICKS = 10;
    private static final int GRACE_TICKS = 60;
    /** The client knows its place only to 1/32 of a block, so whoever stands there may be that much too low. */
    private static final double STAND_TOLERANCE = 0.1D;
    private static final int ATTEMPTS = 64;
    private static final double TEMPT_RANGE = 16;

    private final MountChest mountChest = new MountChest(this, DATA_CHEST, EntityHappyGhast::getChestSlots);
    private final EntitySeat[] seats = new EntitySeat[SEATS];
    private static final FourLeashes LEASHES = new FourLeashes(-0.03125D, 0.4375D, 0.46875D, 0.03125D);
    private static final int HOLDING_TICKS = 5;

    private int holdingTicks;
    private int stillTicks;
    private int passengers;

    private boolean hasTarget;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double targetSpeed = 1;
    private int floatTicks;
    private int panicTicks;

    public EntityHappyGhast(World world) {
        super(world);
        this.setSize(4, 4);
        // The tentacles hang out of its box.
        this.ignoreFrustumCheck = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(20);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(FLYING_SPEED);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_HARNESS, (byte) 0);
        this.dataWatcher.addObject(DATA_STILL, (byte) 0);
        this.dataWatcher.addObject(DATA_HOLDS_LEASH, (byte) 0);
        MountChest.init(this, DATA_CHEST);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public void setScaleForAge(boolean child) {
        this.setScale(child ? BABY_SCALE : 1);
    }

    @Override
    public float getEyeHeight() {
        return this.isChild() ? 0.46875F : 2.6F;
    }

    // Harness

    /** Colour of the harness, or -1. */
    public int getHarness() {
        return this.dataWatcher.getWatchableObjectByte(DATA_HARNESS) - 1;
    }

    public void setHarness(int color) {
        this.dataWatcher.updateObject(DATA_HARNESS, (byte) (color + 1));
    }

    /** From a hand or a dispenser. */
    public boolean equip(ItemStack harness) {
        if (this.isChild() || !this.isEntityAlive() || this.getHarness() >= 0) return false;
        if (this.worldObj.isRemote) return true;
        this.setHarness(harness.getItemDamage() & 15);
        this.playSound(this.getSound("equip"), 1, 1);
        --harness.stackSize;
        return true;
    }

    private boolean shear(EntityPlayer player, ItemStack shears) {
        if (this.getHarness() < 0 || this.isRidden()) return false;
        if (this.worldObj.isRemote) return true;
        this.entityDropItem(new ItemStack(NetherBlocks.harness, 1, this.getHarness()), this.height / 2);
        this.setHarness(-1);
        this.playSound(this.getSound("unequip"), 1, 1);
        shears.damageItem(1, player);
        return true;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held != null) {
            if (held.getItem() == Items.name_tag) return false;
            if (this.isChild() && this.isBreedingItem(held)) return this.feed(player, held);
            if (held.getItem() == NetherBlocks.harness) {
                boolean creative = player.capabilities.isCreativeMode;
                int size = held.stackSize;
                if (this.equip(held)) {
                    if (creative) held.stackSize = size;
                    else if (held.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
                    return true;
                }
            }
            if (!this.isChild() && this.mountChest.equip(player, held)) return true;
            if (held.getItem() == Items.shears && this.shear(player, held)) return true;
        }
        if (!this.isChild() && player.isSneaking()) {
            MountGuis.open(player, this);
            return true;
        }
        if (this.isChild() || this.getHarness() < 0 || player.isSneaking()) return false;
        if (!this.worldObj.isRemote) this.board(player);
        return true;
    }

    /** ageUp: every snowball takes a tenth of the time that is left. */
    private boolean feed(EntityPlayer player, ItemStack held) {
        if (this.worldObj.isRemote) {
            this.worldObj
                .spawnParticle("happyVillager", this.posX, this.posY + this.height, this.posZ, 0.0D, 0.0D, 0.0D);
            return true;
        }
        this.setGrowingAge(Math.min(0, this.getGrowingAge() + -this.getGrowingAge() / 20 / 10 * 20));
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
        return true;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == Items.snowball;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        return null;
    }

    // Riders

    private Entity getPassenger(int place) {
        if (place == 0) return this.riddenByEntity;
        EntitySeat seat = this.seats[place];
        return seat == null || seat.isDead ? null : seat.riddenByEntity;
    }

    private int countPassengers() {
        int count = 0;
        for (int i = 0; i < SEATS; ++i) if (this.getPassenger(i) != null) ++count;
        return count;
    }

    public boolean isRidden() {
        return this.countPassengers() > 0;
    }

    /** Riders on its seats would push it along. */
    @Override
    public boolean canBePushed() {
        return !this.isRidden() && super.canBePushed();
    }

    @Override
    protected void collideWithEntity(Entity entity) {
        if (!(entity.ridingEntity instanceof EntitySeat)) super.collideWithEntity(entity);
    }

    private EntityPlayer getDriver() {
        return this.getHarness() >= 0 && !this.isStill() && this.riddenByEntity instanceof EntityPlayer
            ? (EntityPlayer) this.riddenByEntity
            : null;
    }

    private void board(EntityPlayer player) {
        for (int i = 0; i < SEATS; ++i) if (this.getPassenger(i) == player) return;
        for (int i = 0; i < SEATS; ++i) {
            if (this.getPassenger(i) != null) continue;
            if (i == 0) {
                player.mountEntity(this);
                return;
            }
            if (this.seats[i] == null || this.seats[i].isDead) {
                this.seats[i] = new EntitySeat(this, i);
                this.worldObj.spawnEntityInWorld(this.seats[i]);
            }
            player.mountEntity(this.seats[i]);
            return;
        }
    }

    @Override
    public void setSeat(EntitySeat seat) {
        this.seats[seat.getIndex() & 3] = seat;
    }

    @Override
    public void updateRiderPosition() {
        if (this.riddenByEntity != null) this.placePassenger(this.riddenByEntity, 0);
    }

    @Override
    public void placePassenger(Entity rider, int place) {
        float yaw = this.rotationYaw * (float) Math.PI / 180;
        double left = PLACES[place][0];
        double front = PLACES[place][1];
        rider.setPosition(
            this.posX + left * MathHelper.cos(yaw) - front * MathHelper.sin(yaw),
            this.posY + this.height + (rider instanceof EntityPlayer ? PLAYER_OFFSET : 0) + rider.getYOffset(),
            this.posZ + left * MathHelper.sin(yaw) + front * MathHelper.cos(yaw));
    }

    @Override
    public boolean dismount(EntityLivingBase rider) {
        rider.setPositionAndUpdate(this.posX, this.boundingBox.maxY + 0.1D, this.posZ);
        return true;
    }

    /** Whoever sits in front flies it. */
    private void tickPassengers() {
        if (this.riddenByEntity == null) {
            for (int i = 1; i < SEATS; ++i) {
                Entity next = this.getPassenger(i);
                if (next == null) continue;
                next.mountEntity(this);
                break;
            }
        }
        int count = this.countPassengers();
        if (count > this.passengers) {
            if (this.passengers == 0) this.playSound(this.getSound("harness_goggles_down"), 1, 1);
            this.stillTicks = this.isPlayerAbove() ? Math.min(this.stillTicks, STILL_TICKS) : 0;
        } else if (count < this.passengers) {
            this.stillTicks = STILL_TICKS;
            if (count == 0) {
                this.detachHome();
                this.playSound(this.getSound("harness_goggles_up"), 1, 1);
            }
        }
        this.passengers = count;
    }

    // Standing on it

    /** While somebody is on top of it, it waits and is solid. */
    public boolean isStill() {
        return this.dataWatcher.getWatchableObjectByte(DATA_STILL) != 0;
    }

    private boolean isPlayerAbove() {
        AxisAlignedBB box = this.boundingBox;
        for (Object object : this.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) object;
            Entity root = player;
            while (root.ridingEntity != null) root = root.ridingEntity;
            if (GameModes.isSpectator(player) || root instanceof EntityHappyGhast || root instanceof EntitySeat)
                continue;
            double feet = root.boundingBox.minY;
            if (root.posX > box.minX - 1 && root.posX < box.maxX + 1
                && root.posZ > box.minZ - 1
                && root.posZ < box.maxZ + 1
                && feet >= box.maxY - STAND_TOLERANCE
                && feet < box.maxY + this.height / 2) return true;
        }
        return false;
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        if (this.isChild() || !this.isEntityAlive()) return null;
        if (this.isStill()) return this.boundingBox;
        if (!this.worldObj.isRemote) return null;
        // Nobody falls through it before the server has answered.
        Entity viewer = NetherModule.get()
            .getViewer();
        return viewer != null && viewer.ridingEntity == null && viewer.boundingBox.minY >= this.boundingBox.maxY
            ? this.boundingBox
            : null;
    }

    /** 1.7.10 sends rounded positions, so its back can end up a bit above the feet of whoever stands on it. */
    private void liftViewer() {
        Entity viewer = NetherModule.get()
            .getViewer();
        if (viewer == null || viewer.ridingEntity != null || !this.isStill() || this.getBoundingBox() == null) return;
        double lift = this.boundingBox.maxY - viewer.boundingBox.minY;
        if (lift > 0 && lift < 1 && viewer.boundingBox.intersectsWith(this.boundingBox))
            viewer.setPosition(viewer.posX, viewer.posY + lift, viewer.posZ);
    }

    // Movement

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.worldObj.isRemote) {
            this.tickPassengers();
            if (this.holdingTicks > 0) --this.holdingTicks;
            this.dataWatcher.updateObject(DATA_HOLDS_LEASH, (byte) (this.holdingTicks > 0 ? 1 : 0));
            if (this.stillTicks > 0 && this.ticksExisted > GRACE_TICKS) --this.stillTicks;
            if (!this.isChild() && this.isPlayerAbove()) this.stillTicks = STILL_TICKS;
            this.dataWatcher.updateObject(DATA_STILL, (byte) (this.stillTicks > 0 && !this.isChild() ? 1 : 0));
        } else this.liftViewer();
        for (EntitySeat seat : this.seats) if (seat != null) seat.follow();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
        if (!this.worldObj.isRemote) this.heal();
    }

    @Override
    protected float func_110146_f(float yaw, float distance) {
        this.renderYawOffset = this.rotationYaw;
        return distance;
    }

    /** continuousHeal: a heart half every 30 seconds, every second in rain and clouds. */
    private void heal() {
        if (!this.isEntityAlive() || this.getHealth() >= this.getMaxHealth()) return;
        // The method of the provider only exists on the client.
        float clouds = this.worldObj.getWorldInfo()
            .getTerrainType()
            .getCloudHeight();
        boolean fast = this.worldObj.provider.isSurfaceWorld() && this.boundingBox.maxY > clouds
            && this.boundingBox.minY < clouds + 4
            || this.worldObj.canLightningStrikeAt(
                MathHelper.floor_double(this.posX),
                MathHelper.floor_double(this.boundingBox.maxY),
                MathHelper.floor_double(this.posZ));
        if (this.ticksExisted % (fast ? 20 : 600) == 0) this.heal(1);
    }

    @Override
    protected void updateAITick() {
        super.updateAITick();
        if (this.panicTicks > 0) --this.panicTicks;
        if (this.isChild()) {
            this.thinkAsBaby();
            return;
        }
        this.tickHome();
        if (this.isStill()) {
            this.hasTarget = false;
            this.motionX = this.motionY = this.motionZ = 0;
            this.rotationYaw -= wrapTo90(this.rotationYaw);
            return;
        }
        if (this.getDriver() != null) {
            this.hasTarget = false;
            return;
        }
        if (this.isInWater() && this.rand.nextFloat() < 0.8F) this.motionY += 0.04D;
        this.think();
        this.floatToTarget();
        this.rotationYaw = -(float) Math.atan2(this.motionX, this.motionZ) * 180 / (float) Math.PI;
    }

    private static float wrapTo90(float angle) {
        float rest = angle % 90;
        return rest >= 45 ? rest - 90 : rest < -45 ? rest + 90 : rest;
    }

    private void tickHome() {
        if (this.getLeashed() || this.isRidden()) return;
        int radius = this.getHarness() < 0 ? 64 : 32;
        ChunkCoordinates home = this.getHomePosition();
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY);
        int z = MathHelper.floor_double(this.posZ);
        if (this.hasHome() && this.func_110174_bM() == radius
            && home.getDistanceSquared(x, y, z) < (radius + 16) * (radius + 16)) return;
        this.setHomeArea(x, y, z, radius);
    }

    private void setTarget(double x, double y, double z, double speed) {
        this.hasTarget = true;
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
        this.targetSpeed = speed;
    }

    /** TemptGoal.ForNonPathfinders and RandomFloatAroundGoal. */
    private void think() {
        EntityPlayer tempting = this.findTempting(this.getHarness() < 0);
        if (tempting != null) {
            if (this.getDistanceSqToEntity(tempting) < 49) this.hasTarget = false;
            else this.setTarget(tempting.posX, tempting.posY + tempting.getEyeHeight(), tempting.posZ, 1);
            return;
        }
        double distance = this.hasTarget ? this.getDistanceSq(this.targetX, this.targetY, this.targetZ) : 0;
        if (distance >= 1 && distance <= 3600) return;
        double x = this.posX;
        double y = this.posY;
        double z = this.posZ;
        for (int i = 0; i < ATTEMPTS; ++i) {
            x = this.posX + (this.rand.nextFloat() * 2 - 1) * 16;
            y = this.posY + (this.rand.nextFloat() * 2 - 1) * 16;
            z = this.posZ + (this.rand.nextFloat() * 2 - 1) * 16;
            if (this.isWithinHomeDistance(
                MathHelper.floor_double(x),
                MathHelper.floor_double(y),
                MathHelper.floor_double(z)) && this.isNearBlocks(x, y, z)) {
                this.setTarget(x, y, z, 1);
                return;
            }
        }
        // Above everything it sinks.
        int ground = this.worldObj.getHeightValue(MathHelper.floor_double(x), MathHelper.floor_double(z));
        if (ground > 0 && ground < y) y = this.posY - Math.abs(this.posY - y);
        this.setTarget(x, y, z, 1);
    }

    /** isGoodTarget: air with a block at most 15 away. */
    private boolean isNearBlocks(double toX, double toY, double toZ) {
        int x = MathHelper.floor_double(toX);
        int y = MathHelper.floor_double(toY);
        int z = MathHelper.floor_double(toZ);
        if (!this.worldObj.isAirBlock(x, y, z)) return false;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            for (int i = 1; i < 16; ++i) {
                if (!this.worldObj.isAirBlock(x + side.offsetX * i, y + side.offsetY * i, z + side.offsetZ * i))
                    return true;
            }
        }
        return false;
    }

    private EntityPlayer findTempting(boolean harnesses) {
        EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, TEMPT_RANGE);
        if (player == null || player.getHeldItem() == null || GameModes.isSpectator(player)) return null;
        Item held = player.getHeldItem()
            .getItem();
        return held == Items.snowball || harnesses && held == NetherBlocks.harness ? player : null;
    }

    /** GhastMoveControl: a push every few ticks, if the whole way is free. */
    private void floatToTarget() {
        if (!this.hasTarget || this.floatTicks-- > 0) return;
        this.floatTicks += this.rand.nextInt(5) + 2;
        double x = this.targetX - this.posX;
        double y = this.targetY - this.posY;
        double z = this.targetZ - this.posZ;
        double distance = Math.sqrt(x * x + y * y + z * z);
        if (distance < 1.0E-4D || !this.canReach(x, y, z, distance)) {
            this.hasTarget = false;
            return;
        }
        double push = FLYING_SPEED * 5 / 3 / distance;
        this.motionX += x * push;
        this.motionY += y * push;
        this.motionZ += z * push;
    }

    private boolean canReach(double x, double y, double z, double distance) {
        if (!this.isFree(
            this.boundingBox.getOffsetBoundingBox(x, y, z)
                .expand(1, 1, 1),
            false)) return false;
        boolean wet = this.isInWater();
        int steps = MathHelper.ceiling_double_int(distance);
        for (int i = 1; i < steps; ++i) {
            double part = (double) i / steps;
            if (!this.isFree(this.boundingBox.getOffsetBoundingBox(x * part, y * part, z * part), wet)) return false;
        }
        return true;
    }

    private boolean isFree(AxisAlignedBB box, boolean throughWater) {
        for (int x = MathHelper.floor_double(box.minX); x < box.maxX; ++x) {
            for (int y = MathHelper.floor_double(box.minY); y < box.maxY; ++y) {
                for (int z = MathHelper.floor_double(box.minZ); z < box.maxZ; ++z) {
                    if (!this.isPassable(x, y, z, throughWater)) return false;
                }
            }
        }
        return true;
    }

    /** With the tag happy_ghast_avoids. */
    private boolean isPassable(int x, int y, int z, boolean throughWater) {
        Block block = this.worldObj.getBlock(x, y, z);
        Material material = block.getMaterial();
        if (material == Material.air) return true;
        if (material == Material.water) return throughWater;
        if (material == Material.lava || material == Material.fire || block == Blocks.cactus) return false;
        if (block == ModernBlocks.findBlock("sweet_berry_bush") || block == ModernBlocks.findBlock("wither_rose"))
            return false;
        return block.getCollisionBoundingBoxFromPool(this.worldObj, x, y, z) == null;
    }

    // Ghastling

    /** HappyGhastAi: flees, follows snowballs, then players, then grown animals, or strolls. */
    private void thinkAsBaby() {
        if (this.panicTicks > 0) {
            if (!this.hasTarget) this.stroll(2);
        } else {
            EntityPlayer tempting = this.findTempting(false);
            Entity leader = tempting != null ? tempting : this.findLeader();
            if (leader != null) {
                double distance = this.getDistanceToEntity(leader);
                if (distance > 3) this.setTarget(
                    leader.posX,
                    leader.boundingBox.minY + leader.height,
                    leader.posZ,
                    tempting != null ? 1.25D : 1.1D);
                else this.hasTarget = false;
                this.getLookHelper()
                    .setLookPositionWithEntity(leader, 45, 90);
            } else if (!this.hasTarget && this.rand.nextInt(20) == 0) this.stroll(1);
        }
        if (!this.hasTarget) return;
        double x = this.targetX - this.posX;
        double y = this.targetY - this.posY;
        double z = this.targetZ - this.posZ;
        double flat = Math.sqrt(x * x + z * z);
        if (flat * flat + y * y < 1 || this.isCollided && this.rand.nextInt(20) == 0) {
            this.hasTarget = false;
            return;
        }
        // FlyingMoveControl turns it and pushes it forwards and up by the same speed.
        double push = FLYING_SPEED * this.targetSpeed * FLYING_SPEED * 5 / 3;
        if (flat > 0.1D) {
            this.motionX += x / flat * push;
            this.motionZ += z / flat * push;
            float turn = MathHelper
                .wrapAngleTo180_float(-(float) Math.atan2(x, z) * 180 / (float) Math.PI - this.rotationYaw);
            this.rotationYaw += MathHelper.clamp_float(turn, -90, 90);
        }
        if (Math.abs(y) > 0.1D) this.motionY += Math.signum(y) * push;
    }

    private Entity findLeader() {
        EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, 16);
        if (player != null && !GameModes.isSpectator(player) && this.canEntityBeSeen(player)) return player;
        Entity nearest = null;
        for (Object object : this.worldObj
            .getEntitiesWithinAABB(EntityAnimal.class, this.boundingBox.expand(16, 16, 16))) {
            EntityAnimal animal = (EntityAnimal) object;
            if (animal.isChild()
                || nearest != null && this.getDistanceSqToEntity(animal) >= this.getDistanceSqToEntity(nearest)
                || !this.canEntityBeSeen(animal)) continue;
            nearest = animal;
        }
        return nearest;
    }

    private void stroll(double speed) {
        for (int i = 0; i < 10; ++i) {
            double x = this.posX + this.rand.nextInt(21) - 10;
            double y = this.posY + this.rand.nextInt(15) - 7;
            double z = this.posZ + this.rand.nextInt(21) - 10;
            double distance = Math.sqrt(this.getDistanceSq(x, y, z));
            if (distance < 1 || !this.canReach(x - this.posX, y - this.posY, z - this.posZ, distance)) continue;
            this.setTarget(x, y, z, speed);
            return;
        }
    }

    /** travelFlying, for the rider with the numbers of getRiddenInput. */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (this.worldObj.isRemote) return;
        EntityPlayer driver = this.getDriver();
        if (driver != null) this.steer(driver);
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        double drag = this.isInWater() ? 0.8D : this.handleLavaMovement() ? 0.5D : 0.91D;
        this.motionX *= drag;
        this.motionY *= drag;
        this.motionZ *= drag;
    }

    private void steer(EntityPlayer driver) {
        float turn = MathHelper.wrapAngleTo180_float(driver.rotationYaw - this.rotationYaw);
        this.rotationYaw += turn * 0.08F;
        this.rotationPitch = driver.rotationPitch * 0.5F;
        double side = driver.moveStrafing;
        double front = 0;
        double up = 0;
        if (driver.moveForward != 0) {
            float pitch = driver.rotationPitch * (float) Math.PI / 180;
            double way = driver.moveForward < 0 ? -0.5D : 1;
            front = MathHelper.cos(pitch) * way;
            up = -MathHelper.sin(pitch) * way;
        }
        if (((EntityLivingBaseAccessor) driver).retro$isJumping()) up += 0.5D;
        double scale = 3.9D * FLYING_SPEED * FLYING_SPEED * 5 / 3;
        float yaw = this.rotationYaw * (float) Math.PI / 180;
        this.motionX += (side * MathHelper.cos(yaw) - front * MathHelper.sin(yaw)) * scale;
        this.motionY += up * scale;
        this.motionZ += (front * MathHelper.cos(yaw) + side * MathHelper.sin(yaw)) * scale;
    }

    @Override
    protected void fall(float distance) {}

    @Override
    protected void updateFallState(double distance, boolean onGround) {}

    @Override
    public boolean isOnLadder() {
        return false;
    }

    @Override
    public double getElasticDistance() {
        return 10;
    }

    @Override
    public double getSnapDistance() {
        return 16;
    }

    @Override
    public boolean staysNearHolder() {
        return false;
    }

    /** It does not fly on against the leash. */
    @Override
    public void onLeashPull() {
        this.hasTarget = false;
    }

    @Override
    public void onHolding(Entity leashed) {
        if (Leashes.getFourLeashes(leashed) != null) this.holdingTicks = HOLDING_TICKS;
    }

    /** Whether the ropes are out that carry a boat or a horse. */
    public boolean holdsLeash() {
        return this.dataWatcher.getWatchableObjectByte(DATA_HOLDS_LEASH) != 0;
    }

    @Override
    public Vec3 getLeashOffset(float partialTicks) {
        return Vec3.createVectorHelper(0, 0, 0);
    }

    @Override
    public FourLeashes getFourLeashesAsHolder() {
        return LEASHES;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && this.isChild()) {
            this.panicTicks = 100;
            this.hasTarget = false;
        }
        return hurt;
    }

    /** Only ghastlings breathe water. */
    @Override
    public boolean canBreatheUnderwater() {
        return this.isChild();
    }

    // Sounds, drops, saving

    private String getSound(String event) {
        return "retromcrenewed:entity.happy_ghast." + event;
    }

    private String getVoice(String event) {
        return "retromcrenewed:entity." + (this.isChild() ? "ghastling." : "happy_ghast.") + event;
    }

    @Override
    protected String getLivingSound() {
        return this.getVoice("ambient");
    }

    @Override
    protected String getHurtSound() {
        return this.getVoice("hurt");
    }

    @Override
    protected String getDeathSound() {
        return this.getVoice("death");
    }

    @Override
    protected float getSoundPitch() {
        return 1;
    }

    @Override
    protected float getSoundVolume() {
        return this.isChild() ? 1 : 4;
    }

    @Override
    public int getTalkInterval() {
        return this.isRidden() ? super.getTalkInterval() * 6 : super.getTalkInterval();
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {}

    @Override
    protected Item getDropItem() {
        return null;
    }

    /** Only chests of wood, no larger ones. */
    private static int getChestSlots(ItemStack stack) {
        return stack.getItem() == Item.getItemFromBlock(Blocks.chest) ? ChestTier.WOOD_SLOTS : 0;
    }

    @Override
    public MountChest getMountChest() {
        return this.mountChest;
    }

    @Override
    public ItemStack getGear() {
        return this.getHarness() < 0 ? null : new ItemStack(NetherBlocks.harness, 1, this.getHarness());
    }

    @Override
    public void setGear(ItemStack stack) {
        this.setHarness(stack == null ? -1 : stack.getItemDamage() & 15);
    }

    @Override
    public boolean isGear(ItemStack stack) {
        return stack.getItem() == NetherBlocks.harness;
    }

    @Override
    public boolean canTakeGear() {
        return !this.isRidden();
    }

    @Override
    public ItemStack getGearExample() {
        return new ItemStack(NetherBlocks.harness);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!this.worldObj.isRemote) this.mountChest.drop();
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        if (this.getHarness() >= 0) this.entityDropItem(new ItemStack(NetherBlocks.harness, 1, this.getHarness()), 0);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("still_timeout", this.stillTicks);
        tag.setByte("Harness", (byte) this.getHarness());
        this.mountChest.write(tag);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.stillTicks = tag.getInteger("still_timeout");
        if (tag.hasKey("Harness")) this.setHarness(tag.getByte("Harness"));
        this.mountChest.read(tag);
    }
}
