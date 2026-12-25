package com.marrybye.retromcrenewed.modules.end.dragon;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.potions.PotionsModule;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityAreaEffectCloud;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;

/** DragonFireball of 26.4: leaves a cloud of dragon breath. */
public class EntityDragonFireball extends EntityFireball implements IEntityAdditionalSpawnData {

    private static final byte BURST = 3;
    private static final int BURST_PARTICLES = 200;
    private static final double ACCELERATION = 0.1D;
    private static final int CLOUD_DURATION = 600;
    private static final float CLOUD_RADIUS = 3;
    private static final float CLOUD_END_RADIUS = 7;
    /** The cloud appears at a victim that is as near as this. */
    private static final double SPLASH_RANGE = 4;

    public EntityDragonFireball(World world) {
        super(world);
    }

    EntityDragonFireball(World world, EntityLivingBase shooter, double x, double y, double z, Vec3 way) {
        super(world);
        this.shootingEntity = shooter;
        this.setLocationAndAngles(x, y, z, 0, 0);
        this.accelerationX = way.xCoord * ACCELERATION;
        this.accelerationY = way.yCoord * ACCELERATION;
        this.accelerationZ = way.zCoord * ACCELERATION;
    }

    /** Not that of 1.7.10, which burns and smokes. */
    @Override
    public void onUpdate() {
        if (!this.worldObj.isRemote && (this.shootingEntity != null && this.shootingEntity.isDead
            || !this.worldObj.blockExists((int) this.posX, (int) this.posY, (int) this.posZ))) {
            this.setDead();
            return;
        }
        this.onEntityUpdate();
        MovingObjectPosition hit = this.findHit();
        if (hit != null) this.onImpact(hit);
        this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        float slow = this.isInWater() ? 0.8F : this.getMotionFactor();
        this.motionX = (this.motionX + this.accelerationX) * slow;
        this.motionY = (this.motionY + this.accelerationY) * slow;
        this.motionZ = (this.motionZ + this.accelerationZ) * slow;
        if (this.worldObj.isRemote) {
            PotionsModule.get()
                .showBreath(this.worldObj, this.posX, this.posY + 0.5D, this.posZ, 0, 0, 0);
        }
    }

    private MovingObjectPosition findHit() {
        Vec3 from = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
        Vec3 to = from.addVector(this.motionX, this.motionY, this.motionZ);
        MovingObjectPosition hit = this.worldObj
            .rayTraceBlocks(from.addVector(0, 0, 0), Vec3.createVectorHelper(to.xCoord, to.yCoord, to.zCoord));
        if (hit != null) to = hit.hitVec;
        double best = Double.MAX_VALUE;
        List<?> near = this.worldObj.getEntitiesWithinAABBExcludingEntity(
            this,
            this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ)
                .expand(1, 1, 1));
        for (Object object : near) {
            Entity entity = (Entity) object;
            if (!entity.canBeCollidedWith() || entity instanceof EntityDragon || entity instanceof EntityDragonPart)
                continue;
            MovingObjectPosition at = entity.boundingBox.expand(0.3D, 0.3D, 0.3D)
                .calculateIntercept(from, to);
            if (at == null || from.squareDistanceTo(at.hitVec) >= best) continue;
            best = from.squareDistanceTo(at.hitVec);
            hit = new MovingObjectPosition(entity);
        }
        return hit;
    }

    @Override
    protected void onImpact(MovingObjectPosition hit) {
        if (this.worldObj.isRemote || this.isDead) return;
        EntityAreaEffectCloud cloud = new EntityAreaEffectCloud(this.worldObj);
        cloud.setOwner(this.shootingEntity);
        cloud.setColor(EntityAreaEffectCloud.DRAGON_BREATH);
        cloud.setRadius(CLOUD_RADIUS);
        cloud.setDuration(CLOUD_DURATION);
        cloud.setRadiusPerTick((CLOUD_END_RADIUS - CLOUD_RADIUS) / CLOUD_DURATION);
        cloud.addEffect(new PotionEffect(Potion.harm.id, 1, 1));
        cloud.setPosition(this.posX, this.posY, this.posZ);
        List<?> near = this.worldObj.getEntitiesWithinAABB(
            EntityLivingBase.class,
            this.boundingBox.expand(SPLASH_RANGE, SPLASH_RANGE / 2, SPLASH_RANGE));
        for (Object object : near) {
            Entity entity = (Entity) object;
            if (this.getDistanceSqToEntity(entity) >= SPLASH_RANGE * SPLASH_RANGE) continue;
            cloud.setPosition(entity.posX, entity.boundingBox.minY, entity.posZ);
            break;
        }
        this.worldObj.setEntityState(this, BURST);
        this.playSound("retromcrenewed:entity.dragon_fireball.explode", 1, this.rand.nextFloat() * 0.1F + 0.9F);
        this.worldObj.spawnEntityInWorld(cloud);
        this.setDead();
    }

    /** Level event 2006. */
    @Override
    public void handleHealthUpdate(byte state) {
        if (state != BURST) {
            super.handleHealthUpdate(state);
            return;
        }
        for (int i = 0; i < BURST_PARTICLES; i++) {
            float power = this.rand.nextFloat() * 4;
            float angle = this.rand.nextFloat() * (float) Math.PI * 2;
            double x = MathHelper.cos(angle) * power;
            double y = 0.01D + this.rand.nextDouble() * 0.5D;
            double z = MathHelper.sin(angle) * power;
            PotionsModule.get()
                .showBreath(
                    this.worldObj,
                    Math.floor(this.posX) + x * 0.1D,
                    Math.floor(this.posY) + 0.3D,
                    Math.floor(this.posZ) + z * 0.1D,
                    x * power,
                    (y - 0.1D) * power + 0.1D,
                    z * power);
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return false;
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeDouble(this.accelerationX);
        buffer.writeDouble(this.accelerationY);
        buffer.writeDouble(this.accelerationZ);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.accelerationX = buffer.readDouble();
        this.accelerationY = buffer.readDouble();
        this.accelerationZ = buffer.readDouble();
    }
}
