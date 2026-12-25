package com.marrybye.retromcrenewed.modules.end.dragon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** A way along the three rings of points around the podium, on which the dragon of 26.4 flies. */
final class DragonPath {

    static final int OUTER_RING = 12;
    private static final int MIDDLE_RING = 8;
    private static final int COUNT = 24;
    private static final int LOWEST = 73;
    /** Bit n of entry m: there is a way from m to n. */
    private static final int[] WAYS = { 6146, 8197, 8202, 16404, 32808, 32848, 65696, 131392, 131712, 263424, 526848,
        525313, 1581057, 3166214, 2138120, 6373424, 4358208, 12910976, 9044480, 9706496, 15216640, 13688832, 11763712,
        8257536 };

    private final List<int[]> points;
    private int next;

    private DragonPath(List<int[]> points) {
        this.points = points;
    }

    boolean isDone() {
        return this.next >= this.points.size();
    }

    void skip() {
        this.next++;
    }

    void finish() {
        this.next = this.points.size();
    }

    int[] poll() {
        return this.points.get(this.next++);
    }

    /** The points for an island: outside, in the middle and inside. */
    static int[][] createPoints(World world) {
        int[][] points = new int[COUNT][];
        for (int i = 0; i < COUNT; i++) {
            boolean outer = i < OUTER_RING;
            boolean middle = !outer && i < OUTER_RING + MIDDLE_RING;
            int radius = outer ? 60 : middle ? 40 : 20;
            int index = outer ? i : middle ? i - OUTER_RING : i - OUTER_RING - MIDDLE_RING;
            double angle = 2 * (-Math.PI + Math.PI / (outer ? 12 : middle ? 8 : 4) * index);
            int x = MathHelper.floor_double(radius * Math.cos(angle));
            int z = MathHelper.floor_double(radius * Math.sin(angle));
            int y = world.getTopSolidOrLiquidBlock(x, z) + (middle ? 15 : 5);
            points[i] = new int[] { x, Math.max(LOWEST, y), z };
        }
        return points;
    }

    /** @param first {@link #OUTER_RING} if the dragon does not fly outside any more */
    static int findClosest(int[][] points, int first, double x, double y, double z) {
        int[] from = { MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z) };
        double best = 10000;
        int closest = 0;
        for (int i = first; i < COUNT; i++) {
            double distance = getDistance(points[i], from);
            if (distance * distance < best) {
                best = distance * distance;
                closest = i;
            }
        }
        return closest;
    }

    /**
     * The shortest way, or the way to the point next to the end if there is none.
     *
     * @param last a point behind the end, or null
     */
    static DragonPath find(int[][] points, int first, int from, int to, int[] last) {
        double[] cost = new double[COUNT];
        int[] cameFrom = new int[COUNT];
        boolean[] open = new boolean[COUNT];
        boolean[] closed = new boolean[COUNT];
        open[from] = true;
        cameFrom[from] = -1;
        int closest = from;
        for (int at = from; at >= 0; at = findCheapest(points, open, cost, to)) {
            if (at == to) {
                closest = to;
                break;
            }
            open[at] = false;
            closed[at] = true;
            if (getDistance(points[at], points[to]) < getDistance(points[closest], points[to])) closest = at;
            for (int i = first; i < COUNT; i++) {
                if ((WAYS[at] & 1 << i) == 0 || closed[i]) continue;
                double newCost = cost[at] + getDistance(points[at], points[i]);
                if (open[i] && newCost >= cost[i]) continue;
                open[i] = true;
                cost[i] = newCost;
                cameFrom[i] = at;
            }
        }
        if (closest == from && from != to) return null;
        List<int[]> way = new ArrayList<>();
        if (last != null) way.add(last);
        for (int at = closest; at >= 0; at = cameFrom[at]) way.add(points[at]);
        Collections.reverse(way);
        return new DragonPath(way);
    }

    private static int findCheapest(int[][] points, boolean[] open, double[] cost, int to) {
        int cheapest = -1;
        double best = Double.MAX_VALUE;
        for (int i = 0; i < COUNT; i++) {
            if (!open[i]) continue;
            double whole = cost[i] + getDistance(points[i], points[to]);
            if (whole < best) {
                best = whole;
                cheapest = i;
            }
        }
        return cheapest;
    }

    private static double getDistance(int[] a, int[] b) {
        double x = a[0] - b[0];
        double y = a[1] - b[1];
        double z = a[2] - b[2];
        return Math.sqrt(x * x + y * y + z * z);
    }
}
