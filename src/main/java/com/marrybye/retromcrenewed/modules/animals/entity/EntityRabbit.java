package com.marrybye.retromcrenewed.modules.animals.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.mixins.early.common.EntityLivingAccessor;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;

/** Rabbit of 26.4. */
public class EntityRabbit extends EntityAnimal {

    public static final int BROWN = 0;
    public static final int WHITE = 1;
    public static final int BLACK = 2;
    public static final int WHITE_SPLOTCHED = 3;
    public static final int GOLD = 4;
    public static final int SALT = 5;
    /** The killer rabbit, which only exists on command. */
    public static final int EVIL = 99;

    private static final int TYPE = 18;
    private static final double STROLL = 0.6D;
    private static final double BREED = 0.8D;
    private static final double FLEE = 2.2D;
    private static final double ATTACK = 1.4D;
    private static final int JUMP_TICKS = 15;
    private static final int MORE_CARROTS_DELAY = 40;
    private static final int IDLE_TICKS = 180;
    private static final byte JUMP_EVENT = 1;

    final RabbitControls.Jump jumpControl = new RabbitControls.Jump(this);
    private final RabbitControls.Move moveControl = new RabbitControls.Move(this);
    private int jumpTicks;
    private int jumpDuration;
    private int jumpDelay;
    private boolean wasOnGround;
    private int moreCarrotTicks;
    private int idleTimeout = this.rand.nextInt(40) + IDLE_TICKS;
    private int hopStart = -1;
    private int tiltStart = -1;

    public EntityRabbit(World world) {
        super(world);
        this.setSize(0.49F, 0.6F);
        EntityLivingAccessor parts = (EntityLivingAccessor) this;
        parts.retro$setMoveHelper(this.moveControl);
        parts.retro$setJumpHelper(this.jumpControl);
        this.setSpeed(0);
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(1, new Panic());
        this.tasks.addTask(2, new EntityAIMate(this, BREED));
        this.tasks.addTask(3, new TemptGoal(this, 1, this::isBreedingItem));
        this.tasks.addTask(4, new Avoid(EntityPlayer.class, 8));
        this.tasks.addTask(4, new Avoid(EntityWolf.class, 10));
        this.tasks.addTask(4, new Avoid(EntityMob.class, 4));
        this.tasks.addTask(5, new RaidGardenGoal(this));
        this.tasks.addTask(6, new EntityAIWander(this, STROLL));
        this.tasks.addTask(11, new EntityAIWatchClosest(this, EntityPlayer.class, 10));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(TYPE, (byte) BROWN);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap()
            .registerAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(3);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(3);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.3D);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    // Kinds

    public int getRabbitType() {
        return this.dataWatcher.getWatchableObjectByte(TYPE);
    }

