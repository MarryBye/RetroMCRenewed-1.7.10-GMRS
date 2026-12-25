package com.marrybye.retromcrenewed.modules.ocean.client.render;

import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;
import com.marrybye.retromcrenewed.common.client.render.look.BabyEquipment;
import com.marrybye.retromcrenewed.common.client.render.look.MobLook;
import com.marrybye.retromcrenewed.common.client.render.look.MobLooks;
import com.marrybye.retromcrenewed.modules.ocean.client.model.BabyDrownedModel;
import com.marrybye.retromcrenewed.modules.ocean.client.model.ModelDrowned;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityDrowned;

/**
 * Direct port of Minecraft 26.4 {@code DrownedRenderer}, including smooth underwater swimming body tilt, baby
 * textures and the translucent outer layer texture ({@code drowned_outer_layer.png}).
 */
public class RenderDrowned extends RenderBiped implements MobLooks.Source {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "retromcrenewed:textures/entity/zombie/drowned.png");
    private static final ResourceLocation OUTER_TEXTURE = new ResourceLocation(
        "retromcrenewed:textures/entity/zombie/drowned_outer_layer.png");

    private static final ResourceLocation BABY_TEXTURE = new ResourceLocation(
        "retromcrenewed:textures/entity/zombie/drowned_baby.png");
    private static final ResourceLocation OUTER_BABY_TEXTURE = new ResourceLocation(
        "retromcrenewed:textures/entity/zombie/drowned_outer_layer_baby.png");

    private final TextureLayers<EntityLivingBase> layers = new TextureLayers<>().add(
        TextureLayer.of(OUTER_TEXTURE)
            .model(new ModelDrowned(0.25F)));

    private final MobLook<EntityDrowned> child = BabyEquipment.add(
        new MobLook<EntityDrowned>(new BabyDrownedModel("drowned_baby"), entity -> BABY_TEXTURE).add(
            TextureLayer.<EntityDrowned>of(OUTER_BABY_TEXTURE)
                .model(new BabyDrownedModel("drowned_baby_outer"))),
        "drowned_baby");

    public RenderDrowned() {
        super(new ModelDrowned(), 0.5F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.shadowSize = entity.isChild() ? 0.25F : 0.5F;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    public MobLook<?> getLook(EntityLivingBase entity) {
        return entity.isChild() && BabyEquipment.canShow(entity) ? this.child : null;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ageInTicks,
        float netHeadYaw, float headPitch, float scale) {
        super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        this.layers
            .render(this.mainModel, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float bodyYaw, float partialTicks) {
        super.rotateCorpse(entity, age, bodyYaw, partialTicks);
        if (entity instanceof EntityDrowned drowned) {
            float swimAmount = drowned.getSwimAmount(partialTicks);
            if (swimAmount > 0.0F) {
                float pitch = drowned.prevRotationPitch
                    + (drowned.rotationPitch - drowned.prevRotationPitch) * partialTicks;
                float targetRotX = -10.0F - pitch;
                float rotX = swimAmount * targetRotX;
                float pivotY = drowned.height * 0.5F;
                GL11.glTranslatef(0.0F, pivotY, 0.0F);
                GL11.glRotatef(rotX, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, -pivotY, 0.0F);
            }
        }
    }
}
