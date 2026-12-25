package com.marrybye.retromcrenewed.modules.animals.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;

/** BeeRenderer of 26.4. */
final class RenderBee extends RenderLiving {

    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    private final ModelBase adult = this.mainModel;
    private final ModelBase baby = new ModelBee(true);

    RenderBee() {
        super(new ModelBee(false), 0.4F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityBee bee = (EntityBee) entity;
        String name = (bee.isAngry() ? "bee_angry" : "bee") + (bee.hasNectar() ? "_nectar" : "")
            + (bee.isChild() ? "_baby" : "");
        return TEXTURES.computeIfAbsent(
            name,
            key -> new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/bee/" + key + ".png"));
    }
}
