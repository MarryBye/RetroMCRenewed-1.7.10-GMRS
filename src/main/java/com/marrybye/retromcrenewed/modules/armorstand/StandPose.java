package com.marrybye.retromcrenewed.modules.armorstand;

import java.util.Arrays;

/** The thirteen poses of Bedrock Edition in its order. Java Edition only has them through commands. */
enum StandPose {

    DEFAULT(angles(0, 0, 0), angles(0, 0, 0), angles(-10, 0, -10), angles(-15, 0, 10), angles(-1, 0, -1),
        angles(1, 0, 1)),
    NONE(angles(0, 0, 0), angles(0, 0, 0), angles(0, 0, 0), angles(0, 0, 0), angles(0, 0, 0), angles(0, 0, 0)),
    SOLEMN(angles(15, 0, 0), angles(0, 0, 2), angles(-30, 15, 15), angles(-60, -20, -10), angles(-1, 0, -1),
        angles(1, 0, 1)),
    ATHENA(angles(-5, 0, 0), angles(0, 0, 2), angles(10, 0, -5), angles(-60, 20, -10), angles(-3, -3, -3),
        angles(3, 3, 3)),
    BRANDISH(angles(-15, 0, 0), angles(0, 0, -2), angles(20, 0, -10), angles(-110, 50, 0), angles(5, -3, -3),
        angles(-5, 3, 3)),
    HONOR(angles(-15, 0, 0), angles(0, 0, 0), angles(-110, 35, 0), angles(-110, -35, 0), angles(5, -3, -3),
        angles(-5, 3, 3)),
    ENTERTAIN(angles(-15, 0, 0), angles(0, 0, 0), angles(-110, -35, 0), angles(-110, 35, 0), angles(5, -3, -3),
        angles(-5, 3, 3)),
    SALUTE(angles(0, 0, 0), angles(0, 0, 0), angles(10, 0, -5), angles(-70, -40, 0), angles(-1, 0, -1),
        angles(1, 0, 1)),
    RIPOSTE(angles(16, 20, 0), angles(0, 0, 0), angles(4, 8, 237), angles(246, 0, 89), angles(-14, -18, -16),
        angles(8, 20, 4)),
    ZOMBIE(angles(-10, 0, -5), angles(0, 0, 0), angles(-105, 0, 0), angles(-100, 0, 0), angles(7, 0, 0),
        angles(-46, 0, 0)),
    CANCAN_A(angles(-5, 18, 0), angles(0, 22, 0), angles(8, 0, -114), angles(0, 84, 111), angles(-111, 55, 0),
        angles(0, 23, -13)),
    CANCAN_B(angles(-10, -20, 0), angles(0, -18, 0), angles(0, 0, -112), angles(8, 90, 111), angles(0, 0, 13),
        angles(-119, -42, 0)),
    HERO(angles(-4, 67, 0), angles(0, 8, 0), angles(16, 32, -8), angles(-99, 63, 0), angles(0, -75, -8),
        angles(4, 63, 8));

    /** For every part in the order of the parts of {@link EntityArmorStand}. */
    final float[][] angles;

    StandPose(float[]... angles) {
        this.angles = angles;
    }

    private static float[] angles(float x, float y, float z) {
        return new float[] { x, y, z };
    }

    /** The pose after this one. A pose that was made with a command is followed by the first. */
    static StandPose after(float[][] angles) {
        StandPose[] poses = values();
        for (StandPose pose : poses)
            if (Arrays.deepEquals(pose.angles, angles)) return poses[(pose.ordinal() + 1) % poses.length];
        return DEFAULT;
    }
}
