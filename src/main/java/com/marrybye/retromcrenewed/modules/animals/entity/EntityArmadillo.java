package com.marrybye.retromcrenewed.modules.animals.entity;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;

/** Armadillo of 26.4. It has no brush here, so scutes only fall off by themselves. */
public class EntityArmadillo extends EntityAnimal {

    static final byte PEEK_EVENT = 64;

    private static final int DATA_STATE = 16;
    private static final float BABY_SCALE = 0.6F;
    /** How long it remembers a danger. */
    private static final int DANGER_TICKS = 80;
    private static final int SCAN_TICKS = 5;
    private static final int SCUTE_TICKS = 20 * 60 * 5;
    /** The tag panic_environmental_causes. */
    private static final Set<String> ENVIRONMENT = new HashSet<>(
        Arrays.asList("cactus", "retromcrenewed.freeze", "inFire", "lava", "onFire", "lightningBolt"));

    /** How long an animation lasts, and when the shell is closed. */
    public enum State {

        IDLE(0),
        ROLLING(10),
        SCARED(50),
        UNROLLING(30);

        final int ticks;

        State(int ticks) {
            this.ticks = ticks;
        }

        private boolean isClosed(int time) {
            return switch (this) {
                case IDLE -> false;
                case ROLLING -> time > 5;
                case SCARED -> true;
                case UNROLLING -> time < 26;
            };
        }

        private String getName() {
            return this.name()
                .toLowerCase(Locale.ROOT);
        }
    }

    private State lastState = State.IDLE;
    private int stateTicks;
    private int danger;
    private boolean isPanicking;
    private int scuteTicks = this.pickScuteTicks();
    /** Only on the client: when it looked out of its shell. */
    private int peekStart;

