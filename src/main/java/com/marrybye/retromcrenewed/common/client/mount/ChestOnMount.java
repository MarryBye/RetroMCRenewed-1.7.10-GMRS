package com.marrybye.retromcrenewed.common.client.mount;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Any chest as it is drawn as an item, one block large around the origin of the model of an animal. */
public final class ChestOnMount {

    private static final RenderBlocks BLOCKS = new RenderBlocks();

    private ChestOnMount() {}

    public static void draw(ItemStack chest) {
        GL11.glPushMatrix();
        // Models of animals stand on their heads.
        GL11.glScalef(-1, -1, 1);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1, 1, 1, 1);
        IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(chest, ItemRenderType.ENTITY);
        if (renderer != null) renderer.renderItem(ItemRenderType.ENTITY, chest, BLOCKS);
        else {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TextureMap.locationBlocksTexture);
            BLOCKS.renderBlockAsItem(Block.getBlockFromItem(chest.getItem()), chest.getItemDamage(), 1);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        }
        GL11.glPopMatrix();
    }
}
