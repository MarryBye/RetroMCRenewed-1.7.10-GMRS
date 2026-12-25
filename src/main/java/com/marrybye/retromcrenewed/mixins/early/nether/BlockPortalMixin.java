package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.block.BlockPortal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nether.NetherConfig;
import com.marrybye.retromcrenewed.modules.nether.ReturnPortals;

@Mixin(BlockPortal.class)
public class BlockPortalMixin {

    @Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"))
    private void nether$enter(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
        if (NetherConfig.linkPortals && entity instanceof EntityPlayerMP player && player.ridingEntity == null)
            ReturnPortals.enter(player, world, x, y, z);
    }
}
