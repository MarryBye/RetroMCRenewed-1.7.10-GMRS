package com.marrybye.retromcrenewed.common.leash;

/** Something on a leash that is no mob. 1.7.10 has the leash of mobs in {@code EntityLiving}. */
public interface ILeashed extends ILeashable {

    Leash getLeash();
}
