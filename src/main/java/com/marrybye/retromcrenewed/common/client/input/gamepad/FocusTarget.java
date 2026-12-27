package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.List;

/**
 * One focusable UI element (button, inventory slot, tab, config row, toggle, etc.) for spatial gamepad navigation.
 */
public final class FocusTarget {

    public final String id;
    public final int x;
    public final int y;
    public final int width;
    public final int height;

    public FocusTarget(String id, int x, int y, int width, int height) {
        this.id = id == null ? "" : id;
        this.x = x;
        this.y = y;
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
    }

    public int centerX() {
        return this.x + this.width / 2;
    }

    public int centerY() {
        return this.y + this.height / 2;
    }

    /** The element after something has changed: that with the same name, or else the nearest one. */
    public static FocusTarget findSame(FocusTarget old, List<FocusTarget> targets) {
        for (FocusTarget target : targets) if (target.id.equals(old.id)) return target;
        return findNearest(old, targets);
    }

    /** Null if there are none. */
    public static FocusTarget findNearest(FocusTarget from, List<FocusTarget> targets) {
        FocusTarget nearest = null;
        long least = Long.MAX_VALUE;
        for (FocusTarget target : targets) {
            long x = target.centerX() - from.centerX();
            long y = target.centerY() - from.centerY();
            if (x * x + y * y >= least) continue;
            least = x * x + y * y;
            nearest = target;
        }
        return nearest;
    }

    public boolean overlaps(int otherX, int otherY, int otherWidth, int otherHeight) {
        return this.x < otherX + otherWidth && otherX < this.x + this.width
            && this.y < otherY + otherHeight
            && otherY < this.y + this.height;
    }

    public boolean contains(int px, int py) {
        return px >= this.x && px < this.x + this.width && py >= this.y && py < this.y + this.height;
    }

    /**
     * Spatial directional nearest-neighbor search used by D-Pad and Left Stick menu navigation. Favors elements aligned
     * along {@code (dx, dy)} with a perpendicular distance penalty so grid and list navigation feel natural.
     */
    public static FocusTarget findNext(FocusTarget current, int dx, int dy, List<FocusTarget> candidates) {
        if (candidates == null || candidates.isEmpty()) return null;
        if (current == null || (dx == 0 && dy == 0)) return candidates.get(0);

        int cx = current.centerX();
        int cy = current.centerY();
        FocusTarget best = null;
        double bestScore = Double.MAX_VALUE;

        for (FocusTarget candidate : candidates) {
            if (candidate == current || candidate.id.equals(current.id)) continue;
            int vx = candidate.centerX() - cx;
            int vy = candidate.centerY() - cy;

            int primary = vx * dx + vy * dy;
            if (primary <= 0) continue;

            int secondary = Math.abs(dx != 0 ? vy : vx);
            double score = primary + secondary * 2.5D;
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best != null ? best : current;
    }
}
