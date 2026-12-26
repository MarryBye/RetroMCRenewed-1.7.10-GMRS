package com.marrybye.retromcrenewed.modules.building.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** Cushion of 26.4: a seat that lies on a block and falls when the block is gone. */
public class EntityCushion extends Entity {

    private static final int DATA_COLOR = 10;
    private static final int CHECK_INTERVAL = 100;
    /** How near the block below has to be. */
    private static final double GAP = 1 / 64D;
    /** The seat is 0.25 high, players sink 0.6 into it in 26.4 and 0.5 here. */
    private static final double SEAT = 0.15D;
    private static final String SOUND = RetroMCRenewed.MODID + ":entity.cushion.";

    private boolean wasTaken;

    public EntityCushion(World world) {
        super(world);
        this.setSize(1, 0.25F);
        this.yOffset = 0;
    }

    public EntityCushion(World world, double x, double y, double z, float yaw, int color) {
        this(world);
        this.setLocationAndAngles(x, y, z, MathHelper.floor_float(yaw / 90 + 0.5F) * 90 % 360, 0);
        this.dataWatcher.updateObject(DATA_COLOR, (byte) color);
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(DATA_COLOR, (byte) 0);
    }

    public int getColor() {
        return this.dataWatcher.getWatchableObjectByte(DATA_COLOR) & 15;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public void addVelocity(double x, double y, double z) {}

    @Override
    public double getMountedYOffset() {
        return SEAT;
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.worldObj.isRemote || this.isDead) return;
        if (this.riddenByEntity != null && this.riddenByEntity.ridingEntity != this) this.riddenByEntity = null;
        boolean taken = this.riddenByEntity != null;
        if (this.wasTaken && !taken) this.play("get_up");
        this.wasTaken = taken;
        if (this.ticksExisted++ % CHECK_INTERVAL != CHECK_INTERVAL - 1) return;
        if (!canStay(this.worldObj, this.posX, this.posY, this.posZ)
            || this.worldObj.isMaterialInBB(this.boundingBox.contract(0.001D, 0.001D, 0.001D), Material.fire))
            this.destroy(null);
    }

    /** Something is below it, and it is not inside a block. */
    public static boolean canStay(World world, double x, double y, double z) {
        int blockX = MathHelper.floor_double(x);
        int blockZ = MathHelper.floor_double(z);
        int below = MathHelper.floor_double(y - GAP);
        Block ground = world.getBlock(blockX, below, blockZ);
        if (ground.getMaterial() == Material.air || ground.getMaterial()
            .isLiquid()) return false;
        ground.setBlockBoundsBasedOnState(world, blockX, below, blockZ);
        return below + ground.getBlockBoundsMaxY() >= y - GAP
            && !world.getBlock(blockX, MathHelper.floor_double(y + GAP), blockZ)
                .isNormalCube();
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (player.isSneaking() || this.riddenByEntity != null) return false;
        if (!this.worldObj.isRemote) {
            player.mountEntity(this);
            this.play("sit");
        }
        return true;
    }

    private void play(String sound) {
        this.playSound(SOUND + sound, 1, 1);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.isDead || this.isEntityInvulnerable()) return false;
        EntityPlayer player = source.getEntity() instanceof EntityPlayer attacker ? attacker : null;
        if (player != null && !player.capabilities.allowEdit) return false;
        if (!this.worldObj.isRemote) this.destroy(player);
        return true;
    }

    @Override
    public void onStruckByLightning(EntityLightningBolt lightning) {
        if (!this.isDead) this.destroy(null);
    }

    private void destroy(EntityPlayer player) {
        this.setDead();
        this.play("break");
        ((WorldServer) this.worldObj).func_147487_a(
            "blockcrack_" + Block.getIdFromBlock(Blocks.wool) + "_" + this.getColor(),
            this.posX,
            this.posY + this.height * 2 / 3,
            this.posZ,
            10,
            this.width / 4,
            this.height / 4,
            this.width / 4,
            0.05D);
        if (player != null && player.capabilities.isCreativeMode || !this.worldObj.getGameRules()
            .getGameRuleBooleanValue("doMobLoot")) return;
        EntityItem item = this.entityDropItem(this.toStack(), 0);
        if (item != null) item.delayBeforeCanPickup = 10;
    }

    private ItemStack toStack() {
        return ModernBlocks.getStack(ModernBlocks.COLORS[this.getColor()] + "_cushion", 1);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return this.toStack();
    }

    @Override
    public AxisAlignedBB getCollisionBox(Entity entity) {
        return null;
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int ticks) {
        // Otherwise the client moves it out of the block below.
        this.setPosition(x, y, z);
        this.setRotation(yaw, pitch);
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setByte("Color", (byte) this.getColor());
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.dataWatcher.updateObject(DATA_COLOR, tag.getByte("Color"));
    }
}
