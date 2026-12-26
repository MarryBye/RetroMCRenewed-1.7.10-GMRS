package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.animals.entity.IArmoredWolf;

/** Keeps the armor of a wolf. What it does is in {@code WolfArmor}. */
@Mixin(EntityWolf.class)
public abstract class EntityWolfMixin extends EntityTameable implements IArmoredWolf {

    @Unique
    private static final int animals$DATA_ARMOR = 21;
    @Unique
    private static final String animals$TAG = "RMC_Armor";

    @Unique
    private boolean animals$absorbed;

    private EntityWolfMixin(World world) {
        super(world);
    }

    @Override
    public boolean animals$canWearArmor() {
        // Wolves of other mods may use the number for something else.
        return (Object) this.getClass() == EntityWolf.class;
    }

    @Override
    public ItemStack animals$getArmor() {
        return this.dataWatcher.getWatchableObjectItemStack(animals$DATA_ARMOR);
    }

    @Override
    public void animals$setArmor(ItemStack armor) {
        this.dataWatcher.updateObject(animals$DATA_ARMOR, armor);
    }

    @Override
    public void animals$setAbsorbed() {
        this.animals$absorbed = true;
    }

    @Inject(method = "entityInit", at = @At("TAIL"))
    private void animals$addArmor(CallbackInfo ci) {
        if (this.animals$canWearArmor()) this.dataWatcher.addObjectByDataType(animals$DATA_ARMOR, 5);
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void animals$write(NBTTagCompound tag, CallbackInfo ci) {
        ItemStack armor = this.animals$canWearArmor() ? this.animals$getArmor() : null;
        if (armor != null) tag.setTag(animals$TAG, armor.writeToNBT(new NBTTagCompound()));
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void animals$read(NBTTagCompound tag, CallbackInfo ci) {
        if (this.animals$canWearArmor())
            this.animals$setArmor(ItemStack.loadItemStackFromNBT(tag.getCompoundTag(animals$TAG)));
    }

    @ModifyReturnValue(method = "getHurtSound", at = @At("RETURN"))
    private String animals$hitArmor(String sound) {
        if (!this.animals$absorbed) return sound;
        this.animals$absorbed = false;
        return "retromcrenewed:item.wolf_armor.damage";
    }
}
