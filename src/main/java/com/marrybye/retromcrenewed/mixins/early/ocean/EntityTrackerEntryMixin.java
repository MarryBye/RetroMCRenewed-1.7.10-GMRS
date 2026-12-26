package com.marrybye.retromcrenewed.mixins.early.ocean;

import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.item.ICartographyMap;

/** Maps in item frames are sent by the vanilla item, which does not know the marks of ours. */
@Mixin(EntityTrackerEntry.class)
public class EntityTrackerEntryMixin {

    @WrapOperation(
        method = "sendLocationToAllClients",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemMap;func_150911_c(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/network/Packet;"))
    private Packet ocean$sendMarks(ItemMap vanilla, ItemStack stack, World world, EntityPlayer player,
        Operation<Packet> original) {
        ItemMap map = stack.getItem() instanceof ICartographyMap ? (ItemMap) stack.getItem() : vanilla;
        return original.call(map, stack, world, player);
    }
}
