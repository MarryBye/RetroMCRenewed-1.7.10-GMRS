package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.end.EndBlocks;
import com.marrybye.retromcrenewed.modules.end.dragon.DragonFight;
import com.marrybye.retromcrenewed.modules.end.dragon.IModernCrystal;

/** EndCrystal of 26.4. */
@Mixin(EntityEnderCrystal.class)
public abstract class EntityEnderCrystalMixin extends Entity implements IModernCrystal {

    @Unique
    private static final int END$BOTTOM = 9;
    @Unique
    private static final int END$BEAM = 10;
    @Unique
    private static final int END$NO_BEAM = Integer.MIN_VALUE;

    @Unique
    private boolean end$protected;

    private EntityEnderCrystalMixin(World world) {
        super(world);
    }

    @Inject(method = "entityInit", at = @At("TAIL"))
    private void end$addData(CallbackInfo ci) {
        this.dataWatcher.addObject(END$BOTTOM, (byte) 1);
        this.dataWatcher.addObject(END$BEAM, 0);
        this.dataWatcher.addObject(END$BEAM + 1, END$NO_BEAM);
        this.dataWatcher.addObject(END$BEAM + 2, 0);
    }

    /** In 1.7.10 the box is one block lower than the crystal that is drawn. */
    @Override
    public void setPosition(double x, double y, double z) {
        super.setPosition(x, y, z);
        this.boundingBox.offset(0, this.yOffset, 0);
    }

    @Override
    public ChunkCoordinates getBeamTarget() {
        int y = this.dataWatcher.getWatchableObjectInt(END$BEAM + 1);
        return y == END$NO_BEAM ? null
            : new ChunkCoordinates(
                this.dataWatcher.getWatchableObjectInt(END$BEAM),
                y,
                this.dataWatcher.getWatchableObjectInt(END$BEAM + 2));
    }

    @Override
    public void setBeamTarget(ChunkCoordinates target) {
        this.dataWatcher.updateObject(END$BEAM, target == null ? 0 : target.posX);
        this.dataWatcher.updateObject(END$BEAM + 1, target == null ? END$NO_BEAM : target.posY);
        this.dataWatcher.updateObject(END$BEAM + 2, target == null ? 0 : target.posZ);
    }

    @Override
    public boolean showsBottom() {
        return this.dataWatcher.getWatchableObjectByte(END$BOTTOM) != 0;
    }

    @Override
    public void setShowsBottom(boolean shows) {
        this.dataWatcher.updateObject(END$BOTTOM, (byte) (shows ? 1 : 0));
    }

    @Override
    public void setProtected(boolean isProtected) {
        this.end$protected = isProtected;
    }

    /** The beam is seen even if the crystal is not. */
    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void end$tickBeam(CallbackInfo ci) {
        if (this.worldObj.isRemote) this.ignoreFrustumCheck = this.getBeamTarget() != null;
    }

    @WrapOperation(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;)Z"))
    private boolean end$keepBlocks(World world, int x, int y, int z, Block fire, Operation<Boolean> original) {
        return world.isAirBlock(x, y, z) && original.call(world, x, y, z, fire);
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void end$destroy(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
        if (this.end$protected || this.isEntityInvulnerable() || source.getEntity() instanceof EntityDragon) return;
        cir.setReturnValue(true);
        if (this.isDead || this.worldObj.isRemote) return;
        this.setDead();
        if (!source.isExplosion())
            this.worldObj.createExplosion(source.getEntity(), this.posX, this.posY, this.posZ, 6, true);
        DragonFight fight = DragonFight.get(this.worldObj);
        if (fight != null) fight.onCrystalDestroyed((EntityEnderCrystal) (Object) this, source);
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void end$write(NBTTagCompound tag, CallbackInfo ci) {
        tag.setBoolean("ShowBottom", this.showsBottom());
        if (this.end$protected) tag.setBoolean("PermanentlyInvulnerable", true);
        ChunkCoordinates beam = this.getBeamTarget();
        if (beam != null) tag.setIntArray("beam_target", new int[] { beam.posX, beam.posY, beam.posZ });
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void end$read(NBTTagCompound tag, CallbackInfo ci) {
        this.setShowsBottom(!tag.hasKey("ShowBottom") || tag.getBoolean("ShowBottom"));
        this.end$protected = tag.getBoolean("PermanentlyInvulnerable");
        int[] beam = tag.getIntArray("beam_target");
        if (beam.length == 3) this.setBeamTarget(new ChunkCoordinates(beam[0], beam[1], beam[2]));
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return new ItemStack(EndBlocks.endCrystal);
    }
}
