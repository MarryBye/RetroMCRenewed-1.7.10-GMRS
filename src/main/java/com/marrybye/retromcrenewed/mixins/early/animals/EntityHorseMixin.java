package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.mount.MountChest;
import com.marrybye.retromcrenewed.modules.animals.entity.IBaggedHorse;
import com.marrybye.retromcrenewed.modules.animals.item.ItemSaddlebags;

/** Horses carry saddlebags. */
@Mixin(EntityHorse.class)
public abstract class EntityHorseMixin extends EntityAnimal implements IBaggedHorse {

    @Unique
    private static final int animals$DATA_BAGS = 26;

    @Unique
    private MountChest animals$bags;

    private EntityHorseMixin(World world) {
        super(world);
    }

    @Shadow
    public abstract int getHorseType();

    @Shadow
    public abstract boolean isTame();

    @Shadow
    public abstract boolean isAdultHorse();

    /** Camels and the horses of other mods may use the number for something else. */
    @Unique
    private boolean animals$isOriginal() {
        return (Object) this.getClass() == EntityHorse.class;
    }

    /** The world creates the horse before its fields have values. */
    @Unique
    private MountChest animals$getChest() {
        if (this.animals$bags == null)
            this.animals$bags = new MountChest(this, animals$DATA_BAGS, ItemSaddlebags::getSlots);
        return this.animals$bags;
    }

    @Override
    public MountChest animals$getBags() {
        return this.animals$isOriginal() && this.getHorseType() == 0 ? this.animals$getChest() : null;
    }

    @Inject(method = "entityInit", at = @At("TAIL"))
    private void animals$addBags(CallbackInfo ci) {
        if (this.animals$isOriginal()) MountChest.init(this, animals$DATA_BAGS);
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void animals$write(NBTTagCompound tag, CallbackInfo ci) {
        if (this.animals$isOriginal()) this.animals$getChest()
            .write(tag);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void animals$read(NBTTagCompound tag, CallbackInfo ci) {
        if (this.animals$isOriginal()) this.animals$getChest()
            .read(tag);
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void animals$equip(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack held = player.getHeldItem();
        MountChest bags = this.animals$getBags();
        if (held != null && bags != null
            && this.isTame()
            && this.isAdultHorse()
            && !player.isSneaking()
            && bags.equip(player, held)) cir.setReturnValue(true);
    }

    @Inject(method = "onDeath", at = @At("TAIL"))
    private void animals$drop(DamageSource source, CallbackInfo ci) {
        if (!this.worldObj.isRemote && this.animals$isOriginal()) this.animals$getChest()
            .drop();
    }
}
