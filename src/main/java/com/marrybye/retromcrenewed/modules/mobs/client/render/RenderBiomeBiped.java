package com.marrybye.retromcrenewed.modules.mobs.client.render;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.BabyHumanoidModel;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;
import com.marrybye.retromcrenewed.common.client.render.look.BabyEquipment;
import com.marrybye.retromcrenewed.common.client.render.look.MobLook;
import com.marrybye.retromcrenewed.common.client.render.look.MobLooks;

/** Zombies and skeletons of the biomes: a body, clothes over it and glowing spots. */
public class RenderBiomeBiped extends RenderBiped implements MobLooks.Source {

    private final BiomeTexture texture;
    private final TextureLayers<EntityLivingBase> layers = new TextureLayers<>();
    private ModelBiped clothes;
    private boolean bareChildren;
    private float size = 1.0F;
    private MobLook<EntityLivingBase> child;

    public RenderBiomeBiped(ModelBiped model, String texture) {
        super(model, 0.5F);
        this.texture = new BiomeTexture(texture);
    }

    public RenderBiomeBiped clothes(ModelBiped model, String texture) {
        this.clothes = model;
        this.layers.add(clothesLayer(texture));
        return this;
    }

    public RenderBiomeBiped clothesGlow(String texture) {
        this.layers.add(clothesLayer(texture).glowing());
        return this;
    }

    private TextureLayer<EntityLivingBase> clothesLayer(String texture) {
        return TextureLayer.<EntityLivingBase>of(new BiomeTexture(texture)::of)
            .model(this.clothes)
            .when(entity -> !this.bareChildren || !entity.isChild());
    }

    /** The clothes are drawn for grown mobs only. */
    public RenderBiomeBiped bareChildren() {
        this.bareChildren = true;
        return this;
    }

    /** Glowing spots of the body. Has to come before the clothes that cover them. */
    public RenderBiomeBiped glow(String texture) {
        this.layers.add(
            TextureLayer.<EntityLivingBase>of(new BiomeTexture(texture)::of)
                .glowing());
        return this;
    }

    public RenderBiomeBiped size(float size) {
        this.size = size;
        return this;
    }

    /** The children of 26.4 with the textures {@code name_baby.png}, and {@code glow} over them if it is not null. */
    public RenderBiomeBiped children(String name, String glow) {
        this.child = new MobLook<>(new BabyHumanoidModel("zombie_baby"), new BiomeTexture(name + "_baby")::of);
        if (glow != null) {
            this.child.add(
                TextureLayer.<EntityLivingBase>of(new BiomeTexture(glow + "_baby")::of)
                    .glowing());
        }
        BabyEquipment.add(this.child, "zombie_baby");
        return this;
    }

    @Override
    public MobLook<?> getLook(EntityLivingBase entity) {
        return this.child != null && entity.isChild() && BabyEquipment.canShow(entity) ? this.child : null;
    }

    /** Armour follows the raised arms. */
    @Override
    protected void func_82421_b() {
        this.field_82423_g = new ModelZombie(1.0F, true);
        this.field_82425_h = new ModelZombie(0.5F, true);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return this.texture.of(entity);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        if (this.size != 1.0F) GL11.glScalef(this.size, this.size, this.size);
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbAmount, float age, float headYaw,
        float headPitch, float scale) {
        super.renderModel(entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
        this.layers.render(this.mainModel, entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
    }

    /** Skeletons hold the bow a little lower, as in {@code RenderSkeleton}. */
    @Override
    protected void func_82422_c() {
        if (this.modelBipedMain instanceof net.minecraft.client.model.ModelSkeleton) {
            GL11.glTranslatef(0.09375F, 0.1875F, 0.0F);
        } else {
            super.func_82422_c();
        }
    }
}
