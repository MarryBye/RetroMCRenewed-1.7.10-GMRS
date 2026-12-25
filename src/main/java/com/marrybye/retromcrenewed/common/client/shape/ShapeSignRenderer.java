package com.marrybye.retromcrenewed.common.client.shape;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.sign.SignTexts;
import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.TileEntityShapeSign;
import com.marrybye.retromcrenewed.common.sign.SignKind;

/** Draws the board of a sign from its model. All woods share the model of one. */
final class ShapeSignRenderer extends TileEntitySpecialRenderer {

    /** Models of standing signs, the other directions are quarter turns of them. */
    private static final int TURNED_MODELS = 4;
    private static final String STANDING = "spruce_sign_rot_";
    private static final String ON_WALL = "spruce_wall_sign";
    /** Quarter turns by the metadata of wall signs. */
    private static final int[] WALL_ROTATION = { 0, 0, 2, 0, 1, 3, 0, 0 };
    /** By the attachment of a hanging sign; those on walls only have quarter turns. */
    private static final String[] HANGING = { "spruce_hanging_sign_rot_", "spruce_hanging_sign_attached_rot_" };
    private static final String HANGING_ON_WALL = "spruce_wall_hanging_sign";

    static void loadModels(IIconRegister register) {
        for (int turn = 0; turn < TURNED_MODELS; ++turn) {
            BlockModels.load(register, STANDING + turn);
            for (String hanging : HANGING) BlockModels.load(register, hanging + turn);
        }
        BlockModels.load(register, ON_WALL);
        BlockModels.load(register, HANGING_ON_WALL);
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityShapeSign sign = (TileEntityShapeSign) tile;
        if (!(tile.getWorldObj()
            .getBlock(tile.xCoord, tile.yCoord, tile.zCoord) instanceof IShapeBlock block)) {
            return;
        }
        SignKind kind = SignKind.of(tile.getBlockType());
        int meta = tile.getBlockMetadata();
        int turns = kind == SignKind.WALL ? WALL_ROTATION[meta & 7] : meta / TURNED_MODELS;
        this.bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        BlockModels.get(getModel(sign, kind, meta))
            .render(turns, ShapeIcons.getSign(sign.getShapeMaterial(), block.getShape()));
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
        GL11.glRotatef(-kind.getAngle(meta), 0.0F, 1.0F, 0.0F);
        if (kind == SignKind.WALL) GL11.glTranslatef(0.0F, -0.3125F, -0.4375F);
        SignTexts.draw(sign, kind);
        GL11.glPopMatrix();
    }

    private static String getModel(TileEntityShapeSign sign, SignKind kind, int meta) {
        int turn = meta % TURNED_MODELS;
        if (kind != SignKind.HANGING) return kind == SignKind.WALL ? ON_WALL : STANDING + turn;
        int attachment = sign.getAttachment();
        return attachment == TileEntityShapeSign.WALL ? HANGING_ON_WALL : HANGING[attachment & 1] + turn;
    }
}
