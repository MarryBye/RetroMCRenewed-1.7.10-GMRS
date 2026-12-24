package com.marrybye.retromcrenewed.modules.mobs.client.render;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** A texture of a biome mob in its two looks, {@code name.png} and {@code name_2.png}. */
public final class BiomeTexture {

    private final ResourceLocation first;
    private final ResourceLocation second;

    public BiomeTexture(String name) {
        this.first = new ResourceLocation("retromcrenewed:textures/entity/" + name + ".png");
        this.second = new ResourceLocation("retromcrenewed:textures/entity/" + name + "_2.png");
    }

    public ResourceLocation of(Entity entity) {
        return EntityTextures.look(entity) == 0 ? this.first : this.second;
    }
}
