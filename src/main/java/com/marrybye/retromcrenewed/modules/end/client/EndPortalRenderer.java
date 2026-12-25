package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

/** TheEndPortalRenderer of 26.4: the portal is seen from above and from below. */
final class EndPortalRenderer extends TileEntitySpecialRenderer {

    private static final double BOTTOM = 0.375D;
    private static final double TOP = 0.75D;

    private final StarField stars = new StarField();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        this.stars.draw(x * x + y * y + z * z, tessellator -> {
            StarField.addSide(tessellator, ForgeDirection.UP, x, y, z, TOP);
            StarField.addSide(tessellator, ForgeDirection.DOWN, x, y + BOTTOM, z, TOP);
        });
    }
}
