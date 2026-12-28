package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/** Finds places for a tooltip and what belongs to it, all on the screen and beside the mouse. */
final class TooltipLayout {

    /** From the mouse to the frame, as in the game. */
    private static final int BESIDE_MOUSE = 8;
    private static final int ABOVE_MOUSE = 16;
    static final int MARGIN = 2;
    static final int GAP = 2;
    /** Text is broken at this width even where there is more room, because longer lines are hard to read. */
    private static final int WIDEST = 240;

    /** Letters are sharp if each of their points is a whole number of pixels, so sizes close to that become it. */
    private static final float NEAR = 0.06F;

    private final int width;
    private final int height;
    private final int mouseX;
    private final int mouseY;
    private final boolean prefersLeft;
    private final List<Rectangle> placed = new ArrayList<>();
    /** Whether the first box is on the left side of the mouse. */
    private boolean isLeft;

    TooltipLayout(int width, int height, int mouseX, int mouseY, boolean prefersLeft) {
        this.width = width;
        this.height = height;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.prefersLeft = prefersLeft;
    }

    /** @param guiScale pixels in one unit of the screen */
    static float getSize(int percent, int guiScale) {
        // Letters whose points are smaller than a pixel cannot be read.
        float wanted = Math.max(percent / 100F, 1F / guiScale);
        float sharp = Math.max(1, Math.round(wanted * guiScale)) / (float) guiScale;
        return Math.abs(sharp - wanted) <= NEAR ? sharp : wanted;
    }

    private int getRoom(boolean left) {
        return (left ? this.mouseX : this.width - this.mouseX) - BESIDE_MOUSE - MARGIN;
    }

    /** The widest frame of a tooltip with text. */
    int getWidest() {
        return Math.min(WIDEST, Math.max(getRoom(true), getRoom(false)));
    }

    int getHighest() {
        return this.height - 2 * MARGIN;
    }

    private static int clamp(int value, int size, int room) {
        return Math.max(MARGIN, Math.min(value, room - size - MARGIN));
    }

    Rectangle placeFirst(int boxWidth, int boxHeight) {
        boolean fitsLeft = boxWidth <= getRoom(true);
        boolean fitsRight = boxWidth <= getRoom(false);
        if (fitsLeft == fitsRight) this.isLeft = fitsLeft ? this.prefersLeft : getRoom(true) > getRoom(false);
        else this.isLeft = fitsLeft;
        int x = this.isLeft ? this.mouseX - BESIDE_MOUSE - boxWidth : this.mouseX + BESIDE_MOUSE;
        return add(
            new Rectangle(
                clamp(x, boxWidth, this.width),
                clamp(this.mouseY - ABOVE_MOUSE, boxHeight, this.height),
                boxWidth,
                boxHeight));
    }

    /** Away from the mouse, or else below or above the boxes, or on the other side of the mouse. Null without room. */
    Rectangle placeNext(int boxWidth, int boxHeight) {
        Rectangle all = new Rectangle(this.placed.get(0));
        for (Rectangle box : this.placed) all = all.union(box);
        Rectangle first = this.placed.get(0);
        int away = this.isLeft ? all.x - GAP - boxWidth : all.x + all.width + GAP;
        int beside = this.isLeft ? this.mouseX + BESIDE_MOUSE : this.mouseX - BESIDE_MOUSE - boxWidth;
        int aligned = clamp(this.isLeft ? first.x + first.width - boxWidth : first.x, boxWidth, this.width);
        int top = clamp(first.y, boxHeight, this.height);
        int[][] places = { { away, top }, { aligned, all.y + all.height + GAP }, { aligned, all.y - GAP - boxHeight },
            { beside, top } };
        for (int[] place : places) {
            Rectangle box = new Rectangle(place[0], place[1], boxWidth, boxHeight);
            if (isFree(box)) return add(box);
        }
        return null;
    }

    private boolean isFree(Rectangle box) {
        return box.x >= MARGIN && box.y >= MARGIN
            && box.x + box.width <= this.width - MARGIN
            && box.y + box.height <= this.height - MARGIN
            && !box.contains(this.mouseX, this.mouseY)
            && this.placed.stream()
                .noneMatch(box::intersects);
    }

    private Rectangle add(Rectangle box) {
        this.placed.add(box);
        return box;
    }
}
