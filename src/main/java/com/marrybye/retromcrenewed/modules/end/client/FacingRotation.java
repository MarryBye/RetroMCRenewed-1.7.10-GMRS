package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

/** Direction.getRotation of 26.4: turns what stands upright to one of the six directions. */
final class FacingRotation {

    private FacingRotation() {}

    static void apply(ForgeDirection direction) {
        if (direction == ForgeDirection.UP) return;
        GL11.glRotatef(direction == ForgeDirection.DOWN ? 180 : 90, 1, 0, 0);
        switch (direction) {
            case NORTH -> GL11.glRotatef(180, 0, 0, 1);
            case WEST -> GL11.glRotatef(90, 0, 0, 1);
            case EAST -> GL11.glRotatef(-90, 0, 0, 1);
            default -> {}
        }
    }
}
