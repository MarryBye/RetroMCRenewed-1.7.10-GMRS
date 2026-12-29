package com.marrybye.retromcrenewed.common.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;

/** What the use key does with the thing that the player looks at. One hint is shown at a time, of the first source. */
public final class UseHints {

    @FunctionalInterface
    public interface Source {

        /**
         * @param target the block or entity in reach, or null
         * @return the text, or null if there is nothing to do
         */
        String find(Minecraft mc, MovingObjectPosition target);
    }

    /** Those with an option of their own. */
    private static final List<Source> FIRST = new ArrayList<>();
    private static final List<Source> SOURCES = new ArrayList<>();

    private UseHints() {}

    public static void add(Source source) {
        SOURCES.add(source);
    }

    /** Before all others, and with an option of its own that decides about it. */
    public static void addFirst(Source source) {
        FIRST.add(source);
    }

    public static String find(Minecraft mc, boolean all) {
        MovingObjectPosition target = mc.objectMouseOver;
        if (target != null && target.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) target = null;
        String text = find(FIRST, mc, target);
        return text == null && all ? find(SOURCES, mc, target) : text;
    }

    private static String find(List<Source> sources, Minecraft mc, MovingObjectPosition target) {
        for (Source source : sources) {
            String text = source.find(mc, target);
            if (text != null) return text;
        }
        return null;
    }
}
