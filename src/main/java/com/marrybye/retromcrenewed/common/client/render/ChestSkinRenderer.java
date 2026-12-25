package com.marrybye.retromcrenewed.common.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.tileentity.TileEntityChestRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** The chests of 1.7.10 with another texture, as blocks and as items. */
public abstract class ChestSkinRenderer extends TileEntityChestRenderer implements IItemRenderer {

    /** The texture of a single chest and of a double one. */
    public static final class Skin {

        private final ResourceLocation single;
        private final ResourceLocation pair;

        public Skin(String name) {
            String path = "retromcrenewed:textures/entity/chest/" + name;
            this.single = new ResourceLocation(path + ".png");
            this.pair = new ResourceLocation(path + "_double.png");
        }
    }

    private final ModelChest model = new ModelChest();
    private Skin skin;

    protected abstract Skin getSkin(TileEntityChest chest);

    protected abstract Skin getSkin(ItemStack stack);

    @Override
    public void renderTileEntityAt(TileEntityChest chest, double x, double y, double z, float partialTicks) {
        this.skin = this.getSkin(chest);
        super.renderTileEntityAt(chest, x, y, z, partialTicks);
    }

    /** The renderer of 1.7.10 only has to know whether the chest is a double one. */
    @Override
    protected void bindTexture(ResourceLocation texture) {
        boolean isDouble = texture.getResourcePath()
            .endsWith("_double.png");
        super.bindTexture(isDouble ? this.skin.pair : this.skin.single);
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
            .bindTexture(this.getSkin(item).single);
        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1, 1, 1, 1);
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON)
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        // The front to the viewer, as chests of 1.7.10 are shown.
        GL11.glRotatef(90, 0, 1, 0);
        GL11.glScalef(1, -1, -1);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        this.model.chestLid.rotateAngleX = 0;
        this.model.renderAll();
        // Rescaling stays on: the icons that follow would become dark without it.
        GL11.glPopMatrix();
    }
}
