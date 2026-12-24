package com.marrybye.retromcrenewed.modules.village.raid;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.village.entity.RaiderData;
import com.marrybye.retromcrenewed.modules.workstations.block.BellListener;

/** Villagers hide from a rung bell, and it shows the raiders around it. */
public final class VillageBell implements BellListener {

    @Override
    public void onRing(World world, double x, double y, double z) {
        VillageRaids.alarm(world, x, y, z);
    }

    @Override
    public boolean isRaider(EntityLivingBase entity) {
        return RaiderData.isRaider(entity);
    }
}
