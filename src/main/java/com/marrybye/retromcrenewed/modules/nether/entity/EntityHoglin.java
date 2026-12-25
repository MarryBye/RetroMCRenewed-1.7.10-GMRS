package com.marrybye.retromcrenewed.modules.nether.entity;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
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
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.common.leash.ILeashable;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;

/** Hoglin and HoglinAi of 26.4: a monster that can be bred with crimson fungi. */
public class EntityHoglin extends EntityAnimal implements IMob, IHeadbutting, ILeashable {

    private static final int ATTACK_TICKS = 200;
    private static final int PACIFY_TICKS = 200;
    private static final int THINK_INTERVAL = 5;

    private final Zombification zombification = new Zombification(this);
    private boolean cannotBeHunted;
    private int attackAnimation;
    private int attacking;
    private int pacified;
    private EntityLivingBase avoided;
    private int avoiding;
    private int[] repellent;

    public EntityHoglin(World world) {
        super(world);
        this.setSize(1.3964844F, 1.4F);
        this.experienceValue = 5;
        this.tasks.addTask(1, new EntityAIMate(this, 0.6D));
        this.tasks.addTask(2, new Flee());
        this.tasks.addTask(3, new HoglinAttack.Melee(this));
        this.tasks.addTask(5, new EntityAIFollowParent(this, 0.6D));
        this.tasks.addTask(8, new EntityAIWander(this, 0.4D));
        this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
        this.tasks.addTask(10, new EntityAILookIdle(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap()
            .registerAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(HoglinAttack.ADULT_DAMAGE);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(40);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.3D);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .setBaseValue(0.6D);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    /** Counted and spawned as a monster only. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return type == EnumCreatureType.monster && !(forSpawnCount && this.isNoDespawnRequired());
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        if (this.rand.nextFloat() < HoglinAttack.BABY_CHANCE) this.setGrowingAge(-24000);
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void setGrowingAge(int age) {
        super.setGrowingAge(age);
        this.updateDamage();
    }

    private void updateDamage() {
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(this.isChild() ? HoglinAttack.BABY_DAMAGE : HoglinAttack.ADULT_DAMAGE);
        this.experienceValue = this.isChild() ? 3 : 5;
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return this.experienceValue;
    }

    // Fighting

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!(target instanceof EntityLivingBase living)) return false;
        this.startAnimation();
        this.worldObj.setEntityState(this, HoglinAttack.EVENT);
        this.onHit(living);
        return HoglinAttack.hit(this, living);
    }

    private void startAnimation() {
        this.attackAnimation = HoglinAttack.ANIMATION_TICKS;
        this.playSound(this.getSound("attack"), 1, this.getSoundPitch());
    }

    @Override
    public void handleHealthUpdate(byte event) {
        if (event == HoglinAttack.EVENT) this.attackAnimation = HoglinAttack.ANIMATION_TICKS;
        else super.handleHealthUpdate(event);
    }

    @Override
    public int getAttackAnimation() {
        return this.attackAnimation;
    }

    private List<EntityHoglin> getOthers() {
        return Surroundings.find(this, EntityHoglin.class, true, hoglin -> !hoglin.isChild());
    }

    private boolean arePiglinsMore() {
        if (this.isChild()) return false;
        int piglins = Surroundings.find(this, EntityPiglin.class, true, piglin -> !piglin.isChild())
            .size();
        return piglins > this.getOthers()
            .size() + 1;
    }

    private void onHit(EntityLivingBase target) {
        if (this.isChild()) return;
        if (target instanceof EntityPiglin && this.arePiglinsMore()) {
            this.retreatFrom(target);
            for (EntityHoglin hoglin : this.getOthers()) hoglin.retreatFrom(target);
        } else for (EntityHoglin hoglin : this.getOthers()) hoglin.attackNearer(target);
    }

    private void retreatFrom(EntityLivingBase enemy) {
        EntityLivingBase nearest = Surroundings.nearer(this, this.avoided, enemy);
        this.avoided = Surroundings.nearer(this, nearest, this.getAttackTarget());
        this.avoiding = 20 * (5 + this.rand.nextInt(16));
        this.setAttackTarget(null);
    }

    private void attack(EntityLivingBase target) {
        this.setAttackTarget(target);
        this.attacking = ATTACK_TICKS;
    }

    private void attackNearer(EntityLivingBase target) {
        if (this.pacified == 0) this.attack(Surroundings.nearer(this, this.getAttackTarget(), target));
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (!hurt || this.worldObj.isRemote || !(source.getEntity() instanceof EntityLivingBase attacker)) return hurt;
        this.pacified = 0;
        if (this.isChild()) {
            this.retreatFrom(attacker);
            return true;
        }
        boolean flees = this.avoided != null && attacker instanceof EntityPiglin;
        EntityLivingBase current = this.getAttackTarget();
        boolean far = current != null
            && this.getDistanceSqToEntity(attacker) > this.getDistanceSqToEntity(current) + 16;
        if (flees || far || attacker instanceof EntityHoglin || !Surroundings.canAttack(attacker)) return true;
        this.attack(attacker);
        for (EntityHoglin hoglin : this.getOthers()) hoglin.attackNearer(attacker);
        return true;
    }

    public boolean canBeHunted() {
        return !this.isChild() && !this.cannotBeHunted;
    }

    // Thinking

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.attackAnimation > 0) --this.attackAnimation;
        if (!this.worldObj.isRemote && this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) this.setDead();
    }

    @Override
    protected void updateAITick() {
        super.updateAITick();
        if (this.attacking > 0 && --this.attacking == 0) this.setAttackTarget(null);
        if (this.pacified > 0) --this.pacified;
        if (this.avoiding > 0 && --this.avoiding == 0) this.avoided = null;
        if (this.zombification.tick()) {
            this.playSound(this.getSound("converted_to_zombified"), 1, this.getSoundPitch());
            EntityZoglin zoglin = new EntityZoglin(this.worldObj);
            zoglin.setChild(this.isChild());
            this.zombification.convertTo(zoglin);
            return;
        }
        if ((this.ticksExisted + this.getEntityId()) % THINK_INTERVAL == 0) this.think();
    }

    private void think() {
        this.repellent = EntityPiglin.findBlock(
            this,
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY),
            MathHelper.floor_double(this.posZ),
            EntityHoglin::isRepellent);
        if (this.repellent != null) {
            this.pacified = PACIFY_TICKS;
            this.setAttackTarget(null);
        }
        if (this.avoided != null && (!this.avoided.isEntityAlive() || !this.isChild() && !this.arePiglinsMore()))
            this.avoided = null;
        EntityLivingBase target = this.getAttackTarget();
        if (target != null && (!Surroundings.canAttack(target) || this.isInLove())) this.setAttackTarget(null);
        if (this.getAttackTarget() != null || this.avoided != null || this.pacified > 0 || this.isInLove()) return;
        EntityPlayer player = Surroundings.nearestPlayer(this, other -> true);
        if (player != null) {
            this.attack(player);
            this.playSound(this.getSound("angry"), 1, this.getSoundPitch());
        }
    }

    /** The tag hoglin_repellents. */
    private static boolean isRepellent(Block block) {
        return block == NetherBlocks.warpedFungus || block == Blocks.portal || block == NetherBlocks.respawnAnchor;
    }

    /** From piglins that are more, and from what it does not like. */
    private final class Flee extends EntityAIBase {

        private Flee() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return EntityHoglin.this.avoided != null || EntityHoglin.this.repellent != null;
        }

        @Override
        public void updateTask() {
            EntityHoglin hoglin = EntityHoglin.this;
            if (!hoglin.getNavigator()
                .noPath()) return;
            if (hoglin.avoided != null) {
                if (hoglin.getDistanceSqToEntity(hoglin.avoided) < 225)
                    EntityPiglin.moveAway(hoglin, hoglin.avoided.posX, hoglin.avoided.posY, hoglin.avoided.posZ, 1.3D);
            } else if (hoglin.repellent != null)
                EntityPiglin.moveAway(hoglin, hoglin.repellent[0], hoglin.repellent[1], hoglin.repellent[2], 1);
        }
    }

    // Breeding

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == Item.getItemFromBlock(NetherBlocks.crimsonFungus);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        boolean used = super.interact(player);
        if (used) this.func_110163_bv();
        return used;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        EntityHoglin child = new EntityHoglin(this.worldObj);
        child.func_110163_bv();
        return child;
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
        return this.worldObj.getBlock(x, y - 1, z) == NetherBlocks.crimsonNylium ? 10 : 0;
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }

