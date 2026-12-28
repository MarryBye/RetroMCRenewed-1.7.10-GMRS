package com.marrybye.retromcrenewed.modules.animals.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import com.marrybye.retromcrenewed.common.entity.EntitySeat;
import com.marrybye.retromcrenewed.common.entity.ISeatVehicle;
import com.marrybye.retromcrenewed.common.entity.ISprintingMount;
import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.common.leash.FourLeashes;
import com.marrybye.retromcrenewed.common.leash.ILeashable;
import com.marrybye.retromcrenewed.common.mount.IChestMount;
import com.marrybye.retromcrenewed.common.mount.MountChest;
import com.marrybye.retromcrenewed.common.mount.MountGuis;
import com.marrybye.retromcrenewed.mixins.early.animals.EntityHorseAccessor;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.animals.item.ItemSaddlebags;

/**
 * Camel of 26.4. As there it is a horse, so its inventory, its saddle and the bar for the jump are those of the game.
 * To
 * other mods it looks like a donkey, which has no place for armour.
 */
public class EntityCamel extends EntityHorse implements ISeatVehicle, ILeashable, ISprintingMount, IChestMount {

    public static final int DASH_COOLDOWN = 55;

    /** World time of the last change; negative while it sits. */
    private static final int DATA_POSE_TICK = 23;
    private static final int DATA_DASH = 24;
    private static final int DATA_CHEST = 25;

    private static final int DONKEY = 1;
    private static final int SIT_DOWN_TICKS = 40;
    private static final int STAND_UP_TICKS = 52;
    private static final float WIDTH = 1.7F;
    private static final float HEIGHT = 2.375F;
    private static final float SITTING_DIFFERENCE = 1.43F;
    private static final float BABY_SCALE = 0.6F;
    private static final float MAX_HEAD_TURN = 30;
    private static final float SPRINT_BONUS = 0.1F;
    /** A player is placed 0.6 deeper than a mob; 1.7.10 has 0.5 of it already. */
    private static final double PLAYER_OFFSET = -0.1D;
    private static final FourLeashes FOUR_LEASHES = new FourLeashes(0.02D, 0.48D, 0.25D, 0.82D);

    private final MountChest mountChest = new MountChest(this, DATA_CHEST, ItemSaddlebags::getSlots);
    private EntitySeat seat;
    private int dashCooldown;
    private boolean wasDashing;
    /** Hides the rider from the horse, whose way to move would replace ours. */
    private boolean isMoving;

    /** Only on the client. */
    private int idleTimeout;
    private int idleStart;
    private int dashStart;

