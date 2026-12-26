package com.marrybye.retromcrenewed.modules.terrain.density;

import com.marrybye.retromcrenewed.modules.terrain.noise.BlendedNoise;
import com.marrybye.retromcrenewed.modules.terrain.noise.DoubleNoise;

/** Implementations of the density function types used by Tectonic and by the 1.21 cave functions. */
final class Nodes {

    private Nodes() {}

    static final class Constant extends Density {

        final double value;

        Constant(double value) {
            this.value = value;
        }

        @Override
        public double compute(Point p) {
            return value;
        }

        @Override
        protected boolean isFlat() {
            return true;
        }
    }

    static final class Height extends Density {

        final boolean fromBottom;

        Height(boolean fromBottom) {
            this.fromBottom = fromBottom;
        }

        @Override
        public double compute(Point p) {
            return fromBottom ? p.bottomY : p.y;
        }
    }

    static final class Gradient extends Density {

        final boolean worldFloor;
        final double fromY;
        final double toY;
        final double fromValue;
        final double toValue;

        Gradient(boolean worldFloor, double fromY, double toY, double fromValue, double toValue) {
            this.worldFloor = worldFloor;
            this.fromY = fromY;
            this.toY = toY;
            this.fromValue = fromValue;
            this.toValue = toValue;
        }

        @Override
        public double compute(Point p) {
            double t = ((worldFloor ? p.floorY : p.y) - fromY) / (toY - fromY);
            return t < 0.0 ? fromValue : t > 1.0 ? toValue : fromValue + t * (toValue - fromValue);
        }
    }

    enum Operator {
        ADD,
        MUL,
        MIN,
        MAX
    }

    static final class Binary extends Density {

        final Operator operator;
        final Density a;
        final Density b;

        Binary(Operator operator, Density a, Density b) {
            this.operator = operator;
            this.a = a;
            this.b = b;
        }

        @Override
        public double compute(Point p) {
            double left = a.compute(p);
            switch (operator) {
                case ADD:
                    return left + b.compute(p);
                case MUL:
                    return left == 0.0 ? 0.0 : left * b.compute(p);
                case MIN:
                    return Math.min(left, b.compute(p));
                default:
                    return Math.max(left, b.compute(p));
            }
        }

        @Override
        protected boolean isFlat() {
            return a.isFlat() && b.isFlat();
        }
    }

    enum Function {
        ABS,
        SQUARE,
        CUBE,
        QUARTER_NEGATIVE,
        SQUEEZE
    }

    static final class Unary extends Density {

        final Function function;
        final Density input;

        Unary(Function function, Density input) {
            this.function = function;
            this.input = input;
        }

        @Override
        public double compute(Point p) {
            double v = input.compute(p);
            switch (function) {
                case ABS:
                    return Math.abs(v);
                case SQUARE:
                    return v * v;
                case CUBE:
                    return v * v * v;
                case QUARTER_NEGATIVE:
                    return v > 0.0 ? v : v * 0.25;
                default:
                    double c = v < -1.0 ? -1.0 : v > 1.0 ? 1.0 : v;
                    return c / 2.0 - c * c * c / 24.0;
            }
        }

        @Override
        protected boolean isFlat() {
            return input.isFlat();
        }
    }

    static final class Clamp extends Density {

        final Density input;
        final double min;
        final double max;

        Clamp(Density input, double min, double max) {
            this.input = input;
            this.min = min;
            this.max = max;
        }

        @Override
        public double compute(Point p) {
            double v = input.compute(p);
            return v < min ? min : Math.min(v, max);
        }

        @Override
        protected boolean isFlat() {
            return input.isFlat();
        }
    }

    static final class RangeChoice extends Density {

        final Density input;
        final double min;
        final double max;
        final Density inside;
        final Density outside;

        RangeChoice(Density input, double min, double max, Density inside, Density outside) {
            this.input = input;
            this.min = min;
            this.max = max;
            this.inside = inside;
            this.outside = outside;
        }

        @Override
        public double compute(Point p) {
            double v = input.compute(p);
            return v >= min && v < max ? inside.compute(p) : outside.compute(p);
        }

        @Override
        protected boolean isFlat() {
            return input.isFlat() && inside.isFlat() && outside.isFlat();
        }
    }

    static final class Noise extends Density {

        final DoubleNoise noise;
        final double scaleXZ;
        final double scaleY;

        Noise(DoubleNoise noise, double scaleXZ, double scaleY) {
            this.noise = noise;
            this.scaleXZ = scaleXZ;
            this.scaleY = scaleY;
        }

        @Override
        public double compute(Point p) {
            return noise.sample(p.x * scaleXZ, p.y * scaleY, p.z * scaleXZ);
        }

        @Override
        protected boolean isFlat() {
            return scaleY == 0.0;
        }
    }

    static final class ShiftedNoise extends Density {

        final DoubleNoise noise;
        final double scaleXZ;
        final double scaleY;
        final Density shiftX;
        final Density shiftY;
        final Density shiftZ;

        ShiftedNoise(DoubleNoise noise, double scaleXZ, double scaleY, Density shiftX, Density shiftY, Density shiftZ) {
            this.noise = noise;
            this.scaleXZ = scaleXZ;
            this.scaleY = scaleY;
            this.shiftX = shiftX;
            this.shiftY = shiftY;
            this.shiftZ = shiftZ;
        }

