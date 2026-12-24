package com.marrybye.retromcrenewed.modules.ocean.client.render;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.ocean.client.model.ModelTurtle;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityTurtle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderTurtle extends RenderLiving {

    public static final String TEXTURE = "retromcrenewed:textures/entity/turtle/turtle.png";
    public static final String BABY_TEXTURE = "retromcrenewed:textures/entity/turtle/turtle_baby.png";
    private static final ResourceLocation ADULT = new ResourceLocation(TEXTURE);
    private static final ResourceLocation BABY = new ResourceLocation(BABY_TEXTURE);

    private final ModelBase adult = this.mainModel;
    private final ModelBase baby = new ModelTurtle(true);

    public RenderTurtle() {
        super(new ModelTurtle(false), 0.7F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = entity.isChild() ? this.baby : this.adult;
        this.shadowSize = entity.isChild() ? 0.15F : 0.7F;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityTurtle) entity).isChild() ? BABY : ADULT;
    }
}