    private String getSound(String event) {
        return "retromcrenewed:entity.hoglin." + event;
    }

    @Override
    protected String getLivingSound() {
        return this.getSound(
            this.avoided != null || this.repellent != null || this.zombification.isActive() ? "retreat"
                : this.getAttackTarget() != null ? "angry" : "ambient");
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
    protected void dropFewItems(boolean byPlayer, int looting) {
        Item pork = this.isBurning() ? Items.cooked_porkchop : Items.porkchop;
        this.dropItem(pork, 2 + this.rand.nextInt(3) + this.rand.nextInt(looting + 1));
        int leather = this.rand.nextInt(2) + this.rand.nextInt(looting + 1);
        if (leather > 0) this.dropItem(Items.leather, leather);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    /** For those of a bastion. */
    public void setCannotBeHunted(boolean cannotBeHunted) {
        this.cannotBeHunted = cannotBeHunted;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("IsImmuneToZombification", this.zombification.immune);
        tag.setInteger("TimeInOverworld", this.zombification.ticks);
        tag.setBoolean("CannotBeHunted", this.cannotBeHunted);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.zombification.immune = tag.getBoolean("IsImmuneToZombification");
        this.zombification.ticks = tag.getInteger("TimeInOverworld");
        this.cannotBeHunted = tag.getBoolean("CannotBeHunted");
    }
}
