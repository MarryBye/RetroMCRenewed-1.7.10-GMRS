package com.marrybye.retromcrenewed.modules.ocean.client.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.ocean.client.model.ModelCod;
import com.marrybye.retromcrenewed.modules.ocean.client.model.ModelPufferfish;
import com.marrybye.retromcrenewed.modules.ocean.client.model.ModelSalmon;
import com.marrybye.retromcrenewed.modules.ocean.client.model.ModelTropicalFish;
import com.marrybye.retromcrenewed.modules.ocean.client.model.ModelTropicalFishB;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityAquaFish;

public class RenderAquaFish extends RenderLiving {

    private static final ResourceLocation[] TEXTURES = {
        new ResourceLocation("retromcrenewed:textures/entity/fish/cod.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/salmon.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_a.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/pufferfish.png") };

    private static final ResourceLocation[] TROPICAL_PATTERNS = {
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_a_pattern_1.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_a_pattern_2.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_a_pattern_3.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_a_pattern_4.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_a_pattern_5.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_a_pattern_6.png") };

    private static final ResourceLocation[] TROPICAL_B_PATTERNS = {
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_b_pattern_1.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_b_pattern_2.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_b_pattern_3.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_b_pattern_4.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_b_pattern_5.png"),
        new ResourceLocation("retromcrenewed:textures/entity/fish/tropical_b_pattern_6.png") };

    private static final ResourceLocation TROPICAL_A_TEXTURE = new ResourceLocation(
        "retromcrenewed:textures/entity/fish/tropical_a.png");
    private static final ResourceLocation TROPICAL_B_TEXTURE = new ResourceLocation(
        "retromcrenewed:textures/entity/fish/tropical_b.png");

    private final ModelCod cod = new ModelCod();
    private final ModelSalmon salmon = new ModelSalmon();
    private final ModelTropicalFish tropical = new ModelTropicalFish();
    private final ModelTropicalFishB tropicalB = new ModelTropicalFishB();
    private final ModelPufferfish puffer = new ModelPufferfish();

    /** The pattern of a tropical fish has the shape of its body. */
    private final TextureLayers<EntityAquaFish> layers = new TextureLayers<EntityAquaFish>().add(
        TextureLayer.of(RenderAquaFish::getPattern)
            .blended()
            .tint(fish -> DyeColors.getTint(fish.getPatternColour())));

    public RenderAquaFish() {
        super(new ModelCod(), 0.2F);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityAquaFish fish = (EntityAquaFish) entity;
        switch (fish.getType()) {
            case EntityAquaFish.TYPE_SALMON:
                mainModel = salmon;
                break;
            case EntityAquaFish.TYPE_TROPICAL:
                mainModel = fish.isLargeBase() ? tropicalB : tropical;
                break;
            case EntityAquaFish.TYPE_PUFFERFISH:
                mainModel = puffer;
                break;
            default:
                mainModel = cod;
                break;
        }
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ageInTicks,
        float netHeadYaw, float headPitch, float scale) {
        // Modern fish models use zero-thickness planes for fins and pufferfish spikes, rendered without backface
        // culling (RenderType.entityCutoutNoCull).
        GL11.glDisable(GL11.GL_CULL_FACE);
        EntityAquaFish fish = (EntityAquaFish) entity;
        boolean tropical = fish.getType() == EntityAquaFish.TYPE_TROPICAL;
        if (tropical) TextureLayer.color(DyeColors.getTint(fish.getColour()));
        super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        if (tropical) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.layers
                .render(this.mainModel, fish, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        }
        GL11.glEnable(GL11.GL_CULL_FACE);
    }

    private static ResourceLocation getPattern(EntityAquaFish fish) {
        ResourceLocation[] patterns = fish.isLargeBase() ? TROPICAL_B_PATTERNS : TROPICAL_PATTERNS;
        return patterns[fish.getPatternIndex() % patterns.length];
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityAquaFish fish = (EntityAquaFish) entity;
        if (fish.getType() == EntityAquaFish.TYPE_TROPICAL) {
            return fish.isLargeBase() ? TROPICAL_B_TEXTURE : TROPICAL_A_TEXTURE;
        }
        return TEXTURES[fish.getType() & 3];
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float bodyYaw, float partialTicks) {
        super.rotateCorpse(entity, age, bodyYaw, partialTicks);
        EntityAquaFish fish = (EntityAquaFish) entity;
        float time = entity.ticksExisted + partialTicks;
        if (fish.getType() == EntityAquaFish.TYPE_PUFFERFISH) {
            GL11.glTranslatef(0.0F, (float) Math.cos(time * 0.05F) * 0.08F, 0.0F);
        } else {
            boolean inWater = entity.isInWater() || entity.worldObj
                .getBlock(
                    net.minecraft.util.MathHelper.floor_double(entity.posX),
                    net.minecraft.util.MathHelper.floor_double(entity.posY + 0.1D),
                    net.minecraft.util.MathHelper.floor_double(entity.posZ))
                .getMaterial() == net.minecraft.block.material.Material.water;
            float amplitude = 1.0F;
            float angle = 1.0F;
            if (fish.getType() == EntityAquaFish.TYPE_SALMON && !inWater) {
                amplitude = 1.3F;
                angle = 1.7F;
            }
            GL11.glRotatef(amplitude * 4.3F * (float) Math.sin(angle * 0.6F * time), 0.0F, 1.0F, 0.0F);
            if (!inWater) {
                float tx = fish.getType() == EntityAquaFish.TYPE_COD ? 0.1F : 0.2F;
                GL11.glTranslatef(tx, 0.1F, fish.getType() == EntityAquaFish.TYPE_COD ? -0.1F : 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            }
        }
    }
}
