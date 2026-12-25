package com.marrybye.retromcrenewed.modules.animals.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.common.leash.ILeashable;
import com.marrybye.retromcrenewed.mixins.early.common.EntityLivingAccessor;
import com.marrybye.retromcrenewed.modules.animals.AnimalsModule;
import com.marrybye.retromcrenewed.modules.animals.BeeFlowers;
import com.marrybye.retromcrenewed.modules.animals.block.TileEntityBeehive;

/** Bee of 26.4. */
public class EntityBee extends EntityAnimal implements ILeashable {

    static final int TOO_FAR = 48;
    private static final int FLAGS = 18;
    private static final int ROLLS = 2;
    private static final int HAS_STUNG = 4;
    private static final int HAS_NECTAR = 8;
    private static final int ANGRY = 16;
    private static final int DEATH_AFTER_STING = 1200;
    private static final int TIRED = 3600;
    private static final int MAX_CROPS = 10;
    private static final int POISON_NORMAL = 200;
    private static final int POISON_HARD = 360;
    private static final int LOCATE_HIVE_PAUSE = 200;
    private static final int[] FLOWER_PAUSE = { 20, 60 };
    private static final float FLYING_SPEED = 0.6F;

    final FlyingNavigator navigator = new FlyingNavigator(this);
    private final FlyingMoveHelper moveControl = new FlyingMoveHelper(this, FLYING_SPEED, 20);
    final BeeGoals.Pollinate pollinate = new BeeGoals.Pollinate(this);
    final BeeGoals.GoToHive goToHive = new BeeGoals.GoToHive(this);
    /** Where it found nectar and where it lives, as x, y and z. */
    int[] flower;
    int[] hive;
    int withoutNectar;
    int hivePause;
    int flowerPause;
    private int stayOutside;
    private int cropsGrown;
    private int sinceSting;
    private int underWater;
    private int anger;
    private EntityLivingBase angerTarget;
    private float roll;
    private float lastRoll;

    public EntityBee(World world) {
        super(world);
        this.setSize(0.7F, 0.6F);
        this.pauseFlowers();
        EntityLivingAccessor parts = (EntityLivingAccessor) this;
        parts.retro$setNavigator(this.navigator);
        parts.retro$setMoveHelper(this.moveControl);
        this.tasks.addTask(0, new BeeGoals.Attack(this));
        this.tasks.addTask(1, new BeeGoals.EnterHive(this));
        this.tasks.addTask(2, new EntityAIMate(this, 1));
        this.tasks.addTask(3, new TemptGoal(this, 1.25D, BeeFlowers::isFood));
        this.tasks.addTask(3, new BeeGoals.Validate(this));
        this.tasks.addTask(4, this.pollinate);
        this.tasks.addTask(5, new EntityAIFollowParent(this, 1.25D));
        this.tasks.addTask(5, new BeeGoals.LocateHive(this));
        this.tasks.addTask(5, this.goToHive);
        this.tasks.addTask(6, new BeeGoals.GoToFlower(this));
        this.tasks.addTask(7, new BeeGoals.GrowCrop(this));
        this.tasks.addTask(8, new BeeGoals.Wander(this));
        this.tasks.addTask(9, new EntityAISwimming(this));
        this.targetTasks.addTask(1, new BeeGoals.HurtByOther(this));
        this.targetTasks.addTask(2, new BeeGoals.Remember(this));
    }

