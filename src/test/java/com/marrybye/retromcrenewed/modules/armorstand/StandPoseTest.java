package com.marrybye.retromcrenewed.modules.armorstand;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class StandPoseTest {

    @Test
    public void everyPoseFollowsOnce() {
        StandPose pose = StandPose.DEFAULT;
        for (int i = 1; i < StandPose.values().length; i++) {
            pose = StandPose.after(pose.angles);
            assertEquals(i, pose.ordinal());
        }
        assertSame(StandPose.DEFAULT, StandPose.after(pose.angles));
    }

    @Test
    public void unknownPoseStartsAgain() {
        assertSame(StandPose.DEFAULT, StandPose.after(new float[6][3 - 1]));
    }
}
