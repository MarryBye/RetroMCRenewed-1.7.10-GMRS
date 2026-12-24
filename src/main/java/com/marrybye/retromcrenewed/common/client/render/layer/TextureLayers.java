package com.marrybye.retromcrenewed.common.client.render.layer;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;

/**
 * The layers over the body of a mob, from the inside to the outside. A renderer calls {@link #render} at the end of its
 * {@code renderModel}.
 *
 * @param <E> the kind of mob
 */
public final class TextureLayers<E extends EntityLivingBase> {

    private final List<TextureLayer<E>> layers = new ArrayList<>();

    public TextureLayers<E> add(TextureLayer<E> layer) {
        this.layers.add(layer);
        return this;
    }

    /** Nothing is drawn for an invisible mob. */
    public void render(ModelBase body, E entity, float limbSwing, float limbAmount, float age, float headYaw,
        float headPitch, float scale) {
        if (entity.isInvisible()) return;
        ModelBase drawn = null;
        for (TextureLayer<E> layer : this.layers) {
            ModelBase model = layer.render(body, entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
            if (model == null || model == drawn) continue;
            if (drawn != null) HurtLayer.render(drawn, entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
            drawn = model;
        }
        if (drawn != null) HurtLayer.render(drawn, entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
    }
}