    @Override
    public Vec3 getLeashOffset(float partialTicks) {
        return Vec3.createVectorHelper(0, 0.5D * this.getEyeHeight(), 0.2D * this.width);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(FLAGS, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap()
            .registerAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(2);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(10);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.3D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(TOO_FAR);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    private boolean getBeeFlag(int flag) {
        return (this.dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
    }

    private void setBeeFlag(int flag, boolean value) {
        int flags = this.dataWatcher.getWatchableObjectByte(FLAGS);
        this.dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
    }

    public boolean hasNectar() {
        return this.getBeeFlag(HAS_NECTAR);
    }

    void setNectar(boolean nectar) {
        if (nectar) this.withoutNectar = 0;
        this.setBeeFlag(HAS_NECTAR, nectar);
    }

    public boolean hasStung() {
        return this.getBeeFlag(HAS_STUNG);
    }

    public boolean isAngry() {
        return this.getBeeFlag(ANGRY);
    }

    // Flying

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (this.isInWater() || this.handleLavaMovement()) {
            super.moveEntityWithHeading(strafe, forward);
            return;
        }
        float up = this.worldObj.isRemote ? 0 : this.moveControl.getUp() * 0.98F;
        float friction = 1;
        float speed = 0.02F;
        if (this.onGround) {
            friction = this.worldObj.getBlock(
                MathHelper.floor_double(this.posX),
                MathHelper.floor_double(this.boundingBox.minY) - 1,
                MathHelper.floor_double(this.posZ)).slipperiness;
            speed = this.getAIMoveSpeed() * 0.216F / (friction * friction * friction);
        }
        float length = strafe * strafe + up * up + forward * forward;
        if (length > 1) speed /= MathHelper.sqrt_float(length);
        float sin = MathHelper.sin(this.rotationYaw * (float) Math.PI / 180);
        float cos = MathHelper.cos(this.rotationYaw * (float) Math.PI / 180);
        this.motionX += (strafe * cos - forward * sin) * speed;
        this.motionY += up * speed;
        this.motionZ += (forward * cos + strafe * sin) * speed;
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= friction * 0.91F;
        this.motionY *= 0.91F;
        this.motionZ *= friction * 0.91F;
    }

    @Override
    protected void jump() {
        this.motionY += 0.01D;
    }

    @Override
    protected void fall(float distance) {}

    @Override
    protected void updateFallState(double distance, boolean onGround) {}

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    /** Whether the bee sits, for its model. */
    public boolean isResting() {
        double x = this.posX - this.lastTickPosX;
        double y = this.posY - this.lastTickPosY;
        double z = this.posZ - this.lastTickPosZ;
        return this.onGround && x * x + y * y + z * z < 1.0E-7D;
    }

    public float getRoll(float partialTicks) {
        return this.lastRoll + (this.roll - this.lastRoll) * partialTicks;
    }

    // Life

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.lastRoll = this.roll;
        this.roll = this.getBeeFlag(ROLLS) ? Math.min(1, this.roll + 0.2F) : Math.max(0, this.roll - 0.24F);
        if (this.worldObj.isRemote && this.hasNectar() && this.rand.nextFloat() < 0.05F)
            for (int i = this.rand.nextInt(2); i >= 0; i--) AnimalsModule.get()
                .showNectar(
                    this.worldObj,
                    this.posX + (this.rand.nextDouble() - 0.5D) * 0.6D,
                    this.posY + this.height * 0.5D,
                    this.posZ + (this.rand.nextDouble() - 0.5D) * 0.6D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) return;
        if (this.stayOutside > 0) this.stayOutside--;
        if (this.hivePause > 0) this.hivePause--;
        if (this.flowerPause > 0) this.flowerPause--;
        EntityLivingBase target = this.getAttackTarget();
        this.setBeeFlag(
            ROLLS,
            this.isAngry() && !this.hasStung() && target != null && this.getDistanceSqToEntity(target) < 4);
        if (this.ticksExisted % 20 == 0 && this.getBeehive() == null) this.hive = null;
    }

    @Override
    protected void updateAITick() {
        super.updateAITick();
        this.underWater = this.isInWater() ? this.underWater + 1 : 0;
        if (this.underWater > 20) this.attackEntityFrom(DamageSource.drown, 1);
        if (this.hasStung() && ++this.sinceSting % 5 == 0
            && this.rand.nextInt(MathHelper.clamp_int(DEATH_AFTER_STING - this.sinceSting, 1, DEATH_AFTER_STING)) == 0)
            this.attackEntityFrom(DamageSource.generic, this.getHealth());
        if (!this.hasNectar()) this.withoutNectar++;
        this.updateAnger();
    }

    /** NeutralMob.updatePersistentAnger. */
    private void updateAnger() {
        EntityLivingBase target = this.getAttackTarget();
        if (target != null && target != this.angerTarget) {
            this.angerTarget = target;
            this.anger = 400 + this.rand.nextInt(381);
        }
        if (this.anger > 0) this.anger--;
        if (this.isAngry() && (this.anger == 0 || this.angerTarget == null || !this.angerTarget.isEntityAlive()))
            this.calmDown();
        this.setBeeFlag(ANGRY, this.anger > 0);
    }

    private void calmDown() {
        this.anger = 0;
        this.angerTarget = null;
        this.setAttackTarget(null);
        this.setRevengeTarget(null);
    }

    EntityLivingBase getAngerTarget() {
        return this.angerTarget;
    }

    /** Players in the creative mode are left alone. */
    public void attack(EntityPlayer player) {
        if (!player.capabilities.disableDamage) this.setAttackTarget(player);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean hurt = target.attackEntityFrom(
            new EntityDamageSource("retromcrenewed.sting", this),
            (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .getAttributeValue());
        if (!hurt) return false;
        if (target instanceof EntityLivingBase living) {
            EnumDifficulty difficulty = this.worldObj.difficultySetting;
            int poison = difficulty == EnumDifficulty.NORMAL ? POISON_NORMAL
                : difficulty == EnumDifficulty.HARD ? POISON_HARD : 0;
            if (poison > 0) living.addPotionEffect(new PotionEffect(Potion.poison.id, poison));
        }
        this.setBeeFlag(HAS_STUNG, true);
        this.calmDown();
        this.playSound(sound("sting"), 1, 1);
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!this.isEntityInvulnerable()) this.pollinate.stop();
        return super.attackEntityFrom(source, amount);
    }

    // Hive and flowers

    void pauseFlowers() {
        this.flowerPause = MathHelper.getRandomIntegerInRange(this.rand, FLOWER_PAUSE[0], FLOWER_PAUSE[1]);
    }

    void dropFlower() {
        this.flower = null;
        this.pauseFlowers();
    }

    void dropHive() {
        this.hive = null;
        this.hivePause = LOCATE_HIVE_PAUSE;
    }

    /** Distance between blocks, as BlockPos.closerThan measures it. */
    boolean isCloser(int[] block, int distance) {
        long x = block[0] - MathHelper.floor_double(this.posX);
        long y = block[1] - MathHelper.floor_double(this.posY);
        long z = block[2] - MathHelper.floor_double(this.posZ);
        return x * x + y * y + z * z < (long) distance * distance;
    }

    TileEntityBeehive getBeehive() {
        if (this.hive == null || !this.isCloser(this.hive, TOO_FAR)
            || !this.worldObj.blockExists(this.hive[0], this.hive[1], this.hive[2])) return null;
        return this.worldObj
            .getTileEntity(this.hive[0], this.hive[1], this.hive[2]) instanceof TileEntityBeehive beehive ? beehive
                : null;
    }

    boolean wantsToEnterHive() {
        if (this.stayOutside > 0 || this.pollinate.isActive() || this.hasStung() || this.getAttackTarget() != null)
            return false;
        if (!this.hasNectar() && this.withoutNectar <= TIRED && !TileEntityBeehive.isTimeToStay(this.worldObj))
            return false;
        TileEntityBeehive beehive = this.getBeehive();
        return beehive == null || !beehive.isFireNearby();
    }

    public void setStayOutside(int ticks) {
        this.stayOutside = ticks;
    }

    public int[] getFlower() {
        return this.flower;
    }

    public void setFlower(int[] flower) {
        this.flower = flower;
    }

    public void setHive(int x, int y, int z) {
        this.hive = new int[] { x, y, z };
    }

    public void deliverNectar() {
        this.setNectar(false);
        this.cropsGrown = 0;
    }

    boolean canGrowCrops() {
        return this.cropsGrown < MAX_CROPS && this.hasNectar();
    }

    void countCrop() {
        this.cropsGrown++;
    }

    /** Flies some way into the direction of a place that is too far for one path. */
    void moveTowards(int[] target) {
        int fromY = MathHelper.floor_double(this.posY);
        int rise = target[1] - fromY;
        int distance = Math.abs(target[0] - MathHelper.floor_double(this.posX)) + Math.abs(rise)
            + Math.abs(target[2] - MathHelper.floor_double(this.posZ));
        boolean near = distance < 15;
        Vec3 next = FlyingPositions.find(
            this,
            near ? distance / 2 : 6,
            near ? distance / 2 : 8,
            rise > 2 ? 4 : rise < -2 ? -4 : 0,
            target[0] + 0.5D - this.posX,
            target[2] + 0.5D - this.posZ,
            Math.PI / 10);
        if (next != null) this.navigator.moveTo(
            MathHelper.floor_double(next.xCoord),
            MathHelper.floor_double(next.yCoord),
            MathHelper.floor_double(next.zCoord),
            1,
            0.5F,
            1);
    }

    // Breeding, sounds, saving

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return BeeFlowers.isFood(stack);
    }

    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        return new EntityBee(this.worldObj);
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.ARTHROPOD;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.5F;
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    private static String sound(String event) {
        return "retromcrenewed:entity.bee." + event;
    }

    /** The client plays its humming as long as it flies. */
    @Override
    protected String getLivingSound() {
        return null;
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
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {}

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.hive != null) tag.setIntArray("hive_pos", this.hive);
        if (this.flower != null) tag.setIntArray("flower_pos", this.flower);
        tag.setBoolean("HasNectar", this.hasNectar());
        tag.setBoolean("HasStung", this.hasStung());
        tag.setInteger("TicksSincePollination", this.withoutNectar);
        tag.setInteger("CannotEnterHiveTicks", this.stayOutside);
        tag.setInteger("CropsGrownSincePollination", this.cropsGrown);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.hive = readPosition(tag, "hive_pos");
        this.flower = readPosition(tag, "flower_pos");
        this.setNectar(tag.getBoolean("HasNectar"));
        this.setBeeFlag(HAS_STUNG, tag.getBoolean("HasStung"));
        this.withoutNectar = tag.getInteger("TicksSincePollination");
        this.stayOutside = tag.getInteger("CannotEnterHiveTicks");
        this.cropsGrown = tag.getInteger("CropsGrownSincePollination");
    }

    public static int[] readPosition(NBTTagCompound tag, String key) {
        int[] position = tag.getIntArray(key);
        return position.length == 3 ? position : null;
    }
}
