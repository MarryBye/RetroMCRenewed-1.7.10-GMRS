package com.marrybye.retromcrenewed.mixins.early.workstations;

import net.minecraft.block.BlockEnchantmentTable;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationGuis;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationsConfig;

@Mixin(BlockEnchantmentTable.class)
public abstract class BlockEnchantmentTableMixin {

    @WrapOperation(
        method = "onBlockActivated",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;displayGUIEnchantment(IIILjava/lang/String;)V"))
    private void workstations$openModern(EntityPlayer player, int x, int y, int z, String name,
        Operation<Void> original) {
        if (WorkstationsConfig.modernEnchanting) {
            player.openGui(RetroMCRenewed.instance, WorkstationGuis.GUI_ENCHANTING_TABLE, player.worldObj, x, y, z);
        } else original.call(player, x, y, z, name);
    }
}
