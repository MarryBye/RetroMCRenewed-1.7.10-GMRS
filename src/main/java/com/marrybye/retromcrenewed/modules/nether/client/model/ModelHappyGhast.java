package com.marrybye.retromcrenewed.modules.nether.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;

/** HappyGhastModel of 26.4 before it is scaled by four. */
public class ModelHappyGhast extends ModelBase {

    private static final float[][] TENTACLES = { { -3.75F, -5, 5 }, { 1.25F, -5, 7 }, { 6.25F, -5, 4 },
        { -6.25F, 0, 5 }, { -1.25F, 0, 5 }, { 3.75F, 0, 7 }, { -3.75F, 5, 8 }, { 1.25F, 5, 8 }, { 6.25F, 5, 5 } };
    /** What the harness leaves of the body. */
    private static final float SQUEEZE = 0.9375F;

    private final ModelRenderer body;
    private final ModelRenderer[] tentacles = new ModelRenderer[TENTACLES.length];

    public ModelHappyGhast(boolean baby) {
        this(baby, 0);
    }

    public ModelHappyGhast(boolean baby, float grow) {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.body = new ModelRenderer(this, 0, 0);
        this.body.addBox(-8, -8, -8, 16, 16, 16, grow);
        this.body.setRotationPoint(0, 16, 0);
        if (baby) {
            ModelRenderer inner = new ModelRenderer(this, 0, 32);
            inner.addBox(-8, -16, -8, 16, 16, 16, grow - 0.5F);
            inner.setRotationPoint(0, 8, 0);
            this.body.addChild(inner);
        }
        for (int i = 0; i < TENTACLES.length; ++i) {
            ModelRenderer tentacle = new ModelRenderer(this, 0, 0);
            tentacle.addBox(-1, 0, -1, 2, (int) TENTACLES[i][2], 2, grow);
            tentacle.setRotationPoint(TENTACLES[i][0], 7, TENTACLES[i][1]);
            this.body.addChild(tentacle);
            this.tentacles[i] = tentacle;
        }
    }

    @Override
    public void render(Entity entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        for (int i = 0; i < this.tentacles.length; ++i)
            this.tentacles[i].rotateAngleX = 0.2F * MathHelper.sin(age * 0.3F + i) + 0.4F;
        GL11.glPushMatrix();
        if (((EntityHappyGhast) entity).getHarness() >= 0) {
            GL11.glTranslatef(0, 16 * scale, 0);
            GL11.glScalef(SQUEEZE, SQUEEZE, SQUEEZE);
            GL11.glTranslatef(0, -16 * scale, 0);
        }
        this.body.render(scale);
        GL11.glPopMatrix();
    }
}
