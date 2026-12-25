package com.marrybye.retromcrenewed.modules.accessories;

import java.util.Locale;
import java.util.function.Predicate;

import net.minecraft.item.ItemStack;

/** The slots of this mod for accessories. Their order is the one in which they are saved: new ones go to the end. */
public enum WornSlot {

    SPYGLASS(BodyPart.HEAD, AccessoryItems::isSpyglass, false),
    QUIVER(BodyPart.CHEST, AccessoryItems::isQuiver, true),
    CLOCK(BodyPart.LEGS, AccessoryItems::isClock, true),
    BELT(BodyPart.LEGS, AccessoryItems::isBelt, true),
    /** This and the following ones hang on a belt. */
    LANTERN(BodyPart.LEGS, AccessoryItems::isLantern, true),
    LEFT_BUNDLE(BodyPart.LEGS, AccessoryItems::isBundle, true),
    RIGHT_BUNDLE(BodyPart.LEGS, AccessoryItems::isBundle, true);

    public final BodyPart part;
    public final Predicate<ItemStack> items;
    /** Whether there is something to see that can be hidden. */
    public final boolean canHide;

    WornSlot(BodyPart part, Predicate<ItemStack> items, boolean canHide) {
        this.part = part;
        this.items = items;
        this.canHide = canHide;
    }

    public boolean isOnBelt() {
        return ordinal() >= LANTERN.ordinal();
    }

    public String getName() {
        return name().toLowerCase(Locale.ENGLISH);
    }
}
