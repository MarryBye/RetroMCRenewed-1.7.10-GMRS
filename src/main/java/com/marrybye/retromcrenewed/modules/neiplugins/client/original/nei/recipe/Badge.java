package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.Arrays;
import java.util.List;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.NEIClientUtils;

/** What a slot of a recipe says about its item: how likely it is, or that it stays. */
public class Badge {

    public final String text;
    public final List<String> tooltip;
    /** Read by our side: 1 if it says nothing about this. */
    public final float chance;

    private Badge(String text, float chance, String... tooltip) {
        this.text = text;
        this.chance = chance;
        this.tooltip = Arrays.asList(tooltip);
    }

    public Badge(String text, String... tooltip) {
        this(text, 1, tooltip);
    }

    public static Badge notConsumed() {
        return new Badge("NC", 0);
    }

    public static Badge notConsumedParallel() {
        return notConsumed();
    }

    public static Badge consumeChance(float chance) {
        return new Badge("", chance);
    }

    public static Badge outputChance(float chance) {
        return new Badge("", chance);
    }

    public Badge setAlignment(NEIClientUtils.Alignment alignment) {
        return this;
    }

    public Badge setShadow(boolean shadow) {
        return this;
    }
}
