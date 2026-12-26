package com.marrybye.retromcrenewed.modules.animals.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.mount.ChestOnMount;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityCamel;

/** CamelRenderer of 26.4. */
final class RenderCamel extends RenderLiving {

    private static final float PIXEL = 0.0625F;
    private static final ResourceLocation ADULT = texture("camel/camel");
    private static final ResourceLocation BABY = texture("camel/camel_baby");
    private static final ResourceLocation SADDLE = texture("equipment/camel_saddle/saddle");

    private final CamelModel adult;
    private final CamelModel baby = new CamelModel("camel_baby");

    RenderCamel() {
        this(new CamelModel("camel"));
    }

    private RenderCamel(CamelModel adult) {
        super(adult, 0.7F);
        this.adult = adult;
        this.setRenderPassModel(new CamelModel("camel_saddle"));
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 0 || entity.isChild() || !((EntityCamel) entity).isHorseSaddled()) return -1;
        this.bindTexture(SADDLE);
        return 1;
    }

    /** A chest from before there were saddlebags: half of it on each side. */
    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        ItemStack chest = ((EntityCamel) entity).getMountChest()
            .getChest();
        if (chest == null || chest.getItem() == AnimalItems.saddlebags) return;
        for (int side = -1; side <= 1; side += 2) {
            GL11.glPushMatrix();
            this.adult.part("root")
                .postRender(PIXEL);
            this.adult.part("body")
                .postRender(PIXEL);
            GL11.glTranslatef(side * 9.25F * PIXEL, -7 * PIXEL, -2 * PIXEL);
            GL11.glRotatef(side * 90, 0, 1, 0);
            GL11.glScalef(0.6F, 0.6F, 0.25F);
            ChestOnMount.draw(chest);
            GL11.glPopMatrix();
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityCamel) entity).isChild() ? BABY : ADULT;
    }
}
