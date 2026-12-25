package com.marrybye.retromcrenewed.modules.mobs.client.render;

import net.minecraft.client.renderer.entity.RenderIronGolem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;
import com.marrybye.retromcrenewed.modules.mobs.entity.GolemRepair;

/** IronGolemCrackinessLayer of 26.4. */
final class RenderCrackedGolem extends RenderIronGolem {

    private static final ResourceLocation[] CRACKS = { null, getCracks("low"), getCracks("medium"), getCracks("high") };

    private final TextureLayers<EntityIronGolem> layers = new TextureLayers<EntityIronGolem>()
        .add(TextureLayer.of(golem -> CRACKS[GolemRepair.getCrackiness(golem)]));

    private static ResourceLocation getCracks(String level) {
        return new ResourceLocation(
            "retromcrenewed:textures/entity/iron_golem/iron_golem_crackiness_" + level + ".png");
    }

    @Override
    protected void renderModel(EntityLivingBase golem, float limbSwing, float limbAmount, float age, float headYaw,
        float headPitch, float scale) {
        super.renderModel(golem, limbSwing, limbAmount, age, headYaw, headPitch, scale);
        this.layers
            .render(this.mainModel, (EntityIronGolem) golem, limbSwing, limbAmount, age, headYaw, headPitch, scale);
    }
}
