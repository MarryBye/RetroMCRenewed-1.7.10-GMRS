package com.marrybye.retromcrenewed.modules.mobs.client.model;

import com.marrybye.retromcrenewed.common.client.model.Keyframes;

/** The tables of 26.4 {@code BatAnimation}: per frame the time and three values. */
final class BatAnimations {

    static final Keyframes FLYING = new Keyframes(0.5F, true)
        .turn("head", false, 0F, 0F, 0F, 0F, 0.125F, 20F, 0F, 0F, 0.5F, 0F, 0F, 0F)
        .move(
            "head",
            false,
            0F,
            0F,
            0F,
            0F,
            0.125F,
            0F,
            2F,
            0F,
            0.25F,
            0F,
            1F,
            0F,
            0.375F,
            0F,
            0F,
            0F,
            0.4583F,
            0F,
            -1F,
            0F,
            0.5F,
            0F,
            0F,
            0F)
        .turn("body", false, 0F, 40F, 0F, 0F, 0.25F, 52.5F, 0F, 0F, 0.5F, 40F, 0F, 0F)
        .move(
            "body",
            false,
            0F,
            0F,
            0F,
            0F,
            0.125F,
            0F,
            2F,
            0F,
            0.25F,
            0F,
            1F,
            0F,
            0.375F,
            0F,
            0F,
            0F,
            0.4583F,
            0F,
            -1F,
            0F,
            0.5F,
            0F,
            0F,
            0F)
        .turn("feet", false, 0F, 10F, 0F, 0F, 0.125F, -21.25F, 0F, 0F, 0.25F, -12.5F, 0F, 0F, 0.5F, 10F, 0F, 0F)
        .turn(
            "right_wing",
            false,
            0F,
            0F,
            85F,
            0F,
            0.125F,
            0F,
            -55F,
            0F,
            0.25F,
            0F,
            50F,
            0F,
            0.375F,
            0F,
            70F,
            0F,
            0.5F,
            0F,
            85F,
            0F)
        .turn(
            "right_wing_tip",
            false,
            0F,
            0F,
            10.5F,
            0F,
            0.0417F,
            0F,
            65.5F,
            0F,
            0.2083F,
            0F,
            -135F,
            0F,
            0.5F,
            0F,
            10.5F,
            0F)
        .turn(
            "left_wing",
            false,
            0F,
            0F,
            -85F,
            0F,
            0.125F,
            0F,
            55F,
            0F,
            0.25F,
            0F,
            -50F,
            0F,
            0.375F,
            0F,
            -70F,
            0F,
            0.5F,
            0F,
            -85F,
            0F)
        .turn(
            "left_wing_tip",
            false,
            0F,
            0F,
            -10.5F,
            0F,
            0.0417F,
            0F,
            -65.5F,
            0F,
            0.2083F,
            0F,
            135F,
            0F,
            0.5F,
            0F,
            -10.5F,
            0F);

    static final Keyframes RESTING = new Keyframes(0.5F, true).turn("head", false, 0F, 180F, 0F, 0F)
        .move("head", false, 0F, 0F, 0.5F, 0F)
        .turn("body", false, 0F, 180F, 0F, 0F)
        .move("body", false, 0F, 0F, 0.5F, 0F)
        .turn("right_wing", false, 0F, 0F, -10F, 0F)
        .move("right_wing", false, 0F, 0F, 0F, 1F)
        .turn("right_wing_tip", false, 0F, 0F, -120F, 0F)
        .turn("left_wing", false, 0F, 0F, 10F, 0F)
        .move("left_wing", false, 0F, 0F, 0F, 1F)
        .turn("left_wing_tip", false, 0F, 0F, 120F, 0F);

    private BatAnimations() {}
}
