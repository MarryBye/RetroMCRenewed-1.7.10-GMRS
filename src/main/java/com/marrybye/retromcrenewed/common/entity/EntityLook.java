package com.marrybye.retromcrenewed.common.entity;

import net.minecraft.entity.Entity;

/** Which of its textures a mob has. The number is saved with the mob, the mobs module gives it a meaning. */
public final class EntityLook {

    private static final String TAG = "oceansandcaves.look";

    private EntityLook() {}

    public static boolean isChosen(Entity entity) {
        return entity.getEntityData()
            .hasKey(TAG);
    }

    public static int get(Entity entity) {
        return entity.getEntityData()
            .getByte(TAG);
    }

    /** Before the mob joins the world, or everybody who sees it already keeps the old look. */
    public static void set(Entity entity, int look) {
        entity.getEntityData()
            .setByte(TAG, (byte) look);
    }
}
