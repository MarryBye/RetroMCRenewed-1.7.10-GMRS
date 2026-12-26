package com.marrybye.retromcrenewed.common.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.BlockModels;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Beds of 26.4 have no picture, their items show the block. */
@SideOnly(Side.CLIENT)
public abstract class BedItemRenderer implements IItemRenderer {

    protected abstract String getModel(ItemStack item, boolean head);

    /** In quarter turns, for models that do not lie to the north. */
    protected int getRotation() {
        return 0;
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
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        } else {
            GL11.glTranslatef(0.0F, 0.1F, 0.0F);
        }
        GL11.glScalef(0.6F, 0.6F, 0.6F);
        // The bed lies along the z axis, with the foot at the front.
        GL11.glTranslatef(-0.5F, -0.3F, 0.0F);
        BlockModels.get(getModel(item, false))
            .render(this.getRotation());
        GL11.glTranslatef(0.0F, 0.0F, -1.0F);
        BlockModels.get(getModel(item, true))
            .render(this.getRotation());
        GL11.glPopMatrix();
    }
}
