package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.nio.FloatBuffer;
import java.util.Collection;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.ForgeHooksClient;

import org.apache.logging.log4j.LogManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;
import com.marrybye.retromcrenewed.api.info.Multiblock;
import com.marrybye.retromcrenewed.common.client.gui.Clip;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.StructureWorld;

/** A structure that turns, or is turned with the mouse. */
final class StructurePicture extends Widget {

    private static final float TILT = 30;
    private static final float MOST_TILT = 90;
    private static final float DEGREES_PER_MILLISECOND = 0.02F;
    private static final float DEPTH = 200;
    private static final int MARGIN = 4;
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private final Bounds bounds;
    private final Collection<Multiblock.Cell> cells;
    private final int minX;
    private final int minY;
    private final int minZ;
    private final int maxX;
    private final int maxY;
    private final int maxZ;
    private StructureWorld world;
    /** The highest layer that is shown. */
    private int top;
    private float yaw = 45;
    private float tilt = TILT;
    private long lastTime;
    private boolean isDragged;
    private boolean wasTurned;
    private int lastX;
    private int lastY;

    StructurePicture(Bounds bounds, Collection<Multiblock.Cell> cells) {
        this.bounds = bounds;
        this.cells = cells;
        this.minX = cells.stream()
            .mapToInt(cell -> cell.x)
            .min()
            .orElse(0);
        this.minY = cells.stream()
            .mapToInt(cell -> cell.y)
            .min()
            .orElse(0);
        this.minZ = cells.stream()
            .mapToInt(cell -> cell.z)
            .min()
            .orElse(0);
        this.maxX = cells.stream()
            .mapToInt(cell -> cell.x)
            .max()
            .orElse(0);
        this.maxY = cells.stream()
            .mapToInt(cell -> cell.y)
            .max()
            .orElse(0);
        this.maxZ = cells.stream()
            .mapToInt(cell -> cell.z)
            .max()
            .orElse(0);
        this.top = this.maxY;
    }

    int getLayers() {
        return this.maxY - this.minY + 1;
    }

    /** From 1, or all of them. */
    int getLayer() {
        return this.top - this.minY + 1;
    }

    void moveLayer(int by) {
        this.top = Math.max(this.minY, Math.min(this.maxY, this.top + by));
    }

    @Override
    public Bounds getBounds() {
        return this.bounds;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) return false;
        this.isDragged = true;
        this.wasTurned = true;
        this.lastX = mouseX;
        this.lastY = mouseY;
        return true;
    }

    private void turn(int mouseX, int mouseY) {
        long time = Minecraft.getSystemTime();
        if (this.isDragged && !Mouse.isButtonDown(0)) this.isDragged = false;
        if (this.isDragged) {
            this.yaw += (mouseX - this.lastX) * 2;
            this.tilt = Math.max(-MOST_TILT, Math.min(MOST_TILT, this.tilt + (mouseY - this.lastY) * 2));
            this.lastX = mouseX;
            this.lastY = mouseY;
        } else if (!this.wasTurned && this.lastTime != 0) this.yaw += (time - this.lastTime) * DEGREES_PER_MILLISECOND;
        this.lastTime = time;
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        draw.fill(this.bounds.x(), this.bounds.y(), this.bounds.right(), this.bounds.bottom(), 0xFF8B8B8B);
        draw.fill(
            this.bounds.x() + 1,
            this.bounds.y() + 1,
            this.bounds.right() - 1,
            this.bounds.bottom() - 1,
            0xFF2B2B2B);
        this.turn(mouseX, mouseY);
        if (this.world == null) this.world = new StructureWorld(this.cells);
        this.world.setTop(this.top);

        double width = this.maxX - this.minX + 1;
        double height = this.maxY - this.minY + 1;
        double depth = this.maxZ - this.minZ + 1;
        double around = Math.sqrt(width * width + depth * depth);
        double tall = height * Math.cos(Math.toRadians(TILT)) + around * Math.sin(Math.toRadians(TILT));
        double scale = Math
            .min((this.bounds.width() - 2 * MARGIN) / around, (this.bounds.height() - 2 * MARGIN) / tall);

        // The page is moved to its place, which the clipping does not know.
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MATRIX);
        Clip.draw(
            Math.round(MATRIX.get(12)) + this.bounds.x() + 1,
            Math.round(MATRIX.get(13)) + this.bounds.y() + 1,
            this.bounds.width() - 2,
            this.bounds.height() - 2,
            () -> this.draw(scale, delta));
    }

    private void draw(double scale, float delta) {
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        int occlusion = Minecraft.getMinecraft().gameSettings.ambientOcclusion;
        Minecraft.getMinecraft().gameSettings.ambientOcclusion = 0;
        try {
            GL11.glTranslated(
                this.bounds.x() + this.bounds.width() / 2.0D,
                this.bounds.y() + this.bounds.height() / 2.0D,
                DEPTH);
            GL11.glScaled(scale, -scale, scale);
            GL11.glRotatef(this.tilt, 1, 0, 0);
            GL11.glRotatef(this.yaw, 0, 1, 0);
            GL11.glTranslated(
                -(this.minX + this.maxX + 1) / 2.0D,
                -(this.minY + this.maxY + 1) / 2.0D,
                -(this.minZ + this.maxZ + 1) / 2.0D);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glColor4f(1, 1, 1, 1);
            this.drawBlocks(0);
            this.drawTiles(delta);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            this.drawBlocks(1);
        } finally {
            Minecraft.getMinecraft().gameSettings.ambientOcclusion = occlusion;
            RenderHelper.disableStandardItemLighting();
            GL11.glPopAttrib();
            GL11.glPopMatrix();
            GL11.glColor4f(1, 1, 1, 1);
        }
    }

    private void drawBlocks(int pass) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        RenderHelper.disableStandardItemLighting();
        RenderBlocks renderer = new RenderBlocks(this.world);
        Tessellator tessellator = Tessellator.instance;
        ForgeHooksClient.setRenderPass(pass);
        try {
            for (Multiblock.Cell cell : this.cells) {
                Block block = this.world.getBlock(cell.x, cell.y, cell.z);
                if (block.getRenderType() < 0 || !block.canRenderInPass(pass)) continue;
                // Each on its own: one that fails must not take the others with it.
                tessellator.startDrawingQuads();
                try {
                    renderer.renderBlockByRenderType(block, cell.x, cell.y, cell.z);
                } catch (RuntimeException e) {
                    LogManager.getLogger("RetroMC Renewed")
                        .debug("A block of a structure cannot be drawn", e);
                } finally {
                    tessellator.draw();
                }
            }
        } finally {
            ForgeHooksClient.setRenderPass(-1);
        }
    }

    private void drawTiles(float delta) {
        TileEntityRendererDispatcher dispatcher = TileEntityRendererDispatcher.instance;
        RenderHelper.enableStandardItemLighting();
        for (TileEntity tile : this.world.getTiles()) {
            TileEntitySpecialRenderer renderer = dispatcher.getSpecialRenderer(tile);
            if (renderer == null) continue;
            GL11.glPushMatrix();
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            GL11.glColor4f(1, 1, 1, 1);
            try {
                renderer.renderTileEntityAt(tile, tile.xCoord, tile.yCoord, tile.zCoord, delta);
            } catch (RuntimeException e) {
                this.world.forget(tile);
                LogManager.getLogger("RetroMC Renewed")
                    .debug("A block of a structure cannot be drawn", e);
            } finally {
                GL11.glPopAttrib();
                GL11.glPopMatrix();
            }
        }
    }
}
