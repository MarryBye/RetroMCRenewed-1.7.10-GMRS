package com.marrybye.retromcrenewed.common.client.model;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Draws the blocks that have a model file of 26.4. */
@SideOnly(Side.CLIENT)
public class ModelBlockRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId;

    public ModelBlockRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public int getRenderId() {
        return this.renderId;
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        int meta = world.getBlockMetadata(x, y, z);
        IModelBlock modelBlock = (IModelBlock) block;
        BlockModels.get(modelBlock.getModel(world, x, y, z, meta))
            .renderBlock(world, block, x, y, z, modelBlock.getModelRotation(meta), renderer.overrideBlockTexture);
        return true;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        IModelBlock modelBlock = (IModelBlock) block;
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        BlockModels.get(modelBlock.getModel(metadata))
            .render(modelBlock.getModelRotation(metadata));
        GL11.glPopMatrix();
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }
}
