package com.marrybye.retromcrenewed.modules.mobs.client.render;

import net.minecraft.client.renderer.entity.RenderCreeper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;

public class RenderBiomeCreeper extends RenderCreeper {

    private final BiomeTexture texture;
    private final TextureLayers<EntityLivingBase> layers = new TextureLayers<>();

    public RenderBiomeCreeper(String name, boolean glows) {
        this.texture = new BiomeTexture("creeper/" + name);
        if (glows) {
            this.layers.add(
                TextureLayer.<EntityLivingBase>of(new BiomeTexture("creeper/" + name + "_glow")::of)
                    .glowing());
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCreeper creeper) {
        return this.texture.of(creeper);
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbAmount, float age, float headYaw,
        float headPitch, float scale) {
        super.renderModel(entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
        this.layers.render(this.mainModel, entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
    }
}
