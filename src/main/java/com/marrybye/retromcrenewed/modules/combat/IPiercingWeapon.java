package com.marrybye.retromcrenewed.modules.combat;

import net.minecraft.entity.player.EntityPlayer;

/**
 * An item with the component piercing_weapon of 26.4: a left click is an attack of its own, whatever is in front of the
 * player, and blocks cannot be mined with it.
 */
public interface IPiercingWeapon {

    /** Attacks per second. */
    float getAttackSpeed();

    /** Client only: the left click. */
    void onLeftClick(EntityPlayer player);
}
