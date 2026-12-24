package com.marrybye.retromcrenewed.common.client.animation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The poses of all modules in a fixed order. A later one wins when two want the same limb. */
public final class BipedAnimations {

    public enum Order {
        /** Using an item: eating, throwing a trident. */
        USE_ITEM,
        /** Moving the whole body: swimming, crawling, crouching. */
        MOVE,
        /** Keeping an item ready: shields, crossbows. */
        HOLD_ITEM,
        /** Small differences between the vanilla and the modern model. */
        MODEL
    }

    private static final class Entry {

        final Order order;
        final BipedAnimation animation;

        Entry(Order order, BipedAnimation animation) {
            this.order = order;
            this.animation = animation;
        }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private BipedAnimations() {}

    /** Only while the game starts. Animations of the same order run as they were registered. */
    public static void register(Order order, BipedAnimation animation) {
        ENTRIES.add(new Entry(order, animation));
        ENTRIES.sort(Comparator.comparing(entry -> entry.order));
    }

    public static void before(BipedPose pose) {
        for (Entry entry : ENTRIES) entry.animation.before(pose);
    }

    public static void beforeSwing(BipedPose pose) {
        for (Entry entry : ENTRIES) entry.animation.beforeSwing(pose);
    }

    public static void after(BipedPose pose) {
        pose.restoreHeldItems();
        for (Entry entry : ENTRIES) entry.animation.after(pose);
    }
}
