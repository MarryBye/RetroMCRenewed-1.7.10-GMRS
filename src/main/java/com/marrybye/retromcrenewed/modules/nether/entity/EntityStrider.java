package com.marrybye.retromcrenewed.modules.nether.entity;

import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.common.leash.ILeashable;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;

/**
 * Strider of 26.4. It stands on lava, which 1.7.10 neither lets a mob do nor finds ways over, so the lava counts as
 * ground in {@link #moveEntity} and the wandering is a task of its own.
 */
public class EntityStrider extends EntityAnimal implements ILeashable {

    private static final int DATA_FLAGS = 16;
    private static final int SADDLED = 1;
    private static final int COLD = 2;
    private static final UUID COLD_ID = UUID.fromString("9e362924-01de-4ddd-a2b2-d0f7a405a174");
    private static final AttributeModifier COLD_MODIFIER = new AttributeModifier(COLD_ID, "Suffocating", -0.34D, 1)
        .setSaved(false);
    /** Height of the shape that lava has for it. */
    private static final double LAVA_FLOOR = 0.5D;

    private int boostTime;
    private int boostLength;

    public EntityStrider(World world) {
        super(world);
        this.setSize(0.9F, 1.7F);
        this.isImmuneToFire = true;
        this.preventEntitySpawning = true;
        this.tasks.addTask(1, new EntityAIPanic(this, 1.65D));
        this.tasks.addTask(2, new EntityAIMate(this, 1));
        this.tasks.addTask(3, new EntityAITempt(this, 1.4D, Item.getItemFromBlock(NetherBlocks.warpedFungus), false));
        this.tasks.addTask(3, new EntityAITempt(this, 1.4D, NetherBlocks.warpedFungusOnAStick, false));
        this.tasks.addTask(5, new EntityAIFollowParent(this, 1));
        this.tasks.addTask(7, new Stroll());
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
        this.tasks.addTask(9, new EntityAILookIdle(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(20);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.175D);
    }

    @Override
    public Vec3 getLeashOffset(float partialTicks) {
        return Vec3.createVectorHelper(0, 0.6D * this.getEyeHeight(), 0.4D * this.width);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_FLAGS, (byte) 0);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    private boolean hasState(int state) {
        return (this.dataWatcher.getWatchableObjectByte(DATA_FLAGS) & state) != 0;
    }

    private void setState(int state, boolean on) {
        byte old = this.dataWatcher.getWatchableObjectByte(DATA_FLAGS);
        this.dataWatcher.updateObject(DATA_FLAGS, (byte) (on ? old | state : old & ~state));
    }

    public boolean isSaddled() {
        return this.hasState(SADDLED);
    }

    public void setSaddled(boolean saddled) {
        this.setState(SADDLED, saddled);
    }

    /** Off the lava it shivers and is slow. */
    public boolean isCold() {
        return this.hasState(COLD);
    }

    private void setCold(boolean cold) {
        if (cold == this.isCold()) return;
        this.setState(COLD, cold);
        IAttributeInstance speed = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        speed.removeModifier(COLD_MODIFIER);
        if (cold) speed.applyModifier(COLD_MODIFIER);
    }

    // Lava

    private static boolean isLava(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial() == Material.lava;
    }

    /** Height of the surface it can stand on, or NaN. */
    private double getLavaFloor(double y) {
        int x = MathHelper.floor_double(this.posX);
        int z = MathHelper.floor_double(this.posZ);
        int blockY = MathHelper.floor_double(y);
        return isLava(this.worldObj, x, blockY, z) && !isLava(this.worldObj, x, blockY + 1, z) ? blockY + LAVA_FLOOR
            : Double.NaN;
    }

    public boolean isOnLava() {
        return !Double.isNaN(this.getLavaFloor(this.boundingBox.minY));
    }

    /** Vanilla would let it swim slowly and splash. */
    @Override
    public boolean handleLavaMovement() {
        return false;
    }

    @Override
    public void moveEntity(double x, double y, double z) {
        double feet = this.boundingBox.minY;
        double floor = this.getLavaFloor(feet + Math.min(y, 0));
        boolean stands = !Double.isNaN(floor) && feet >= floor - 1.0E-3D && feet + y <= floor;
        super.moveEntity(x, stands ? floor - feet : y, z);
        if (stands) {
            this.onGround = true;
            this.isCollidedVertically = true;
            this.fallDistance = 0;
            this.motionY = 0;
        }
    }

    @Override
    public void onLivingUpdate() {
        double floor = this.getLavaFloor(this.boundingBox.minY);
        boolean deep = isLava(
            this.worldObj,
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.boundingBox.minY),
            MathHelper.floor_double(this.posZ)) && !(this.boundingBox.minY >= floor - 1.0E-3D);
        if (deep) {
            this.motionX *= 0.5D;
            this.motionY = this.motionY * 0.5D + 0.13D;
            this.motionZ *= 0.5D;
            this.fallDistance = 0;
        }
        super.onLivingUpdate();
        if (this.worldObj.isRemote) return;
        boolean warmStrider = this.ridingEntity instanceof EntityStrider strider && !strider.isCold();
        int x = MathHelper.floor_double(this.posX);
        int z = MathHelper.floor_double(this.posZ);
        boolean warm = isLava(this.worldObj, x, MathHelper.floor_double(this.boundingBox.minY), z)
            || isLava(this.worldObj, x, MathHelper.floor_double(this.boundingBox.minY - 0.2D), z);
        this.setCold(!warm && !warmStrider);
        if (this.isWet()) this.attackEntityFrom(DamageSource.drown, 1);
    }

