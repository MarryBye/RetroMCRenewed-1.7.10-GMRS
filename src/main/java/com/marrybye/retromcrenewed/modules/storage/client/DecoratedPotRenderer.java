package com.marrybye.retromcrenewed.modules.storage.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.HorizontalFacing;
import com.marrybye.retromcrenewed.modules.storage.ItemPotterySherd;
import com.marrybye.retromcrenewed.modules.storage.PotDecorations;
import com.marrybye.retromcrenewed.modules.storage.TileEntityDecoratedPot;

/** DecoratedPotRenderer of 26.4, for the block and for its item. */
final class DecoratedPotRenderer extends TileEntitySpecialRenderer implements IItemRenderer {

    private static final float PIXEL = 0.0625F;
    private static final float PI = (float) Math.PI;
    private static final float DEGREES = 180 / PI;
    private static final float TILT = 0.015625F;
    private static final float TURN = 0.125F;
    private static final ResourceLocation BASE = getTexture("decorated_pot_base");
    private static final ResourceLocation PLAIN = getTexture("decorated_pot_side");
    private static final ResourceLocation[] PATTERNS = new ResourceLocation[ItemPotterySherd.NAMES.length];
    /** Turns for a player who looked north, south, west and east. */
    private static final int[] TURNS = { 0, 180, 90, 270 };
    /** Turns that bring the back, the left, the right and the front to the south. */
    private static final int[] SIDE_TURNS = { 180, 270, 90, 0 };

    static {
        for (int i = 0; i < PATTERNS.length; i++)
            PATTERNS[i] = getTexture(ItemPotterySherd.NAMES[i] + "_pottery_pattern");
    }

    private final ModelRenderer neck;

    DecoratedPotRenderer() {
        ModelBase model = new ModelBase() {};
        model.textureWidth = 32;
        model.textureHeight = 32;
        this.neck = new ModelRenderer(model, 0, 0);
        this.neck.addBox(4, 17, 4, 8, 3, 8, -0.1F);
        this.neck.setTextureOffset(0, 5)
            .addBox(5, 20, 5, 6, 1, 6, 0.2F);
        this.neck.setRotationPoint(0, 37, 16);
        this.neck.rotateAngleX = PI;
    }

    private static ResourceLocation getTexture(String name) {
        return new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/decorated_pot/" + name + ".png");
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityDecoratedPot pot = (TileEntityDecoratedPot) tile;
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(TURNS[HorizontalFacing.getSide(tile.getBlockMetadata()) - 2], 0, 1, 0);
        if (pot.getWobble() >= 0) wobble(pot.getWobble(), pot.getWobbleProgress(partialTicks));
        GL11.glTranslatef(-0.5F, 0, -0.5F);
        this.draw(pot.getSides());
        GL11.glPopMatrix();
    }

    private static void wobble(int style, float progress) {
        if (progress < 0 || progress > 1) return;
        if (style == TileEntityDecoratedPot.POSITIVE) {
            float time = progress * PI * 2;
            float tilt = -1.5F * (MathHelper.cos(time) + 0.5F) * MathHelper.sin(time / 2);
            GL11.glRotatef(-tilt * TILT * DEGREES, 1, 0, 0);
            GL11.glRotatef(MathHelper.sin(time) * TILT * DEGREES, 0, 0, 1);
        } else GL11.glRotatef(MathHelper.sin(progress * 3 * PI) * TURN * (1 - progress) * DEGREES, 0, 1, 0);
    }

    private static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
    }

    /** From the corner of the block. */
    private void draw(int[] sides) {
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1, 1, 1, 1);
        bind(BASE);
        this.neck.render(PIXEL);
        Tessellator tessellator = Tessellator.instance;
        double low = PIXEL;
        double high = 1 - PIXEL;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0, 1, 0);
        tessellator.addVertexWithUV(low, 1, low, 14 / 32D, 13 / 32D);
        tessellator.addVertexWithUV(low, 1, high, 14 / 32D, 27 / 32D);
        tessellator.addVertexWithUV(high, 1, high, 28 / 32D, 27 / 32D);
        tessellator.addVertexWithUV(high, 1, low, 28 / 32D, 13 / 32D);
        tessellator.setNormal(0, -1, 0);
        tessellator.addVertexWithUV(low, 0, high, 0, 13 / 32D);
        tessellator.addVertexWithUV(low, 0, low, 0, 27 / 32D);
        tessellator.addVertexWithUV(high, 0, low, 14 / 32D, 27 / 32D);
        tessellator.addVertexWithUV(high, 0, high, 14 / 32D, 13 / 32D);
        tessellator.draw();
        for (int side = 0; side < sides.length; side++) {
            bind(sides[side] < 0 ? PLAIN : PATTERNS[sides[side]]);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.5F, 0, 0.5F);
            GL11.glRotatef(SIDE_TURNS[side], 0, 1, 0);
            GL11.glTranslatef(-0.5F, 0, -0.5F);
            tessellator.startDrawingQuads();
            tessellator.setNormal(0, 0, 1);
            tessellator.addVertexWithUV(low, 1, high, low, 0);
            tessellator.addVertexWithUV(low, 0, high, low, 1);
            tessellator.addVertexWithUV(high, 0, high, high, 1);
            tessellator.addVertexWithUV(high, 1, high, high, 0);
            tessellator.draw();
            GL11.glPopMatrix();
        }
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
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
        GL11.glPushMatrix();
        if (type != ItemRenderType.EQUIPPED && type != ItemRenderType.EQUIPPED_FIRST_PERSON)
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        this.draw(PotDecorations.read(item));
        GL11.glPopMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
    }
}
