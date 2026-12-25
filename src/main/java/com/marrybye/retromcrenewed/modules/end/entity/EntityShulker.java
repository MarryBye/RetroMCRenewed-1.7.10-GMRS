package com.marrybye.retromcrenewed.modules.end.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.modules.end.EndBlocks;
import com.marrybye.retromcrenewed.modules.end.ShulkerShape;

/** Shulker of 26.4: sits on a face of a block, hides in its shell and shoots bullets that lift their victim. */
public class EntityShulker extends EntityGolem implements IMob {

    /** For a shulker without a dye. */
    public static final int NO_COLOR = 16;
    static final int PEEK = 30;
    static final int OPEN = 100;

    private static final int DATA_FACE = 16;
    private static final int DATA_PEEK = 17;
    private static final int DATA_COLOR = 18;
    private static final float PEEK_PER_TICK = 0.05F;
    private static final int COVERED_ARMOR = 20;
    private static final int TELEPORT_TICKS = 6;
    private static final int TELEPORT_ATTEMPTS = 5;
    private static final int TELEPORT_DISTANCE = 8;
    private static final int TELEPORT_PARTICLES = 32;
    private static final float CROWD = 5;

    private final EntityLookHelper look = new ShulkerLook(this);
    private float open;
    private float lastOpen;
    /** Where it was before it teleported, relative to the new place; only on the client. */
    private int fromX;
    private int fromY;
    private int fromZ;
    private int teleportTicks;

    public EntityShulker(World world) {
        super(world);
        this.setSize(1, 1);
        this.isImmuneToFire = true;
        this.experienceValue = 5;
        this.tasks.addTask(1, new EntityAIWatchClosest(this, EntityPlayer.class, 8, 0.02F));
        this.tasks.addTask(4, new ShulkerGoals.Shoot(this));
        this.tasks.addTask(7, new ShulkerGoals.Peek(this));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new ShulkerGoals.FindPlayer(this));
        this.targetTasks.addTask(3, new ShulkerGoals.Defend(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(30);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DATA_FACE, (byte) ForgeDirection.DOWN.ordinal());
        this.dataWatcher.addObject(DATA_PEEK, (byte) 0);
        this.dataWatcher.addObject(DATA_COLOR, (byte) NO_COLOR);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public EntityLookHelper getLookHelper() {
        return this.look;
    }

    /** The face of the block that it sits at. */
    public ForgeDirection getAttachFace() {
        // The first call comes from the constructor of Entity.
        return this.dataWatcher == null ? ForgeDirection.DOWN
            : ForgeDirection.getOrientation(this.dataWatcher.getWatchableObjectByte(DATA_FACE));
    }

    private void setAttachFace(ForgeDirection face) {
        this.dataWatcher.updateObject(DATA_FACE, (byte) face.ordinal());
        this.updateBox();
    }

    /** The wool colour or {@link #NO_COLOR}. */
    public int getColor() {
        return this.dataWatcher.getWatchableObjectByte(DATA_COLOR);
    }

    private void setColor(int color) {
        this.dataWatcher.updateObject(DATA_COLOR, (byte) color);
    }

    private int getPeek() {
        return this.dataWatcher.getWatchableObjectByte(DATA_PEEK);
    }

    void setPeek(int peek) {
        this.playSound(peek == 0 ? sound("close") : sound("open"), 1, 1);
        this.dataWatcher.updateObject(DATA_PEEK, (byte) peek);
    }

    private boolean isClosed() {
        return this.getPeek() == 0;
    }

    /** How far the lid is open, from 0 to 1. */
    public float getOpen(float partialTicks) {
        return this.lastOpen + (this.open - this.lastOpen) * partialTicks;
    }

    private static float getLidHeight(float open) {
        return 0.5F - MathHelper.sin((0.5F + open) * (float) Math.PI) * 0.5F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.worldObj.isRemote && this.ridingEntity == null
            && !this.canStayAt(
                MathHelper.floor_double(this.posX),
                MathHelper.floor_double(this.posY),
                MathHelper.floor_double(this.posZ),
                this.getAttachFace()))
            this.findNewPlace();
        this.lastOpen = this.open;
        float target = this.getPeek() * 0.01F;
        if (this.open != target) {
            float step = MathHelper.clamp_float(target - this.open, -PEEK_PER_TICK, PEEK_PER_TICK);
            this.open = Math.abs(target - this.open) <= PEEK_PER_TICK ? target : this.open + step;
            this.moveLid();
        }
        // The data of the server does not tell when it arrives.
        if (this.worldObj.isRemote) this.updateBox();
        if (this.teleportTicks > 0) this.teleportTicks--;
    }

