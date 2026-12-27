package com.marrybye.retromcrenewed.modules.boats.client;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.render.LeashRenderer;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.registry.BoatWoods;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityChestBoat;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;

/** AbstractBoatRenderer of 26.4. */
public class RenderModernBoat extends Render {

    private static final ResourceLocation[] CHESTS = new ResourceLocation[ChestTier.values().length];
    static {
        for (ChestTier tier : ChestTier.values()) CHESTS[tier.ordinal()] = new ResourceLocation(
            "retromcrenewed",
            "textures/entity/chest_boat/" + tier.getName() + "_chest.png");
    }

    private final boolean chest;
    private final ModelModernBoat boat;
    private final ModelModernBoat raft;

    public RenderModernBoat(boolean chest) {
        this.chest = chest;
        this.boat = new ModelModernBoat(false, chest);
        this.raft = new ModelModernBoat(true, chest);
        this.shadowSize = 0.8F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityModernBoat boat = (EntityModernBoat) entity;
        ModelModernBoat model = boat.getWood().raft ? this.raft : this.boat;
        GL11.glPushMatrix();
        GL11.glTranslated(x, y + 0.375D, z);
        GL11.glRotatef(180 - yaw, 0, 1, 0);
        float hurt = boat.getTimeSinceHit() - partialTicks;
        if (hurt > 0) {
            float damage = Math.max(boat.getDamageTaken() - partialTicks, 0);
            GL11.glRotatef(MathHelper.sin(hurt) * hurt * damage / 10 * boat.getForwardDirection(), 1, 0, 0);
        }
        float angle = boat.getBubbleAngle(partialTicks);
        if (angle != 0 && !boat.isUnderWater()) GL11.glRotatef(angle, 1, 0, 1);
        GL11.glScalef(-1, -1, 1);
        GL11.glRotatef(90, 0, 1, 0);
        this.bindEntityTexture(entity);
        model.render(boat, partialTicks);
        if (boat instanceof EntityChestBoat chestBoat) {
            ChestTier tier = chestBoat.getChestTier();
            if (tier != null) this.bindTexture(CHESTS[tier.ordinal()]);
            model.renderChest();
            if (tier != null) this.bindEntityTexture(entity);
        }
        if (!boat.isUnderWater()) {
            // Only the depth, so that the water behind it is not drawn.
            GL11.glColorMask(false, false, false, false);
            model.renderWaterPatch();
            GL11.glColorMask(true, true, true, true);
        }
        GL11.glPopMatrix();
        LeashRenderer.draw(entity, x, y, z, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        BoatWoods.Wood wood = ((EntityModernBoat) entity).getWood();
        return new ResourceLocation(
            "retromcrenewed",
            "textures/entity/" + (this.chest ? "chest_boat/" : "boat/") + wood.name + ".png");
    }
}
