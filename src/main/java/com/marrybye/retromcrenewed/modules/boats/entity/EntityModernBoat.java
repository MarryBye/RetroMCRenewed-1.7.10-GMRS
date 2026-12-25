package com.marrybye.retromcrenewed.modules.boats.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.EntitySeat;
import com.marrybye.retromcrenewed.common.entity.ISeatVehicle;
import com.marrybye.retromcrenewed.common.leash.FourLeashes;
import com.marrybye.retromcrenewed.common.leash.ILeashed;
import com.marrybye.retromcrenewed.common.leash.Leash;
import com.marrybye.retromcrenewed.common.leash.Leashes;
import com.marrybye.retromcrenewed.modules.boats.BoatWoods;
import com.marrybye.retromcrenewed.modules.boats.BoatsModule;
import com.marrybye.retromcrenewed.modules.boats.network.BoatsNetwork;
import com.marrybye.retromcrenewed.modules.boats.network.MoveBoat;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;
import com.marrybye.retromcrenewed.modules.waterlogging.IBubbleColumnInteractable;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * AbstractBoat of 26.4. It is a boat of 1.7.10 only for other mods; nothing of the old movement is left. The player in
 * front moves it on their side and tells the server. 1.7.10 knows only one rider, so the second one sits on an
 * {@link EntitySeat}.
 */
public class EntityModernBoat extends EntityBoat implements IBubbleColumnInteractable, ISeatVehicle, ILeashed {

    public static final float WIDTH = 1.375F;
    public static final float HEIGHT = 0.5625F;

    private static final int DATA_WOOD = 20;
    private static final int DATA_PADDLES = 21;
    private static final int DATA_BUBBLES = 22;
    private static final float PADDLE_SPEED = (float) Math.PI / 8;
    private static final int EJECT_TICKS = 60;
    private static final int BUBBLE_TICKS = 60;
    private static final double GRAVITY = 0.04D;
    /** How much lower than the seat of a boat a player is, less what 1.7.10 takes off by itself. */
    private static final double PLAYER_OFFSET = -0.1D;

    private enum Status {
        IN_WATER,
        UNDER_WATER,
        UNDER_FLOWING_WATER,
        ON_LAND,
        IN_AIR
    }

    private static final FourLeashes LEASHES = new FourLeashes(0, 0.64D, 0.382D, 0.88D);

    private final Leash leash = new Leash();
    private final float[] paddlePositions = new float[2];
    private float outOfControlTicks;
    private float deltaRotation;
    /** Turn of the boat that the player in it has not made yet. */
    private float riderTurn;
    private double waterLevel;
    private float landFriction;
    private Status status;
    private double lastMotionY;
    private boolean aboveBubbles;
    private boolean bubblesPullDown;
    private float bubbleStrength;
    private float bubbleAngle;
    private float lastBubbleAngle;
    private EntitySeat seat;

    private int lerpTicks;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;

    public EntityModernBoat(World world) {
        super(world);
        this.setSize(WIDTH, HEIGHT);
        this.yOffset = 0;
    }

