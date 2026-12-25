package com.marrybye.retromcrenewed.modules.storage.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.block.HorizontalFacing;
import com.marrybye.retromcrenewed.common.client.render.HeldItemTransforms;
import com.marrybye.retromcrenewed.modules.storage.TileEntityShelf;

/** ShelfRenderer of 26.4: the items on a shelf. */
final class ShelfRenderer extends TileEntitySpecialRenderer {

    private static final float ITEM_SIZE = 0.25F;
    private static final float DISTANCE = 0.3125F;
    /** Turns for fronts in the north, south, west and east. */
    private static final int[] TURNS = { 180, 0, 270, 90 };

    private final RenderBlocks blocks = new RenderBlocks();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityShelf shelf = (TileEntityShelf) tile;
        for (int slot = 0; slot < shelf.getSizeInventory(); slot++) {
            ItemStack stack = shelf.getStackInSlot(slot);
            if (stack == null || stack.getItem() == null) continue;
            GL11.glPushMatrix();
            GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
            GL11.glRotatef(TURNS[HorizontalFacing.getSide(tile.getBlockMetadata()) - 2], 0, 1, 0);
            GL11.glTranslatef((slot - 1) * DISTANCE, 0, -ITEM_SIZE);
            GL11.glScalef(ITEM_SIZE, ITEM_SIZE, ITEM_SIZE);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            this.draw(shelf, stack);
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glPopMatrix();
        }
    }

    private void draw(TileEntityShelf shelf, ItemStack stack) {
        IItemRenderer custom = MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.ENTITY);
        Block block = stack.getItem() instanceof ItemBlock ? Block.getBlockFromItem(stack.getItem()) : null;
        GL11.glColor4f(1, 1, 1, 1);
        if (custom != null) {
            EntityItem entity = new EntityItem(shelf.getWorldObj(), 0, 0, 0, stack);
            entity.hoverStart = 0;
            custom.renderItem(IItemRenderer.ItemRenderType.ENTITY, stack, this.blocks, entity);
        } else if (block != null && stack.getItemSpriteNumber() == 0
            && RenderBlocks.renderItemIn3d(block.getRenderType())) {
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(TextureMap.locationBlocksTexture);
                this.blocks.renderBlockAsItem(block, stack.getItemDamage(), 1);
            } else drawSprite(stack);
    }

    private static void drawSprite(ItemStack stack) {
        Item item = stack.getItem();
        int passes = item.requiresMultipleRenderPasses() ? item.getRenderPasses(stack.getItemDamage()) : 1;
        for (int pass = 0; pass < passes; pass++) {
            int color = item.getColorFromItemStack(stack, pass);
            GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
            HeldItemTransforms.renderSprite(stack, passes == 1 ? stack.getIconIndex() : item.getIcon(stack, pass));
        }
    }
}
