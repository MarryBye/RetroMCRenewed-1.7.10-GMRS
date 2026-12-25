package com.marrybye.retromcrenewed.common.leash;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;

/**
 * Leashable of 26.4: a leash is a spring that pulls from 6 blocks on and breaks at 12. Everything that can be leashed
 * can
 * hold others. Mobs keep the leash of 1.7.10 and only behave differently, so other mods see it as usual.
 */
public final class Leashes {

    public static final String TIED = "retromcrenewed:item.lead.tied";
    public static final String UNTIED = "retromcrenewed:item.lead.untied";
    private static final String BREAK = "retromcrenewed:item.lead.break";

    /** So long a leash waits for its holder to be loaded. */
    public static final int RESTORE_TICKS = 100;

    private static final double SEARCH_RANGE = 16;
    private static final double TORSION = 10;
    private static final double STIFFNESS = 0.11D;
    private static final double SAME_DIRECTION = 0.3D;
    private static final double WANTED_DISTANCE = 2;
    private static final int PATH_TICKS = 5;

    private static final FourLeashes CORNERS = new FourLeashes(0, 0.5D, 0.5D, 0.5D);
    private static final FourLeashes HORSE = new FourLeashes(0.04D, 0.52D, 0.23D, 0.87D);
    private static final FourLeashes DONKEY = new FourLeashes(0.04D, 0.41D, 0.18D, 0.73D);

    /** What changes from tick to tick, only on the server. */
    private static final class Swing {

        Entity holder;
        double momentum;
        double x;
        double y;
        double z;
    }

    private static final Map<Entity, Swing> SWINGS = new WeakHashMap<>();

    private static boolean isEnabled = true;

    private Leashes() {}