        @Override
        public double compute(Point p) {
            return noise.sample(
                p.x * scaleXZ + shiftX.compute(p),
                p.y * scaleY + shiftY.compute(p),
                p.z * scaleXZ + shiftZ.compute(p));
        }

        @Override
        protected boolean isFlat() {
            return scaleY == 0.0 && shiftX.isFlat() && shiftY.isFlat() && shiftZ.isFlat();
        }
    }

    /** Horizontal domain warp shared by the climate noises. */
    static final class Shift extends Density {

        final DoubleNoise noise;
        final boolean swapped;

        Shift(DoubleNoise noise, boolean swapped) {
            this.noise = noise;
            this.swapped = swapped;
        }

        @Override
        public double compute(Point p) {
            double x = p.x * 0.25;
            double z = p.z * 0.25;
            return (swapped ? noise.sample(z, x, 0.0) : noise.sample(x, 0.0, z)) * 4.0;
        }

        @Override
        protected boolean isFlat() {
            return true;
        }
    }

    static final class Blended extends Density {

        final BlendedNoise noise;

        Blended(BlendedNoise noise) {
            this.noise = noise;
        }

        @Override
        public double compute(Point p) {
            return noise.sample(p.x, p.y, p.z);
        }
    }

    /** Tunnel noise whose scale changes in steps with a rarity value. */
    static final class RarityNoise extends Density {

        final Density rarity;
        final DoubleNoise noise;
        final boolean wide;

        RarityNoise(Density rarity, DoubleNoise noise, boolean wide) {
            this.rarity = rarity;
            this.noise = noise;
            this.wide = wide;
        }

        @Override
        public double compute(Point p) {
            double v = rarity.compute(p);
            double scale;
            if (wide) {
                scale = v < -0.75 ? 0.5 : v < -0.5 ? 0.75 : v < 0.5 ? 1.0 : v < 0.75 ? 2.0 : 3.0;
            } else {
                scale = v < -0.5 ? 0.75 : v < 0.0 ? 1.0 : v < 0.5 ? 1.5 : 2.0;
            }
            return scale * Math.abs(noise.sample(p.x / scale, p.y / scale, p.z / scale));
        }
    }

    enum CacheKind {
        FLAT,
        COLUMN,
        ONCE
    }

    static final class Cache extends Density {

        final CacheKind kind;
        final int slot;
        final Density source;

        Cache(CacheKind kind, int slot, Density source) {
            this.kind = kind;
            this.slot = slot;
            this.source = source;
        }

        @Override
        public double compute(Point p) {
            switch (kind) {
                case FLAT:
                    return p.flat(slot, source);
                case COLUMN:
                    return p.column(slot, source);
                default:
                    return p.once(slot, source);
            }
        }

        @Override
        protected boolean isFlat() {
            return kind != CacheKind.ONCE || source.isFlat();
        }
    }

    /** Evaluated at cell corners and interpolated linearly inside the cell. */
    static final class Interpolated extends Density {

        final int index;
        final Density source;

        Interpolated(int index, Density source) {
            this.index = index;
            this.source = source;
        }

        @Override
        public double compute(Point p) {
            return p.interpolated != null ? p.interpolated[index] : source.compute(p);
        }

        @Override
        protected boolean isFlat() {
            return source.isFlat();
        }
    }

    /** Cubic spline with nested splines as values. Uses float arithmetic like the original. */
    static final class Spline extends Density {

        final Density coordinate;
        final float[] locations;
        final float[] derivatives;
        /** Fixed values; NaN where {@link #nested} holds a spline. */
        final float[] values;
        final Spline[] nested;

        Spline(Density coordinate, float[] locations, float[] derivatives, float[] values, Spline[] nested) {
            this.coordinate = coordinate;
            this.locations = locations;
            this.derivatives = derivatives;
            this.values = values;
            this.nested = nested;
        }

        @Override
        public double compute(Point p) {
            return evaluate(p);
        }

        private float value(int i, Point p) {
            Spline spline = nested[i];
            return spline == null ? values[i] : spline.evaluate(p);
        }

        float evaluate(Point p) {
            float at = (float) coordinate.compute(p);
            int last = locations.length - 1;
            int i = -1;
            while (i < last && at >= locations[i + 1]) {
                i++;
            }
            if (i < 0 || i == last) {
                int edge = i < 0 ? 0 : last;
                float value = value(edge, p);
                float slope = derivatives[edge];
                return slope == 0.0F ? value : value + slope * (at - locations[edge]);
            }
            float width = locations[i + 1] - locations[i];
            float t = (at - locations[i]) / width;
            float from = value(i, p);
            float to = value(i + 1, p);
            float c = derivatives[i] * width - (to - from);
            float d = -derivatives[i + 1] * width + (to - from);
            return from + t * (to - from) + t * (1.0F - t) * (c + t * (d - c));
        }

        @Override
        protected boolean isFlat() {
            if (!coordinate.isFlat()) {
                return false;
            }
            for (Spline spline : nested) {
                if (spline != null && !spline.isFlat()) {
                    return false;
                }
            }
            return true;
        }
    }
}
