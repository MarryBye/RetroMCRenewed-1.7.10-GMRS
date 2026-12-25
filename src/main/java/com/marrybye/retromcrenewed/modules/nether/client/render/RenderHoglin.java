package com.marrybye.retromcrenewed.modules.nether.client.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.nether.client.model.ModelHoglin;

/** Hoglins and zoglins. */
public class RenderHoglin extends RenderLiving {

    private final ModelHoglin adult;
    private final ModelHoglin baby = new ModelHoglin(true);
    private final ResourceLocation texture;
    private final ResourceLocation babyTexture;

    public RenderHoglin(String name) {
        this(name, new ModelHoglin(false));
    }

    private RenderHoglin(String name, ModelHoglin adult) {
        super(adult, 0.7F);
        this.adult = adult;
        this.texture = new ResourceLocation("retromcrenewed", "textures/entity/hoglin/" + name + ".png");
        this.babyTexture = new ResourceLocation("retromcrenewed", "textures/entity/hoglin/" + name + "_baby.png");
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityLiving) entity).isChild() ? this.babyTexture : this.texture;
    }
}
