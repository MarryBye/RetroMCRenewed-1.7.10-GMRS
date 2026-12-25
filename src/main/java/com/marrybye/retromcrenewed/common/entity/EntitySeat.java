package com.marrybye.retromcrenewed.common.entity;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Another place of an {@link ISeatVehicle}. It is saved as a seat of a boat, which it was at first. */
public class EntitySeat extends Entity {

    private static final int DATA_VEHICLE = 10;
    private static final int DATA_INDEX = 11;
    /** How long it looks for its vehicle after the world was loaded. */
    private static final int SEARCH_TICKS = 40;

    private UUID vehicleId;
    private long lastTick;

    public EntitySeat(World world) {
        super(world);
        this.setSize(0.1F, 0.1F);
        this.noClip = true;
    }

    /** @param index from 1 */
    public EntitySeat(Entity vehicle, int index) {
        this(vehicle.worldObj);
        this.dataWatcher.updateObject(DATA_VEHICLE, vehicle.getEntityId());
        this.dataWatcher.updateObject(DATA_INDEX, (byte) index);
        this.vehicleId = vehicle.getUniqueID();
        this.setPosition(vehicle.posX, vehicle.posY, vehicle.posZ);
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(DATA_VEHICLE, 0);
        this.dataWatcher.addObject(DATA_INDEX, (byte) 1);
    }

    public int getIndex() {
        return this.dataWatcher.getWatchableObjectByte(DATA_INDEX);
    }

    /** An {@link ISeatVehicle}, or null. */
    public Entity getVehicle() {
        Entity entity = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(DATA_VEHICLE));
        return entity instanceof ISeatVehicle && !entity.isDead ? entity : null;
    }

    @Override
    public void onUpdate() {
        this.onEntityUpdate();
        this.lastTick = this.worldObj.getTotalWorldTime();
        Entity vehicle = this.getVehicle();
        if (vehicle == null && !this.worldObj.isRemote) vehicle = this.findVehicle();
        if (vehicle != null) {
            ((ISeatVehicle) vehicle).setSeat(this);
            this.setPosition(vehicle.posX, vehicle.posY, vehicle.posZ);
            this.rotationYaw = vehicle.rotationYaw;
        }
        if (!this.worldObj.isRemote && this.ticksExisted > 1
            && (this.riddenByEntity == null || vehicle == null && this.ticksExisted > SEARCH_TICKS)) this.setDead();
    }

    private Entity findVehicle() {
        for (Object object : this.worldObj
            .getEntitiesWithinAABB(ISeatVehicle.class, this.boundingBox.expand(4, 4, 4))) {
            Entity vehicle = (Entity) object;
            if (!vehicle.getUniqueID()
                .equals(this.vehicleId)) continue;
            this.dataWatcher.updateObject(DATA_VEHICLE, vehicle.getEntityId());
            return vehicle;
        }
        return null;
    }

    /** The vehicle has moved. If the seat had its turn in this tick already, its rider would be a tick behind. */
    public void follow() {
        if (this.lastTick == this.worldObj.getTotalWorldTime()) this.updateRiderPosition();
    }

    @Override
    public void updateRiderPosition() {
        if (this.riddenByEntity == null) return;
        Entity vehicle = this.getVehicle();
        if (vehicle == null) super.updateRiderPosition();
        else((ISeatVehicle) vehicle).placePassenger(this.riddenByEntity, this.getIndex());
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int ticks) {
        if (this.getVehicle() == null) super.setPositionAndRotation2(x, y, z, yaw, pitch, ticks);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.vehicleId = new UUID(tag.getLong("BoatMost"), tag.getLong("BoatLeast"));
        if (tag.hasKey("Seat")) this.dataWatcher.updateObject(DATA_INDEX, tag.getByte("Seat"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (this.vehicleId == null) return;
        tag.setLong("BoatMost", this.vehicleId.getMostSignificantBits());
        tag.setLong("BoatLeast", this.vehicleId.getLeastSignificantBits());
        tag.setByte("Seat", (byte) this.getIndex());
    }
}
