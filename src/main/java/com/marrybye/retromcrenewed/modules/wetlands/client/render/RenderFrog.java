package com.marrybye.retromcrenewed.modules.wetlands.client.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.wetlands.client.model.ModelFrog;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderFrog extends RenderLiving {

    public static final String TEXTURE = "retromcrenewed:textures/entity/frog/frog.png";
    private static final ResourceLocation LOCATION = new ResourceLocation(TEXTURE);

    public RenderFrog() {
        super(new ModelFrog(), 0.3F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return LOCATION;
    }
}
