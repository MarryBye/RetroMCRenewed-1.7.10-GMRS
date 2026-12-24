package com.marrybye.retromcrenewed.modules.commands.arguments;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.Vec2;

/** A place or a rotation as it was typed: absolute, relative (~) or in the direction of view (^). */
public abstract class Coordinates {

    static final SimpleCommandExceptionType ERROR_INCOMPLETE_2D = Errors.simple("argument.pos2d.incomplete");
    static final SimpleCommandExceptionType ERROR_INCOMPLETE_3D = Errors.simple("argument.pos3d.incomplete");
    static final SimpleCommandExceptionType ERROR_MIXED = Errors.simple("argument.pos.mixed");
    static final SimpleCommandExceptionType ERROR_EXPECTED_DOUBLE = Errors.simple("argument.pos.missing.double");
    static final SimpleCommandExceptionType ERROR_EXPECTED_INT = Errors.simple("argument.pos.missing.int");

    public abstract Vec3 getPosition(CommandSource source);

    public abstract Vec2 getRotation(CommandSource source);

    public abstract boolean isXRelative();

    public abstract boolean isYRelative();

    public abstract boolean isZRelative();

    public ChunkCoordinates getBlock(CommandSource source) {
        Vec3 at = getPosition(source);
        return new ChunkCoordinates(
            MathHelper.floor_double(at.xCoord),
            MathHelper.floor_double(at.yCoord),
            MathHelper.floor_double(at.zCoord));
    }

    static Coordinates parse(StringReader reader, boolean flat, Kind horizontal, Kind vertical)
        throws CommandSyntaxException {
        SimpleCommandExceptionType incomplete = flat ? ERROR_INCOMPLETE_2D : ERROR_INCOMPLETE_3D;
        int start = reader.getCursor();
        boolean local = reader.canRead() && reader.peek() == '^';
        if (flat && !reader.canRead()) throw incomplete.createWithContext(reader);
        int count = flat ? 2 : 3;
        Part[] parts = new Part[count];
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                if (!reader.canRead() || reader.peek() != ' ') {
                    reader.setCursor(start);
                    throw incomplete.createWithContext(reader);
                }
                reader.skip();
            }
            parts[i] = local ? Part.parseLocal(reader, start)
                : Part.parse(reader, !flat && i == 1 ? vertical : horizontal);
        }
        if (local) return new Local(parts[0].value, flat ? 0.0D : parts[1].value, parts[count - 1].value, flat);
        return new Global(parts[0], flat ? Part.ZERO : parts[1], parts[count - 1]);
    }

    static Coordinates parseRotation(StringReader reader, SimpleCommandExceptionType incomplete)
        throws CommandSyntaxException {
        int start = reader.getCursor();
        if (!reader.canRead()) throw incomplete.createWithContext(reader);
        Part yaw = Part.parse(reader, Kind.CORNER);
        if (!reader.canRead() || reader.peek() != ' ') {
            reader.setCursor(start);
            throw incomplete.createWithContext(reader);
        }
        reader.skip();
        return new Global(Part.parse(reader, Kind.CORNER), yaw, Part.ZERO);
    }

    enum Kind {
        /** Whole numbers mean the middle of the block. */
        CENTER,
        CORNER,
        WHOLE
    }

    static final class Part {

        static final Part ZERO = new Part(false, 0.0D);

        final boolean relative;
        final double value;

        Part(boolean relative, double value) {
            this.relative = relative;
            this.value = value;
        }

        double get(double origin) {
            return this.relative ? this.value + origin : this.value;
        }

        static Part parse(StringReader reader, Kind kind) throws CommandSyntaxException {
            if (reader.canRead() && reader.peek() == '^') throw ERROR_MIXED.createWithContext(reader);
            if (!reader.canRead())
                throw (kind == Kind.WHOLE ? ERROR_EXPECTED_INT : ERROR_EXPECTED_DOUBLE).createWithContext(reader);
            boolean relative = reader.peek() == '~';
            if (relative) reader.skip();
            if (!reader.canRead() || reader.peek() == ' ') return new Part(relative, 0.0D);
            int start = reader.getCursor();
            if (kind == Kind.WHOLE && !relative) return new Part(false, reader.readInt());
            double value = reader.readDouble();
            boolean whole = reader.getString()
                .substring(start, reader.getCursor())
                .indexOf('.') < 0;
            if (kind == Kind.CENTER && whole && !relative) value += 0.5D;
            return new Part(relative, value);
        }

        static Part parseLocal(StringReader reader, int start) throws CommandSyntaxException {
            if (!reader.canRead()) throw ERROR_EXPECTED_DOUBLE.createWithContext(reader);
            if (reader.peek() != '^') {
                reader.setCursor(start);
                throw ERROR_MIXED.createWithContext(reader);
            }
            reader.skip();
            return new Part(true, reader.canRead() && reader.peek() != ' ' ? reader.readDouble() : 0.0D);
        }
    }

    private static final class Global extends Coordinates {

        private final Part x;
        private final Part y;
        private final Part z;

        Global(Part x, Part y, Part z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        public Vec3 getPosition(CommandSource source) {
            Vec3 at = source.getPosition();
            return Vec3.createVectorHelper(this.x.get(at.xCoord), this.y.get(at.yCoord), this.z.get(at.zCoord));
        }

        @Override
        public Vec2 getRotation(CommandSource source) {
            Vec2 at = source.getRotation();
            return new Vec2((float) this.x.get(at.x), (float) this.y.get(at.y));
        }

        @Override
        public boolean isXRelative() {
            return this.x.relative;
        }

        @Override
        public boolean isYRelative() {
            return this.y.relative;
        }

        @Override
        public boolean isZRelative() {
            return this.z.relative;
        }
    }

    private static final class Local extends Coordinates {

        private final double left;
        private final double up;
        private final double forwards;
        private final boolean flat;

        Local(double left, double up, double forwards, boolean flat) {
            this.left = left;
            this.up = up;
            this.forwards = forwards;
            this.flat = flat;
        }

        @Override
        public Vec3 getPosition(CommandSource source) {
            Vec3 at = source.getAnchor()
                .apply(source);
            Vec2 rotation = source.getRotation();
            double yaw = Math.toRadians(rotation.y + 90.0F);
            double pitch = this.flat ? 0.0D : Math.toRadians(-rotation.x);
            Vec3 forward = direction(yaw, pitch);
            Vec3 upward = direction(yaw, pitch + Math.PI / 2.0D);
            Vec3 side = upward.crossProduct(forward);
            return at.addVector(
                forward.xCoord * this.forwards + upward.xCoord * this.up + side.xCoord * this.left,
                forward.yCoord * this.forwards + upward.yCoord * this.up + side.yCoord * this.left,
                forward.zCoord * this.forwards + upward.zCoord * this.up + side.zCoord * this.left);
        }

        private static Vec3 direction(double yaw, double pitch) {
            double flat = Math.cos(pitch);
            return Vec3.createVectorHelper(Math.cos(yaw) * flat, Math.sin(pitch), Math.sin(yaw) * flat);
        }

        @Override
        public Vec2 getRotation(CommandSource source) {
            return Vec2.ZERO;
        }

        @Override
        public boolean isXRelative() {
            return true;
        }

        @Override
        public boolean isYRelative() {
            return true;
        }

        @Override
        public boolean isZRelative() {
            return true;
        }
    }
}
