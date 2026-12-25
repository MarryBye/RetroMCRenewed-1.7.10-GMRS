package com.marrybye.retromcrenewed.common.block;

import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** A block that notices what hits it: {@code BlockBehaviour.onProjectileHit} of 26.4. */
public interface IProjectileTarget {

    /** @param side the side of the block that was hit */
    void onProjectileHit(World world, int x, int y, int z, Entity projectile, Vec3 hit, int side);
}
