package com.marrybye.retromcrenewed.common.client.model;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.block.IPlacedModel;
import com.marrybye.retromcrenewed.common.client.render.TessellatorAccess;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Draws the blocks that use a model of {@link PlacedModels}. */
@SideOnly(Side.CLIENT)
public class PlacedModelRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId;
    private final boolean modelItem;

    public PlacedModelRenderer(int renderId, boolean modelItem) {
        this.renderId = renderId;
        this.modelItem = modelItem;
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        if (!(block instanceof IPlacedModel model)) return false;
        int meta = world.getBlockMetadata(x, y, z);
        boolean[] rendered = { false };
        model.forEachModel(
            world,
            x,
            y,
            z,
            meta,
            (name, rotation) -> rendered[0] |= renderModel(world, x, y, z, block, model, name, rotation, renderer));
        return rendered[0];
    }

    private static boolean renderModel(IBlockAccess world, int x, int y, int z, Block block, IPlacedModel model,
        String name, int rotation, RenderBlocks renderer) {
        PlacedModels.Quad[] quads = PlacedModels.get(name, rotation);
        if (quads == null) return false;
        Tessellator tessellator = TessellatorAccess.current();
        double left = x + model.getOffsetX(x, z);
        double front = z + model.getOffsetZ(x, z);
        int brightness = block.getMixedBrightnessForBlock(world, x, y, z);
        boolean smooth = Minecraft.isAmbientOcclusionEnabled() && block.getLightValue() == 0;
        SmoothLight[] sides = smooth ? new SmoothLight[6] : null;
        boolean rendered = false;
        for (PlacedModels.Quad quad : quads) {
            int light = brightness;
            if (quad.cull >= 0) {
                ForgeDirection side = ForgeDirection.getOrientation(quad.cull);
                int nx = x + side.offsetX;
                int ny = y + side.offsetY;
                int nz = z + side.offsetZ;
                if (!renderer.renderAllFaces && world.getBlock(nx, ny, nz)
                    .isOpaqueCube()) continue;
                light = block.getMixedBrightnessForBlock(world, nx, ny, nz);
            }
            int tint = quad.tint < 0 ? 0xFFFFFF : model.getTint(world, x, y, z, quad.tint);
            if (smooth && quad.cull >= 0 && quad.emission == 0) {
                if (sides[quad.cull] == null)
                    sides[quad.cull] = new SmoothLight(world, block, x, y, z, ForgeDirection.getOrientation(quad.cull));
                drawSmooth(tessellator, quad, left, y, front, renderer.overrideBlockTexture, sides[quad.cull], tint);
                rendered = true;
                continue;
            }
            if (quad.emission > 0) light = light & 0xFF0000 | Math.max(light & 255, quad.emission << 4);
            tessellator.setBrightness(light);
            tessellator.setColorOpaque_F(
                quad.shade * (tint >> 16 & 255) / 255,
                quad.shade * (tint >> 8 & 255) / 255,
                quad.shade * (tint & 255) / 255);
            draw(tessellator, quad, left, y, front, renderer.overrideBlockTexture);
            rendered = true;
        }
        return rendered;
    }

    private static void drawSmooth(Tessellator tessellator, PlacedModels.Quad quad, double x, double y, double z,
        IIcon override, SmoothLight side, int tint) {
        IIcon icon = override != null ? override : quad.icon;
        for (int i = 0; i < 4; i++) {
            float shade = quad.shade * side.getShade(quad.x[i], quad.y[i], quad.z[i]) / 255;
            tessellator.setBrightness(side.getLight(quad.x[i], quad.y[i], quad.z[i]));
            tessellator.setColorOpaque_F(shade * (tint >> 16 & 255), shade * (tint >> 8 & 255), shade * (tint & 255));
            tessellator.addVertexWithUV(
                x + quad.x[i],
                y + quad.y[i],
                z + quad.z[i],
                icon.getInterpolatedU(quad.u[i]),
                icon.getInterpolatedV(quad.v[i]));
        }
    }

    private static void draw(Tessellator tessellator, PlacedModels.Quad quad, double x, double y, double z,
        IIcon override) {
        IIcon icon = override != null ? override : quad.icon;
        for (int i = 0; i < 4; i++) {
            tessellator.addVertexWithUV(
                x + quad.x[i],
                y + quad.y[i],
                z + quad.z[i],
                icon.getInterpolatedU(quad.u[i]),
                icon.getInterpolatedV(quad.v[i]));
        }
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        if (!(block instanceof IPlacedModel model)) return;
        drawAlone(model.getModel(null, 0, 0, 0, metadata), 0, renderer.overrideBlockTexture);
    }

    /** Draws a model around the current origin, for items and falling blocks. */
    public static void drawAlone(String name, int rotation, IIcon override) {
        PlacedModels.Quad[] quads = PlacedModels.get(name, rotation);
        if (quads == null) return;
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        for (PlacedModels.Quad quad : quads) {
            tessellator.setNormal(quad.normalX, quad.normalY, quad.normalZ);
            draw(tessellator, quad, 0.0D, 0.0D, 0.0D, override);
        }
        tessellator.draw();
        GL11.glPopMatrix();
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return modelItem;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }
}
