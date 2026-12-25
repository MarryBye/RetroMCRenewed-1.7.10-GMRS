package com.marrybye.retromcrenewed.modules.end.tile;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.modules.end.world.EndGateways;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** TheEndGatewayBlockEntity of 26.4. */
public class TileEntityEndGateway extends TileEntity {

    private static final int SPAWN_TIME = 200;
    private static final int COOLDOWN = 40;
    private static final int ATTENTION_INTERVAL = 2400;
    private static final int COOLDOWN_EVENT = 1;
    private static final double VIEW_DISTANCE = 256;

    private long age;
    private int cooldown;
    private ChunkCoordinates exit;
    private boolean exact;

    public void setExit(ChunkCoordinates exit, boolean exact) {
        this.exit = exit;
        this.exact = exact;
        this.markDirty();
    }

    @Override
    public void updateEntity() {
        boolean spawning = this.isSpawning();
        boolean coolingDown = this.isCoolingDown();
        this.age++;
        if (coolingDown) this.cooldown--;
        else if (!this.worldObj.isRemote && this.age % ATTENTION_INTERVAL == 0) this.startCooldown();
        if (spawning != this.isSpawning() || coolingDown != this.isCoolingDown()) this.markDirty();
    }

    public boolean isSpawning() {
        return this.age < SPAWN_TIME;
    }

    public boolean isCoolingDown() {
        return this.cooldown > 0;
    }

    /** From 0 to 1 while the gateway appears or after somebody went through. */
    public float getBeamProgress(float partialTicks) {
        return this.isSpawning() ? MathHelper.clamp_float((this.age + partialTicks) / SPAWN_TIME, 0, 1)
            : 1 - MathHelper.clamp_float((this.cooldown - partialTicks) / COOLDOWN, 0, 1);
    }

    private void startCooldown() {
        this.cooldown = COOLDOWN;
        this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), COOLDOWN_EVENT, 0);
        this.markDirty();
    }

    @Override
    public boolean receiveClientEvent(int id, int value) {
        if (id != COOLDOWN_EVENT) return super.receiveClientEvent(id, value);
        this.cooldown = COOLDOWN;
        return true;
    }

    public void teleport(Entity entity) {
        if (this.isCoolingDown() || entity.ridingEntity != null || entity.riddenByEntity != null) return;
        this.startCooldown();
        if (this.exit == null) {
            if (this.worldObj.provider.dimensionId != 1) return;
            this.exit = EndGateways.createExit(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
            this.markDirty();
        }
        ChunkCoordinates to = this.exact ? this.exit : EndGateways.findLanding(this.worldObj, this.exit);
        // The gateway at the other end must not send everybody back at once.
        if (this.worldObj
            .getTileEntity(this.exit.posX, this.exit.posY, this.exit.posZ) instanceof TileEntityEndGateway other)
            other.startCooldown();
        double x = to.posX + 0.5D;
        double z = to.posZ + 0.5D;
        if (entity instanceof EntityPlayerMP player) player.setPositionAndUpdate(x, to.posY, z);
        else entity.setLocationAndAngles(x, to.posY + entity.yOffset, z, entity.rotationYaw, entity.rotationPitch);
        entity.motionX = entity.motionY = entity.motionZ = 0;
        entity.fallDistance = 0;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.age = tag.getLong("Age");
        this.exact = tag.getBoolean("ExactTeleport");
        int[] place = tag.getIntArray("exit_portal");
        this.exit = place.length == 3 ? new ChunkCoordinates(place[0], place[1], place[2]) : null;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setLong("Age", this.age);
        if (this.exact) tag.setBoolean("ExactTeleport", true);
        if (this.exit != null)
            tag.setIntArray("exit_portal", new int[] { this.exit.posX, this.exit.posY, this.exit.posZ });
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return VIEW_DISTANCE * VIEW_DISTANCE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return INFINITE_EXTENT_AABB;
    }
}
