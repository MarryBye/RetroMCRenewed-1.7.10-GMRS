package com.marrybye.retromcrenewed.modules.end.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.end.EndModule;
import com.marrybye.retromcrenewed.modules.potions.ModernEffects;

import cpw.mods.fml.common.registry.IThrowableEntity;

/** ShulkerBullet of 26.4: follows its target along the axes of the world and makes it levitate. */
public class EntityShulkerBullet extends Entity implements IThrowableEntity {

    private static final double SPEED = 0.15D;
    private static final double GRAVITY = 0.04D;
    private static final float DAMAGE = 4;
    private static final int LEVITATION_TICKS = 200;
    private static final double VIEW_DISTANCE = 128;

    private Entity owner;
    private UUID ownerId;
    private boolean leftOwner;
    private Entity target;
    private UUID targetId;
    /** Null after a load without one. */
    private ForgeDirection direction;
    private int steps;
    private double wantedX;
    private double wantedY;
    private double wantedZ;

    public EntityShulkerBullet(World world) {
        super(world);
        this.setSize(0.3125F, 0.3125F);
        this.noClip = true;
    }

    EntityShulkerBullet(EntityShulker shooter, Entity target) {
        this(shooter.worldObj);
        this.owner = shooter;
        this.target = target;
        AxisAlignedBB box = shooter.boundingBox;
        this.setPosition((box.minX + box.maxX) / 2, (box.minY + box.maxY) / 2, (box.minZ + box.maxZ) / 2);
        this.direction = ForgeDirection.UP;
        this.selectDirection(shooter.getAttachFace(), target);
    }

    @Override
    protected void entityInit() {}

    private static int axis(ForgeDirection direction) {
        return direction == null ? -1 : direction.ordinal() / 2;
    }

    private boolean isFree(int x, int y, int z, ForgeDirection way) {
        return this.worldObj.isAirBlock(x + way.offsetX, y + way.offsetY, z + way.offsetZ);
    }

    private void addWay(List<ForgeDirection> ways, int from, int to, ForgeDirection up, int x, int y, int z) {
        if (from == to) return;
        ForgeDirection way = from < to ? up : up.getOpposite();
        if (this.isFree(x, y, z, way)) ways.add(way);
    }

