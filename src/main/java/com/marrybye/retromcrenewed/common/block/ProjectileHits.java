package com.marrybye.retromcrenewed.common.block;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;

public final class ProjectileHits {

    private ProjectileHits() {}

    public static void hit(Entity projectile, MovingObjectPosition hit) {
        if (projectile.worldObj.isRemote || hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK)
            return;
        Block block = projectile.worldObj.getBlock(hit.blockX, hit.blockY, hit.blockZ);
        if (block instanceof IProjectileTarget target) target.onProjectileHit(
            projectile.worldObj,
            hit.blockX,
            hit.blockY,
            hit.blockZ,
            projectile,
            hit.hitVec,
            hit.sideHit);
    }
}