    // Riding

    @Override
    public boolean canBeSteered() {
        return this.riddenByEntity instanceof EntityPlayer player && player.getHeldItem() != null
            && player.getHeldItem()
                .getItem() == NetherBlocks.warpedFungusOnAStick;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!this.isSaddled() || !this.canBeSteered()) {
            this.stepHeight = 0.5F;
            super.moveEntityWithHeading(strafe, forward);
            return;
        }
        EntityPlayer rider = (EntityPlayer) this.riddenByEntity;
        this.prevRotationYaw = this.rotationYaw = rider.rotationYaw;
        this.rotationPitch = rider.rotationPitch * 0.5F;
        this.setRotation(this.rotationYaw, this.rotationPitch);
        this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
        this.stepHeight = 1;
        if (this.worldObj.isRemote) return;
        this.setAIMoveSpeed(
            (float) this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .getAttributeValue() * (this.isCold() ? 0.35F : 0.55F) * this.tickBoost());
        super.moveEntityWithHeading(0, 1);
    }

    /** ItemBasedSteering. */
    private float tickBoost() {
        if (this.boostLength > 0 && this.boostTime++ > this.boostLength) this.boostLength = 0;
        return this.boostLength == 0 ? 1
            : 1 + 1.15F * MathHelper.sin((float) this.boostTime / this.boostLength * (float) Math.PI);
    }

    /** False while it runs faster already. */
    public boolean boost() {
        if (this.boostLength > 0) return false;
        this.boostTime = 0;
        this.boostLength = this.rand.nextInt(841) + 140;
        return true;
    }

    @Override
    public double getMountedYOffset() {
        float speed = Math.min(0.25F, this.limbSwingAmount);
        double bob = this.worldObj.isRemote ? 0.12F * MathHelper.cos(this.limbSwing * 1.5F) * 2 * speed : 0;
        return this.height - 0.19D + bob;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        boolean food = this.isBreedingItem(held);
        if (!food && this.isSaddled() && this.riddenByEntity == null && !player.isSneaking()) {
            if (!this.worldObj.isRemote) player.mountEntity(this);
            return true;
        }
        if (super.interact(player)) {
            if (food)
                this.playSound(this.getSound("eat"), 1, 1 + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F);
            return true;
        }
        if (held == null || held.getItem() != Items.saddle || this.isSaddled() || this.isChild()) return false;
        if (this.worldObj.isRemote) return true;
        this.setSaddled(true);
        this.playSound(this.getSound("saddle"), 0.5F, 1);
        if (!player.capabilities.isCreativeMode) --held.stackSize;
        return true;
    }

    // Breeding, spawning

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == Item.getItemFromBlock(NetherBlocks.warpedFungus);
    }

    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        return new EntityStrider(this.worldObj);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        if (this.isChild()) return super.onSpawnWithEgg(data);
        if (this.rand.nextInt(30) == 0) {
            EntityPigZombie rider = new EntityPigZombie(this.worldObj);
            this.addRider(rider);
            rider.setCurrentItemOrArmor(0, new ItemStack(NetherBlocks.warpedFungusOnAStick));
            this.setSaddled(true);
        } else if (this.rand.nextInt(10) == 0) {
            EntityStrider child = new EntityStrider(this.worldObj);
            child.setGrowingAge(-24000);
            this.addRider(child);
        }
        return super.onSpawnWithEgg(data);
    }

    private void addRider(EntityLiving rider) {
        rider.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0);
        rider.onSpawnWithEgg(null);
        this.worldObj.spawnEntityInWorld(rider);
        rider.mountEntity(this);
    }

    /** {@link StriderSpawner} looks for the lava. */
    @Override
    public boolean getCanSpawnHere() {
        return this.worldObj.checkNoEntityCollision(this.boundingBox);
    }

    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        return isLava(this.worldObj, x, y, z) ? 10 : 0;
    }

    /** RandomStrollGoal and StriderGoToLavaGoal: straight on, over lava and flat ground. */
    private final class Stroll extends EntityAIBase {

        private static final int REACH = 10;
        private static final int LAVA_REACH = 8;

        private double x;
        private double z;
        private int left;

        private Stroll() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            EntityStrider strider = EntityStrider.this;
            boolean cold = !strider.isOnLava();
            if (strider.riddenByEntity instanceof EntityPlayer || strider.rand.nextInt(cold ? 20 : 60) != 0)
                return false;
            int reach = cold ? LAVA_REACH : REACH;
            for (int i = 0; i < 10; ++i) {
                int atX = MathHelper.floor_double(strider.posX) + strider.rand.nextInt(reach * 2 + 1) - reach;
                int atY = MathHelper.floor_double(strider.boundingBox.minY);
                int atZ = MathHelper.floor_double(strider.posZ) + strider.rand.nextInt(reach * 2 + 1) - reach;
                boolean lava = isLava(strider.worldObj, atX, atY, atZ) || isLava(strider.worldObj, atX, atY - 1, atZ);
                if (!lava && (!cold || i < 8)) continue;
                this.x = atX + 0.5D;
                this.z = atZ + 0.5D;
                this.left = 100;
                return true;
            }
            return false;
        }

        @Override
        public boolean continueExecuting() {
            double dx = this.x - EntityStrider.this.posX;
            double dz = this.z - EntityStrider.this.posZ;
            return --this.left > 0 && dx * dx + dz * dz > 1 && !EntityStrider.this.isCollidedHorizontally;
        }

        @Override
        public void updateTask() {
            EntityStrider.this.getMoveHelper()
                .setMoveTo(this.x, EntityStrider.this.boundingBox.minY, this.z, 1);
        }
    }

    // Looks, sounds, saving

    @Override
    public AxisAlignedBB getCollisionBox(Entity entity) {
        return null;
    }

    @Override
    public boolean isBurning() {
        return false;
    }

    private String getSound(String event) {
        return "retromcrenewed:entity.strider." + event;
    }

    @Override
    protected String getLivingSound() {
        return this.getSound("ambient");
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
        this.playSound(this.getSound(this.isOnLava() ? "step_lava" : "step"), 1, 1);
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        this.dropItem(Items.string, 2 + this.rand.nextInt(4) + this.rand.nextInt(looting + 1));
        if (this.isSaddled()) this.dropItem(Items.saddle, 1);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Saddle", this.isSaddled());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setSaddled(tag.getBoolean("Saddle"));
    }
}
