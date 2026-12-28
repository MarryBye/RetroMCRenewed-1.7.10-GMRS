package com.marrybye.retromcrenewed.modules.pale.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;
import com.marrybye.retromcrenewed.modules.pale.block.BlockCreakingHeart;
import com.marrybye.retromcrenewed.modules.pale.block.TileEntityCreakingHeart;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The creaking of 26.4: it only moves while nobody looks, and cannot be hurt while its heart beats. */
public class EntityCreaking extends EntityMob {

    private static final int FLAGS = 16;
    private static final int CAN_MOVE = 1;
    private static final int ACTIVE = 2;
    private static final int TEARING_DOWN = 4;
    private static final int HAS_HEART = 8;

    private static final byte ATTACK_STATUS = 4;
    private static final byte INVULNERABLE_STATUS = 66;
    private static final int ATTACK_ANIMATION = 15;
    private static final int INVULNERABLE_ANIMATION = 8;
    private static final int ATTACK_INTERVAL = 40;
    private static final int TWITCH_TICKS = 45;
    private static final int MAX_STUCK = 4;
    private static final double RANGE = 32;
    private static final double ACTIVATION_RANGE_SQ = 144;
    private static final double IDLE_SPEED = 0.3D;
    private static final int MAX_GLASS = 16;

    private ChunkCoordinates heart;
    private int attackTicks;
    private int invulnerableTicks;
    private int attackCooldown;
    private int stuck;
    private int tearingTicks;
    private int nextFlicker;
    private boolean eyesFlicker;

