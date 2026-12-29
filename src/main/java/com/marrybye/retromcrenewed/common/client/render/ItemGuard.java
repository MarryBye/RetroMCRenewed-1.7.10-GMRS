package com.marrybye.retromcrenewed.common.client.render;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;

/**
 * Draws items of any mod in lists of all items. Some of them fail there, because nobody ever sees them in a slot. Such
 * an item becomes the picture of a missing texture; what it has left behind must not move or colour what comes after
 * it.
 */
public final class ItemGuard {

    private static final ModuleLogger LOG = new ModuleLogger("items", () -> false);
    private static final RenderItem ITEMS = new RenderItem();
    private static final Set<String> KNOWN = new HashSet<>();

    private ItemGuard() {}

    public static void draw(ItemStack stack, int x, int y, Runnable drawing) {
        int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
        try {
            drawing.run();
        } catch (RuntimeException | LinkageError e) {
            restore(depth);
            report(stack, e);
            Minecraft mc = Minecraft.getMinecraft();
            mc.getTextureManager()
                .bindTexture(TextureMap.locationBlocksTexture);
            GL11.glDisable(GL11.GL_LIGHTING);
            ITEMS.renderIcon(
                x,
                y,
                mc.getTextureMapBlocks()
                    .getAtlasSprite("missingno"),
                16,
                16);
        }
    }

    private static void restore(int depth) {
        Tessellator tessellator = Tessellator.instance;
        try {
            tessellator.draw();
        } catch (IllegalStateException e) {
            // It had already finished drawing, as it should.
        }
        tessellator.setTranslation(0, 0, 0);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        for (int i = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH); i > depth; i--) GL11.glPopMatrix();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(true);
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void report(ItemStack stack, Throwable error) {
        String name = Item.itemRegistry.getNameForObject(stack.getItem()) + "@" + stack.getItemDamage();
        if (KNOWN.add(name)) LOG.warn("The item " + name + " cannot be drawn", error);
    }
}
