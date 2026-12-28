package com.marrybye.retromcrenewed.modules.hud.client;

/** Room for the texts above the hotbar if there are many rows of hearts, armour and food. */
public final class HudRows {

    /** Where the texts end, above the lower edge of the screen: the name of the held item, and messages. */
    public static final int NAME = 51;
    public static final int MESSAGE = 44;
    private static final int ROW = 10;

    private HudRows() {}

    /** @param next where the next row of the bars would begin */
    public static int getTextShift(int next, int textEnd) {
        return Math.max(0, next - ROW + 1 - textEnd);
    }
}
