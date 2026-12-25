package com.marrybye.retromcrenewed.mixins.early.offhand;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/**
 * The slot of the second hand follows those of the armour, as in 26.4. It is not counted by {@code getSizeInventory}:
 * screens of 1.7.10 and its mods find the armour by counting backwards from there.
 */
@Mixin(InventoryPlayer.class)
public abstract class InventoryPlayerMixin implements Offhand.Inventory {

    /** The number under which vanilla saves it since 1.9. */
    @Unique
    private static final byte offhand$NBT_SLOT = -106;

    @Shadow
    public ItemStack[] mainInventory;
    @Shadow
    public int currentItem;
    @Shadow
    public EntityPlayer player;

    /** The item of the main hand while the hands are exchanged. */
    @Unique
    private ItemStack offhand$stack;
    @Unique
    private boolean offhand$active;
    @Unique
    private int offhand$exchanged;

    @Override
    public ItemStack offhand$get() {
        return this.offhand$active ? this.mainInventory[this.offhand$exchanged] : this.offhand$stack;
    }

    @Override
    public void offhand$set(ItemStack stack) {
        if (this.offhand$active) this.mainInventory[this.offhand$exchanged] = stack;
        else this.offhand$stack = stack;
    }

    @Override
    public boolean offhand$isActive() {
        return this.offhand$active;
    }

    @Override
    public void offhand$setActive(boolean active) {
        if (active == this.offhand$active) return;
        if (active)
            this.offhand$exchanged = Math.max(0, Math.min(this.currentItem, InventoryPlayer.getHotbarSize() - 1));
        ItemStack stack = this.mainInventory[this.offhand$exchanged];
        this.mainInventory[this.offhand$exchanged] = this.offhand$stack;
        this.offhand$stack = stack;
        this.offhand$active = active;
    }

    @Unique
    private boolean offhand$isSlot(int slot) {
        return slot == Offhand.getSlot((InventoryPlayer) (Object) this);
    }

    @Inject(method = "getStackInSlot", at = @At("HEAD"), cancellable = true)
    private void offhand$getStack(int slot, CallbackInfoReturnable<ItemStack> cir) {
        if (offhand$isSlot(slot)) cir.setReturnValue(offhand$get());
    }

    @Inject(method = "setInventorySlotContents", at = @At("HEAD"), cancellable = true)
    private void offhand$setStack(int slot, ItemStack stack, CallbackInfo ci) {
        if (!offhand$isSlot(slot)) return;
        offhand$set(stack);
        ci.cancel();
    }

    @Inject(method = "getStackInSlotOnClosing", at = @At("HEAD"), cancellable = true)
    private void offhand$takeStack(int slot, CallbackInfoReturnable<ItemStack> cir) {
        if (!offhand$isSlot(slot)) return;
        cir.setReturnValue(offhand$get());
        offhand$set(null);
    }

    @Inject(method = "decrStackSize", at = @At("HEAD"), cancellable = true)
    private void offhand$splitStack(int slot, int count, CallbackInfoReturnable<ItemStack> cir) {
        if (!offhand$isSlot(slot)) return;
        ItemStack stack = offhand$get();
        if (stack == null || stack.stackSize <= count) {
            offhand$set(null);
            cir.setReturnValue(stack);
        } else {
            cir.setReturnValue(stack.splitStack(count));
        }
    }

    @ModifyReturnValue(method = "hasItemStack", at = @At("RETURN"))
    private boolean offhand$hasStack(boolean found, ItemStack stack) {
        ItemStack offhand = offhand$get();
        return found || offhand != null && offhand.isItemEqual(stack);
    }

    @ModifyReturnValue(method = "hasItem", at = @At("RETURN"))
    private boolean offhand$hasItem(boolean found, Item item) {
        ItemStack offhand = offhand$get();
        return found || offhand != null && offhand.getItem() == item;
    }

    /** Arrows are taken from the second hand first: Player.getProjectile of 26.4. */
    @Inject(method = "consumeInventoryItem", at = @At("HEAD"), cancellable = true)
    private void offhand$consume(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (this.offhand$stack == null || this.offhand$stack.getItem() != item) return;
        if (--this.offhand$stack.stackSize <= 0) this.offhand$stack = null;
        cir.setReturnValue(true);
    }

    /** Collected items join those in the hands first: Inventory.getSlotWithRemainingSpace of 26.4. */
    @Inject(method = "storePartialItemStack", at = @At("HEAD"), cancellable = true)
    private void offhand$collect(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        ItemStack offhand = this.offhand$stack;
        if (!offhand$fits(offhand, stack) || offhand$fits(((InventoryPlayer) (Object) this).getCurrentItem(), stack))
            return;
        int moved = Math.min(stack.stackSize, offhand.getMaxStackSize() - offhand.stackSize);
        offhand.stackSize += moved;
        offhand.animationsToGo = 5;
        cir.setReturnValue(stack.stackSize - moved);
    }

    @Unique
    private static boolean offhand$fits(ItemStack slot, ItemStack stack) {
        return slot != null && slot.isStackable()
            && slot.stackSize < slot.getMaxStackSize()
            && slot.isItemEqual(stack)
            && ItemStack.areItemStackTagsEqual(slot, stack);
    }

    @ModifyReturnValue(method = "clearInventory", at = @At("RETURN"))
    private int offhand$clear(int count, Item item, int damage) {
        ItemStack stack = offhand$get();
        if (stack == null || item != null && stack.getItem() != item || damage > -1 && stack.getItemDamage() != damage)
            return count;
        offhand$set(null);
        return count + stack.stackSize;
    }

    /** Maps are told that they are held, so that they are drawn further. */
    @Inject(method = "decrementAnimations", at = @At("TAIL"))
    private void offhand$tick(CallbackInfo ci) {
        ItemStack stack = offhand$get();
        if (stack != null) stack.updateAnimation(
            this.player.worldObj,
            this.player,
            Offhand.getSlot((InventoryPlayer) (Object) this),
            stack.getItem() instanceof ItemMap);
    }

    @Inject(method = "dropAllItems", at = @At("TAIL"))
    private void offhand$drop(CallbackInfo ci) {
        if (offhand$get() == null) return;
        this.player.func_146097_a(offhand$get(), true, false);
        offhand$set(null);
    }

    @Inject(method = "copyInventory", at = @At("TAIL"))
    private void offhand$copy(InventoryPlayer other, CallbackInfo ci) {
        offhand$set(ItemStack.copyItemStack(((Offhand.Inventory) other).offhand$get()));
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void offhand$save(NBTTagList list, CallbackInfoReturnable<NBTTagList> cir) {
        ItemStack stack = offhand$get();
        if (stack == null) return;
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("Slot", offhand$NBT_SLOT);
        stack.writeToNBT(tag);
        list.appendTag(tag);
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void offhand$load(NBTTagList list, CallbackInfo ci) {
        offhand$set(null);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            if (tag.getByte("Slot") == offhand$NBT_SLOT) offhand$set(ItemStack.loadItemStackFromNBT(tag));
        }
    }
}
