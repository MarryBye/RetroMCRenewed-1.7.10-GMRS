package com.marrybye.retromcrenewed.mixins.early.potions;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.potions.Arrows;

/** What Arrow and SpectralArrow of 26.4 do beyond the ordinary arrow. */
@Mixin(EntityArrow.class)
public abstract class EntityArrowMixin extends Entity implements Arrows.Special {

    /** Far from the ones that arrows of other mods add. */
    @Unique
    private static final int DATA_COLOR = 28;
    @Unique
    private static final int EXPOSED_TICKS = 600;

    @Shadow
    private boolean inGround;
    @Shadow
    private int ticksInGround;
    @Shadow
    public Entity shootingEntity;

    @Unique
    private ItemStack potions$item;

    private EntityArrowMixin(World world) {
        super(world);
    }

    @Override
    public ItemStack potions$getItem() {
        return this.potions$item;
    }

    @Override
    public void potions$setItem(ItemStack stack) {
        this.potions$item = stack;
        this.dataWatcher.updateObject(DATA_COLOR, Arrows.getColor(stack));
    }

    @Override
    public int potions$getColor() {
        return this.dataWatcher.getWatchableObjectInt(DATA_COLOR);
    }

    @Inject(method = "entityInit", at = @At("TAIL"))
    private void potions$init(CallbackInfo ci) {
        this.dataWatcher.addObject(DATA_COLOR, Arrows.NORMAL);
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void potions$tick(CallbackInfo ci) {
        int color = this.potions$getColor();
        if (color == Arrows.NORMAL) return;
        if (!this.worldObj.isRemote) {
            if (color != Arrows.SPECTRAL && this.inGround && this.ticksInGround >= EXPOSED_TICKS)
                this.potions$setItem(null);
        } else if (color == Arrows.SPECTRAL) {
            if (!this.inGround) this.worldObj.spawnParticle("spell", this.posX, this.posY, this.posZ, 0, 0, 0);
        } else if (!this.inGround || this.ticksInGround % 5 == 0) {
            for (int i = this.inGround ? 1 : 0; i < 2; ++i) {
                this.worldObj.spawnParticle(
                    "mobSpell",
                    this.posX + (this.rand.nextDouble() - 0.5D) * this.width,
                    this.posY + this.rand.nextDouble() * this.height,
                    this.posZ + (this.rand.nextDouble() - 0.5D) * this.width,
                    (color >> 16 & 255) / 255D,
                    (color >> 8 & 255) / 255D,
                    (color & 255) / 255D);
            }
        }
    }

    @WrapOperation(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
    private boolean potions$hit(Entity target, DamageSource source, float amount, Operation<Boolean> original) {
        boolean hurt = original.call(target, source, amount);
        if (hurt && !this.worldObj.isRemote && target instanceof EntityLivingBase living) Arrows.hit(
            this.potions$item,
            living,
            this.shootingEntity instanceof EntityLivingBase ? (EntityLivingBase) this.shootingEntity : null);
        return hurt;
    }

    @ModifyArg(
        method = "onCollideWithPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;addItemStackToInventory(Lnet/minecraft/item/ItemStack;)Z"))
    private ItemStack potions$pickUp(ItemStack arrow) {
        return this.potions$item == null ? arrow : this.potions$item.copy();
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void potions$write(NBTTagCompound tag, CallbackInfo ci) {
        if (this.potions$item != null) tag.setTag("item", this.potions$item.writeToNBT(new NBTTagCompound()));
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void potions$read(NBTTagCompound tag, CallbackInfo ci) {
        if (tag.hasKey("item", 10)) this.potions$setItem(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("item")));
    }
}
