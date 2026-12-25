package com.marrybye.retromcrenewed.modules.nether.client.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.nether.client.model.ModelStrider;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityStrider;

/** StriderRenderer of 26.4. */
public class RenderStrider extends RenderLiving {

    private static final ResourceLocation SADDLE = texture("strider_saddle");
    private static final ResourceLocation[] TEXTURES = { texture("strider"), texture("strider_cold"),
        texture("strider_baby"), texture("strider_cold_baby") };

    private final ModelStrider adult;
    private final ModelStrider baby = new ModelStrider(true);

    public RenderStrider() {
        this(new ModelStrider(false));
    }

    private RenderStrider(ModelStrider adult) {
        super(adult, 0.5F);
        this.adult = adult;
        this.setRenderPassModel(new ModelStrider(false));
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("retromcrenewed", "textures/entity/strider/" + name + ".png");
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
        if (((EntityStrider) entity).isCold()) yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D);
        super.rotateCorpse(entity, age, yaw, partialTicks);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 0 || entity.isChild() || !((EntityStrider) entity).isSaddled()) return -1;
        this.bindTexture(SADDLE);
        return 1;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityStrider strider = (EntityStrider) entity;
        return TEXTURES[(strider.isChild() ? 2 : 0) + (strider.isCold() ? 1 : 0)];
    }
}
