package com.marrybye.retromcrenewed.bridges;

import com.marrybye.retromcrenewed.modules.depths.world.LargeOreVeins;
import com.marrybye.retromcrenewed.modules.ores.world.WorldGenOres;

/** Large veins consist of the ores for the rock around them. */
public final class DepthsOresBridge implements IBridge {

    @Override
    public void connect() {
        LargeOreVeins.setOres(WorldGenOres::place);
    }
}
