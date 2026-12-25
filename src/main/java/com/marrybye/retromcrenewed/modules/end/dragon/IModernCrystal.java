package com.marrybye.retromcrenewed.modules.end.dragon;

import net.minecraft.util.ChunkCoordinates;

/** What end crystals learned with 1.9; every EntityEnderCrystal implements it. */
public interface IModernCrystal {

    /** Where the beam goes, or null. */
    ChunkCoordinates getBeamTarget();

    void setBeamTarget(ChunkCoordinates target);

    boolean showsBottom();

    void setShowsBottom(boolean shows);

    /** Nothing destroys the crystals of new pillars before the dragon is there. */
    void setProtected(boolean isProtected);
}