    public static EntityModernBoat create(World world, BoatWoods.Wood wood, boolean chest) {
        EntityModernBoat boat = chest ? new EntityChestBoat(world) : new EntityModernBoat(world);
        boat.dataWatcher.updateObject(DATA_WOOD, wood.name);
        return boat;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_WOOD, "oak");
        this.dataWatcher.addObject(DATA_PADDLES, (byte) 0);
        this.dataWatcher.addObject(DATA_BUBBLES, 0);
    }

    public BoatWoods.Wood getWood() {
        return BoatWoods.get(this.dataWatcher.getWatchableObjectString(DATA_WOOD));
    }

    protected Item getItem() {
        return this.getWood().boat;
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return new ItemStack(this.getItem());
    }

    // Leash

    @Override
    public Leash getLeash() {
        return this.leash;
    }

    @Override
    public Vec3 getLeashOffset(float partialTicks) {
        return Vec3.createVectorHelper(0, 0.88D * this.height, 0.64D * this.width);
    }

    @Override
    public FourLeashes getFourLeashes() {
        return LEASHES;
    }

    /** Otherwise the leash disappears together with the boat. */
    @SideOnly(Side.CLIENT)
    @Override
    public boolean isInRangeToRender3d(double x, double y, double z) {
        this.ignoreFrustumCheck = Leashes.getHolder(this) != null;
        return super.isInRangeToRender3d(x, y, z);
    }

    // Riders

    protected int getMaxPassengers() {
        return 2;
    }

    /** Distance of a single rider from the middle. */
    protected float getSingleOffset() {
        return 0;
    }

    private Entity getSecondPassenger() {
        return this.seat == null || this.seat.isDead ? null : this.seat.riddenByEntity;
    }

    @Override
    public void setSeat(EntitySeat seat) {
        this.seat = seat;
    }

    private boolean isPassenger(Entity entity) {
        return entity == this.riddenByEntity || entity == this.seat || entity == this.getSecondPassenger();
    }

    protected boolean canBoard() {
        return !this.isUnderWater()
            && (this.riddenByEntity == null || this.getMaxPassengers() > 1 && this.getSecondPassenger() == null);
    }

    private void board(Entity entity) {
        if (this.riddenByEntity == null) {
            entity.mountEntity(this);
            return;
        }
        if (this.seat == null || this.seat.isDead) {
            this.seat = new EntitySeat(this, 1);
            this.worldObj.spawnEntityInWorld(this.seat);
        }
        entity.mountEntity(this.seat);
    }

    private void ejectPassengers() {
        if (this.getSecondPassenger() != null) this.getSecondPassenger()
            .mountEntity(null);
        if (this.riddenByEntity != null) this.riddenByEntity.mountEntity(null);
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (player.isSneaking() || this.outOfControlTicks >= EJECT_TICKS) return false;
        if (!this.worldObj.isRemote && !this.isPassenger(player) && this.canBoard()) this.board(player);
        return true;
    }

    @Override
    public double getMountedYOffset() {
        return this.getWood().raft ? HEIGHT * 0.8888889F : HEIGHT / 3;
    }

    @Override
    public void updateRiderPosition() {
        Entity rider = this.riddenByEntity;
        if (rider == null) return;
        this.placePassenger(rider, 0);
        if (this.riderTurn != 0 && this.isLocal(rider)) {
            rider.rotationYaw += this.riderTurn;
            this.riderTurn = 0;
        }
    }

    @Override
    public void placePassenger(Entity rider, int place) {
        boolean second = place > 0;
        float offset = this.getSingleOffset();
        if (second || this.getSecondPassenger() != null) {
            offset = second ? -0.6F : 0.2F;
            if (rider instanceof EntityAnimal) offset += 0.2F;
        }
        float yaw = this.rotationYaw * (float) Math.PI / 180;
        rider.setPosition(
            this.posX - MathHelper.sin(yaw) * offset,
            this.posY + this.getMountedYOffset()
                + (rider instanceof EntityPlayer ? PLAYER_OFFSET : 0)
                + rider.getYOffset(),
            this.posZ + MathHelper.cos(yaw) * offset);
        if (rider instanceof EntityLivingBase living) this.turnPassenger(living);
    }

    private void turnPassenger(EntityLivingBase rider) {
        boolean sideways = rider instanceof EntityAnimal
            && (this.getMaxPassengers() == 1 || this.getSecondPassenger() != null);
        float body = this.rotationYaw + (sideways ? rider.getEntityId() % 2 == 0 ? 90 : 270 : 0);
        rider.renderYawOffset = body;
        if (rider instanceof EntityLiving) {
            rider.rotationYaw = body;
            float head = MathHelper.wrapAngleTo180_float(rider.rotationYawHead - body);
            rider.rotationYawHead = body + MathHelper.clamp_float(head, -75, 75);
        } else {
            float turn = MathHelper.wrapAngleTo180_float(rider.rotationYaw - body);
            float change = MathHelper.clamp_float(turn, -105, 105) - turn;
            rider.rotationYaw += change;
            rider.prevRotationYaw += change;
        }
    }

    private boolean isLocal(Entity player) {
        return this.worldObj.isRemote && BoatsModule.get()
            .isLocalPlayer(player);
    }

    /** Where somebody lands who gets out: beside the boat, in the direction they look. */
    @Override
    public boolean dismount(EntityLivingBase rider) {
        float yaw = rider.rotationYaw * (float) Math.PI / 180;
        double x = -MathHelper.sin(yaw);
        double z = MathHelper.cos(yaw);
        double distance = (this.width * MathHelper.sqrt_float(2) + rider.width + 1.0E-5F) / 2
            / Math.max(Math.abs(x), Math.abs(z));
        x = this.posX + x * distance;
        z = this.posZ + z * distance;
        int blockX = MathHelper.floor_double(x);
        int blockY = MathHelper.floor_double(this.boundingBox.maxY);
        int blockZ = MathHelper.floor_double(z);
        if (FluidlogManager.getLiquidLevel(this.worldObj, blockX, blockY - 1, blockZ) < 0) {
            for (int y = blockY; y >= blockY - 1; --y) {
                double floor = this.getFloor(blockX, y, blockZ);
                double half = rider.width / 2;
                AxisAlignedBB box = AxisAlignedBB
                    .getBoundingBox(x - half, y + floor, z - half, x + half, y + floor + rider.height, z + half);
                if (floor < 1 && this.worldObj.func_147461_a(box)
                    .isEmpty()) {
                    rider.setPositionAndUpdate(x, y + floor, z);
                    return true;
                }
            }
        }
        rider.setPositionAndUpdate(this.posX, this.boundingBox.maxY, this.posZ);
        return true;
    }

    /** Height of the ground in a block, from 0 to 1; more if there is none. */
    private double getFloor(int x, int y, int z) {
        double top = this.getTop(x, y, z);
        if (top > 0) return top;
        return this.getTop(x, y - 1, z) >= 1 ? this.getTop(x, y - 1, z) - 1 : 2;
    }

    private double getTop(int x, int y, int z) {
        AxisAlignedBB box = this.worldObj.getBlock(x, y, z)
            .getCollisionBoundingBoxFromPool(this.worldObj, x, y, z);
        return box == null ? 0 : box.maxY - y;
    }

    // Collisions

    @Override
    public AxisAlignedBB getCollisionBox(Entity entity) {
        return entity.canBePushed() && !this.isPassenger(entity) ? entity.boundingBox : null;
    }

    /** The own boat is not in the way of the crosshair. */
    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead && !this.isLocal(this.riddenByEntity) && !this.isLocal(this.getSecondPassenger());
    }

    @Override
    public void applyEntityCollision(Entity entity) {
        if (this.isPassenger(entity)) return;
        if (entity instanceof EntityBoat ? entity.boundingBox.minY < this.boundingBox.maxY
            : entity.boundingBox.minY <= this.boundingBox.minY) super.applyEntityCollision(entity);
    }

    private void collide() {
        boolean takes = !this.worldObj.isRemote && !(this.riddenByEntity instanceof EntityPlayer);
        List<?> near = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.2D, -0.01D, 0.2D));
        for (Object object : near) {
            Entity entity = (Entity) object;
            if (!entity.canBePushed() || this.isPassenger(entity)) continue;
            if (takes && this.canBoard()
                && entity.ridingEntity == null
                && entity.width < this.width
                && entity instanceof EntityLivingBase
                && !(entity instanceof EntityWaterMob)
                && !(entity instanceof EntityPlayer)) this.board(entity);
            else this.applyEntityCollision(entity);
        }
    }

    // Damage

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.worldObj.isRemote || this.isDead) return true;
        if (this.isEntityInvulnerable()) return false;
        this.setForwardDirection(-this.getForwardDirection());
        this.setTimeSinceHit(10);
        this.setBeenAttacked();
        this.setDamageTaken(this.getDamageTaken() + amount * 10);
        boolean creative = source.getEntity() instanceof EntityPlayer player && player.capabilities.isCreativeMode;
        if (creative || this.getDamageTaken() > 40) {
            this.ejectPassengers();
            Leashes.detach(this, true);
            if (!creative) this.func_145778_a(this.getItem(), 1, 0);
            this.setDead();
        }
        return true;
    }

    @Override
    protected void updateFallState(double distance, boolean onGround) {
        this.lastMotionY = this.motionY;
        this.fallDistance = 0;
    }

    // Movement

    @Override
    public void onUpdate() {
        Status before = this.status;
        this.status = this.findStatus();
        this.outOfControlTicks = this.isUnderWater() ? this.outOfControlTicks + 1 : 0;
        if (!this.worldObj.isRemote && this.outOfControlTicks >= EJECT_TICKS) this.ejectPassengers();
        if (this.getTimeSinceHit() > 0) this.setTimeSinceHit(this.getTimeSinceHit() - 1);
        if (this.getDamageTaken() > 0) this.setDamageTaken(this.getDamageTaken() - 1);
        this.onEntityUpdate();
        if (!this.worldObj.isRemote && this.riddenByEntity == null && this.getSecondPassenger() != null)
            this.getSecondPassenger()
                .mountEntity(this);

        if (!this.worldObj.isRemote) Leashes.tick(this);
        boolean driven = this.riddenByEntity instanceof EntityPlayer;
        if (this.worldObj.isRemote ? this.isLocal(this.riddenByEntity) : !driven) {
            if (!driven) this.setPaddles((byte) 0);
            this.floatBoat(before);
            if (this.worldObj.isRemote) this.steer((EntityPlayer) this.riddenByEntity);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            if (this.worldObj.isRemote) BoatsNetwork.INSTANCE.sendToServer(new MoveBoat(this, this.getPaddles()));
        } else {
            this.motionX = this.motionY = this.motionZ = 0;
            this.deltaRotation = 0;
            if (this.worldObj.isRemote) this.lerp();
        }
        if (!this.worldObj.isRemote) this.breakLilyPads();
        this.tickBubbles();
        this.row();
        this.collide();
        if (this.seat != null) this.seat.follow();
    }

    private void lerp() {
        if (this.lerpTicks <= 0) return;
        this.setPosition(
            this.posX + (this.lerpX - this.posX) / this.lerpTicks,
            this.posY + (this.lerpY - this.posY) / this.lerpTicks,
            this.posZ + (this.lerpZ - this.posZ) / this.lerpTicks);
        this.rotationYaw += MathHelper.wrapAngleTo180_double(this.lerpYaw - this.rotationYaw) / this.lerpTicks;
        --this.lerpTicks;
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int ticks) {
        // The player who steers knows better.
        if (this.isLocal(this.riddenByEntity)) return;
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYaw = yaw;
        this.lerpTicks = 3;
    }

    /** Only the side that moves the boat has a speed. */
    @Override
    public void setVelocity(double x, double y, double z) {}

    /** handleMoveVehicle of 26.4. False if the boat cannot get there and stays where it was. */
    public boolean moveByPlayer(double x, double y, double z, float yaw) {
        double fromX = this.posX;
        double fromY = this.posY;
        double fromZ = this.posZ;
        double moveX = x - fromX;
        double moveY = y - fromY;
        double moveZ = z - fromZ;
        if (moveX * moveX + moveY * moveY + moveZ * moveZ > 100) return false;
        boolean free = this.isFree();
        this.moveEntity(moveX, moveY - 1.0E-6D, moveZ);
        moveX = x - this.posX;
        moveY = y - this.posY;
        moveZ = z - this.posZ;
        if (Math.abs(moveY) < 0.5D) moveY = 0;
        boolean wrong = moveX * moveX + moveY * moveY + moveZ * moveZ > 0.0625D;
        this.setPosition(x, y, z);
        if (wrong && free && !this.isFree()) {
            this.setPosition(fromX, fromY, fromZ);
            return false;
        }
        this.setRotation(yaw, 0);
        return true;
    }

    private boolean isFree() {
        return this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.contract(0.0625D, 0.0625D, 0.0625D))
            .isEmpty();
    }

    /** Called on the client when the server refuses a move. */
    public void correct(double x, double y, double z, float yaw) {
        this.setPosition(x, y, z);
        this.setRotation(yaw, 0);
        this.motionX = this.motionY = this.motionZ = 0;
    }

    private void steer(EntityPlayer player) {
        boolean left = player.moveStrafing > 0;
        boolean right = player.moveStrafing < 0;
        boolean up = player.moveForward > 0;
        boolean down = player.moveForward < 0;
        float acceleration = 0;
        if (left) --this.deltaRotation;
        if (right) ++this.deltaRotation;
        if (left != right && !up && !down) acceleration += 0.005F;
        this.rotationYaw += this.deltaRotation;
        this.riderTurn += this.deltaRotation;
        if (up) acceleration += 0.04F;
        if (down) acceleration -= 0.005F;
        float yaw = this.rotationYaw * (float) Math.PI / 180;
        this.motionX -= MathHelper.sin(yaw) * acceleration;
        this.motionZ += MathHelper.cos(yaw) * acceleration;
        this.setPaddles((byte) ((right || up ? 1 : 0) | (left || up ? 2 : 0)));
    }

    private void floatBoat(Status before) {
        double gravity = -GRAVITY;
        double buoyancy = 0;
        float friction = 0.05F;
        if (before == Status.IN_AIR && this.status != Status.IN_AIR && this.status != Status.ON_LAND) {
            this.waterLevel = this.boundingBox.maxY;
            double target = this.getWaterAbove() - this.height + 0.101D;
            if (this.worldObj
                .getCollidingBoundingBoxes(this, this.boundingBox.getOffsetBoundingBox(0, target - this.posY, 0))
                .isEmpty()) {
                this.setPosition(this.posX, target, this.posZ);
                this.motionY = 0;
                this.lastMotionY = 0;
            }
            this.status = Status.IN_WATER;
            return;
        }
        switch (this.status) {
            case IN_WATER:
                buoyancy = (this.waterLevel - this.posY) / this.height;
                friction = 0.9F;
                break;
            case UNDER_FLOWING_WATER:
                gravity = -7.0E-4D;
                friction = 0.9F;
                break;
            case UNDER_WATER:
                buoyancy = 0.01F;
                friction = 0.45F;
                break;
            case IN_AIR:
                friction = 0.9F;
                break;
            case ON_LAND:
                friction = this.landFriction;
                if (this.riddenByEntity instanceof EntityPlayer) this.landFriction /= 2;
                break;
        }
        this.motionX *= friction;
        this.motionZ *= friction;
        this.motionY += gravity;
        this.deltaRotation *= friction;
        if (buoyancy > 0) this.motionY = (this.motionY + buoyancy * (GRAVITY / 0.65D)) * 0.75D;
    }

    // Water and ground

    public boolean isUnderWater() {
        return this.status == Status.UNDER_WATER || this.status == Status.UNDER_FLOWING_WATER;
    }

    private Status findStatus() {
        Status under = this.findStatusUnderWater();
        if (under != null) {
            this.waterLevel = this.boundingBox.maxY;
            return under;
        }
        if (this.findWater()) return Status.IN_WATER;
        float friction = this.getGroundFriction();
        if (friction <= 0) return Status.IN_AIR;
        this.landFriction = friction;
        return Status.ON_LAND;
    }

    /** Height of the water in a block; -1 if there is none. */
    private float getWaterHeight(int x, int y, int z) {
        int level = FluidlogManager.getLiquidLevel(this.worldObj, x, y, z);
        if (level < 0) return -1;
        return FluidlogManager.getLiquidLevel(this.worldObj, x, y + 1, z) >= 0 ? 1
            : 1 - BlockLiquid.getLiquidHeightPercent(level);
    }

    private Status findStatusUnderWater() {
        AxisAlignedBB box = this.boundingBox;
        double top = box.maxY + 0.001D;
        boolean under = false;
        for (int x = MathHelper.floor_double(box.minX); x < MathHelper.ceiling_double_int(box.maxX); ++x) {
            for (int y = MathHelper.floor_double(box.maxY); y < MathHelper.ceiling_double_int(top); ++y) {
                for (int z = MathHelper.floor_double(box.minZ); z < MathHelper.ceiling_double_int(box.maxZ); ++z) {
                    if (top >= y + this.getWaterHeight(x, y, z)) continue;
                    if (FluidlogManager.getLiquidLevel(this.worldObj, x, y, z) != 0) return Status.UNDER_FLOWING_WATER;
                    under = true;
                }
            }
        }
        return under ? Status.UNDER_WATER : null;
    }

    private boolean findWater() {
        AxisAlignedBB box = this.boundingBox;
        boolean found = false;
        this.waterLevel = -Double.MAX_VALUE;
        for (int x = MathHelper.floor_double(box.minX); x < MathHelper.ceiling_double_int(box.maxX); ++x) {
            for (int y = MathHelper.floor_double(box.minY); y < MathHelper.ceiling_double_int(box.minY + 0.001D); ++y) {
                for (int z = MathHelper.floor_double(box.minZ); z < MathHelper.ceiling_double_int(box.maxZ); ++z) {
                    float height = this.getWaterHeight(x, y, z);
                    if (height < 0) continue;
                    this.waterLevel = Math.max(this.waterLevel, y + height);
                    found |= box.minY < y + height;
                }
            }
        }
        return found;
    }

    private float getWaterAbove() {
        AxisAlignedBB box = this.boundingBox;
        int maxY = MathHelper.ceiling_double_int(box.maxY - this.lastMotionY);
        for (int y = MathHelper.floor_double(box.maxY); y < maxY; ++y) {
            float height = 0;
            for (int x = MathHelper.floor_double(box.minX); x < MathHelper.ceiling_double_int(box.maxX); ++x) {
                for (int z = MathHelper.floor_double(box.minZ); z < MathHelper.ceiling_double_int(box.maxZ); ++z) {
                    height = Math.max(height, this.getWaterHeight(x, y, z));
                }
            }
            if (height < 1) return y + height;
        }
        return maxY + 1;
    }

    /** Average of the blocks below; 0 in the air. */
    private float getGroundFriction() {
        AxisAlignedBB box = this.boundingBox;
        AxisAlignedBB ground = AxisAlignedBB
            .getBoundingBox(box.minX, box.minY - 0.001D, box.minZ, box.maxX, box.minY, box.maxZ);
        float friction = 0;
        int count = 0;
        int y = MathHelper.floor_double(ground.minY);
        for (int x = MathHelper.floor_double(box.minX); x < MathHelper.ceiling_double_int(box.maxX); ++x) {
            for (int z = MathHelper.floor_double(box.minZ); z < MathHelper.ceiling_double_int(box.maxZ); ++z) {
                // Fences and walls are higher than their block.
                for (int below = y; below >= y - 1; --below) {
                    Block block = this.worldObj.getBlock(x, below, z);
                    if (block == Blocks.waterlily) continue;
                    List<AxisAlignedBB> boxes = new ArrayList<>();
                    block.addCollisionBoxesToList(this.worldObj, x, below, z, ground, boxes, this);
                    if (boxes.isEmpty()) continue;
                    friction += block.slipperiness;
                    ++count;
                }
            }
        }
        return count == 0 ? 0 : friction / count;
    }

    private void breakLilyPads() {
        AxisAlignedBB box = this.boundingBox;
        for (int x = MathHelper.floor_double(box.minX); x <= MathHelper.floor_double(box.maxX); ++x) {
            for (int y = MathHelper.floor_double(box.minY); y <= MathHelper.floor_double(box.maxY); ++y) {
                for (int z = MathHelper.floor_double(box.minZ); z <= MathHelper.floor_double(box.maxZ); ++z) {
                    if (this.worldObj.getBlock(x, y, z) == Blocks.waterlily) this.worldObj.func_147480_a(x, y, z, true);
                }
            }
        }
    }

    // Paddles

    private byte getPaddles() {
        return this.dataWatcher.getWatchableObjectByte(DATA_PADDLES);
    }

    public void setPaddles(byte paddles) {
        this.dataWatcher.updateObject(DATA_PADDLES, paddles);
    }

    private boolean isRowing(int side) {
        return (this.getPaddles() & 1 << side) != 0 && this.riddenByEntity != null;
    }

    public float getRowingTime(int side, float partialTicks) {
        return this.isRowing(side) ? this.paddlePositions[side] - PADDLE_SPEED * (1 - partialTicks) : 0;
    }

    private void row() {
        for (int side = 0; side < 2; ++side) {
            if (!this.isRowing(side)) {
                this.paddlePositions[side] = 0;
                continue;
            }
            float circle = (float) Math.PI * 2;
            float moment = (float) Math.PI / 4;
            if (!this.worldObj.isRemote && this.status != Status.IN_AIR
                && this.paddlePositions[side] % circle <= moment
                && (this.paddlePositions[side] + PADDLE_SPEED) % circle >= moment) {
                Vec3 look = this.getLookVec(this.rotationYaw);
                int sign = side == 1 ? -1 : 1;
                this.worldObj.playSoundEffect(
                    this.posX + look.zCoord * sign,
                    this.posY,
                    this.posZ - look.xCoord * sign,
                    "retromcrenewed:entity.boat." + (this.status == Status.ON_LAND ? "paddle_land" : "paddle_water"),
                    1,
                    0.8F + 0.4F * this.rand.nextFloat());
            }
            this.paddlePositions[side] += PADDLE_SPEED;
        }
    }

    private Vec3 getLookVec(float yaw) {
        double angle = Math.toRadians(yaw);
        return Vec3.createVectorHelper(-Math.sin(angle), 0, Math.cos(angle));
    }

    // Bubble columns

    @Override
    public void onEnterBubbleColumnWithAirAbove(boolean downwards) {
        if (this.worldObj.isRemote) return;
        this.aboveBubbles = true;
        this.bubblesPullDown = downwards;
        if (this.dataWatcher.getWatchableObjectInt(DATA_BUBBLES) == 0)
            this.dataWatcher.updateObject(DATA_BUBBLES, BUBBLE_TICKS);
        if (!this.isUnderWater() && this.rand.nextInt(100) == 0)
            this.playSound(this.getSplashSound(), 1, 0.8F + 0.4F * this.rand.nextFloat());
    }

    /** Inside of a column only what floats on it moves. */
    @Override
    public void onEnterBubbleColumn(boolean downwards) {}

    private void tickBubbles() {
        int ticks = this.dataWatcher.getWatchableObjectInt(DATA_BUBBLES);
        if (this.worldObj.isRemote) {
            this.bubbleStrength = MathHelper.clamp_float(this.bubbleStrength + (ticks > 0 ? 0.05F : -0.1F), 0, 1);
            this.lastBubbleAngle = this.bubbleAngle;
            this.bubbleAngle = 10 * (float) Math.sin(0.5D * this.ticksExisted) * this.bubbleStrength;
            return;
        }
        if (!this.aboveBubbles) {
            if (ticks != 0) this.dataWatcher.updateObject(DATA_BUBBLES, 0);
            return;
        }
        this.aboveBubbles = false;
        if (ticks <= 0) return;
        this.dataWatcher.updateObject(DATA_BUBBLES, ticks - 1);
        if (ticks > 1) return;
        if (this.bubblesPullDown) this.ejectPassengers();
        // Entity events 71 and 72 of 26.4: whoever moves the boat gives it the push.
        this.worldObj.setEntityState(this, (byte) (this.bubblesPullDown ? 71 : 72));
        this.push(this.bubblesPullDown);
    }

    @Override
    public void handleHealthUpdate(byte event) {
        if (event == 71 || event == 72) this.push(event == 71);
        else super.handleHealthUpdate(event);
    }

    private void push(boolean downwards) {
        this.motionY = downwards ? this.motionY - 0.7D : 0.6D;
    }

    public float getBubbleAngle(float partialTicks) {
        return this.lastBubbleAngle + (this.bubbleAngle - this.lastBubbleAngle) * partialTicks;
    }

    // Saving

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setString("Type", this.getWood().name);
        this.leash.write(tag);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        if (tag.hasKey("Type")) this.dataWatcher.updateObject(DATA_WOOD, tag.getString("Type"));
        this.leash.read(tag);
    }

    @Override
    public float getShadowSize() {
        return 0.8F;
    }
}
