package com.marrybye.retromcrenewed.modules.animals.entity;

import net.minecraft.item.ItemStack;

/** Every wolf of the game itself. */
public interface IArmoredWolf {

    /** Whether it has a place for armor. Wolves of other mods do not. */
    boolean animals$canWearArmor();

    ItemStack animals$getArmor();

    void animals$setArmor(ItemStack armor);

    /** The armor has taken the damage of the hit that comes to an end now. */
    void animals$setAbsorbed();
}
