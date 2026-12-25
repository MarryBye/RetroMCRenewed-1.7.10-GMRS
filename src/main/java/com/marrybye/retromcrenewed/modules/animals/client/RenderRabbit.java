package com.marrybye.retromcrenewed.modules.animals.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;

/** RabbitRenderer of 26.4. */
final class RenderRabbit extends RenderLiving {

    private static final String[] NAMES = { "brown", "white", "black", "white_splotched", "gold", "salt" };
    private static final String TOAST = "Toast";
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    private final ModelBase adult = this.mainModel;
    private final ModelBase baby = new ModelRabbit(true);

    RenderRabbit() {
        super(new ModelRabbit(false), 0.3F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityRabbit rabbit = (EntityRabbit) entity;
        int type = rabbit.getRabbitType();
        String name = TOAST.equals(rabbit.getCustomNameTag()) ? "toast"
            : type == EntityRabbit.EVIL ? "caerbannog" : NAMES[type >= 0 && type < NAMES.length ? type : 0];
        return TEXTURES.computeIfAbsent(
            rabbit.isChild() ? name + "_baby" : name,
            key -> new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/rabbit/rabbit_" + key + ".png"));
    }
}
