package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;

/** A line that shows how much of an ore there is at each height, and which height is the best one. */
final class OreChart {

    static final int HEIGHT = 34;
    private static final int ROCK = 0xFF2B2B2B;
    private static final int GRID = 0xFF3C3C3C;
    private static final int AREA = 0x505FB8C8;
    private static final int LINE = 0xFF7FD8E8;
    private static final int BEST = 0xFFFFD34D;
    private static final int CURSOR = 0xFFFFFFFF;
    /** Of the best height: what is below is not worth a place in the chart. */
    private static final double LEAST = 0.01D;
    /** Of the best height: nobody has to look for a better one here. */
    private static final double GOOD = 0.85D;

    private final double[] density;
    private final int width;
    final int min;
    final int max;
    final int best;
    /** Around the best height, where it is nearly as good. */
    final int goodMin;
    final int goodMax;
    /** Heights at the left and at the right end. */
    private final int from;
    private final int to;

    OreChart(double[] density, int width) {
        this.density = density;
        this.width = width;
        int best = 0;
        for (int y = 0; y < density.length; y++) if (density[y] > density[best]) best = y;
        int min = best;
        int max = best;
        for (int y = 0; y < density.length; y++) if (density[y] > density[best] * LEAST) {
            min = Math.min(min, y);
            max = Math.max(max, y);
        }
        // The middle, if several heights are as good.
        int last = best;
        while (last + 1 < density.length && density[last + 1] >= density[best] * 0.999D) last++;
        this.best = (best + last) / 2;
        int low = this.best;
        while (low > min && density[low - 1] >= density[best] * GOOD) low--;
        int high = this.best;
        while (high < max && density[high + 1] >= density[best] * GOOD) high++;
        this.goodMin = low;
        this.goodMax = high;
        this.min = min;
        this.max = max;
        int margin = Math.max(2, (max - min) / 12);
        this.from = Math.max(0, min - margin);
        this.to = Math.max(this.from + 16, Math.min(255, max + margin));
    }

    int getX(double height) {
        return (int) Math.round((height - this.from) * (this.width - 1) / (this.to - this.from));
    }

    int getHeight(int x) {
        int height = (int) Math.round(this.from + (double) x * (this.to - this.from) / (this.width - 1));
        return Math.max(this.from, Math.min(this.to, height));
    }

    /** Compared to the best height. */
    double getShare(int height) {
        return this.density[this.best] == 0 ? 0 : this.density[height] / this.density[this.best];
    }

    double getDensity(int height) {
        return this.density[height];
    }

    double getTotal() {
        double total = 0;
        for (double blocks : this.density) total += blocks;
        return total;
    }

    /** From the top, between two heights as well, so that the line has no steps. */
    int getY(int x) {
        double at = this.from + (double) x * (this.to - this.from) / (this.width - 1);
        int low = Math.max(0, Math.min(254, (int) at));
        double part = Math.min(1, at - low);
        double share = this.getShare(low) * (1 - part) + this.getShare(low + 1) * part;
        return HEIGHT - 3 - (int) Math.round(Math.min(1, share) * (HEIGHT - 7));
    }

    /** @param mouseX -1 if the mouse is somewhere else */
    void draw(DrawContext draw, int mouseX) {
        draw.fill(0, 0, this.width, HEIGHT, ROCK);
        for (int height = (this.from / 16 + 1) * 16; height < this.to; height += 16)
            draw.fill(this.getX(height), 1, this.getX(height) + 1, HEIGHT - 1, GRID);
        int bestX = this.getX(this.best);
        for (int y = 1; y < HEIGHT - 1; y += 3) draw.fill(bestX, y, bestX + 1, y + 1, BEST);
        int before = this.getY(0);
        for (int x = 0; x < this.width; x++) {
            int y = this.getY(x);
            draw.fill(x, y + 1, x + 1, HEIGHT - 1, AREA);
            // Up to the height of the column before it, so that steep parts have no gaps.
            draw.fill(x, Math.min(y, before + (before < y ? 1 : 0)), x + 1, Math.max(y + 1, before), LINE);
            before = y;
        }
        this.drawDot(draw, bestX, BEST);
        if (mouseX < 0 || mouseX >= this.width) return;
        draw.fill(mouseX, 1, mouseX + 1, HEIGHT - 1, 0x80FFFFFF);
        this.drawDot(draw, mouseX, CURSOR);
    }

    private void drawDot(DrawContext draw, int x, int color) {
        int y = this.getY(x);
        draw.fill(Math.max(0, x - 1), y - 1, Math.min(this.width, x + 2), y + 2, color);
    }
}
