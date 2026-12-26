package com.marrybye.retromcrenewed.modules.nether.client.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.mount.ChestOnMount;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.nether.client.model.ModelHappyGhast;
import com.marrybye.retromcrenewed.modules.nether.client.model.ModelHarness;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;

public class RenderHappyGhast extends RenderLiving {

    private static final ResourceLocation ADULT = texture("happy_ghast");
    private static final ResourceLocation BABY = texture("happy_ghast_baby");
    private static final float SCALE = 4;
    private static final float CHEST_SCALE = 1.5F / SCALE;
    private static final float BABY_SCALE = 0.2375F;

    private static final ResourceLocation ROPES = texture("happy_ghast_ropes");

    private final ModelHarness harness = new ModelHarness();
    private final ModelHappyGhast ropes = new ModelHappyGhast(false, 0.2F);
    private final ModelHappyGhast adult;
    private final ModelHappyGhast baby = new ModelHappyGhast(true);
    private final ResourceLocation[] harnesses = new ResourceLocation[DyeColors.COUNT];

    public RenderHappyGhast() {
        this(new ModelHappyGhast(false));
    }

    private RenderHappyGhast(ModelHappyGhast adult) {
        super(adult, 2);
        this.adult = adult;
        for (int i = 0; i < this.harnesses.length; ++i) this.harnesses[i] = texture(DyeColors.getName(i) + "_harness");
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("retromcrenewed", "textures/entity/ghast/" + name + ".png");
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        this.shadowSize = entity.isChild() ? 2 * BABY_SCALE : 2;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        float scale = entity.isChild() ? SCALE * BABY_SCALE : SCALE;
        GL11.glScalef(scale, scale, scale);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        int color = ((EntityHappyGhast) entity).getHarness();
        if (pass > 1 || color < 0 || entity.isChild()) return -1;
        if (pass == 1 && !((EntityHappyGhast) entity).holdsLeash()) return -1;
        this.setRenderPassModel(pass == 0 ? this.harness : this.ropes);
        this.bindTexture(pass == 0 ? this.harnesses[color & 15] : ROPES);
        return 1;
    }

    /** In the middle between the riders. */
    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        ItemStack chest = ((EntityHappyGhast) entity).getMountChest()
            .getChest();
        if (chest == null || entity.isChild()) return;
        GL11.glPushMatrix();
        // On the back, one and a half blocks large.
        GL11.glTranslatef(0, 0.5F - CHEST_SCALE / 2, 0);
        GL11.glScalef(CHEST_SCALE, CHEST_SCALE, CHEST_SCALE);
        ChestOnMount.draw(chest);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityLivingBase) entity).isChild() ? BABY : ADULT;
    }
}
