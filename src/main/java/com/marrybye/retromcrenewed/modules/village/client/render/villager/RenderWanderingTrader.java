package com.marrybye.retromcrenewed.modules.village.client.render.villager;

import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.PartModel;

/** WanderingTraderRenderer of 26.4. */
public final class RenderWanderingTrader extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "retromcrenewed",
        "textures/entity/wandering_trader/wandering_trader.png");
    private static final float DEGREES = 180 / (float) Math.PI;

    public RenderWanderingTrader() {
        super(new Model(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    /** CrossedArmsItemLayer: a flat item in front of the arms. */
    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        ItemStack held = entity.getHeldItem();
        if (held == null) return;
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glPushMatrix();
        ((Model) this.mainModel).part("arms")
            .postRender(0.0625F);
        GL11.glRotatef(0.75F * DEGREES, 1, 0, 0);
        GL11.glScalef(1.07F, 1.07F, 1.07F);
        GL11.glTranslatef(0, 0.13F, -0.34F);
        GL11.glRotatef(180, 1, 0, 0);
        // The place "ground" of flat items: half as large and an eighth higher.
        GL11.glTranslatef(0, 0.125F, 0);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        GL11.glTranslatef(-0.5F, -0.5F, 0.03125F);
        this.bindTexture(TextureMap.locationItemsTexture);
        for (int pass = 0; pass < held.getItem()
            .getRenderPasses(held.getItemDamage()); pass++) {
            int color = held.getItem()
                .getColorFromItemStack(held, pass);
            GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
            IIcon icon = held.getItem()
                .getIcon(held, pass);
            ItemRenderer.renderItemIn2D(
                Tessellator.instance,
                icon.getMaxU(),
                icon.getMinV(),
                icon.getMinU(),
                icon.getMaxV(),
                icon.getIconWidth(),
                icon.getIconHeight(),
                0.0625F);
        }
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glPopMatrix();
    }

    /** VillagerModel of 26.4. */
    private static final class Model extends PartModel {

        private Model() {
            super("wandering_trader");
        }

        @Override
        protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
            this.part("head").rotateAngleY = yaw;
            this.part("head").rotateAngleX = pitch;
            this.part("right_leg").rotateAngleX = MathHelper.cos(swing * 0.6662F) * 1.4F * amount * 0.5F;
            this.part("left_leg").rotateAngleX = MathHelper.cos(swing * 0.6662F + (float) Math.PI) * 1.4F
                * amount
                * 0.5F;
        }
    }
}
