package com.marrybye.retromcrenewed.modules.workstations.block;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

/** What a rung bell means to the inhabitants of a village. */
public interface BellListener {

    /** On both sides. */
    void onRing(World world, double x, double y, double z);

    /** Whether the bell shows this entity to the ringer. */
    boolean isRaider(EntityLivingBase entity);
}