    public EntityCamel(World world) {
        super(world);
        this.setSize(WIDTH, HEIGHT);
        this.tasks.taskEntries.clear();
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new CamelGoals.Panic(this));
        this.tasks.addTask(2, new EntityAIMate(this, 1));
        this.tasks.addTask(3, new TemptGoal(this, 2.5D, this::isFood, 3.5D));
        this.tasks.addTask(4, new EntityAIFollowParent(this, 2.5D));
        this.tasks.addTask(5, new CamelGoals.Idle(this));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
        this.tasks.addTask(7, new EntityAILookIdle(this));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_POSE_TICK, 0);
        this.dataWatcher.addObject(DATA_DASH, (byte) 0);
        MountChest.init(this, DATA_CHEST);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(32);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.09D);
        this.getAttributeMap()
            .getAttributeInstanceByName("horse.jumpStrength")
            .setBaseValue(0.42D);
    }

    /** Without the random colours and strength of horses. */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        this.resetPoseToFullStand();
        return data;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setLong("LastPoseTick", this.dataWatcher.getWatchableObjectInt(DATA_POSE_TICK));
        this.mountChest.write(tag);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.dataWatcher.updateObject(DATA_POSE_TICK, (int) tag.getLong("LastPoseTick"));
        this.mountChest.read(tag);
        this.updateSize();
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY);
        int z = MathHelper.floor_double(this.posZ);
        return this.worldObj.getBlock(x, y - 1, z)
            .getMaterial() == Material.sand && this.worldObj.getFullBlockLightValue(x, y, z) > 8
            && this.worldObj.checkNoEntityCollision(this.boundingBox)
            && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox)
                .isEmpty()
            && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    // What a horse is and a camel is not

    @Override
    public int getHorseType() {
        return DONKEY;
    }

    @Override
    public boolean isTame() {
        return true;
    }

    /** Horses do not mate with it. */
    @Override
    public boolean func_110222_cv() {
        return true;
    }

    @Override
    public boolean isHorseSaddled() {
        return !this.isMoving && super.isHorseSaddled();
    }

    @Override
    public void setEating(boolean eating) {}

    @Override
    public void setRearing(boolean rearing) {}

    @Override
    public String getCommandSenderName() {
        return this.hasCustomNameTag() ? this.getCustomNameTag()
            : StatCollector.translateToLocal("entity.retromcrenewed.camel.name");
    }

    // Size

    @Override
    public void setScaleForAge(boolean child) {
        this.updateSize();
    }

    private void updateSize() {
        boolean isSitting = this.isSitting();
        if (this.isChild()) this.setSize(0.95F, isSitting ? 0.425F : 1.4F);
        else this.setSize(WIDTH, isSitting ? HEIGHT - SITTING_DIFFERENCE : HEIGHT);
        this.setScale(1);
    }

    @Override
    public float getEyeHeight() {
        if (this.isChild()) return this.isSitting() ? 0.41F : 1.38F;
        return this.isSitting() ? 0.845F : 2.275F;
    }

    // Sitting

    public boolean isSitting() {
        return this.dataWatcher.getWatchableObjectInt(DATA_POSE_TICK) < 0;
    }

    /** Ticks since it sat down or stood up. Negative if the client has not reached that time yet. */
    public long getPoseTime() {
        return this.worldObj.getTotalWorldTime() - Math.abs(this.dataWatcher.getWatchableObjectInt(DATA_POSE_TICK));
    }

    public boolean isChangingPose() {
        return this.getPoseTime() < (this.isSitting() ? SIT_DOWN_TICKS : STAND_UP_TICKS);
    }

    public boolean refusesToMove() {
        return this.isSitting() || this.isChangingPose();
    }

    public boolean canChangePose() {
        AxisAlignedBB box = this.boundingBox.copy();
        box.maxY = box.minY + (this.isChild() ? 1.4F : HEIGHT);
        return this.worldObj.func_147461_a(box)
            .isEmpty();
    }

    public void sitDown() {
        if (this.isSitting()) return;
        this.playSound(sound("sit"), this.getSoundVolume(), this.getSoundPitch());
        this.setPoseTick(-this.worldObj.getTotalWorldTime());
    }

    public void standUp() {
        if (!this.isSitting()) return;
        this.playSound(sound("stand"), this.getSoundVolume(), this.getSoundPitch());
        this.setPoseTick(this.worldObj.getTotalWorldTime());
    }

    public void standUpInstantly() {
        this.resetPoseToFullStand();
    }

    private void resetPoseToFullStand() {
        this.setPoseTick(Math.max(0, this.worldObj.getTotalWorldTime() - STAND_UP_TICKS - 1));
    }

    private void setPoseTick(long tick) {
        this.dataWatcher.updateObject(DATA_POSE_TICK, (int) tick);
        this.updateSize();
    }

    // Every tick

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.updateSize();
        boolean isDashing = this.isDashing();
        if (this.worldObj.isRemote) {
            if (isDashing && !this.wasDashing) {
                this.dashCooldown = DASH_COOLDOWN;
                this.dashStart = this.ticksExisted;
            }
            if (--this.idleTimeout <= 0) {
                this.idleTimeout = this.rand.nextInt(40) + 80;
                this.idleStart = this.ticksExisted;
            }
        } else {
            if (isDashing && this.dashCooldown < 50
                && (this.onGround || this.isInWater() || this.handleLavaMovement() || this.ridingEntity != null))
                this.setDashing(false);
            if (this.isSitting() && this.isInWater()) this.standUpInstantly();
            Entity second = this.getSecondPassenger();
            if (this.riddenByEntity == null && second != null) second.mountEntity(this);
        }
        this.wasDashing = isDashing;
        if (this.dashCooldown > 0 && --this.dashCooldown == 0 && !this.worldObj.isRemote)
            this.playSound(sound("dash_ready"), 1, 1);
        if (this.refusesToMove()) {
            float turn = MathHelper.wrapAngleTo180_float(this.rotationYawHead - this.renderYawOffset);
            this.rotationYawHead = this.renderYawOffset + MathHelper.clamp_float(turn, -MAX_HEAD_TURN, MAX_HEAD_TURN);
        }
    }

    /** CamelMoveControl: gets up when it wants to go somewhere. */
    @Override
    protected void updateAITick() {
        super.updateAITick();
        if (!this.getNavigator()
            .noPath() && !this.getLeashed() && this.isSitting() && !this.isChangingPose() && this.canChangePose())
            this.standUp();
    }

    @Override
    protected float func_110146_f(float yaw, float distance) {
        return this.refusesToMove() ? distance : super.func_110146_f(yaw, distance);
    }

    @Override
    protected void damageEntity(DamageSource source, float amount) {
        this.standUpInstantly();
        super.damageEntity(source, amount);
    }

    // Movement

    private EntityPlayer getDriver() {
        return this.isHorseSaddled() && this.riddenByEntity instanceof EntityPlayer player ? player : null;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        float swing = this.limbSwing;
        float amount = this.limbSwingAmount;
        double x = this.posX;
        double z = this.posZ;
        EntityPlayer driver = this.getDriver();
        if (driver != null) {
            if (driver.moveForward > 0 && this.isSitting() && !this.isChangingPose() && !this.worldObj.isRemote)
                this.standUp();
            if (!this.refusesToMove()) {
                this.prevRotationYaw = this.rotationYaw = driver.rotationYaw;
                this.setRotation(this.rotationYaw, driver.rotationPitch * 0.5F);
                this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
            }
            strafe = driver.moveStrafing * 0.5F;
            forward = driver.moveForward;
            if (forward <= 0) forward *= 0.25F;
            float speed = (float) this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .getAttributeValue();
            if (driver.isSprinting() && this.dashCooldown == 0) speed += SPRINT_BONUS;
            this.setAIMoveSpeed(speed);
            if (this.jumpPower > 0 && this.onGround && !this.worldObj.isRemote) this.dash(this.jumpPower);
            this.jumpPower = 0;
            // In the air a horse with a rider has a tenth of its speed, everything else 0.02.
            if (!this.onGround) {
                strafe *= speed * 5;
                forward *= speed * 5;
            }
        }
        if (this.refusesToMove() && this.onGround) {
            this.motionX = 0;
            this.motionZ = 0;
            strafe = 0;
            forward = 0;
        }
        if (driver == null || !this.worldObj.isRemote) {
            if (this.riddenByEntity != null && this.isDeepInWater()) this.motionY += 0.04D;
            this.isMoving = true;
            super.moveEntityWithHeading(strafe, forward);
            this.isMoving = false;
        } else {
            // The server moves it.
            x = this.prevPosX;
            z = this.prevPosZ;
        }
        this.updateWalk(swing, amount, x, z);
    }

    private boolean isDeepInWater() {
        return this.worldObj
            .getBlock(
                MathHelper.floor_double(this.posX),
                MathHelper.floor_double(this.boundingBox.minY + 0.4D),
                MathHelper.floor_double(this.posZ))
            .getMaterial() == Material.water;
    }

    /** updateWalkAnimation: it does not walk while it sits or dashes, and takes slower steps than other mobs. */
    private void updateWalk(float swing, float amount, double x, double z) {
        float wanted = 0;
        if (!this.isSitting() && !this.isDashing()) wanted = Math
            .min(MathHelper.sqrt_double((this.posX - x) * (this.posX - x) + (this.posZ - z) * (this.posZ - z)) * 6, 1);
        this.prevLimbSwingAmount = amount;
        this.limbSwingAmount = amount + (wanted - amount) * 0.2F;
        this.limbSwing = swing + this.limbSwingAmount * (this.isChild() ? 3 : 1);
    }

    /** The horse sets its own step height before it moves. */
    @Override
    public void moveEntity(double x, double y, double z) {
        this.stepHeight = 1.5F;
        super.moveEntity(x, y, z);
    }

    // The dash instead of a jump

    public boolean isDashing() {
        return this.dataWatcher.getWatchableObjectByte(DATA_DASH) != 0;
    }

    private void setDashing(boolean isDashing) {
        this.dataWatcher.updateObject(DATA_DASH, (byte) (isDashing ? 1 : 0));
    }

    public int getDashCooldown() {
        return this.dashCooldown;
    }

    @Override
    public void setJumpPower(int power) {
        if (!this.isHorseSaddled() || this.dashCooldown > 0 || !this.onGround || this.refusesToMove()) return;
        this.jumpPower = power >= 90 ? 1 : 0.4F + 0.4F * Math.max(0, power) / 90;
        this.playSound(sound("dash"), this.getSoundVolume(), this.getSoundPitch());
    }

    private void dash(float amount) {
        double jump = this.getHorseJumpStrength();
        if (this.isPotionActive(Potion.jump)) jump += 0.1D * (this.getActivePotionEffect(Potion.jump)
            .getAmplifier() + 1);
        double speed = 22.2222D * amount
            * this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .getAttributeValue();
        float yaw = this.rotationYaw * (float) Math.PI / 180;
        this.motionX -= MathHelper.sin(yaw) * speed;
        this.motionZ += MathHelper.cos(yaw) * speed;
        this.motionY += 1.4285D * amount * jump;
        this.isAirBorne = true;
        this.dashCooldown = DASH_COOLDOWN;
        this.setDashing(true);
        ForgeHooks.onLivingJump(this);
    }

    // Players

    private boolean isFood(ItemStack stack) {
        return stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.cactus);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() == Items.spawn_egg) return super.interact(player);
        if (player.isSneaking() && !this.isChild()) {
            this.openGUI(player);
            return true;
        }
        if (held != null) {
            if (held.interactWithEntity(player, this) || this.useSaddle(player, held)) return true;
            if (!this.isChild() && this.mountChest.equip(player, held)) return true;
            if (this.isFood(held)) return this.feed(player, held);
        }
        if (this.isChild() || this.riddenByEntity != null && this.getSecondPassenger() != null) return false;
        if (!this.worldObj.isRemote) this.board(player);
        return true;
    }

    /** Puts a saddle on or takes it off with shears. */
    private boolean useSaddle(EntityPlayer player, ItemStack held) {
        AnimalChest chest = ((EntityHorseAccessor) this).getHorseChest();
        if (held.getItem() == Items.saddle && !this.isHorseSaddled() && !this.isChild()) {
            if (this.worldObj.isRemote) return true;
            chest.setInventorySlotContents(0, new ItemStack(Items.saddle));
            if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
            return true;
        }
        if (held.getItem() == Items.shears && this.isHorseSaddled() && this.riddenByEntity == null) {
            if (this.worldObj.isRemote) return true;
            this.entityDropItem(chest.getStackInSlot(0), this.height / 2);
            chest.setInventorySlotContents(0, null);
            this.playSound("mob.sheep.shear", 1, 1);
            held.damageItem(1, player);
            return true;
        }
        return false;
    }

    private boolean feed(EntityPlayer player, ItemStack held) {
        boolean heals = this.getHealth() < this.getMaxHealth();
        boolean loves = this.getGrowingAge() == 0 && !this.isInLove();
        boolean grows = this.isChild();
        if (!heals && !loves && !grows) return false;
        if (this.worldObj.isRemote) {
            if (grows) this.worldObj.spawnParticle(
                "happyVillager",
                this.posX + (this.rand.nextFloat() - 0.5D) * this.width,
                this.posY + 0.5D + this.rand.nextFloat() * this.height,
                this.posZ + (this.rand.nextFloat() - 0.5D) * this.width,
                0,
                0,
                0);
            return true;
        }
        if (heals) this.heal(2);
        if (loves) this.func_146082_f(player);
        if (grows) this.addGrowth(10);
        this.playSound(sound("eat"), 1, 1 + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) player.setCurrentItemOrArmor(0, null);
        return true;
    }

    @Override
    public void openGUI(EntityPlayer player) {
        MountGuis.open(player, this);
    }

    @Override
    public MountChest getMountChest() {
        return this.mountChest;
    }

    @Override
    public ItemStack getGear() {
        return ((EntityHorseAccessor) this).getHorseChest()
            .getStackInSlot(0);
    }

    @Override
    public void setGear(ItemStack stack) {
        ((EntityHorseAccessor) this).getHorseChest()
            .setInventorySlotContents(0, stack);
    }

    @Override
    public boolean isGear(ItemStack stack) {
        return stack.getItem() == Items.saddle;
    }

    @Override
    public boolean canTakeGear() {
        return true;
    }

    @Override
    public ItemStack getGearExample() {
        return new ItemStack(Items.saddle);
    }

    @Override
    public ItemStack getChestExample() {
        return new ItemStack(AnimalItems.saddlebags);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!this.worldObj.isRemote) this.mountChest.drop();
    }

    @Override
    public boolean canMateWith(EntityAnimal other) {
        return other != this && other instanceof EntityCamel camel && this.canParent() && camel.canParent();
    }

    private boolean canParent() {
        return this.riddenByEntity == null && this.ridingEntity == null
            && !this.isChild()
            && this.getHealth() >= this.getMaxHealth()
            && this.isInLove();
    }

    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        EntityCamel child = new EntityCamel(this.worldObj);
        child.resetPoseToFullStand();
        return child;
    }

    // Two riders

    private Entity getSecondPassenger() {
        return this.seat == null || this.seat.isDead ? null : this.seat.riddenByEntity;
    }

    private void board(EntityPlayer player) {
        if (this.riddenByEntity == null) {
            player.rotationYaw = this.rotationYaw;
            player.rotationPitch = this.rotationPitch;
            player.mountEntity(this);
            return;
        }
        if (this.seat == null || this.seat.isDead) {
            this.seat = new EntitySeat(this, 1);
            this.worldObj.spawnEntityInWorld(this.seat);
        }
        player.mountEntity(this.seat);
    }

    @Override
    public void setSeat(EntitySeat seat) {
        this.seat = seat;
    }

    @Override
    public void updateRiderPosition() {
        if (this.riddenByEntity != null) this.placePassenger(this.riddenByEntity, 0);
        if (this.seat != null) this.seat.follow();
    }

    @Override
    public void placePassenger(Entity rider, int place) {
        float offset = 0.5F;
        if (this.getSecondPassenger() != null) {
            if (place > 0) offset = -0.7F;
            if (rider instanceof EntityAnimal) offset += 0.2F;
        }
        float yaw = this.renderYawOffset * (float) Math.PI / 180;
        rider.setPosition(
            this.posX - MathHelper.sin(yaw) * offset,
            this.posY + this.getBackHeight(place == 0, 0)
                + (rider instanceof EntityPlayer ? PLAYER_OFFSET : 0)
                + rider.getYOffset(),
            this.posZ + MathHelper.cos(yaw) * offset);
        if (rider instanceof EntityLivingBase living) living.renderYawOffset = this.renderYawOffset;
    }

    @Override
    public boolean dismount(EntityLivingBase rider) {
        return false;
    }

    /** getBodyAnchorAnimationYOffset: where the back is while the camel sits down or gets up. */
    private double getBackHeight(boolean isFront, float partialTicks) {
        float scale = this.isChild() ? BABY_SCALE : 1;
        double height = this.height - (this.isChild() ? 0.09375D : 0.375D);
        float difference = scale * SITTING_DIFFERENCE;
        float drop = difference - scale * 0.2F;
        float bottom = difference - drop;
        boolean isSitting = this.isSitting();
        if (!this.isChangingPose()) return isSitting ? height + bottom : height;
        int duration = isSitting ? SIT_DOWN_TICKS : STAND_UP_TICKS;
        int half = isSitting ? 28 : isFront ? 24 : 32;
        float flexOffset = isSitting ? isFront ? 0.5F : 0.1F : isFront ? 0.6F : 0.35F;
        float time = MathHelper.clamp_float(this.getPoseTime() + partialTicks, 0, duration);
        boolean isFirst = time < half;
        float part = isFirst ? time / half : (time - half) / (duration - half);
        float flex = difference - flexOffset * drop;
        float from = isSitting ? isFirst ? difference : flex : isFirst ? bottom - difference : bottom - flex;
        float to = isSitting ? isFirst ? flex : bottom : isFirst ? bottom - flex : 0;
        return height + from + (to - from) * part;
    }

    /** Riders on the second seat would push it along. */
    @Override
    protected void collideWithEntity(Entity entity) {
        if (!(entity.ridingEntity instanceof EntitySeat)) super.collideWithEntity(entity);
    }

    // Leashes

    @Override
    public void onLeashPull() {
        if (this.isSitting() && !this.isChangingPose() && this.canChangePose()) this.standUp();
    }

    @Override
    public FourLeashes getFourLeashes() {
        return FOUR_LEASHES;
    }

    @Override
    public Vec3 getLeashOffset(float partialTicks) {
        float scale = this.isChild() ? BABY_SCALE : 1;
        return Vec3.createVectorHelper(0, this.getBackHeight(true, partialTicks) - 0.2F * scale, this.width * 0.56F);
    }

    // Looks: seconds since an animation began, or -1

    /** Whether the client shows it sitting; it can be a moment behind. */
    private boolean looksSitting() {
        return this.getPoseTime() < 0 != this.isSitting();
    }

    public float getSitDownTime(float partialTicks) {
        long time = this.getPoseTime();
        return this.isSitting() && time >= 0 && time < SIT_DOWN_TICKS ? (time + partialTicks) / 20 : -1;
    }

    public float getSitTime(float partialTicks) {
        return this.looksSitting() && this.getSitDownTime(0) < 0 ? (this.ticksExisted + partialTicks) / 20 : -1;
    }

    public float getStandUpTime(float partialTicks) {
        long time = this.getPoseTime();
        return !this.isSitting() && time >= 0 && time < STAND_UP_TICKS ? (time + partialTicks) / 20 : -1;
    }

    public float getDashTime(float partialTicks) {
        return this.isDashing() && !this.looksSitting() ? (this.ticksExisted - this.dashStart + partialTicks) / 20 : -1;
    }

    public float getIdleTime(float partialTicks) {
        return (this.ticksExisted - this.idleStart + partialTicks) / 20;
    }

    // Sounds and loot

    private static String sound(String event) {
        return "retromcrenewed:entity.camel." + event;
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
    protected String getAngrySoundName() {
        return null;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        this.playSound(sound(block.getMaterial() == Material.sand ? "step_sand" : "step"), 1, 1);
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }
}
