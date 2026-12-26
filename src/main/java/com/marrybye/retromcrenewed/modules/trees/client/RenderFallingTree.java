package com.marrybye.retromcrenewed.modules.trees.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.trees.EntityFallingTree;
import com.marrybye.retromcrenewed.modules.trees.EntityFallingTree.Part;

/** Thousands of blocks that keep their shape, so they are drawn once into a list. */
public class RenderFallingTree extends Render {

    private final Map<EntityFallingTree, Integer> lists = new HashMap<>();

    public RenderFallingTree() {
        this.shadowSize = 0;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityFallingTree tree = (EntityFallingTree) entity;
        this.deleteOld(tree);
        Integer list = this.lists.get(tree);
        GL11.glPushMatrix();
        RenderHelper.disableStandardItemLighting();
        this.bindEntityTexture(tree);
        if (list == null) this.lists.put(tree, list = compile(tree));
        GL11.glTranslated(x, y, z);
        float angle = tree.getAngle(partialTicks) * 180 / (float) Math.PI;
        GL11.glRotatef(angle, tree.getDirectionZ(), 0, -tree.getDirectionX());
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GL11.glCallList(list);
        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glColor4f(1, 1, 1, 1);
        RenderHelper.enableStandardItemLighting();
        GL11.glPopMatrix();
    }

    private void deleteOld(EntityFallingTree current) {
        this.lists.entrySet()
            .removeIf(entry -> {
                EntityFallingTree tree = entry.getKey();
                if (!tree.isDead && tree.worldObj == current.worldObj) return false;
                GLAllocation.deleteDisplayLists(entry.getValue());
                return true;
            });
    }

    private static int compile(EntityFallingTree tree) {
        int x = MathHelper.floor_double(tree.posX);
        int y = MathHelper.floor_double(tree.posY);
        int z = MathHelper.floor_double(tree.posZ);
        TreeBlocks blocks = new TreeBlocks(tree.worldObj, x, y, z, tree.getTreeParts());
        RenderBlocks renderer = new RenderBlocks(blocks);
        Tessellator tessellator = Tessellator.instance;
        int list = GLAllocation.generateDisplayLists(1);
        GL11.glNewList(list, GL11.GL_COMPILE);
        tessellator.startDrawingQuads();
        tessellator.setTranslation(-x - 0.5D, -y, -z - 0.5D);
        for (Part part : tree.getTreeParts())
            renderer.renderBlockByRenderType(part.block, x + part.x, y + part.y, z + part.z);
        tessellator.draw();
        tessellator.setTranslation(0, 0, 0);
        GL11.glEndList();
        return list;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationBlocksTexture;
    }
}
