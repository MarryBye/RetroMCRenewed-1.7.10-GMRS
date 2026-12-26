package com.marrybye.retromcrenewed.modules.pale.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;
import com.marrybye.retromcrenewed.modules.pale.entity.EntityCreaking;

/** CreakingRenderer of 26.4. */
final class RenderCreaking extends RenderLiving {

    private static final ResourceLocation TEXTURE = texture("creaking");
    private static final ResourceLocation EYES = texture("creaking_eyes");

    private final TextureLayers<EntityCreaking> layers = new TextureLayers<EntityCreaking>().add(
        TextureLayer.<EntityCreaking>of(EYES)
            .when(EntityCreaking::hasGlowingEyes)
            .glowing());

    RenderCreaking() {
        super(new CreakingModel(), 0.6F);
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/creaking/" + name + ".png");
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected void renderModel(EntityLivingBase creaking, float limbSwing, float limbAmount, float age, float headYaw,
        float headPitch, float scale) {
        super.renderModel(creaking, limbSwing, limbAmount, age, headYaw, headPitch, scale);
        this.layers
            .render(this.mainModel, (EntityCreaking) creaking, limbSwing, limbAmount, age, headYaw, headPitch, scale);
    }
}
