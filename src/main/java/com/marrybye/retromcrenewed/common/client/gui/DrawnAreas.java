package com.marrybye.retromcrenewed.common.client.gui;

import java.awt.Rectangle;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/**
 * What a screen draws outside of its window: tabs, panels of upgrades and whatever else mods paint without telling
 * anybody; and the small things that it draws inside, which may be buttons. Only textures count, and only in the layers
 * that belong to the screen itself, so neither items nor tooltips.
 */
public final class DrawnAreas {

    /** Numbers of a vertex and a rectangle in the buffer of the tessellator. */
    private static final int VERTEX = 8;
    private static final int QUAD = 4 * VERTEX;
    /** Something that moves is an animation or follows the mouse. */
    private static final int STEADY_FRAMES = 3;
    /** Letters are smaller, and a text beside the window is no reason to make room. */
    private static final int LEAST = 10;
    /** The background of the whole screen is none of its parts. */
    private static final int MOST = 90;
    /** Larger things inside of the window are its background. */
    private static final int LARGEST_WIDGET = 100;

    /** Of its own, so that the rest works without the library of the game. */
    private static final class Matrix {

        private static final FloatBuffer VALUES = BufferUtils.createFloatBuffer(16);
    }

    private static final List<Rectangle> DRAWN = new ArrayList<>();
    /** They only become more while the screen is open: bars that grow must not push anything around. */
    private static final Set<Rectangle> WIDGETS = new HashSet<>();
    private static GuiContainer screen;
    private static Rectangle window;
    private static boolean isRecording;
    private static int paused;
    private static List<Rectangle> last = Collections.emptyList();
    private static List<Rectangle> steady = Collections.emptyList();
    private static int frames;

    private DrawnAreas() {}

    public static boolean isRecording() {
        return isRecording && paused == 0;
    }

    /** While this layer of the screen is drawn. */
    public static void record(GuiContainer gui, Rectangle inside, Runnable layer) {
        boolean before = isRecording;
        begin(gui, inside);
        try {
            layer.run();
        } finally {
            isRecording = before;
        }
    }

    static void end() {
        isRecording = false;
    }

    static void begin(GuiContainer gui, Rectangle inside) {
        if (screen != gui) {
            screen = gui;
            last = steady = Collections.emptyList();
            frames = 0;
            WIDGETS.clear();
        }
        window = inside;
        isRecording = true;
    }

    /** What is drawn meanwhile is a tooltip or something of ours. */
    public static void pause(Runnable drawing) {
        paused++;
        try {
            drawing.run();
        } finally {
            paused--;
        }
    }

    public static void drawn(int[] vertices, int count, boolean hasTexture) {
        FloatBuffer matrix = Matrix.VALUES;
        matrix.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, matrix);
        add(vertices, count, hasTexture, matrix.get(0), matrix.get(5), matrix.get(12), matrix.get(13));
    }

    static void add(int[] vertices, int count, boolean hasTexture, float scaleX, float scaleY, float moveX,
        float moveY) {
        Rectangle full = new Rectangle(0, 0, screen.width, screen.height);
        for (int quad = 0; quad + QUAD <= count * VERTEX; quad += QUAD) {
            float x = Float.intBitsToFloat(vertices[quad]) * scaleX + moveX;
            float y = Float.intBitsToFloat(vertices[quad + 1]) * scaleY + moveY;
            float oppositeX = Float.intBitsToFloat(vertices[quad + 2 * VERTEX]) * scaleX + moveX;
            float oppositeY = Float.intBitsToFloat(vertices[quad + 2 * VERTEX + 1]) * scaleY + moveY;
            Rectangle area = new Rectangle(
                Math.round(Math.min(x, oppositeX)),
                Math.round(Math.min(y, oppositeY)),
                Math.round(Math.abs(oppositeX - x)),
                Math.round(Math.abs(oppositeY - y))).intersection(full);
            if (hasTexture && isPart(area, window, full)) DRAWN.add(area);
            else if (isWidget(area, window)) WIDGETS.add(area);
        }
    }

    static boolean isPart(Rectangle area, Rectangle inside, Rectangle full) {
        if (area.isEmpty() || inside.contains(area)) return false;
        if (area.width < LEAST && area.height < LEAST) return false;
        return area.width * 100 < full.width * MOST || area.height * 100 < full.height * MOST;
    }

    static boolean isWidget(Rectangle area, Rectangle inside) {
        return !area.isEmpty() && inside.contains(area)
            && area.width <= LARGEST_WIDGET
            && area.height <= LARGEST_WIDGET;
    }

    /** Buttons, slots, letters and whatever else is drawn inside of the window. */
    public static Collection<Rectangle> getWidgets(GuiContainer gui) {
        return screen == gui ? WIDGETS : Collections.emptySet();
    }

    /** After the screen has been drawn. */
    public static void finish(GuiContainer gui) {
        if (screen != gui) return;
        List<Rectangle> now = join(DRAWN);
        DRAWN.clear();
        frames = now.equals(last) ? frames + 1 : 0;
        last = now;
        if (frames >= STEADY_FRAMES) steady = now;
    }

    /** Areas that touch each other are one. */
    static List<Rectangle> join(List<Rectangle> areas) {
        List<Rectangle> joined = new ArrayList<>();
        for (Rectangle area : areas) {
            Rectangle sum = new Rectangle(area);
            for (int i = 0; i < joined.size(); i++) {
                Rectangle other = joined.get(i);
                // Two that only touch at a corner would take away much more than they need.
                if (!other.intersects(sum) || !isTight(other, sum)) continue;
                sum = sum.union(other);
                joined.remove(i);
                i = -1;
            }
            joined.add(sum);
        }
        return joined;
    }

    private static boolean isTight(Rectangle first, Rectangle second) {
        Rectangle union = first.union(second);
        Rectangle shared = first.intersection(second);
        int covered = first.width * first.height + second.width * second.height - shared.width * shared.height;
        return union.width * union.height <= covered * 5 / 4;
    }

    public static List<Rectangle> get(GuiContainer gui) {
        return screen == gui ? steady : Collections.emptyList();
    }
}
