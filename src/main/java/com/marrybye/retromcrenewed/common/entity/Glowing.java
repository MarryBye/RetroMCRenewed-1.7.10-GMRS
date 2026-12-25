package com.marrybye.retromcrenewed.common.entity;

import net.minecraft.entity.Entity;

/** Whether an entity has an outline: the flag of 26.4, whose bit is free in 1.7.10 too. */
public final class Glowing {

    /** Bit of the shared flags. */
    public static final int FLAG = 6;

    private Glowing() {}

    public static boolean isGlowing(Entity entity) {
        return (entity.getDataWatcher()
            .getWatchableObjectByte(0) & 1 << FLAG) != 0;
    }

    public static void setGlowing(Entity entity, boolean glowing) {
        if (isGlowing(entity) == glowing) return;
        byte flags = entity.getDataWatcher()
            .getWatchableObjectByte(0);
        entity.getDataWatcher()
            .updateObject(0, (byte) (glowing ? flags | 1 << FLAG : flags & ~(1 << FLAG)));
    }
}
