package com.marrybye.retromcrenewed.modules.nether.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.common.leash.ILeashable;

/** Zoglin of 26.4: attacks everything that lives, except creepers. */
public class EntityZoglin extends EntityMob implements IHeadbutting, ILeashable {

    private static final int DATA_BABY = 16;
    private static final int ATTACK_TICKS = 200;
    private static final int THINK_INTERVAL = 5;

    private int attackAnimation;
    private int attacking;

    public EntityZoglin(World world) {
        super(world);
        this.setSize(1.3964844F, 1.4F);
        this.isImmuneToFire = true;
        this.experienceValue = 5;
        this.tasks.addTask(3, new HoglinAttack.Melee(this));
        this.tasks.addTask(8, new EntityAIWander(this, 0.4D));
        this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
        this.tasks.addTask(10, new EntityAILookIdle(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(HoglinAttack.ADULT_DAMAGE);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(40);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.3D);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .setBaseValue(0.6D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_BABY, (byte) 0);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    @Override
    public boolean isChild() {
        return this.dataWatcher.getWatchableObjectByte(DATA_BABY) != 0;
    }

    public void setChild(boolean child) {
        this.dataWatcher.updateObject(DATA_BABY, (byte) (child ? 1 : 0));
        if (child) this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(HoglinAttack.BABY_DAMAGE);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        if (this.rand.nextFloat() < HoglinAttack.BABY_CHANCE) this.setChild(true);
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void onLivingUpdate() {
        float width = this.isChild() ? 0.75F : 1.3964844F;
        if (this.width != width) this.setSize(width, this.isChild() ? 0.85F : 1.4F);
        super.onLivingUpdate();
        if (this.attackAnimation > 0) --this.attackAnimation;
    }

    @Override
    protected void updateAITick() {
        super.updateAITick();
        if (this.attacking > 0 && --this.attacking == 0) this.setAttackTarget(null);
        if ((this.ticksExisted + this.getEntityId()) % THINK_INTERVAL != 0) return;
        if (this.getAttackTarget() != null && !Surroundings.canAttack(this.getAttackTarget()))
            this.setAttackTarget(null);
        if (this.getAttackTarget() != null) return;
        EntityLivingBase prey = Surroundings.nearest(
            this,
            EntityLivingBase.class,
            entity -> !(entity instanceof EntityZoglin || entity instanceof EntityCreeper)
                && Surroundings.canAttack(entity));
        if (prey == null) return;
        this.attack(prey);
        this.playSound(this.getSound("angry"), 1, this.getSoundPitch());
    }

    private void attack(EntityLivingBase target) {
        this.setAttackTarget(target);
        this.attacking = ATTACK_TICKS;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !this.worldObj.isRemote
            && source.getEntity() instanceof EntityLivingBase attacker
            && Surroundings.canAttack(attacker)) {
            EntityLivingBase current = this.getAttackTarget();
            if (current == null || this.getDistanceSqToEntity(attacker) <= this.getDistanceSqToEntity(current) + 16)
                this.attack(attacker);
        }
        return hurt;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!(target instanceof EntityLivingBase living)) return false;
        this.attackAnimation = HoglinAttack.ANIMATION_TICKS;
        this.worldObj.setEntityState(this, HoglinAttack.EVENT);
        this.playSound(this.getSound("attack"), 1, this.getSoundPitch());
        return HoglinAttack.hit(this, living);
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

    private String getSound(String event) {
        return "retromcrenewed:entity.zoglin." + event;
    }

    @Override
    protected String getLivingSound() {
        return this.getSound(this.getAttackTarget() != null ? "angry" : "ambient");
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
        this.dropItem(Items.rotten_flesh, 1 + this.rand.nextInt(3) + this.rand.nextInt(looting + 1));
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("IsBaby", this.isChild());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setChild(tag.getBoolean("IsBaby"));
    }
}