    /** It never goes on along the same axis. */
    private void selectDirection(ForgeDirection last, Entity goal) {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY);
        int z = MathHelper.floor_double(this.posZ);
        double height = goal.height * 0.5D;
        int goalX = MathHelper.floor_double(goal.posX);
        int goalY = MathHelper.floor_double(goal.boundingBox.minY + height);
        int goalZ = MathHelper.floor_double(goal.posZ);
        double aimX = goalX + 0.5D;
        double aimY = goalY + height;
        double aimZ = goalZ + 0.5D;
        ForgeDirection selected = null;
        if (this.getDistanceSq(goalX + 0.5D, goalY + 0.5D, goalZ + 0.5D) >= 4) {
            List<ForgeDirection> ways = new ArrayList<>();
            int avoided = axis(last);
            if (avoided != axis(ForgeDirection.EAST)) this.addWay(ways, x, goalX, ForgeDirection.EAST, x, y, z);
            if (avoided != axis(ForgeDirection.UP)) this.addWay(ways, y, goalY, ForgeDirection.UP, x, y, z);
            if (avoided != axis(ForgeDirection.SOUTH)) this.addWay(ways, z, goalZ, ForgeDirection.SOUTH, x, y, z);
            selected = ForgeDirection.getOrientation(this.rand.nextInt(6));
            if (!ways.isEmpty()) selected = ways.get(this.rand.nextInt(ways.size()));
            else for (int attempts = 5; !this.isFree(x, y, z, selected) && attempts > 0; attempts--)
                selected = ForgeDirection.getOrientation(this.rand.nextInt(6));
            aimX = this.posX + selected.offsetX;
            aimY = this.posY + selected.offsetY;
            aimZ = this.posZ + selected.offsetZ;
        }
        this.direction = selected;
        double wayX = aimX - this.posX;
        double wayY = aimY - this.posY;
        double wayZ = aimZ - this.posZ;
        double distance = Math.sqrt(wayX * wayX + wayY * wayY + wayZ * wayZ);
        double speed = distance == 0 ? 0 : SPEED / distance;
        this.wantedX = wayX * speed;
        this.wantedY = wayY * speed;
        this.wantedZ = wayZ * speed;
        this.isAirBorne = true;
        this.steps = 10 + this.rand.nextInt(5) * 10;
    }

    private Entity find(UUID id) {
        for (Object object : this.worldObj.loadedEntityList)
            if (id.equals(((Entity) object).getUniqueID())) return (Entity) object;
        return null;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        MovingObjectPosition hit = null;
        if (!this.worldObj.isRemote) {
            if (this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
                this.setDead();
                return;
            }
            if (this.ownerId != null) this.owner = this.find(this.ownerId);
            if (this.targetId != null) this.target = this.find(this.targetId);
            this.ownerId = null;
            this.targetId = null;
            this.steer();
            hit = this.findHit();
        }
        this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        if (hit != null) this.onImpact(hit);
        this.turn();
        if (this.worldObj.isRemote) EndModule.get()
            .showEndRod(
                this.worldObj,
                this.posX - this.motionX,
                this.posY - this.motionY + 0.15D,
                this.posZ - this.motionZ,
                0,
                0,
                0);
        else if (this.target != null) this.followTarget();
    }

    private void steer() {
        if (this.target == null || !this.target.isEntityAlive() || GameModes.isSpectator(this.target)) {
            this.motionY -= GRAVITY;
            return;
        }
        this.wantedX = MathHelper.clamp_double(this.wantedX * 1.025D, -1, 1);
        this.wantedY = MathHelper.clamp_double(this.wantedY * 1.025D, -1, 1);
        this.wantedZ = MathHelper.clamp_double(this.wantedZ * 1.025D, -1, 1);
        this.motionX += (this.wantedX - this.motionX) * 0.2D;
        this.motionY += (this.wantedY - this.motionY) * 0.2D;
        this.motionZ += (this.wantedZ - this.motionZ) * 0.2D;
    }

    private void followTarget() {
        if (this.steps > 0 && --this.steps == 0) this.selectDirection(this.direction, this.target);
        if (this.direction == null) return;
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY);
        int z = MathHelper.floor_double(this.posZ);
        boolean arrived = switch (axis(this.direction)) {
            case 0 -> y == MathHelper.floor_double(this.target.boundingBox.minY);
            case 1 -> z == MathHelper.floor_double(this.target.posZ);
            default -> x == MathHelper.floor_double(this.target.posX);
        };
        if (arrived || World.doesBlockHaveSolidTopSurface(
            this.worldObj,
            x + this.direction.offsetX,
            y + this.direction.offsetY,
            z + this.direction.offsetZ)) this.selectDirection(this.direction, this.target);
    }

    /** ProjectileUtil.rotateTowardsMovement of 26.4. */
    private void turn() {
        if (this.motionX == 0 && this.motionY == 0 && this.motionZ == 0) return;
        double horizontal = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
        float yaw = (float) Math.toDegrees(Math.atan2(this.motionZ, this.motionX)) + 90;
        float pitch = (float) Math.toDegrees(Math.atan2(horizontal, this.motionY)) - 90;
        this.rotationYaw += MathHelper.wrapAngleTo180_float(yaw - this.rotationYaw) * 0.5F;
        this.rotationPitch += MathHelper.wrapAngleTo180_float(pitch - this.rotationPitch) * 0.5F;
        while (this.rotationYaw - this.prevRotationYaw >= 180) this.prevRotationYaw += 360;
        while (this.rotationYaw - this.prevRotationYaw < -180) this.prevRotationYaw -= 360;
    }

    private MovingObjectPosition findHit() {
        Vec3 from = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        Vec3 to = from.addVector(this.motionX, this.motionY, this.motionZ);
        MovingObjectPosition hit = this.worldObj.func_147447_a(
            from.addVector(0, 0, 0),
            Vec3.createVectorHelper(to.xCoord, to.yCoord, to.zCoord),
            false,
            true,
            false);
        if (hit != null) to = hit.hitVec;
        AxisAlignedBB way = this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ)
            .expand(1, 1, 1);
        if (this.owner == null || !this.owner.boundingBox.intersectsWith(way)) this.leftOwner = true;
        double best = Double.MAX_VALUE;
        for (Object object : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, way)) {
            Entity entity = (Entity) object;
            if (!entity.canBeCollidedWith() || entity.noClip
                || entity == this.owner && !this.leftOwner
                || GameModes.isSpectator(entity)) continue;
            AxisAlignedBB box = entity.boundingBox.expand(0.3D, 0.3D, 0.3D);
            MovingObjectPosition at = box.calculateIntercept(from, to);
            boolean inside = box.isVecInside(from);
            if (at == null && !inside) continue;
            double distance = inside ? 0 : from.squareDistanceTo(at.hitVec);
            if (distance >= best) continue;
            best = distance;
            hit = new MovingObjectPosition(entity);
        }
        return hit;
    }

    private void onImpact(MovingObjectPosition hit) {
        if (hit.entityHit != null) {
            DamageSource source = new EntityDamageSourceIndirect("mob", this, this.owner).setProjectile();
            if (hit.entityHit.attackEntityFrom(source, DAMAGE) && hit.entityHit instanceof EntityLivingBase living)
                living.addPotionEffect(new PotionEffect(ModernEffects.levitation.id, LEVITATION_TICKS));
        } else {
            this.showParticles("largeexplode", 2, 0);
            this.playSound("retromcrenewed:entity.shulker_bullet.hit", 1, 1);
        }
        this.setDead();
    }

    private void showParticles(String name, int count, double speed) {
        if (this.worldObj instanceof WorldServer server)
            server.func_147487_a(name, this.posX, this.posY, this.posZ, count, 0.2D, 0.2D, 0.2D, speed);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (this.worldObj.isRemote || this.isDead) return true;
        this.playSound("retromcrenewed:entity.shulker_bullet.hurt", 1, 1);
        this.showParticles("crit", 15, 0);
        this.setDead();
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public boolean isBurning() {
        return false;
    }

    @Override
    public boolean isInRangeToRenderDist(double distance) {
        return distance < VIEW_DISTANCE * VIEW_DISTANCE;
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 1;
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return super.getBrightnessForRender(partialTicks) | 240;
    }

    @Override
    public float getShadowSize() {
        return 0;
    }

    @Override
    public Entity getThrower() {
        return this.owner;
    }

    @Override
    public void setThrower(Entity entity) {
        this.owner = entity;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        writeId(tag, "Owner", this.owner);
        writeId(tag, "Target", this.target);
        if (this.direction != null) tag.setInteger("Dir", this.direction.ordinal());
        tag.setBoolean("LeftOwner", this.leftOwner);
        tag.setInteger("Steps", this.steps);
        tag.setDouble("TXD", this.wantedX);
        tag.setDouble("TYD", this.wantedY);
        tag.setDouble("TZD", this.wantedZ);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.ownerId = readId(tag, "Owner");
        this.targetId = readId(tag, "Target");
        if (tag.hasKey("Dir")) this.direction = ForgeDirection.getOrientation(tag.getInteger("Dir"));
        this.leftOwner = tag.getBoolean("LeftOwner");
        this.steps = tag.getInteger("Steps");
        this.wantedX = tag.getDouble("TXD");
        this.wantedY = tag.getDouble("TYD");
        this.wantedZ = tag.getDouble("TZD");
    }

    private static void writeId(NBTTagCompound tag, String name, Entity entity) {
        if (entity != null) tag.setString(
            name,
            entity.getUniqueID()
                .toString());
    }

    private static UUID readId(NBTTagCompound tag, String name) {
        return tag.hasKey(name) ? UUID.fromString(tag.getString(name)) : null;
    }
}
