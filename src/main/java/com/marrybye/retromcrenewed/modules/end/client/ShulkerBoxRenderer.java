package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;

/** ShulkerBoxRenderer of 26.4, for the block and for its item. */
final class ShulkerBoxRenderer extends TileEntitySpecialRenderer implements IItemRenderer {

    /** Keeps the box out of the faces of its neighbours. */
    private static final float SCALE = 0.9995F;
    private static final float PIXEL = 0.0625F;

    private final ModelShulker model = new ModelShulker();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityShulkerBox box = (TileEntityShulkerBox) tile;
        if (!(box.getBlockType() instanceof BlockShulkerBox block)) return;
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
        this.draw(block, BlockShulkerBox.getFacing(box.getBlockMetadata()), box.getProgress(partialTicks));
        // Not after icons: those that follow would become dark.
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    /** Around the origin. */
    private void draw(BlockShulkerBox block, ForgeDirection facing, float progress) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(ModelShulker.getTexture(block.getColor()));
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        // The head end of the shell is hollow.
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glScalef(SCALE, SCALE, SCALE);
        FacingRotation.apply(facing);
        GL11.glScalef(1, -1, -1);
        GL11.glTranslatef(0, -1, 0);
        this.model.renderBox(progress, PIXEL);
        GL11.glEnable(GL11.GL_CULL_FACE);
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (!(Block.getBlockFromItem(item.getItem()) instanceof BlockShulkerBox block)) return;
        GL11.glPushMatrix();
        GL11.glColor4f(1, 1, 1, 1);
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON)
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        this.draw(block, ForgeDirection.UP, 0);
        GL11.glPopMatrix();
    }
}
