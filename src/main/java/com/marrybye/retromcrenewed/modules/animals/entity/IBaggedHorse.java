package com.marrybye.retromcrenewed.modules.animals.entity;

import com.marrybye.retromcrenewed.common.mount.MountChest;

/** Every horse of the game itself. */
public interface IBaggedHorse {

    /** The place for saddlebags. Null for donkeys, mules, undead horses and those of other mods. */
    MountChest animals$getBags();
}