    public EntityArmadillo(World world) {
        super(world);
        this.setSize(0.7F, 0.65F);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new ArmadilloGoals.Panic(this));
        this.tasks.addTask(2, new ArmadilloGoals.BallUp(this));
        this.tasks.addTask(3, new EntityAIMate(this, 1));
        this.tasks.addTask(4, new TemptGoal(this, 1.25D, this::isBreedingItem, 2));
        this.tasks.addTask(5, new EntityAIFollowParent(this, 1.25D));
        this.tasks.addTask(6, new EntityAIWander(this, 1));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
        this.tasks.addTask(8, new EntityAILookIdle(this));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_STATE, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(12);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.14D);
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
        return this.isChild() ? 0.21875F : 0.26F;
    }

    // States

    public State getState() {
        return State.values()[this.dataWatcher.getWatchableObjectByte(DATA_STATE) & 3];
    }

    void setState(State state) {
        this.dataWatcher.updateObject(DATA_STATE, (byte) state.ordinal());
        this.lastState = state;
        this.stateTicks = 0;
    }

    int getStateTicks() {
        return this.stateTicks;
    }

    public boolean isScared() {
        return this.getState() != State.IDLE;
    }

    /** Whether only its shell can be seen. */
    public boolean isInShell() {
        return this.getState()
            .isClosed(this.stateTicks);
    }

    void rollUp() {
        if (this.isScared()) return;
        this.getNavigator()
            .clearPathEntity();
        this.resetInLove();
        this.playSound(sound("roll"), this.getSoundVolume(), this.getSoundPitch());
        this.setState(State.ROLLING);
    }

    void rollOut() {
        if (!this.isScared()) return;
        this.playSound(sound("unroll_finish"), this.getSoundVolume(), this.getSoundPitch());
        this.setState(State.IDLE);
    }

    boolean canStayRolledUp() {
        return !this.isPanicking && !this.isInWater()
            && !this.handleLavaMovement()
            && !this.getLeashed()
            && this.ridingEntity == null
            && this.riddenByEntity == null;
    }

    int getDanger() {
        return this.danger;
    }

    boolean isPanicking() {
        return this.isPanicking;
    }

    void stopPanicking() {
        this.isPanicking = false;
    }

    private boolean isScaredBy(EntityLivingBase other) {
        if (other == this || !other.isEntityAlive()) return false;
        if (other.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD || other == this.getAITarget()) return true;
        return other instanceof EntityPlayer player && !GameModes.isSpectator(player)
            && (player.isSprinting() || player.ridingEntity != null);
    }

    private boolean seesDanger() {
        List<?> near = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(7, 2, 7));
        for (Object other : near) if (this.isScaredBy((EntityLivingBase) other)) return true;
        return false;
    }

    // Every tick

    @Override
    protected void updateAITasks() {
        if (this.danger > 0) this.danger--;
        if (this.ticksExisted % SCAN_TICKS == 0) {
            if (!this.canStayRolledUp()) this.danger = 0;
            else if (this.seesDanger()) this.danger = DANGER_TICKS;
        }
        super.updateAITasks();
        if (this.danger == 0) this.rollOut();
        if (--this.scuteTicks > 0) return;
        this.scuteTicks = this.pickScuteTicks();
        if (!this.worldObj.getGameRules()
            .getGameRuleBooleanValue("doMobLoot")) return;
        this.dropItem(AnimalItems.armadilloScute, 1);
        this.playSound(sound("scute_drop"), 1, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1);
    }

    private int pickScuteTicks() {
        return this.rand.nextInt(SCUTE_TICKS) + SCUTE_TICKS;
    }

    @Override
    public void onUpdate() {
        State state = this.getState();
        if (state != this.lastState) {
            this.lastState = state;
            this.stateTicks = 0;
            // It hides at once; the animation of looking out is over.
            this.peekStart = this.ticksExisted - State.SCARED.ticks;
        }
        super.onUpdate();
        if (this.isScared()) this.rotationYawHead = this.renderYawOffset;
        this.stateTicks++;
    }

    /** The body does not turn while it is rolled up. */
    @Override
    protected float func_110146_f(float yaw, float distance) {
        return this.isScared() ? distance : super.func_110146_f(yaw, distance);
    }

    @Override
    public void handleHealthUpdate(byte event) {
        if (event != PEEK_EVENT) {
            super.handleHealthUpdate(event);
            return;
        }
        this.peekStart = this.ticksExisted;
        this.worldObj.playSound(this.posX, this.posY, this.posZ, sound("peek"), 1, 1, false);
    }

    // Animations of the client: seconds since they began

    public float getStateTime(float partialTicks) {
        return Math.max(0, this.stateTicks - 1 + partialTicks) / 20;
    }

    public float getPeekTime(float partialTicks) {
        return (this.ticksExisted - this.peekStart + partialTicks) / 20;
    }

    // Damage

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return super.attackEntityFrom(source, this.isScared() ? Math.max(0, (amount - 1) / 2) : amount);
    }

    @Override
    protected void damageEntity(DamageSource source, float amount) {
        super.damageEntity(source, amount);
        if (this.worldObj.isRemote || !this.isEntityAlive()) return;
        if (source.getEntity() instanceof EntityLivingBase) {
            this.danger = DANGER_TICKS;
            if (this.canStayRolledUp()) this.rollUp();
        } else if (ENVIRONMENT.contains(source.damageType)) {
            this.isPanicking = true;
            this.rollOut();
        }
    }

    // Players and children

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (this.isScared() && this.isBreedingItem(held)) return false;
        boolean wasInLove = this.isInLove();
        boolean result = super.interact(player);
        if (!this.worldObj.isRemote && !wasInLove && this.isInLove())
            this.playSound(sound("eat"), this.getSoundVolume(), this.getSoundPitch());
        return result;
    }

    /** The tag armadillo_food. */
    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == Items.spider_eye;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        return new EntityArmadillo(this.worldObj);
    }

    /** The tag armadillo_spawnable_on. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY);
        int z = MathHelper.floor_double(this.posZ);
        Block ground = this.worldObj.getBlock(x, y - 1, z);
        int meta = this.worldObj.getBlockMetadata(x, y - 1, z);
        boolean isGood = ground == Blocks.grass || ground == Blocks.hardened_clay
            || ground == Blocks.stained_hardened_clay
            || ground == Blocks.sand && meta == 1
            || ground == Blocks.dirt && meta == 1;
        return isGood && this.worldObj.getFullBlockLightValue(x, y, z) > 8
            && this.worldObj.checkNoEntityCollision(this.boundingBox)
            && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox)
                .isEmpty()
            && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    // Sounds and loot

    static String sound(String event) {
        return "retromcrenewed:entity.armadillo." + event;
    }

    @Override
    protected String getLivingSound() {
        return this.isScared() ? null : sound("ambient");
    }

    @Override
    protected String getHurtSound() {
        return sound(this.isScared() ? "hurt_reduced" : "hurt");
    }

    @Override
    protected String getDeathSound() {
        return sound("death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        this.playSound(sound("step"), 0.15F, 1);
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString(
            "state",
            this.getState()
                .getName());
        tag.setInteger("scute_time", this.scuteTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        for (State state : State.values()) if (state.getName()
            .equals(tag.getString("state"))) this.setState(state);
        if (tag.hasKey("scute_time")) this.scuteTicks = tag.getInteger("scute_time");
    }
}
