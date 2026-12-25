package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/** ElytraModel of 26.4. */
final class ModelElytra extends ModelBase {

    private final ModelRenderer leftWing = new ModelRenderer(this, 22, 0);
    private final ModelRenderer rightWing = new ModelRenderer(this, 22, 0);

    ModelElytra() {
        this.leftWing.addBox(-10, 0, 0, 10, 20, 2, 1);
        this.leftWing.rotationPointX = 5;
        this.rightWing.mirror = true;
        this.rightWing.addBox(0, 0, 0, 10, 20, 2, 1);
        this.rightWing.rotationPointX = -5;
    }

    void render(boolean crouching, float x, float y, float z, float scale) {
        this.leftWing.rotationPointY = crouching ? 3 : 0;
        this.leftWing.rotateAngleX = x;
        this.leftWing.rotateAngleY = y;
        this.leftWing.rotateAngleZ = z;
        this.rightWing.rotationPointY = this.leftWing.rotationPointY;
        this.rightWing.rotateAngleX = x;
        this.rightWing.rotateAngleY = -y;
        this.rightWing.rotateAngleZ = -z;
        this.leftWing.render(scale);
        this.rightWing.render(scale);
    }
}
