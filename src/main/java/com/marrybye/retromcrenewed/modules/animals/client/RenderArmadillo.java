package com.marrybye.retromcrenewed.modules.animals.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** ArmadilloRenderer of 26.4. */
final class RenderArmadillo extends RenderLiving {

    private static final ResourceLocation ADULT = texture("armadillo");
    private static final ResourceLocation BABY = texture("armadillo_baby");

    private final ModelBase adult = this.mainModel;
    private final ModelBase baby = new ArmadilloModel(true);

    RenderArmadillo() {
        super(new ArmadilloModel(false), 0.4F);
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/armadillo/" + name + ".png");
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityLivingBase) entity).isChild() ? BABY : ADULT;
    }
}