    private void moveLid() {
        this.updateBox();
        float from = getLidHeight(this.lastOpen);
        float to = getLidHeight(this.open);
        if (to <= from) return;
        ForgeDirection direction = this.getAttachFace()
            .getOpposite();
        AxisAlignedBB path = ShulkerShape.getLidPath(
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY),
            MathHelper.floor_double(this.posZ),
            direction,
            from,
            to);
        ShulkerShape.push(this.worldObj, this, path, direction, to - from);
    }

    private void updateBox() {
        ForgeDirection direction = this.getAttachFace()
            .getOpposite();
        AxisAlignedBB box = ShulkerShape.getBox(0, 0, 0, direction, getLidHeight(this.open));
        this.boundingBox.setBB(box.offset(this.posX - 0.5D, this.posY, this.posZ - 0.5D));
    }

    /** It is always in the middle of a block. */
    @Override
    public void setPosition(double x, double y, double z) {
        if (this.ridingEntity != null) {
            this.posX = x;
            this.posY = y;
            this.posZ = z;
            this.updateBox();
            return;
        }
        int oldX = MathHelper.floor_double(this.posX);
        int oldY = MathHelper.floor_double(this.posY);
        int oldZ = MathHelper.floor_double(this.posZ);
        int newX = MathHelper.floor_double(x);
        int newY = MathHelper.floor_double(y + 0.5D);
        int newZ = MathHelper.floor_double(z);
        this.posX = newX + 0.5D;
        this.posY = newY;
        this.posZ = newZ + 0.5D;
        if (this.ticksExisted > 0 && (oldX != newX || oldY != newY || oldZ != newZ)) {
            if (this.worldObj.isRemote) this.showTeleport(oldX - newX, oldY - newY, oldZ - newZ);
            else this.dataWatcher.updateObject(DATA_PEEK, (byte) 0);
        }
        this.updateBox();
    }

    private void showTeleport(int fromX, int fromY, int fromZ) {
        this.fromX = fromX;
        this.fromY = fromY;
        this.fromZ = fromZ;
        this.teleportTicks = TELEPORT_TICKS;
        this.lastTickPosX = this.prevPosX = this.posX;
        this.lastTickPosY = this.prevPosY = this.posY;
        this.lastTickPosZ = this.prevPosZ = this.posZ;
        for (int i = 0; i < TELEPORT_PARTICLES; i++) {
            double way = this.rand.nextDouble();
            this.worldObj.spawnParticle(
                "portal",
                this.posX + fromX * way + (this.rand.nextDouble() - 0.5D),
                this.posY + fromY * way + this.rand.nextDouble(),
                this.posZ + fromZ * way + (this.rand.nextDouble() - 0.5D),
                (this.rand.nextFloat() - 0.5F) * 0.2F,
                (this.rand.nextFloat() - 0.5F) * 0.2F,
                (this.rand.nextFloat() - 0.5F) * 0.2F);
        }
    }

    /** How much of the way of the last teleport is still ahead; it slides there for some ticks. */
    public float getWayLeft(float partialTicks) {
        float left = Math.max(this.teleportTicks - partialTicks, 0) / TELEPORT_TICKS;
        return left * left;
    }

    public int getFromX() {
        return this.fromX;
    }

    public int getFromY() {
        return this.fromY;
    }

    public int getFromZ() {
        return this.fromZ;
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
        this.setPosition(x, y, z);
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        this.motionX = 0;
        this.motionY = 0;
        this.motionZ = 0;
    }

    /** Only pistons and shulker boxes move it. 26.4 lets pistons shift it, 1.7.10 does not tell them apart. */
    @Override
    public void moveEntity(double x, double y, double z) {
        if (!this.worldObj.isRemote && x * x + y * y + z * z > 0) this.teleportSomewhere();
    }

    @Override
    public void mountEntity(Entity vehicle) {
        this.teleportTicks = 0;
        if (vehicle != null) this.setAttachFace(ForgeDirection.DOWN);
        super.mountEntity(vehicle);
    }

    private boolean canStayAt(int x, int y, int z, ForgeDirection face) {
        int wallX = x + face.offsetX;
        int wallY = y + face.offsetY;
        int wallZ = z + face.offsetZ;
        return this.worldObj.isAirBlock(x, y, z) && this.worldObj.blockExists(wallX, wallY, wallZ)
            && this.worldObj.isSideSolid(wallX, wallY, wallZ, face.getOpposite())
            && ShulkerShape
                .isFree(this.worldObj, this, ShulkerShape.getBox(x, y, z, face.getOpposite(), getLidHeight(1)));
    }

    boolean canStay() {
        return this.canStayAt(
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY),
            MathHelper.floor_double(this.posZ),
            this.getAttachFace());
    }

    private ForgeDirection findFace(int x, int y, int z) {
        for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) if (this.canStayAt(x, y, z, face)) return face;
        return null;
    }

    private void findNewPlace() {
        ForgeDirection face = this.findFace(
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY),
            MathHelper.floor_double(this.posZ));
        if (face != null) this.setAttachFace(face);
        else this.teleportSomewhere();
    }

    private int randomOffset() {
        return this.rand.nextInt(2 * TELEPORT_DISTANCE + 1) - TELEPORT_DISTANCE;
    }

    private boolean teleportSomewhere() {
        if (!this.isEntityAlive()) return false;
        for (int attempt = 0; attempt < TELEPORT_ATTEMPTS; attempt++) {
            int x = MathHelper.floor_double(this.posX) + this.randomOffset();
            int y = MathHelper.floor_double(this.posY) + this.randomOffset();
            int z = MathHelper.floor_double(this.posZ) + this.randomOffset();
            if (y <= 0 || !this.worldObj.blockExists(x, y, z) || !this.worldObj.isAirBlock(x, y, z)) continue;
            ForgeDirection face = this.findFace(x, y, z);
            if (face == null) continue;
            if (this.ridingEntity != null) this.mountEntity(null);
            this.setAttachFace(face);
            this.playSound(sound("teleport"), 1, 1);
            this.setPosition(x + 0.5D, y, z + 0.5D);
            this.setAttackTarget(null);
            return true;
        }
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        Entity missile = source.getSourceOfDamage();
        if (this.isClosed() && missile instanceof EntityArrow) return false;
        if (!super.attackEntityFrom(source, damage)) return false;
        if (this.worldObj.isRemote) return true;
        if (this.getHealth() < this.getMaxHealth() * 0.5D && this.rand.nextInt(4) == 0) this.teleportSomewhere();
        else if (missile instanceof EntityShulkerBullet) this.multiply();
        return true;
    }

    /** Hit by a bullet of another shulker it leaves a new one behind, unless there are many already. */
    private void multiply() {
        double x = this.posX;
        double y = this.posY;
        double z = this.posZ;
        AxisAlignedBB box = this.boundingBox.expand(TELEPORT_DISTANCE, TELEPORT_DISTANCE, TELEPORT_DISTANCE);
        if (this.isClosed() || !this.teleportSomewhere()) return;
        int count = this.worldObj.getEntitiesWithinAABB(EntityShulker.class, box)
            .size();
        if (this.rand.nextFloat() < (count - 1) / CROWD) return;
        EntityShulker other = new EntityShulker(this.worldObj);
        other.setColor(this.getColor());
        other.setPosition(x, y, z);
        this.worldObj.spawnEntityInWorld(other);
    }

    /** Shulkers do not take revenge on each other. */
    @Override
    public void setRevengeTarget(EntityLivingBase attacker) {
        if (!(attacker instanceof EntityShulker)) super.setRevengeTarget(attacker);
    }

    @Override
    public int getTotalArmorValue() {
        return this.isClosed() ? COVERED_ARMOR : 0;
    }

    @Override
    protected void updateAITasks() {
        float yaw = this.rotationYawHead;
        super.updateAITasks();
        // The look helper of 1.7.10, which nobody uses here, has turned the head back.
        this.rotationYawHead = yaw;
        this.look.onUpdateLook();
    }

    /** The shell never turns. */
    @Override
    protected float func_110146_f(float yaw, float distance) {
        this.renderYawOffset = 0;
        this.rotationYaw = 0;
        return distance;
    }

    @Override
    public float getEyeHeight() {
        return 0.5F;
    }

    /** The middle of the box, where 1.7.10 looks for light, can be in the block above. */
    @Override
    public int getBrightnessForRender(float partialTicks) {
        return this.worldObj.getLightBrightnessForSkyBlocks(
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY),
            MathHelper.floor_double(this.posZ),
            0);
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return this.isEntityAlive() ? this.boundingBox : null;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithEntity(Entity entity) {}

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    private static String sound(String event) {
        return "retromcrenewed:entity.shulker." + event;
    }

    @Override
    public void playLivingSound() {
        if (!this.isClosed()) super.playLivingSound();
    }

    @Override
    protected String getLivingSound() {
        return sound("ambient");
    }

    @Override
    protected String getHurtSound() {
        return this.isClosed() ? sound("hurt_closed") : sound("hurt");
    }

    @Override
    protected String getDeathSound() {
        return sound("death");
    }

    @Override
    protected Item getDropItem() {
        return EndBlocks.shulkerShell;
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        if (this.rand.nextFloat() < 0.5F + 0.0625F * looting) this.dropItem(EndBlocks.shulkerShell, 1);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return SpawnEggs.of(this);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte(
            "AttachFace",
            (byte) this.getAttachFace()
                .ordinal());
        tag.setByte("Peek", (byte) this.getPeek());
        tag.setByte("Color", (byte) this.getColor());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setAttachFace(ForgeDirection.getOrientation(tag.getByte("AttachFace")));
        this.dataWatcher.updateObject(DATA_PEEK, tag.getByte("Peek"));
        if (tag.hasKey("Color")) this.setColor(tag.getByte("Color"));
    }
}
