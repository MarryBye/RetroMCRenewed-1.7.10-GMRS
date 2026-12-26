package com.marrybye.retromcrenewed.modules.terrain.density;

import java.util.ArrayList;
import java.util.List;

/** Allocates cache slots and collects the nodes that are interpolated between cell corners. */
public final class DensityGraph {

    private int slots;
    private int flatSlots;
    private final List<Nodes.Interpolated> interpolated = new ArrayList<>();

    int slots() {
        return slots;
    }

    int flatSlots() {
        return flatSlots;
    }

    Density cache(Nodes.CacheKind kind, Density source) {
        if (source instanceof Nodes.Constant) {
            return source;
        }
        if (source instanceof Nodes.Cache) {
            Nodes.Cache inner = (Nodes.Cache) source;
            if (inner.kind == kind || inner.kind == Nodes.CacheKind.FLAT) {
                return inner;
            }
            if (kind == Nodes.CacheKind.FLAT) {
                source = inner.source;
            }
        }
        int slot = kind == Nodes.CacheKind.FLAT ? flatSlots++ : slots++;
        return new Nodes.Cache(kind, slot, source);
    }

    Density interpolate(Density source) {
        for (Nodes.Interpolated known : interpolated) {
            if (known.source == source) {
                return known;
            }
        }
        Nodes.Interpolated node = new Nodes.Interpolated(interpolated.size(), source);
        interpolated.add(node);
        return node;
    }

    public int interpolatedCount() {
        return interpolated.size();
    }

    /** Computes every interpolated node at a cell corner. */
    public void computeCorner(Point p, double[][] target, int index) {
        p.interpolated = null;
        for (int i = 0; i < target.length; i++) {
            target[i][index] = interpolated.get(i).source.compute(p);
        }
    }

    /** Makes interpolated nodes read from the given values, or compute directly when null. */
    public static void useInterpolated(Point p, double[] values) {
        p.interpolated = values;
    }

    /** Finds the interpolated node that a product or squeeze is built around, or -1. */
    public static int leadingInterpolated(Density density) {
        while (true) {
            if (density instanceof Nodes.Interpolated) {
                return ((Nodes.Interpolated) density).index;
            } else if (density instanceof Nodes.Unary && ((Nodes.Unary) density).function == Nodes.Function.SQUEEZE) {
                density = ((Nodes.Unary) density).input;
            } else if (density instanceof Nodes.Binary) {
                Nodes.Binary binary = (Nodes.Binary) density;
                if (binary.operator == Nodes.Operator.MIN) {
                    density = binary.a;
                } else if (binary.operator == Nodes.Operator.MUL && binary.a instanceof Nodes.Constant
                    && ((Nodes.Constant) binary.a).value > 0.0) {
                        density = binary.b;
                    } else {
                        return -1;
                    }
            } else {
                return -1;
            }
        }
    }
}
