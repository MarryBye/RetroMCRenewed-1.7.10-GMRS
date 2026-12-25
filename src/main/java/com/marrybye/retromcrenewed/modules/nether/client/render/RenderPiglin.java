package com.marrybye.retromcrenewed.modules.nether.client.render;

import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.render.HandMirror;
import com.marrybye.retromcrenewed.common.client.render.HeldItemLayer;
import com.marrybye.retromcrenewed.modules.nether.client.model.ModelBabyPiglin;
import com.marrybye.retromcrenewed.modules.nether.client.model.ModelPiglin;
import com.marrybye.retromcrenewed.modules.nether.client.model.PiglinPose;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityAbstractPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglinBrute;

/** PiglinRenderer and ZombifiedPiglinRenderer of 26.4. The armour of 1.7.10 has no size for babies, they show none. */
public class RenderPiglin extends RenderBiped {

    private static final String FOLDER = "textures/entity/piglin/";
    private static final ResourceLocation PIGLIN = texture("piglin");
    private static final ResourceLocation BABY = texture("piglin_baby");
    private static final ResourceLocation BRUTE = texture("piglin_brute");
    private static final ResourceLocation ZOMBIFIED = texture("zombified_piglin");
    private static final ResourceLocation ZOMBIFIED_BABY = texture("zombified_piglin_baby");

    private final ModelPiglin adult;
    private final ModelPiglin baby = new ModelBabyPiglin();

    public RenderPiglin() {
        this(new ModelPiglin());
    }

    private RenderPiglin(ModelPiglin adult) {
        super(adult, 0.5F);
        this.adult = adult;
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("retromcrenewed", FOLDER + name + ".png");
    }

    @Override
    protected void func_82421_b() {
        this.field_82423_g = new PiglinPose.Armor(1);
        this.field_82425_h = new PiglinPose.Armor(0.5F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        this.mainModel = this.modelBipedMain = entity.isChild() ? this.baby : this.adult;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    /** Shivers before it becomes a zombie. */
    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
        if (entity instanceof EntityAbstractPiglin piglin && piglin.isConverting())
            yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D);
        super.rotateCorpse(entity, age, yaw, partialTicks);
    }

    @Override
    protected int shouldRenderPass(EntityLiving entity, int pass, float partialTicks) {
        return entity.isChild() ? -1 : super.shouldRenderPass(entity, pass, partialTicks);
    }

    @Override
    protected void renderEquippedItems(EntityLiving entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        ItemStack admired = entity instanceof EntityPiglin piglin ? piglin.getOffhandItem() : null;
        if (admired == null) return;
        GL11.glPushMatrix();
        this.modelBipedMain.bipedLeftArm.postRender(0.0625F);
        HandMirror.begin();
        HeldItemLayer.draw(entity, admired, false);
        HandMirror.end();
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLiving entity) {
        if (entity instanceof EntityPigZombie) return entity.isChild() ? ZOMBIFIED_BABY : ZOMBIFIED;
        if (entity instanceof EntityPiglinBrute) return BRUTE;
        return entity.isChild() ? BABY : PIGLIN;
    }
}
