package com.marrybye.retromcrenewed.modules.village.ai;

import net.minecraft.entity.IRangedAttackMob;

/** A mob that {@link EntityAICrossbowAttack} lets shoot. */
public interface ICrossbowMob extends IRangedAttackMob {

    void setAggressive(boolean aggressive);

    void setChargingCrossbow(boolean charging);
}
