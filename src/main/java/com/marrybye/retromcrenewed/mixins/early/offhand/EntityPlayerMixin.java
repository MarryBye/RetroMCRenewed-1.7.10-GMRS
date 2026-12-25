package com.marrybye.retromcrenewed.mixins.early.offhand;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** Remembers the hand that uses an item, and lets the item work in that hand. */
@Mixin(EntityPlayer.class)
public abstract class EntityPlayerMixin extends EntityLivingBase implements Offhand.User {

    /** A free bit of the options of the player, for the clients of other players. */
    @Unique
    private static final int offhand$WATCHER = 16;
    @Unique
    private static final int offhand$USING = 1 << 6;

    @Shadow
    public InventoryPlayer inventory;

    @Unique
    private boolean offhand$using;
    @Unique
    private boolean offhand$swinging;

    private EntityPlayerMixin(World world) {
        super(world);
    }

    @Unique
    private EntityPlayer offhand$self() {
        return (EntityPlayer) (Object) this;
    }

    @Override
    public boolean offhand$isUsing() {
        return this.offhand$using;
    }

    @Override
    public boolean offhand$isShownUsing() {
        return (this.dataWatcher.getWatchableObjectByte(offhand$WATCHER) & offhand$USING) != 0;
    }

    @Unique
    private void offhand$setUsing(boolean using) {
        this.offhand$using = using;
        if (this.worldObj.isRemote) return;
        byte options = this.dataWatcher.getWatchableObjectByte(offhand$WATCHER);
        byte changed = (byte) (using ? options | offhand$USING : options & ~offhand$USING);
        if (changed != options) this.dataWatcher.updateObject(offhand$WATCHER, changed);
    }

    @Override
    public boolean offhand$isSwinging() {
        return this.offhand$swinging;
    }

    @Override
    public void offhand$setSwinging(boolean swinging) {
        this.offhand$swinging = swinging;
    }

    @Inject(method = "setItemInUse", at = @At("HEAD"))
    private void offhand$startUse(ItemStack stack, int duration, CallbackInfo ci) {
        offhand$setUsing(Offhand.isActive(offhand$self()));
    }

    @Inject(method = "clearItemInUse", at = @At("RETURN"))
    private void offhand$endUse(CallbackInfo ci) {
        offhand$setUsing(false);
    }

    @ModifyExpressionValue(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;getCurrentItem()Lnet/minecraft/item/ItemStack;",
            ordinal = 0))
    private ItemStack offhand$itemOfUse(ItemStack held) {
        return this.offhand$using ? Offhand.getItem(offhand$self()) : held;
    }

    @WrapOperation(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/Item;onUsingTick(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;I)V",
            remap = false))
    private void offhand$tickUse(Item item, ItemStack stack, EntityPlayer player, int count, Operation<Void> original) {
        Offhand.run(player, offhand$isUsing(), () -> original.call(item, stack, player, count));
    }

    @WrapMethod(method = "onItemUseFinish")
    private void offhand$finishUse(Operation<Void> original) {
        Offhand.run(offhand$self(), offhand$isUsing(), original::call);
    }

    @WrapMethod(method = "stopUsingItem")
    private void offhand$stopUse(Operation<Void> original) {
        Offhand.run(offhand$self(), offhand$isUsing(), original::call);
    }
}
