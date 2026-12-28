package com.marrybye.retromcrenewed.modules.nature.client;

/** The size of the picture around the view, which grows in the first moments: Gui.scopeScale of 26.4. */
final class ScopeFrame {

    private static final float SMALLEST = 0.5F;
    private static final float LARGEST = 1.125F;
    private static final double TICK = 50_000_000;

    private float scale = SMALLEST;
    private long lastFrame;

    void reset() {
        this.scale = SMALLEST;
    }

    /**
     * @param now nanoseconds of any clock. Whatever it says, the picture has to stay a hole: everything around it is
     *            black.
     */
    float update(long now) {
        double ticks = Math.max(0, Math.min(1, (now - this.lastFrame) / TICK));
        this.lastFrame = now;
        this.scale += (LARGEST - this.scale) * (float) (0.5 * ticks);
        return this.scale;
    }
}
