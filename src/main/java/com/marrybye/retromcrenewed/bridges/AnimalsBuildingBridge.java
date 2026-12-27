package com.marrybye.retromcrenewed.bridges;

import com.marrybye.retromcrenewed.modules.animals.block.TileEntityBeehive;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;
import com.marrybye.retromcrenewed.modules.building.block.BlockCampfire;
import com.marrybye.retromcrenewed.modules.building.block.BlockSweetBerryBush;

/** Campfires calm bees, and the thorns of berries do not hurt them. */
public final class AnimalsBuildingBridge implements IBridge {

    @Override
    public void connect() {
        TileEntityBeehive.setSmoke(BlockCampfire::isInSmoke);
        BlockSweetBerryBush.addImmune(EntityBee.class);
    }
}
