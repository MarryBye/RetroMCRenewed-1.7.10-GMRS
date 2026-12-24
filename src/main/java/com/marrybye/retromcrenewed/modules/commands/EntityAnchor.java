package com.marrybye.retromcrenewed.modules.commands;

import java.util.Locale;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/** The part of an entity that a place refers to. */
public enum EntityAnchor {

    FEET,
    EYES;

    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Vec3 apply(Entity entity) {
        Vec3 feet = CommandSource.feet(entity);
        return this == FEET ? feet : feet.addVector(0.0D, entity.getEyeHeight(), 0.0D);
    }

    public Vec3 apply(CommandSource source) {
        Entity entity = source.getEntity();
        Vec3 at = source.getPosition();
        return this == FEET || entity == null ? at : at.addVector(0.0D, entity.getEyeHeight(), 0.0D);
    }

    public static Vec2 lookAt(Vec3 from, Vec3 to) {
        double x = to.xCoord - from.xCoord;
        double y = to.yCoord - from.yCoord;
        double z = to.zCoord - from.zCoord;
        double flat = Math.sqrt(x * x + z * z);
        return new Vec2(
            MathHelper.wrapAngleTo180_float((float) -(Math.atan2(y, flat) * 180.0D / Math.PI)),
            MathHelper.wrapAngleTo180_float((float) (Math.atan2(z, x) * 180.0D / Math.PI) - 90.0F));
    }
}
