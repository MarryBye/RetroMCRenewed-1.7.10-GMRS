package com.marrybye.retromcrenewed.modules.copper.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.tileentity.TileEntityChestRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperChest;

/** The chests of 1.7.10 in copper. */
final class CopperChestRenderer extends TileEntityChestRenderer implements IItemRenderer {

    private static final String[] AGES = { "copper", "copper_exposed", "copper_weathered", "copper_oxidized" };
    private static final ResourceLocation[] SINGLE = new ResourceLocation[AGES.length];
    private static final ResourceLocation[] DOUBLE = new ResourceLocation[AGES.length];
    static {
        for (int i = 0; i < AGES.length; i++) {
            String path = "retromcrenewed:textures/entity/chest/" + AGES[i];
            SINGLE[i] = new ResourceLocation(path + ".png");
            DOUBLE[i] = new ResourceLocation(path + "_double.png");
        }
    }

    private final ModelChest model = new ModelChest();
    private int age;

    @Override
    public void renderTileEntityAt(TileEntityChest chest, double x, double y, double z, float partialTicks) {
        this.age = chest.getBlockType() instanceof BlockCopperChest block ? block.getAge() : 0;
        super.renderTileEntityAt(chest, x, y, z, partialTicks);
    }

    /** The renderer of 1.7.10 only has to know whether the chest is a double one. */
    @Override
    protected void bindTexture(ResourceLocation texture) {
        boolean isDouble = texture.getResourcePath()
            .endsWith("_double.png");
        super.bindTexture((isDouble ? DOUBLE : SINGLE)[this.age]);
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
        if (!(Block.getBlockFromItem(item.getItem()) instanceof BlockCopperChest chest)) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(SINGLE[chest.getAge()]);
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
