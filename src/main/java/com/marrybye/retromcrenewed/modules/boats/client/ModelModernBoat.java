package com.marrybye.retromcrenewed.modules.boats.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;

/** BoatModel and RaftModel of 26.4. */
public class ModelModernBoat extends ModelBase {

    private static final float SCALE = 1 / 16F;
    private static final float HALF = (float) Math.PI / 2;

    private final ModelRenderer body = new ModelRenderer(this);
    private final ModelRenderer chest = new ModelRenderer(this);
    private final ModelRenderer leftPaddle;
    private final ModelRenderer rightPaddle;
    /** Keeps the water out of the boat; a raft has none. */
    private final ModelRenderer waterPatch;

    public ModelModernBoat(boolean raft, boolean chest) {
        this.textureWidth = 128;
        this.textureHeight = chest ? 128 : 64;
        if (raft) {
            ModelRenderer bottom = part(this.body, 0, 0, 0, -2.1F, 1, 1.5708F, 0);
            bottom.addBox(-14, -11, -4, 28, 20, 4);
            bottom.addBox(-14, -9, -8, 28, 16, 4);
            this.waterPatch = null;
        } else {
            part(this.body, 0, 0, 0, 3, 1, HALF, 0).addBox(-14, -9, -3, 28, 16, 3);
            part(this.body, 0, 19, -15, 4, 4, 0, HALF * 3).addBox(-13, -7, -1, 18, 6, 2);
            part(this.body, 0, 27, 15, 4, 0, 0, HALF).addBox(-8, -7, -1, 16, 6, 2);
            part(this.body, 0, 35, 0, 4, -9, 0, HALF * 2).addBox(-14, -7, -1, 28, 6, 2);
            part(this.body, 0, 43, 0, 4, 9, 0, 0).addBox(-14, -7, -1, 28, 6, 2);
            this.waterPatch = new ModelRenderer(this, 0, 0);
            this.waterPatch.addBox(-14, -9, -3, 28, 16, 3);
            this.waterPatch.setRotationPoint(0, -3, 1);
            this.waterPatch.rotateAngleX = HALF;
        }
        if (chest) {
            float up = raft ? -5.1F : 0;
            part(this.chest, 0, 76, -2, -5 + up, -6, 0, -HALF).addBox(0, 0, 0, 12, 8, 12);
            part(this.chest, 0, 59, -2, -9 + up, -6, 0, -HALF).addBox(0, 0, 0, 12, 4, 12);
            part(this.chest, 0, 59, -1, -6 + up, -1, 0, -HALF).addBox(0, 0, 0, 2, 4, 1);
        }
        this.leftPaddle = raft ? this.paddle(0, 24, -4, 9, -1.001F) : this.paddle(62, 0, -5, 9, -1.001F);
        this.rightPaddle = raft ? this.paddle(40, 24, -4, -9, 0.001F) : this.paddle(62, 20, -5, -9, 0.001F);
    }

    private ModelRenderer part(ModelRenderer parent, int u, int v, float x, float y, float z, float turnX,
        float turnY) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.setRotationPoint(x, y, z);
        part.rotateAngleX = turnX;
        part.rotateAngleY = turnY;
        parent.addChild(part);
        return part;
    }

    private ModelRenderer paddle(int u, int v, float y, float z, float bladeX) {
        ModelRenderer paddle = new ModelRenderer(this, u, v);
        paddle.addBox(-1, 0, -5, 2, 2, 18);
        paddle.addBox(bladeX, -3, 8, 1, 6, 7);
        paddle.setRotationPoint(3, y, z);
        paddle.rotateAngleZ = (float) Math.PI / 16;
        return paddle;
    }

    public void render(EntityModernBoat boat, float partialTicks) {
        turn(this.leftPaddle, boat.getRowingTime(0, partialTicks), false);
        turn(this.rightPaddle, boat.getRowingTime(1, partialTicks), true);
        this.body.render(SCALE);
        this.leftPaddle.render(SCALE);
        this.rightPaddle.render(SCALE);
    }

    /** It has a texture of its own when it is of metal. */
    public void renderChest() {
        this.chest.render(SCALE);
    }

    public void renderWaterPatch() {
        if (this.waterPatch != null) this.waterPatch.render(SCALE);
    }

    private static void turn(ModelRenderer paddle, float time, boolean right) {
        float pi = (float) Math.PI;
        paddle.rotateAngleX = lerp((MathHelper.sin(-time) + 1) / 2, -pi / 3, -pi / 12);
        paddle.rotateAngleY = lerp((MathHelper.sin(-time + 1) + 1) / 2, -pi / 4, pi / 4);
        if (right) paddle.rotateAngleY = pi - paddle.rotateAngleY;
    }

    private static float lerp(float progress, float from, float to) {
        return from + progress * (to - from);
    }
}
