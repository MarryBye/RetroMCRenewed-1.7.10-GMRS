package com.marrybye.retromcrenewed.common.client.shape;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.TileEntityShapeSign;

/** Draws the board of a sign from its model and the text like 1.7.10. All woods share the model of one. */
final class ShapeSignRenderer extends TileEntitySpecialRenderer {

    /** Models of standing signs, the other directions are quarter turns of them. */
    private static final int TURNED_MODELS = 4;
    private static final String STANDING = "spruce_sign_rot_";
    private static final String ON_WALL = "spruce_wall_sign";
    /** Quarter turns by the metadata of wall signs. */
    private static final int[] WALL_ROTATION = { 0, 0, 2, 0, 1, 3, 0, 0 };
    private static final float BOARD_SCALE = 2.0F / 3.0F;
    private static final float TEXT_SCALE = BOARD_SCALE / 60.0F;

    static void loadModels(IIconRegister register) {
        for (int turn = 0; turn < TURNED_MODELS; ++turn) BlockModels.load(register, STANDING + turn);
        BlockModels.load(register, ON_WALL);
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityShapeSign sign = (TileEntityShapeSign) tile;
        if (!(tile.getWorldObj()
            .getBlock(tile.xCoord, tile.yCoord, tile.zCoord) instanceof IShapeBlock block)) {
            return;
        }
        boolean standing = block.getShape() == Shape.SIGN;
        int meta = tile.getBlockMetadata();
        int turns = standing ? meta / TURNED_MODELS : WALL_ROTATION[meta & 7];
        this.bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        BlockModels.get(standing ? STANDING + meta % TURNED_MODELS : ON_WALL)
            .render(turns, ShapeIcons.getSign(sign.getShapeMaterial()));
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
        if (standing) {
            GL11.glRotatef(-meta * 22.5F, 0.0F, 1.0F, 0.0F);
        } else {
            GL11.glRotatef(-90.0F * turns, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.3125F, -0.4375F);
        }
        GL11.glTranslatef(0.0F, 0.5F * BOARD_SCALE, 0.07F * BOARD_SCALE);
        GL11.glScalef(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
        GL11.glNormal3f(0.0F, 0.0F, -TEXT_SCALE);
        GL11.glDepthMask(false);
        FontRenderer font = this.func_147498_b();
        for (int line = 0; line < sign.signText.length; ++line) {
            String text = line == sign.lineBeingEdited ? "> " + sign.signText[line] + " <" : sign.signText[line];
            font.drawString(text, -font.getStringWidth(text) / 2, line * 10 - sign.signText.length * 5, 0);
        }
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
