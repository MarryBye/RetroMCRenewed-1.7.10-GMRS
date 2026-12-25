package com.marrybye.retromcrenewed.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

/**
 * An entity with several riders. 1.7.10 knows only one, who sits on the entity itself; the others each sit on an
 * {@link EntitySeat}.
 */
public interface ISeatVehicle {

    /** A seat of this vehicle exists. Called again and again. */
    void setSeat(EntitySeat seat);

    /** @param seat number of the seat, from 1; 0 is the vehicle itself */
    void placePassenger(Entity rider, int seat);

    /** Puts a rider who has left somewhere. False leaves that to the game. */
    boolean dismount(EntityLivingBase rider);
}
