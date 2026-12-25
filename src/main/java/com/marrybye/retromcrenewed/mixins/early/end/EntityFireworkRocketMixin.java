package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.entity.IModernRocket;
import com.marrybye.retromcrenewed.modules.end.Rockets;

/** FireworkRocketEntity of 26.4. */
@Mixin(EntityFireworkRocket.class)
public abstract class EntityFireworkRocketMixin extends Entity implements IModernRocket {

    @Unique
    private static final int END$TARGET = 9;
    @Unique
    private static final int END$SHOT = 10;
    @Unique
    private static final String END$SHOT_TAG = "ShotAtAngle";

    @Unique
    private EntityLivingBase end$owner;

    public EntityFireworkRocketMixin(World world) {
        super(world);
    }

    @Inject(method = "entityInit", at = @At("TAIL"))
    private void end$initData(CallbackInfo ci) {
        // One more than the id, 0 is nobody.
        this.dataWatcher.addObject(END$TARGET, 0);
        this.dataWatcher.addObject(END$SHOT, (byte) 0);
    }

    @Override
    public void rocket$setOwner(EntityLivingBase owner) {
        this.end$owner = owner;
    }

    @Override
    public void rocket$attachTo(EntityLivingBase target) {
        this.end$owner = target;
        this.dataWatcher.updateObject(END$TARGET, target.getEntityId() + 1);
    }

    @Override
    public boolean rocket$isAttached() {
        return this.dataWatcher.getWatchableObjectInt(END$TARGET) != 0;
    }

    @Override
    public void rocket$shoot(double x, double y, double z, float power, float inaccuracy) {
        this.dataWatcher.updateObject(END$SHOT, (byte) 1);
        double spread = 0.0075D * inaccuracy;
        double length = Math.sqrt(x * x + y * y + z * z);
        this.motionX = (x / length + this.rand.nextGaussian() * spread) * power;
        this.motionY = (y / length + this.rand.nextGaussian() * spread) * power;
        this.motionZ = (z / length + this.rand.nextGaussian() * spread) * power;
    }

    @Unique
    private boolean end$isShot() {
        return this.dataWatcher.getWatchableObjectByte(END$SHOT) != 0;
    }

    @ModifyExpressionValue(method = "onUpdate", at = @At(value = "CONSTANT", args = "doubleValue=1.15D"))
    private double end$keepSpeed(double factor) {
        return this.end$isShot() || this.isCollidedHorizontally ? 1 : factor;
    }

    @ModifyExpressionValue(method = "onUpdate", at = @At(value = "CONSTANT", args = "doubleValue=0.04D"))
    private double end$keepHeight(double lift) {
        return this.end$isShot() ? 0 : lift;
    }

    @WrapOperation(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityFireworkRocket;moveEntity(DDD)V"))
    private void end$move(EntityFireworkRocket rocket, double x, double y, double z, Operation<Void> original) {
        if (this.rocket$isAttached()) {
            Entity target = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(END$TARGET) - 1);
            if (target instanceof EntityLivingBase living) Rockets.follow(rocket, living);
        }
        boolean hit = !this.worldObj.isRemote && Rockets.isHitting(rocket, this.end$owner);
        if (!this.rocket$isAttached()) {
            original.call(rocket, x, y, z);
            this.motionX = x;
            this.motionY = y;
            this.motionZ = z;
        }
        if (hit) {
            this.worldObj.setEntityState(this, (byte) 17);
            Rockets.hurt(rocket, this.end$owner);
            this.setDead();
        }
    }

    @Inject(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityFireworkRocket;setDead()V"))
    private void end$explode(CallbackInfo ci) {
        Rockets.hurt((EntityFireworkRocket) (Object) this, this.end$owner);
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void end$save(NBTTagCompound tag, CallbackInfo ci) {
        tag.setBoolean(END$SHOT_TAG, this.end$isShot());
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void end$load(NBTTagCompound tag, CallbackInfo ci) {
        this.dataWatcher.updateObject(END$SHOT, tag.getByte(END$SHOT_TAG));
    }
}