    /** Otherwise the leashes of mobs are those of 1.7.10. */
    public static void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }

    public static boolean isEnabled() {
        return isEnabled;
    }

    // Who holds whom

    public static Entity getHolder(Entity entity) {
        if (entity instanceof EntityLiving living) return living.getLeashedToEntity();
        return entity instanceof ILeashed leashed ? leashed.getLeash().holder : null;
    }

    public static boolean canBeLeashed(Entity entity) {
        if (entity instanceof ILeashable leashable) return leashable.canBeLeashed();
        // The method of 1.7.10 also says no while there is a leash already.
        return entity instanceof EntityLiving living && !(entity instanceof EntityWaterMob)
            && (living.getLeashed() || living.allowLeashing());
    }

    public static boolean canAttach(Entity entity, Entity holder) {
        return entity != holder && canBeLeashed(entity) && getDistance(entity, holder) <= getSnapDistance(entity);
    }

    public static void attach(Entity entity, Entity holder) {
        if (entity instanceof EntityLiving living) living.setLeashedToEntity(holder, true);
        else if (entity instanceof ILeashed leashed) {
            onReleased(entity, leashed.getLeash().holder, holder);
            leashed.getLeash().holder = holder;
            send(entity, holder);
        }
        if (entity.ridingEntity != null) entity.mountEntity(null);
    }

    public static void detach(Entity entity, boolean drops) {
        if (entity instanceof EntityLiving living) living.clearLeashed(true, drops);
        else if (entity instanceof ILeashed leashed && leashed.getLeash().holder != null) {
            onReleased(entity, leashed.getLeash().holder, null);
            leashed.getLeash().holder = null;
            if (drops) entity.func_145778_a(Items.lead, 1, 0);
            send(entity, null);
        }
    }

    /** The client learned who holds something that is no mob. */
    public static void setClientHolder(ILeashed leashed, Entity holder) {
        leashed.getLeash().holder = holder;
    }

    private static void send(Entity entity, Entity holder) {
        if (entity.worldObj instanceof WorldServer world) world.getEntityTracker()
            .func_151247_a(entity, new S1BPacketEntityAttach(1, entity, holder));
    }

    /** A knot without leashes disappears. */
    public static void onReleased(Entity entity, Entity oldHolder, Entity newHolder) {
        if (!isEnabled || !(oldHolder instanceof EntityLeashKnot)
            || oldHolder == newHolder
            || oldHolder.worldObj.isRemote) return;
        for (Entity other : findLeashedTo(oldHolder, oldHolder)) if (other != entity) return;
        oldHolder.setDead();
    }

    /** Everything near a place that this one holds. */
    public static List<Entity> findLeashedTo(Entity holder, Entity place) {
        return findLeashedTo(holder, place.posX, place.posY, place.posZ);
    }

    public static List<Entity> findLeashedTo(Entity holder, double x, double y, double z) {
        List<Entity> found = new ArrayList<>();
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y, z, x, y, z)
            .expand(SEARCH_RANGE, SEARCH_RANGE, SEARCH_RANGE);
        for (Object entity : holder.worldObj.getEntitiesWithinAABB(Entity.class, box))
            if (getHolder((Entity) entity) == holder) found.add((Entity) entity);
        return found;
    }

    /** Moves the leashes that one holds to another. */
    public static boolean moveAll(List<Entity> leashed, Entity holder) {
        boolean isMoved = false;
        for (Entity entity : leashed) {
            if (!canAttach(entity, holder)) continue;
            attach(entity, holder);
            isMoved = true;
        }
        return isMoved;
    }

    public static boolean isLiving(Entity entity) {
        return entity.isEntityAlive();
    }

    // Saving

    static NBTTagCompound write(Entity holder) {
        NBTTagCompound tag = new NBTTagCompound();
        if (holder instanceof EntityHanging knot) {
            tag.setInteger("X", knot.field_146063_b);
            tag.setInteger("Y", knot.field_146064_c);
            tag.setInteger("Z", knot.field_146062_d);
        } else {
            tag.setLong(
                "UUIDMost",
                holder.getUniqueID()
                    .getMostSignificantBits());
            tag.setLong(
                "UUIDLeast",
                holder.getUniqueID()
                    .getLeastSignificantBits());
        }
        return tag;
    }

    /** What the game of 1.7.10 has saved about the leash of a mob, or cannot save. */
    public static NBTTagCompound complete(EntityLiving mob, NBTTagCompound waiting) {
        Entity holder = mob.getLeashedToEntity();
        return holder == null ? waiting : write(holder);
    }

    /** The holder from a saved leash, or null if it is not there yet. */
    public static Entity find(Entity entity, NBTTagCompound saved) {
        if (saved.hasKey("UUIDMost", 4)) {
            UUID id = new UUID(saved.getLong("UUIDMost"), saved.getLong("UUIDLeast"));
            AxisAlignedBB box = entity.boundingBox.expand(SEARCH_RANGE, SEARCH_RANGE, SEARCH_RANGE);
            for (Object near : entity.worldObj.getEntitiesWithinAABB(Entity.class, box))
                if (((Entity) near).getUniqueID()
                    .equals(id)) return (Entity) near;
            return null;
        }
        if (!saved.hasKey("X", 99)) return null;
        int x = saved.getInteger("X");
        int y = saved.getInteger("Y");
        int z = saved.getInteger("Z");
        EntityLeashKnot knot = EntityLeashKnot.getKnotForBlock(entity.worldObj, x, y, z);
        return knot == null ? EntityLeashKnot.func_110129_a(entity.worldObj, x, y, z) : knot;
    }

    // Movement

    private static double getElasticDistance(Entity entity) {
        return entity instanceof ILeashable leashable ? leashable.getElasticDistance() : 6;
    }

    private static double getSnapDistance(Entity entity) {
        return entity instanceof ILeashable leashable ? leashable.getSnapDistance() : 12;
    }

    private static double getDistance(Entity first, Entity second) {
        double x = first.posX - second.posX;
        double y = first.boundingBox.minY + first.height / 2 - second.boundingBox.minY - second.height / 2;
        double z = first.posZ - second.posZ;
        return Math.sqrt(x * x + y * y + z * z);
    }

    /** Every tick on the server, before the entity moves. */
    public static void tick(Entity entity) {
        if (entity instanceof ILeashed leashed) leashed.getLeash()
            .restore(entity);
        Entity holder = getHolder(entity);
        if (holder == null) return;
        if (!isLiving(entity) || !isLiving(holder)
            || holder.worldObj != entity.worldObj
            || entity.ridingEntity != null) {
            detach(entity, true);
            return;
        }
        Swing swing = SWINGS.computeIfAbsent(entity, key -> new Swing());
        if (swing.holder != holder) {
            swing.holder = holder;
            swing.momentum = 0;
            follow(swing, holder);
        }
        if (holder instanceof ILeashable leashable) leashable.onHolding(entity);
        double elastic = getElasticDistance(entity);
        if (entity instanceof EntityCreature creature) creature.setHomeArea(
            MathHelper.floor_double(holder.posX),
            MathHelper.floor_double(holder.posY),
            MathHelper.floor_double(holder.posZ),
            (int) elastic - 1);
        double distance = getDistance(entity, holder);
        if (distance > getSnapDistance(entity)) {
            holder.worldObj.playSoundAtEntity(holder, BREAK, 1, 1);
            detach(entity, true);
        } else if (distance > elastic - holder.width - entity.width && pull(entity, holder, swing, elastic)) {
            if (entity.motionY > -0.5D && entity.fallDistance > 1) entity.fallDistance = 1;
            if (entity instanceof ILeashable leashable) leashable.onLeashPull();
        } else if (entity instanceof EntityCreature creature) stayNear(creature, holder);
        follow(swing, holder);
        entity.rotationYaw -= (float) swing.momentum;
        swing.momentum *= getFriction(entity);
    }

    /** The server does not know the speed of players, only where they have been. */
    private static void follow(Swing swing, Entity holder) {
        swing.x = holder.posX;
        swing.y = holder.posY;
        swing.z = holder.posZ;
    }

    private static float getFriction(Entity entity) {
        if (!entity.onGround) return entity.isInWater() ? 0.8F : 0.91F;
        return entity.worldObj.getBlock(
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.boundingBox.minY - 0.5D),
            MathHelper.floor_double(entity.posZ)).slipperiness * 0.91F;
    }

    private static Vec3 turn(Vec3 offset, float yaw) {
        offset.rotateAroundY(-yaw * (float) Math.PI / 180);
        return offset;
    }

    private static boolean pull(Entity entity, Entity holder, Swing swing, double slack) {
        boolean isFour = getFourLeashes(entity) != null && getFourLeashesAsHolder(holder) != null;
        Vec3[] ties = isFour ? CORNERS.getOffsets(entity)
            : new Vec3[] { Vec3.createVectorHelper(0, entity.height * 0.5D, entity.width * 0.5D) };
        Vec3[] ends = isFour ? CORNERS.getOffsets(holder)
            : new Vec3[] { Vec3.createVectorHelper(0, holder.height * 0.5D, 0) };
        double forceX = 0;
        double forceY = 0;
        double forceZ = 0;
        double torque = 0;
        boolean isPulled = false;
        for (int i = 0; i < ties.length; i++) {
            Vec3 tie = turn(ties[i], entity.rotationYaw);
            Vec3 end = turn(ends[i], holder.rotationYaw);
            double x = holder.posX + end.xCoord - entity.posX - tie.xCoord;
            double y = holder.boundingBox.minY + end.yCoord - entity.boundingBox.minY - tie.yCoord;
            double z = holder.posZ + end.zCoord - entity.posZ - tie.zCoord;
            double distance = Math.sqrt(x * x + y * y + z * z);
            if (distance < slack || distance < 1.0E-4D) continue;
            isPulled = true;
            double scale = (distance - slack) / distance;
            x *= scale;
            y *= scale;
            z *= scale;
            torque += tie.zCoord * x - tie.xCoord * z;
            if (entity.motionX * x + entity.motionY * y + entity.motionZ * z >= 0) {
                x *= SAME_DIRECTION;
                y *= SAME_DIRECTION;
                z *= SAME_DIRECTION;
            }
            forceX += x;
            forceY += y;
            forceZ += z;
        }
        if (!isPulled) return false;
        double share = 1.0D / ties.length;
        swing.momentum += TORSION * torque * share;
        double holderX = holder.posX - swing.x;
        double holderY = holder.posY - swing.y;
        double holderZ = holder.posZ - swing.z;
        entity.motionX += forceX * share * 0.8D + (holderX - entity.motionX) * STIFFNESS;
        entity.motionY += forceY * share * 0.2D + (holderY - entity.motionY) * STIFFNESS;
        entity.motionZ += forceZ * share * 0.8D + (holderZ - entity.motionZ) * STIFFNESS;
        entity.isAirBorne = true;
        return true;
    }

    private static void stayNear(EntityCreature mob, Entity holder) {
        if (mob instanceof ILeashable leashable && !leashable.staysNearHolder() || mob.getAITarget() != null) return;
        double x = holder.posX - mob.posX;
        double y = holder.boundingBox.minY - mob.boundingBox.minY;
        double z = holder.posZ - mob.posZ;
        double distance = Math.sqrt(x * x + y * y + z * z);
        if (distance <= WANTED_DISTANCE) {
            mob.getNavigator()
                .clearPathEntity();
            return;
        }
        // 26.4 looks for a new path in every tick.
        if ((mob.ticksExisted + mob.getEntityId()) % PATH_TICKS != 0) return;
        double scale = (distance - WANTED_DISTANCE) / distance;
        mob.getNavigator()
            .tryMoveToXYZ(mob.posX + x * scale, mob.posY + y * scale, mob.posZ + z * scale, 1);
    }

    // Where the leash is tied

    public static FourLeashes getFourLeashes(Entity entity) {
        if (entity instanceof ILeashable leashable) return leashable.getFourLeashes();
        if (!(entity instanceof EntityHorse horse)) return null;
        // Donkeys, mules and undead horses.
        return horse.getHorseType() == 0 ? HORSE : DONKEY;
    }

    public static FourLeashes getFourLeashesAsHolder(Entity entity) {
        return entity instanceof ILeashable leashable ? leashable.getFourLeashesAsHolder() : null;
    }

    public static Vec3 getOffset(Entity entity, float partialTicks) {
        Vec3 own = entity instanceof ILeashable leashable ? leashable.getLeashOffset(partialTicks) : null;
        if (own != null) return own;
        double height = entity instanceof EntityIronGolem ? 0.875D
            : entity instanceof EntitySnowman ? 0.75D : entity instanceof EntityOcelot ? 0.5D : 1;
        return Vec3.createVectorHelper(0, entity.getEyeHeight() * height, entity.width * 0.4D);
    }
}
