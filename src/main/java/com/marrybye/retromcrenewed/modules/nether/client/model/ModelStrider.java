package com.marrybye.retromcrenewed.modules.nether.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** AdultStriderModel and BabyStriderModel of 26.4. */
public class ModelStrider extends ModelBase {

    private static final float SPEED = 1.5F;
    private static final float PI = (float) Math.PI;
    private static final float[] BRISTLE_ANGLES = { 0.87266463F, 1.134464F, 1.2217305F };

    private final boolean baby;
    private final ModelRenderer body;
    private final ModelRenderer rightLeg;
    private final ModelRenderer leftLeg;
    /** From the top to the bottom, or from the front to the back. */
    private final ModelRenderer[] right = new ModelRenderer[3];
    private final ModelRenderer[] left = new ModelRenderer[3];

    public ModelStrider(boolean baby) {
        this.baby = baby;
        this.textureWidth = baby ? 32 : 64;
        this.textureHeight = baby ? 32 : 128;
        this.body = new ModelRenderer(this, 0, 0);
        if (baby) {
            this.body.addBox(-3.5F, -3.75F, -4, 7, 7, 8);
            this.rightLeg = this.part(0, 24, -1, 0, -1, 2, 4, 2, -1.5F, 20, 0);
            this.leftLeg = this.part(8, 24, -1, 0, -1, 2, 4, 2, 1.5F, 20, 0);
            for (int i = 0; i < 3; ++i) {
                this.right[i] = this.part(0, 15 + 3 * i, -3.5F, -2.5F, 0, 7, 3, 0, 0, -4.25F, -2 + 2 * i);
                this.body.addChild(this.right[i]);
            }
            return;
        }
        this.body.addBox(-8, -6, -8, 16, 14, 16);
        this.rightLeg = this.part(0, 32, -2, 0, -2, 4, 16, 4, -4, 8, 0);
        this.leftLeg = this.part(0, 55, -2, 0, -2, 4, 16, 4, 4, 8, 0);
        float[] rightY = { -5, -1, 4 };
        float[] leftY = { -6, -2, 3 };
        for (int i = 0; i < 3; ++i) {
            this.right[i] = new ModelRenderer(this, 16, 33 + 16 * i);
            this.right[i].mirror = true;
            this.right[i].addBox(-12, 0, 0, 12, 0, 16);
            this.right[i].setRotationPoint(-8, rightY[i], -8);
            this.left[i] = this.part(16, 33 + 16 * i, 0, 0, 0, 12, 0, 16, 8, leftY[i], -8);
            this.body.addChild(this.right[i]);
            this.body.addChild(this.left[i]);
        }
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, int width, int height, int depth, float atX,
        float atY, float atZ) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.addBox(x, y, z, width, height, depth);
        part.setRotationPoint(atX, atY, atZ);
        return part;
    }

    @Override
    public void render(Entity entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        amount = Math.min(amount, 0.25F);
        boolean ridden = entity.riddenByEntity != null;
        this.body.rotateAngleX = ridden ? 0 : pitch * PI / 180;
        this.body.rotateAngleY = ridden ? 0 : yaw * PI / 180;
        this.body.rotateAngleZ = 0.1F * MathHelper.sin(swing * SPEED) * 4 * amount;
        float step = swing * SPEED * 0.5F;
        this.leftLeg.rotateAngleX = MathHelper.sin(step) * 2 * amount;
        this.rightLeg.rotateAngleX = MathHelper.sin(step + PI) * 2 * amount;
        this.leftLeg.rotateAngleZ = PI / 18 * MathHelper.cos(step) * amount;
        this.rightLeg.rotateAngleZ = PI / 18 * MathHelper.cos(step + PI) * amount;
        float legs = this.baby ? 20 : 8;
        this.leftLeg.rotationPointY = legs + 4 * MathHelper.sin(step + PI) * amount;
        this.rightLeg.rotationPointY = legs + 4 * MathHelper.sin(step) * amount;
        this.body.rotationPointY = this.baby ? 17.25F - 2 * MathHelper.cos(swing * SPEED) * amount
            : 2 - 4 * MathHelper.cos(swing * SPEED) * amount;
        float flow = MathHelper.cos(swing * SPEED + PI) * amount;
        float[] moves = { flow * 0.6F + 0.1F * MathHelper.sin(age * 0.4F),
            flow * 1.2F + 0.1F * MathHelper.sin(age * 0.2F), flow * 1.3F + 0.05F * MathHelper.sin(age * -0.4F) };
        for (int i = 0; i < 3; ++i) {
            if (this.baby) this.right[i].rotateAngleX = moves[i];
            else {
                this.right[i].rotateAngleZ = -BRISTLE_ANGLES[i] + moves[i];
                this.left[i].rotateAngleZ = BRISTLE_ANGLES[i] + moves[i];
            }
        }
        this.body.render(scale);
        this.rightLeg.render(scale);
        this.leftLeg.render(scale);
    }
}
