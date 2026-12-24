package com.marrybye.retromcrenewed.common.client.animation;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;

/** The model that is being posed and what the game knows about its movement. Lives for one call only. */
public final class BipedPose {

    public final ModelBiped model;
    /** Null when a model is drawn without a mob. */
    public final Entity entity;
    public final float limbSwing;
    public final float limbSwingAmount;
    public final float age;
    public final float headYaw;
    public final float headPitch;

    /** Set by an animation that needs the arms, so that later ones leave them alone. */
    public boolean armsBusy;

    private final int heldItemLeft;
    private final int heldItemRight;

    public BipedPose(ModelBiped model, Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
        float headPitch) {
        this.model = model;
        this.entity = entity;
        this.limbSwing = limbSwing;
        this.limbSwingAmount = limbSwingAmount;
        this.age = age;
        this.headYaw = headYaw;
        this.headPitch = headPitch;
        this.heldItemLeft = model.heldItemLeft;
        this.heldItemRight = model.heldItemRight;
    }

    /** Undoes what {@link BipedAnimation#before} did to the held items, which belong to the renderer. */
    void restoreHeldItems() {
        this.model.heldItemLeft = this.heldItemLeft;
        this.model.heldItemRight = this.heldItemRight;
    }
}
