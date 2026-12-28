package com.marrybye.retromcrenewed.bridges;

import com.marrybye.retromcrenewed.api.info.MobDrop;
import com.marrybye.retromcrenewed.api.info.MobDrops;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityGuardian;
import com.marrybye.retromcrenewed.modules.trims.TrimPattern;
import com.marrybye.retromcrenewed.modules.trims.TrimsModule;

/** Elder guardians drop the template of the tide. */
public final class TrimsOceanBridge implements IBridge {

    private static final float CHANCE = 0.2F;

    @Override
    public void connect() {
        MobDrops.add(
            EntityGuardian.class,
            MobDrop.of(() -> TrimsModule.get(TrimPattern.TIDE, 1))
                .chance(CHANCE)
                .only(guardian -> ((EntityGuardian) guardian).isElder()));
    }
}
