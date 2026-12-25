package com.marrybye.retromcrenewed.mixins.early.animals;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemLead;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.leash.Leashes;

@Mixin(ItemLead.class)
public abstract class ItemLeadMixin {

    /** A fence takes everything that the player leads, also boats, and from as far as a leash reaches. */
    @Inject(method = "func_150909_a", at = @At("HEAD"), cancellable = true)
    private static void animals$tie(EntityPlayer player, World world, int x, int y, int z,
        CallbackInfoReturnable<Boolean> cir) {
        if (!Leashes.isEnabled()) return;
        cir.setReturnValue(false);
        List<Entity> leashed = Leashes.findLeashedTo(player, x + 0.5D, y + 0.5D, z + 0.5D);
        if (leashed.isEmpty()) return;
        EntityLeashKnot knot = EntityLeashKnot.getKnotForBlock(world, x, y, z);
        boolean isNew = knot == null;
        if (isNew) knot = EntityLeashKnot.func_110129_a(world, x, y, z);
        if (Leashes.moveAll(leashed, knot)) {
            knot.playSound(Leashes.TIED, 1, 1);
            cir.setReturnValue(true);
        } else if (isNew) knot.setDead();
    }
}