    public void setRabbitType(int type) {
        if (type == EVIL && this.getRabbitType() != EVIL) {
            this.tasks.addTask(4, new EntityAIAttackOnCollide(this, ATTACK, true));
            this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
            this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 10, true));
            this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityWolf.class, 10, true));
            if (!this.hasCustomNameTag())
                this.setCustomNameTag(StatCollector.translateToLocal("entity.retromcrenewed.killer_bunny.name"));
        }
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(type == EVIL ? 8 : 3);
        this.dataWatcher.updateObject(TYPE, (byte) type);
    }

    @Override
    public int getTotalArmorValue() {
        return this.getRabbitType() == EVIL ? 8 : super.getTotalArmorValue();
    }

    /** The tags spawns_white_rabbits and spawns_gold_rabbits. */
    private int getTypeOfPlace() {
        BiomeGenBase biome = this.worldObj
            .getBiomeGenForCoords(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posZ));
        int chance = this.rand.nextInt(100);
        if (biome.getEnableSnow()) return chance < 80 ? WHITE : WHITE_SPLOTCHED;
        if (biome == BiomeGenBase.desert || biome == BiomeGenBase.desertHills) return GOLD;
        return chance < 50 ? BROWN : chance < 90 ? SALT : BLACK;
    }

    private static final class Group implements IEntityLivingData {

        private final int type;

        private Group(int type) {
            this.type = type;
        }
    }

    /** A group has one colour, and all but the first may be young. */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        super.onSpawnWithEgg(data);
        if (data instanceof Group group) {
            this.setRabbitType(group.type);
            this.setGrowingAge(-24000);
            return group;
        }
        Group group = new Group(this.getTypeOfPlace());
        this.setRabbitType(group.type);
        return group;
    }

    // Hopping

    boolean isInJump() {
        return this.isJumping;
    }

    void setSpeed(double speed) {
        this.getNavigator()
            .setSpeed(speed);
        this.moveControl.setSpeed(speed);
    }

    void startJumping() {
        this.setJumping(true);
        this.jumpDuration = JUMP_TICKS;
        this.jumpTicks = 0;
    }

    @Override
    public void setJumping(boolean jumping) {
        super.setJumping(jumping);
        if (jumping) this.playSound(
            sound("jump"),
            this.getSoundVolume(),
            ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1) * 0.8F);
    }

    private double getJumpPower() {
        PathEntity path = this.getNavigator()
            .getPath();
        if (this.isCollidedHorizontally || this.isJumping && this.moveControl.getY() > this.posY + 0.5D) return 0.5D;
        if (path != null && !path.isFinished() && path.getPosition(this).yCoord > this.posY + 0.5D) return 0.5D;
        return this.moveControl.getSpeed() <= STROLL ? 0.2D : 0.3D;
    }

    @Override
    protected void jump() {
        double power = this.getJumpPower();
        super.jump();
        this.motionY += power - 0.42D;
        if (this.moveControl.getSpeed() > 0 && this.motionX * this.motionX + this.motionZ * this.motionZ < 0.01D) {
            // moveRelative(0.1, (0, up, 1))
            double up = this.isChild() ? 0.5D : 1.5D;
            double scale = 0.1D / Math.sqrt(up * up + 1);
            float yaw = this.rotationYaw * (float) Math.PI / 180;
            this.motionX -= MathHelper.sin(yaw) * scale;
            this.motionY += up * scale;
            this.motionZ += MathHelper.cos(yaw) * scale;
        }
        if (!this.worldObj.isRemote) this.worldObj.setEntityState(this, JUMP_EVENT);
    }

    @Override
    public void handleHealthUpdate(byte event) {
        if (event != JUMP_EVENT) {
            super.handleHealthUpdate(event);
            return;
        }
        this.jumpDuration = JUMP_TICKS;
        this.jumpTicks = 0;
        Block ground = this.worldObj.getBlock(
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY - 0.2D),
            MathHelper.floor_double(this.posZ));
        if (ground.getMaterial() != Material.air) this.worldObj.spawnParticle(
            "blockcrack_" + Block.getIdFromBlock(ground)
                + "_"
                + this.worldObj.getBlockMetadata(
                    MathHelper.floor_double(this.posX),
                    MathHelper.floor_double(this.posY - 0.2D),
                    MathHelper.floor_double(this.posZ)),
            this.posX + (this.rand.nextFloat() - 0.5D) * this.width,
            this.boundingBox.minY + 0.1D,
            this.posZ + (this.rand.nextFloat() - 0.5D) * this.width,
            0,
            1.5D,
            0);
    }

    @Override
    protected void updateAITick() {
        super.updateAITick();
        if (this.jumpDelay > 0) this.jumpDelay--;
        if (this.moreCarrotTicks > 0) this.moreCarrotTicks = Math.max(0, this.moreCarrotTicks - this.rand.nextInt(3));
        if (this.onGround) {
            if (!this.wasOnGround) {
                this.setJumping(false);
                this.land();
            }
            EntityLivingBase target = this.getAttackTarget();
            if (this.getRabbitType() == EVIL && this.jumpDelay == 0
                && target != null
                && this.getDistanceSqToEntity(target) < 16) {
                this.face(target.posX, target.posZ);
                this.moveControl.setMoveTo(target.posX, target.posY, target.posZ, this.moveControl.getSpeed());
                this.startJumping();
                this.wasOnGround = true;
            }
            if (this.jumpControl.isWanted()) {
                if (!this.jumpControl.isAllowed()) this.jumpControl.setAllowed(true);
            } else if (this.moveControl.isUpdating() && this.jumpDelay == 0) {
                PathEntity path = this.getNavigator()
                    .getPath();
                Vec3 next = path != null && !path.isFinished() ? path.getPosition(this) : null;
                if (next == null) this.face(this.moveControl.getX(), this.moveControl.getZ());
                else this.face(next.xCoord, next.zCoord);
                this.startJumping();
            }
        }
        this.wasOnGround = this.onGround;
    }

    private void land() {
        this.jumpDelay = this.moveControl.getSpeed() < FLEE ? 10 : 3;
        this.jumpControl.setAllowed(false);
    }

    private void face(double x, double z) {
        this.rotationYaw = (float) (Math.atan2(z - this.posZ, x - this.posX) * 180 / Math.PI) - 90;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.jumpTicks != this.jumpDuration) this.jumpTicks++;
        else if (this.jumpDuration != 0) {
            this.jumpTicks = 0;
            this.jumpDuration = 0;
            this.setJumping(false);
        }
        if (this.worldObj.isRemote) this.updateAnimations();
    }

    // Animations of the client

    private void updateAnimations() {
        if (this.idleTimeout <= 0 && !this.getLeashed()) {
            this.idleTimeout = this.rand.nextInt(40) + IDLE_TICKS;
            this.tiltStart = this.ticksExisted;
        } else if (this.jumpTicks > 0) {
            if (this.hopStart < 0) this.hopStart = this.ticksExisted;
            this.tiltStart = -1;
        } else {
            this.idleTimeout--;
            this.hopStart = -1;
        }
    }

    /** Seconds since the rabbit began to hop, or less than 0. */
    public float getHopTime(float partialTicks) {
        return getSeconds(this.hopStart, partialTicks);
    }

    /** Seconds since it began to tilt its head, or less than 0. */
    public float getTiltTime(float partialTicks) {
        return getSeconds(this.tiltStart, partialTicks);
    }

    private float getSeconds(int start, float partialTicks) {
        return start < 0 ? -1 : (this.ticksExisted - start + partialTicks) / 20;
    }

    // Behaviour

    boolean wantsMoreFood() {
        return this.moreCarrotTicks <= 0;
    }

    void eatCarrot() {
        this.moreCarrotTicks = MORE_CARROTS_DELAY;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (this.getRabbitType() == EVIL)
            this.playSound(sound("attack"), 1, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1);
        return target.attackEntityFrom(
            DamageSource.causeMobDamage(this),
            (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .getAttributeValue());
    }

    /** The tag rabbit_food. */
    @Override
    public boolean isBreedingItem(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        return item == Items.carrot || item == Items.golden_carrot
            || item == Item.getItemFromBlock(Blocks.yellow_flower);
    }

    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        EntityRabbit child = new EntityRabbit(this.worldObj);
        int type = this.getTypeOfPlace();
        if (this.rand.nextInt(20) != 0)
            type = partner instanceof EntityRabbit other && this.rand.nextBoolean() ? other.getRabbitType()
                : this.getRabbitType();
        child.setRabbitType(type);
        return child;
    }

    /** The tag rabbits_spawnable_on. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY);
        int z = MathHelper.floor_double(this.posZ);
        Block ground = this.worldObj.getBlock(x, y - 1, z);
        if (ground != Blocks.grass && ground != Blocks.sand && ground != Blocks.snow && ground != Blocks.snow_layer)
            return false;
        return this.worldObj.getFullBlockLightValue(x, y, z) > 8
            && this.worldObj.checkNoEntityCollision(this.boundingBox)
            && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox)
                .isEmpty()
            && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        this.dropItem(AnimalItems.rabbitHide, this.rand.nextInt(2) + this.rand.nextInt(looting + 1));
        this.dropItem(
            this.isBurning() ? AnimalItems.cookedRabbit : AnimalItems.rabbit,
            1 + this.rand.nextInt(looting + 1));
        if (byPlayer && this.rand.nextFloat() < 0.1F + looting * 0.03F) this.dropItem(AnimalItems.rabbitFoot, 1);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    private static String sound(String event) {
        return "retromcrenewed:entity.rabbit." + event;
    }

    @Override
    protected String getLivingSound() {
        return sound("ambient");
    }

    @Override
    protected String getHurtSound() {
        return sound("hurt");
    }

    @Override
    protected String getDeathSound() {
        return sound("death");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("RabbitType", this.getRabbitType());
        tag.setInteger("MoreCarrotTicks", this.moreCarrotTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setRabbitType(tag.getInteger("RabbitType"));
        this.moreCarrotTicks = tag.getInteger("MoreCarrotTicks");
    }

    private final class Panic extends EntityAIPanic {

        private Panic() {
            super(EntityRabbit.this, FLEE);
        }

        @Override
        public void updateTask() {
            super.updateTask();
            EntityRabbit.this.setSpeed(FLEE);
        }
    }

    private final class Avoid extends EntityAIAvoidEntity {

        private Avoid(Class<? extends Entity> enemy, float range) {
            super(EntityRabbit.this, enemy, range, FLEE, FLEE);
        }

        @Override
        public boolean shouldExecute() {
            return EntityRabbit.this.getRabbitType() != EVIL && super.shouldExecute();
        }
    }
}
