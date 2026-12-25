package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.end.block.BlockEndGateway;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityEndGateway;

/** TheEndGatewayRenderer of 26.4 with the beam of BeaconRenderer. */
final class EndGatewayRenderer extends TileEntitySpecialRenderer {

    private static final ResourceLocation BEAM = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/entity/end_gateway_beam.png");
    private static final int MAGENTA = 0xC74EBD;
    private static final int PURPLE = 0x8932B8;
    private static final int GLOW_ALPHA = 32;
    private static final float SOLID_RADIUS = 0.15F;
    private static final float GLOW_RADIUS = 0.175F;
    private static final float COOLDOWN_HEIGHT = 50;
    private static final float SPAWN_HEIGHT = 255;
    private static final int FULL_BRIGHT = 240;

    private final StarField stars = new StarField();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityEndGateway gateway = (TileEntityEndGateway) tile;
        if (gateway.isSpawning() || gateway.isCoolingDown()) this.renderBeam(gateway, x, y, z, partialTicks);
        this.stars.draw(x * x + y * y + z * z, tessellator -> {
            for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
                if (BlockEndGateway.isOpen(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord, side))
                    StarField.addSide(tessellator, side, x, y, z, 1);
            }
        });
    }

    private void renderBeam(TileEntityEndGateway gateway, double x, double y, double z, float partialTicks) {
        float scale = MathHelper.sin(gateway.getBeamProgress(partialTicks) * (float) Math.PI);
        int height = MathHelper.floor_float(scale * (gateway.isSpawning() ? SPAWN_HEIGHT : COOLDOWN_HEIGHT));
        if (height <= 0) return;
        int color = gateway.isSpawning() ? MAGENTA : PURPLE;
        float time = gateway.getWorldObj()
            .getTotalWorldTime() % 40 + partialTicks;
        float scroll = -time * 0.2F - MathHelper.floor_float(-time * 0.1F);
        float start = -1 + scroll - MathHelper.floor_float(scroll);
        this.bindTexture(BEAM);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        boolean fog = GL11.glIsEnabled(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(true);
        GL11.glPushMatrix();
        GL11.glRotatef(time * 2.25F - 45, 0, 1, 0);
        float end = height * 2 * scale * (0.5F / SOLID_RADIUS) + start;
        draw(
            color,
            255,
            height,
            start,
            end,
            new float[] { 0, SOLID_RADIUS, 0, -SOLID_RADIUS },
            new float[] { SOLID_RADIUS, 0, -SOLID_RADIUS, 0 });
        GL11.glPopMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        draw(
            color,
            GLOW_ALPHA,
            height,
            start,
            height * 2 * scale + start,
            new float[] { -GLOW_RADIUS, GLOW_RADIUS, GLOW_RADIUS, -GLOW_RADIUS },
            new float[] { -GLOW_RADIUS, -GLOW_RADIUS, GLOW_RADIUS, GLOW_RADIUS });
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
        if (fog) GL11.glEnable(GL11.GL_FOG);
        GL11.glPopMatrix();
    }

    /** Four walls between the corners, from the height below the block to the same height above it. */
    private static void draw(int color, int alpha, int height, float start, float end, float[] x, float[] z) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setBrightness(FULL_BRIGHT << 16 | FULL_BRIGHT);
        tessellator.setColorRGBA_I(color, alpha);
        for (int i = 0; i < x.length; i++) {
            int next = (i + 1) % x.length;
            tessellator.addVertexWithUV(x[i], height, z[i], 1, end);
            tessellator.addVertexWithUV(x[i], -height, z[i], 1, start);
            tessellator.addVertexWithUV(x[next], -height, z[next], 0, start);
            tessellator.addVertexWithUV(x[next], height, z[next], 0, end);
        }
        tessellator.draw();
    }
}
