package com.marrybye.retromcrenewed.modules.boats.entity;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** The place of the second passenger, because an entity of 1.7.10 has only one rider. Nobody sees it. */
public class EntityBoatSeat extends Entity {

    private static final int DATA_BOAT = 10;
    /** How long it looks for its boat after the world was loaded. */
    private static final int SEARCH_TICKS = 40;

    private UUID boatId;
    private long lastTick;

    public EntityBoatSeat(World world) {
        super(world);
        this.setSize(0.1F, 0.1F);
        this.noClip = true;
    }

    EntityBoatSeat(EntityModernBoat boat) {
        this(boat.worldObj);
        this.dataWatcher.updateObject(DATA_BOAT, boat.getEntityId());
        this.boatId = boat.getUniqueID();
        this.setPosition(boat.posX, boat.posY, boat.posZ);
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(DATA_BOAT, 0);
    }

    public EntityModernBoat getBoat() {
        Entity entity = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(DATA_BOAT));
        return entity instanceof EntityModernBoat boat && !boat.isDead ? boat : null;
    }

    @Override
    public void onUpdate() {
        this.onEntityUpdate();
        this.lastTick = this.worldObj.getTotalWorldTime();
        EntityModernBoat boat = this.getBoat();
        if (boat == null && !this.worldObj.isRemote) boat = this.findBoat();
        if (boat != null) {
            boat.setSeat(this);
            this.setPosition(boat.posX, boat.posY, boat.posZ);
            this.rotationYaw = boat.rotationYaw;
        }
        if (!this.worldObj.isRemote && this.ticksExisted > 1
            && (this.riddenByEntity == null || boat == null && this.ticksExisted > SEARCH_TICKS)) this.setDead();
    }

    private EntityModernBoat findBoat() {
        for (Object object : this.worldObj
            .getEntitiesWithinAABB(EntityModernBoat.class, this.boundingBox.expand(4, 4, 4))) {
            EntityModernBoat boat = (EntityModernBoat) object;
            if (!boat.getUniqueID()
                .equals(this.boatId)) continue;
            this.dataWatcher.updateObject(DATA_BOAT, boat.getEntityId());
            return boat;
        }
        return null;
    }

    /** The boat has moved. If the seat had its turn in this tick already, its rider would be a tick behind. */
    void follow() {
        if (this.lastTick == this.worldObj.getTotalWorldTime()) this.updateRiderPosition();
    }

    @Override
    public void updateRiderPosition() {
        EntityModernBoat boat = this.getBoat();
        if (this.riddenByEntity == null) return;
        if (boat == null) super.updateRiderPosition();
        else boat.placePassenger(this.riddenByEntity, true);
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int ticks) {
        if (this.getBoat() == null) super.setPositionAndRotation2(x, y, z, yaw, pitch, ticks);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.boatId = new UUID(tag.getLong("BoatMost"), tag.getLong("BoatLeast"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (this.boatId == null) return;
        tag.setLong("BoatMost", this.boatId.getMostSignificantBits());
        tag.setLong("BoatLeast", this.boatId.getLeastSignificantBits());
    }
}