    public EntityCreaking(World world) {
        super(world);
        this.setSize(0.9F, 2.7F);
        this.stepHeight = 1.0625F;
        this.experienceValue = 0;
        this.getNavigator()
            .setCanSwim(true);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1, false));
        this.tasks.addTask(2, new EntityAIWander(this, IDLE_SPEED));
        this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
        this.tasks.addTask(3, new EntityAILookIdle(this));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(FLAGS, (byte) CAN_MOVE);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(1);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.4D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(3);
        this.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(RANGE);
    }

    private boolean getState(int flag) {
        return (this.dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
    }

    private void setState(int flag, boolean value) {
        int flags = this.dataWatcher.getWatchableObjectByte(FLAGS);
        this.dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
    }

    /** Whether nobody looks. */
    public boolean canMove() {
        return this.getState(CAN_MOVE);
    }

    public boolean isActive() {
        return this.getState(ACTIVE);
    }

    public boolean isTearingDown() {
        return this.getState(TEARING_DOWN);
    }

    private boolean hasHeart() {
        return this.getState(HAS_HEART);
    }

    public void setHeart(int x, int y, int z) {
        this.heart = new ChunkCoordinates(x, y, z);
        this.isImmuneToFire = true;
        this.setState(HAS_HEART, true);
        this.setHomeArea(x, y, z, (int) RANGE);
    }

    private TileEntityCreakingHeart getHeart() {
        return this.heart != null && this.worldObj
            .getTileEntity(this.heart.posX, this.heart.posY, this.heart.posZ) instanceof TileEntityCreakingHeart tile
            && tile.isProtector(this) ? tile : null;
    }

    /** Dead, or not in the world while its chunk is not loaded. */
    public boolean isGone() {
        return this.isDead || !this.worldObj.loadedEntityList.contains(this);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    /** While somebody looks, not even its head turns. */
    @Override
    protected boolean isMovementBlocked() {
        return super.isMovementBlocked() || !this.canMove();
    }

    @Override
    protected float func_110146_f(float yaw, float distance) {
        return this.canMove() ? super.func_110146_f(yaw, distance) : distance;
    }

    @Override
    public void onUpdate() {
        if (!this.worldObj.isRemote && this.heart != null
            && !this.isTearingDown()
            && this.worldObj.blockExists(this.heart.posX, this.heart.posY, this.heart.posZ)
            && this.getHeart() == null) this.setHealth(0);
        super.onUpdate();
        if (this.worldObj.isRemote && this.tearingTicks > this.nextFlicker) {
            // The eyes are out for longer and longer.
            int from = this.eyesFlicker ? 2 : this.tearingTicks / 4;
            int to = this.eyesFlicker ? 8 : this.tearingTicks / 2;
            this.nextFlicker = this.tearingTicks + from + this.rand.nextInt(to - from + 1);
            this.eyesFlicker = !this.eyesFlicker;
        }
    }

    @Override
    public void onLivingUpdate() {
        if (this.invulnerableTicks > 0) this.invulnerableTicks--;
        if (this.attackTicks > 0) this.attackTicks--;
        if (this.attackCooldown > 0) this.attackCooldown--;
        if (!this.worldObj.isRemote && this.isEntityAlive()) {
            boolean canMoveNow = this.checkCanMove();
            if (canMoveNow != this.canMove()) {
                if (!canMoveNow) this.stop();
                this.makeSound(canMoveNow ? "unfreeze" : "freeze");
                this.setState(CAN_MOVE, canMoveNow);
            }
            this.updateTarget();
        }
        super.onLivingUpdate();
    }

    private void stop() {
        this.getNavigator()
            .clearPathEntity();
        this.setAIMoveSpeed(0);
        this.moveForward = 0;
        this.moveStrafing = 0;
        this.motionX = this.motionY = this.motionZ = 0;
    }

    private boolean isTarget(EntityPlayer player) {
        return player.isEntityAlive() && !player.capabilities.disableDamage && !GameModes.isSpectator(player);
    }

    private boolean checkCanMove() {
        boolean active = this.isActive();
        boolean hasTarget = false;
        for (Object entity : this.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) entity;
            double distance = player.getDistanceSqToEntity(this);
            if (distance > RANGE * RANGE || !this.isTarget(player)) continue;
            hasTarget = true;
            if (active && isDisguised(player) || !this.isSeenBy(player)) continue;
            if (active) return false;
            if (distance < ACTIVATION_RANGE_SQ) {
                this.setAttackTarget(player);
                this.makeSound("activate");
                this.setState(ACTIVE, true);
                return false;
            }
        }
        if (!hasTarget && active) {
            this.setAttackTarget(null);
            this.makeSound("deactivate");
            this.setState(ACTIVE, false);
        }
        return true;
    }

    /** A pumpkin on the head. */
    private static boolean isDisguised(EntityPlayer player) {
        ItemStack helmet = player.inventory.armorItemInSlot(3);
        return helmet != null && helmet.getItem() == Item.getItemFromBlock(Blocks.pumpkin);
    }

    /** LivingEntity.isLookingAtMe for the eyes, the feet and the middle between them. */
    private boolean isSeenBy(EntityPlayer player) {
        Vec3 look = player.getLook(1);
        double feet = this.boundingBox.minY;
        double eyes = feet + this.getEyeHeight();
        for (double y : new double[] { eyes, feet + 0.5D, (eyes + feet) / 2 }) {
            Vec3 from = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
            Vec3 way = Vec3.createVectorHelper(this.posX - from.xCoord, y - from.yCoord, this.posZ - from.zCoord);
            if (look.dotProduct(way.normalize()) > 0.5D && this.isFree(from, way)) return true;
        }
        return false;
    }

    /** Glass does not hide it. */
    private boolean isFree(Vec3 from, Vec3 way) {
        Vec3 to = from.addVector(way.xCoord, way.yCoord, way.zCoord);
        Vec3 step = way.normalize();
        for (int i = 0; i < MAX_GLASS; i++) {
            MovingObjectPosition hit = this.worldObj
                .func_147447_a(from.addVector(0, 0, 0), to.addVector(0, 0, 0), false, true, false);
            if (hit == null) return true;
            Block block = this.worldObj.getBlock(hit.blockX, hit.blockY, hit.blockZ);
            if (block.getMaterial() != Material.glass) return false;
            from = hit.hitVec.addVector(step.xCoord * 0.05D, step.yCoord * 0.05D, step.zCoord * 0.05D);
            if (from.distanceTo(to) < 0.1D) return true;
        }
        return false;
    }

    /** While it is active it follows the nearest player it can see. */
    private void updateTarget() {
        if (!this.isActive()) return;
        if (this.getAttackTarget() instanceof EntityPlayer player && this.isTarget(player)
            && player.getDistanceSqToEntity(this) <= RANGE * RANGE
            && this.canEntityBeSeen(player)) return;
        EntityPlayer nearest = null;
        for (Object entity : this.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) entity;
            double distance = player.getDistanceSqToEntity(this);
            if (distance <= RANGE * RANGE && this.isTarget(player)
                && (nearest == null || distance < nearest.getDistanceSqToEntity(this))
                && this.canEntityBeSeen(player)) nearest = player;
        }
        this.setAttackTarget(nearest);
    }

    /** Asked now and then: somebody who stands in it could not get out. */
    public boolean isPlayerStuck() {
        for (Object entity : this.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) entity;
            if (!GameModes.isSpectator(player) && this.boundingBox
                .isVecInside(Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ)))
                return ++this.stuck > MAX_STUCK;
        }
        this.stuck = 0;
        return false;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (this.attackCooldown > 0 || !(target instanceof EntityLivingBase)) return false;
        this.attackCooldown = ATTACK_INTERVAL;
        this.attackTicks = ATTACK_ANIMATION;
        this.worldObj.setEntityState(this, ATTACK_STATUS);
        return super.attackEntityAsMob(target);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.heart == null || source.canHarmInCreative()) return super.attackEntityFrom(source, amount);
        if (this.worldObj.isRemote || this.isEntityInvulnerable()
            || this.invulnerableTicks > 0
            || !this.isEntityAlive()) return false;
        Entity direct = source.getSourceOfDamage();
        boolean isPlayer = source.getEntity() instanceof EntityPlayer;
        if (!isPlayer && !(direct instanceof EntityLivingBase)
            && !(direct instanceof IProjectile)
            && !(direct instanceof EntityFireball)) return false;
        this.invulnerableTicks = INVULNERABLE_ANIMATION;
        this.worldObj.setEntityState(this, INVULNERABLE_STATUS);
        TileEntityCreakingHeart tile = this.getHeart();
        if (isPlayer && tile != null) tile.onCreakingHurt();
        return true;
    }

    /** Somebody broke the heart. */
    public void dieWithHeart(DamageSource source) {
        this.onDeath(source);
        this.makeSound("twitch");
        this.setState(TEARING_DOWN, true);
        this.setHealth(0);
    }

    @Override
    protected void onDeathUpdate() {
        if (!this.hasHeart() || !this.isTearingDown()) {
            super.onDeathUpdate();
            return;
        }
        // Not deathTime, which would let it fall over and turn red.
        if (++this.tearingTicks > TWITCH_TICKS && !this.worldObj.isRemote) this.tearDown();
    }

    /** Falls apart into splinters. */
    public void tearDown() {
        if (this.worldObj instanceof WorldServer server) {
            this.showSplinters(server, PaleBlocks.log, 2, 100);
            this.showSplinters(server, PaleBlocks.creakingHeart, BlockCreakingHeart.AWAKE, 10);
        }
        this.makeSound("death");
        this.setDead();
    }

    private void showSplinters(WorldServer server, Block block, int meta, int count) {
        server.func_147487_a(
            "blockcrack_" + Block.getIdFromBlock(block) + "_" + meta,
            this.posX,
            this.boundingBox.minY + this.height / 2,
            this.posZ,
            count,
            this.width * 0.3D,
            this.height * 0.3D,
            this.width * 0.3D,
            0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte status) {
        if (status == ATTACK_STATUS) {
            this.attackTicks = ATTACK_ANIMATION;
            this.playHere("attack");
        } else if (status == INVULNERABLE_STATUS) {
            this.invulnerableTicks = INVULNERABLE_ANIMATION;
            this.playHere("sway");
        } else super.handleHealthUpdate(status);
    }

    @SideOnly(Side.CLIENT)
    private void playHere(String event) {
        this.worldObj.playSound(this.posX, this.posY, this.posZ, getSound(event), 1, this.getSoundPitch(), false);
    }

    /** Seconds since the last attack began, or -1. */
    @SideOnly(Side.CLIENT)
    public float getAttackTime(float partialTicks) {
        return this.attackTicks <= 0 ? -1 : (ATTACK_ANIMATION - this.attackTicks + partialTicks) / 20;
    }

    @SideOnly(Side.CLIENT)
    public float getInvulnerableTime(float partialTicks) {
        return this.invulnerableTicks <= 0 ? -1 : (INVULNERABLE_ANIMATION - this.invulnerableTicks + partialTicks) / 20;
    }

    @SideOnly(Side.CLIENT)
    public float getTearingTime(float partialTicks) {
        return this.isTearingDown() ? (this.tearingTicks + partialTicks) / 20 : -1;
    }

    public boolean hasGlowingEyes() {
        return this.isTearingDown() ? this.eyesFlicker : this.isActive();
    }

    private static String getSound(String event) {
        return RetroMCRenewed.MODID + ":entity.creaking." + event;
    }

    public void makeSound(String event) {
        this.playSound(getSound(event), this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    protected String getLivingSound() {
        return this.isActive() ? null : getSound("ambient");
    }

    @Override
    protected String getHurtSound() {
        return this.hasHeart() ? getSound("sway") : super.getHurtSound();
    }

    @Override
    protected String getDeathSound() {
        return getSound("death");
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        this.playSound(getSound("step"), 0.15F, 1);
    }

    @Override
    public float getEyeHeight() {
        return 2.3F;
    }

    @Override
    public boolean canBePushed() {
        return super.canBePushed() && this.canMove();
    }

    @Override
    public void addVelocity(double x, double y, double z) {
        if (this.canMove()) super.addVelocity(x, y, z);
    }

    @Override
    public void knockBack(Entity from, float strength, double x, double z) {
        if (this.canMove()) super.knockBack(from, strength, x, z);
    }

    @Override
    public void travelToDimension(int dimension) {
        if (this.heart == null) super.travelToDimension(dimension);
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.heart != null)
            tag.setIntArray("home_pos", new int[] { this.heart.posX, this.heart.posY, this.heart.posZ });
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        int[] home = tag.getIntArray("home_pos");
        if (home.length == 3) this.setHeart(home[0], home[1], home[2]);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }
}
