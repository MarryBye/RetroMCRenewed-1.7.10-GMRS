package com.marrybye.retromcrenewed.modules.trees.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import com.marrybye.retromcrenewed.modules.trees.BlockChoppedLog;
import com.marrybye.retromcrenewed.modules.trees.TileEntityChoppedLog;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;

/** A trunk with a notch that gets deeper, and later without bark at all. */
public class RenderChoppedLog implements ISimpleBlockRenderingHandler {

    private static final float NOTCH_FROM = 0.25F;
    private static final float NOTCH_TO = 0.75F;

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        TileEntityChoppedLog tile = BlockChoppedLog.getTile(world, x, y, z);
        if (tile == null) return false;
        int chops = tile.getChops();
        int meta = world.getBlockMetadata(x, y, z);
        Block end = BlockChoppedLog.hasBark(chops) ? tile.getLog() : block;
        float radius = BlockChoppedLog.getEndRadius(chops);
        boolean allFaces = renderer.renderAllFaces;
        renderer.renderAllFaces = true;
        renderPart(renderer, end, x, y, z, BlockChoppedLog.getBounds(meta, 0, NOTCH_FROM, radius));
        renderPart(renderer, end, x, y, z, BlockChoppedLog.getBounds(meta, NOTCH_TO, 1, radius));
        radius = BlockChoppedLog.getRadius(chops);
        renderPart(renderer, block, x, y, z, BlockChoppedLog.getBounds(meta, NOTCH_FROM, NOTCH_TO, radius));
        renderer.renderAllFaces = allFaces;
        return true;
    }

    private static void renderPart(RenderBlocks renderer, Block look, int x, int y, int z, float[] box) {
        renderer.overrideBlockBounds(box[0], box[1], box[2], box[3], box[4], box[5]);
        // Turns the textures of lying logs.
        renderer.renderBlockLog(look, x, y, z);
        renderer.unlockBlockBounds();
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return BlockChoppedLog.renderId;
    }
}
