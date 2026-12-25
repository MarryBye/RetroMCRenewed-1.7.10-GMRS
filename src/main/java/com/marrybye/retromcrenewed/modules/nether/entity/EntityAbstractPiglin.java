package com.marrybye.retromcrenewed.modules.nether.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;

/** AbstractPiglin of 26.4: what piglins and piglin brutes have in common. */
public abstract class EntityAbstractPiglin extends EntityMob {

    public enum ArmPose {
        DEFAULT,
        ATTACKING,
        CROSSBOW_HOLD,
        CROSSBOW_CHARGE,
        ADMIRING,
        DANCING
    }

    protected static final int AGGRESSIVE = 1;
    protected static final int CHARGING = 2;
    protected static final int DANCING = 4;
    protected static final int BABY = 8;
    private static final int DATA_FLAGS = 16;
    private static final int ANGER_TICKS = 600;
    private static final int THINK_INTERVAL = 5;

    protected final Zombification zombification = new Zombification(this);
    /** Whom it is angry at, however far away, and for how long. */
    private EntityLivingBase enemy;
    private int angerTicks;

    protected EntityAbstractPiglin(World world) {
        super(world);
        this.setSize(0.6F, 1.95F);
        this.getNavigator()
            .setBreakDoors(true);
        this.getNavigator()
            .setEnterDoors(true);
        this.setCanPickUpLoot(false);
        this.tasks.addTask(3, new Melee());
        this.tasks.addTask(7, new EntityAIOpenDoor(this, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.35D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_FLAGS, (byte) 0);
    }

    protected boolean hasState(int state) {
        return (this.dataWatcher.getWatchableObjectByte(DATA_FLAGS) & state) != 0;
    }

    protected void setState(int state, boolean on) {
        byte old = this.dataWatcher.getWatchableObjectByte(DATA_FLAGS);
        byte next = (byte) (on ? old | state : old & ~state);
        if (next != old) this.dataWatcher.updateObject(DATA_FLAGS, next);
    }

    public boolean isAggressive() {
        return this.hasState(AGGRESSIVE);
    }

    public boolean isConverting() {
        return this.zombification.isActive();
    }

    public abstract ArmPose getArmPose();

    protected abstract boolean canHunt();

    /** Whom it wants to attack now, or null. */
    protected abstract EntityLivingBase findTarget();

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    // Anger

    protected EntityLivingBase getEnemy() {
        if (this.enemy != null
            && (this.angerTicks <= 0 || !Surroundings.canAttack(this.enemy) || this.enemy.worldObj != this.worldObj))
            this.enemy = null;
        return this.enemy;
    }

    protected void forgetEnemy() {
        this.enemy = null;
    }

    public void setAngryAt(EntityLivingBase target) {
        if (!Surroundings.canAttack(target)) return;
        this.enemy = target;
        this.angerTicks = ANGER_TICKS;
    }

    /** maybeRetaliate of 26.4. */
    protected void retaliate(EntityLivingBase attacker) {
        EntityLivingBase current = this.getAttackTarget();
        if (!Surroundings.canAttack(attacker)
            || current != null && this.getDistanceSqToEntity(attacker) > this.getDistanceSqToEntity(current) + 16)
            return;
        this.setAngryAt(attacker);
        this.callOthers(attacker);
    }

    protected void callOthers(EntityLivingBase target) {
        for (EntityAbstractPiglin piglin : Surroundings
            .find(this, EntityAbstractPiglin.class, false, piglin -> !piglin.isChild())) {
            if (target instanceof EntityHoglin hoglin && (!piglin.canHunt() || !hoglin.canBeHunted())) continue;
            piglin.setAngryAt(Surroundings.nearer(piglin, piglin.getEnemy(), target));
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !this.worldObj.isRemote && source.getEntity() instanceof EntityLivingBase attacker)
            this.onHurtBy(attacker);
        return hurt;
    }

    protected abstract void onHurtBy(EntityLivingBase attacker);

    /** 1.7.10 would let every monster attack the player who hit it, and in peaceful mode nothing else is needed. */
    @Override
    protected Entity findPlayerToAttack() {
        return null;
    }

    // Thinking

    @Override
    protected void updateAITick() {
        super.updateAITick();
        if (this.angerTicks > 0) --this.angerTicks;
        if (this.zombification.tick()) {
            this.convert();
            return;
        }
        if ((this.ticksExisted + this.getEntityId()) % THINK_INTERVAL == 0) this.think();
        this.setState(AGGRESSIVE, this.getAttackTarget() != null);
    }

    protected void think() {
        this.setAttackTarget(this.findTarget());
    }

    protected void convert() {
        this.playSound(this.getSound("converted_to_zombified"), this.getSoundVolume(), this.getSoundPitch());
        EntityPigZombie zombie = new EntityPigZombie(this.worldObj);
        zombie.setChild(this.isChild());
        this.zombification.convertTo(zombie);
    }

    /** Not while it admires gold or runs away. */
    protected boolean canFight() {
        return true;
    }

    private final class Melee extends EntityAIAttackOnCollide {

        private Melee() {
            super(EntityAbstractPiglin.this, 1, false);
        }

        private boolean mayAttack() {
            return EntityAbstractPiglin.this.canFight() && EntityAbstractPiglin.this.fightsWithHands();
        }

        @Override
        public boolean shouldExecute() {
            return this.mayAttack() && super.shouldExecute();
        }

        @Override
        public boolean continueExecuting() {
            return this.mayAttack() && EntityAbstractPiglin.this.getAttackTarget() != null && super.continueExecuting();
        }
    }

    protected boolean fightsWithHands() {
        return true;
    }

    // Spawning, sounds, saving

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY);
        int z = MathHelper.floor_double(this.posZ);
        return this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && this.worldObj.getBlock(x, y - 1, z) != NetherBlocks.netherWartBlock
            && this.worldObj.checkNoEntityCollision(this.boundingBox)
            && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox)
                .isEmpty()
            && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        return 0;
    }

    protected abstract String getSoundName();

    protected String getSound(String event) {
        return "retromcrenewed:entity." + this.getSoundName() + "." + event;
    }

    @Override
    protected String getHurtSound() {
        return this.getSound("hurt");
    }

    @Override
    protected String getDeathSound() {
        return this.getSound("death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        this.playSound(this.getSound("step"), 0.15F, 1);
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {}

    @Override
    protected void dropRareDrop(int looting) {}

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("IsImmuneToZombification", this.zombification.immune);
        tag.setInteger("TimeInOverworld", this.zombification.ticks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.zombification.immune = tag.getBoolean("IsImmuneToZombification");
        this.zombification.ticks = tag.getInteger("TimeInOverworld");
    }

    static boolean isZombified(Entity entity) {
        return entity instanceof EntityPigZombie || entity instanceof EntityZoglin;
    }

    protected static boolean isPlayer(EntityLivingBase entity) {
        return entity instanceof EntityPlayer;
    }
}
