package com.marrybye.retromcrenewed.common.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.INpc;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.leash.FourLeashes;
import com.marrybye.retromcrenewed.common.leash.Leashes;

/** Draws a leash as 26.4 does: hanging through, with the light at both ends. */
public final class LeashRenderer {

    private static final int STEPS = 24;
    private static final double WIDTH = 0.05D;

    private LeashRenderer() {}

    private static double lerp(double from, double to, float part) {
        return from + (to - from) * part;
    }

    private static float getBodyYaw(Entity entity, float partialTicks) {
        float from = entity.prevRotationYaw;
        float to = entity.rotationYaw;
        if (entity instanceof EntityLivingBase living) {
            from = living.prevRenderYawOffset;
            to = living.renderYawOffset;
        }
        return from + MathHelper.wrapAngleTo180_float(to - from) * partialTicks;
    }

    private static Vec3 turn(Vec3 offset, float yaw) {
        offset.rotateAroundY(-yaw * (float) Math.PI / 180);
        return offset;
    }

    /** The feet, also of the player whose position is that of the eyes. */
    private static Vec3 getPosition(Entity entity, float partialTicks) {
        return Vec3.createVectorHelper(
            lerp(entity.lastTickPosX, entity.posX, partialTicks),
            lerp(entity.lastTickPosY, entity.posY, partialTicks) - entity.yOffset,
            lerp(entity.lastTickPosZ, entity.posZ, partialTicks));
    }

    /** getRopeHoldPosition of 26.4. */
    private static Vec3 getHand(Entity holder, float partialTicks) {
        Vec3 position = getPosition(holder, partialTicks);
        Vec3 offset = Vec3.createVectorHelper(0, holder.getEyeHeight() * 0.7D, 0);
        if (holder instanceof EntityLeashKnot) offset.yCoord = 0.075D;
        else if (holder instanceof EntityPlayer player) offset = getHand(player, partialTicks);
        else if (holder instanceof INpc)
            offset = turn(Vec3.createVectorHelper(0, holder.height - 1, 0.2D), getBodyYaw(holder, partialTicks));
        return position.addVector(offset.xCoord, offset.yCoord, offset.zCoord);
    }

    private static Vec3 getHand(EntityPlayer player, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (player != mc.renderViewEntity || mc.gameSettings.thirdPersonView != 0) return turn(
            Vec3.createVectorHelper(-0.22D, player.height - 1, player.isSneaking() ? -0.2D : 0.07D),
            getBodyYaw(player, partialTicks));
        Vec3 hand = Vec3.createVectorHelper(-0.39D, -0.6D, 0.3D);
        hand.rotateAroundX(
            -(float) lerp(player.prevRotationPitch, player.rotationPitch, partialTicks) * (float) Math.PI / 180);
        turn(hand, (float) lerp(player.prevRotationYaw, player.rotationYaw, partialTicks));
        hand.yCoord += 1.62D;
        return hand;
    }

    /** @param x where the entity is drawn */
    public static void draw(Entity entity, double x, double y, double z, float partialTicks) {
        Entity holder = Leashes.getHolder(entity);
        if (holder == null || holder.isDead) return;
        Vec3 position = getPosition(entity, partialTicks);
        float yaw = getBodyYaw(entity, partialTicks);
        FourLeashes ties = Leashes.getFourLeashes(entity);
        FourLeashes ends = Leashes.getFourLeashesAsHolder(holder);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        if (ties == null || ends == null) {
            Vec3 tie = turn(Leashes.getOffset(entity, partialTicks), yaw);
            draw(entity, holder, x, y, z, position, tie, getHand(holder, partialTicks), true, partialTicks);
        } else {
            Vec3[] from = ties.getOffsets(entity);
            Vec3[] to = ends.getOffsets(holder);
            Vec3 place = getPosition(holder, partialTicks);
            float holderYaw = getBodyYaw(holder, partialTicks);
            for (int i = 0; i < from.length; i++) {
                Vec3 end = turn(to[i], holderYaw);
                draw(
                    entity,
                    holder,
                    x,
                    y,
                    z,
                    position,
                    turn(from[i], yaw),
                    place.addVector(end.xCoord, end.yCoord, end.zCoord),
                    false,
                    partialTicks);
            }
        }
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_CULL_FACE);
    }

    private static void draw(Entity entity, Entity holder, double x, double y, double z, Vec3 position, Vec3 tie,
        Vec3 end, boolean isSlack, float partialTicks) {
        double dx = end.xCoord - position.xCoord - tie.xCoord;
        double dy = end.yCoord - position.yCoord - tie.yCoord;
        double dz = end.zCoord - position.zCoord - tie.zCoord;
        double length = Math.sqrt(dx * dx + dz * dz);
        double sideX = length < 1.0E-4D ? WIDTH / 2 : dz / length * WIDTH / 2;
        double sideZ = length < 1.0E-4D ? 0 : dx / length * WIDTH / 2;
        int startLight = entity.getBrightnessForRender(partialTicks);
        int endLight = holder.getBrightnessForRender(partialTicks);
        // Two bands that cross each other.
        for (int band = 0; band < 2; band++) {
            double low = band == 0 ? WIDTH : 0;
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawing(GL11.GL_TRIANGLE_STRIP);
            for (int step = 0; step <= STEPS; step++) {
                float part = (float) step / STEPS;
                double height = !isSlack ? dy * part : dy > 0 ? dy * part * part : dy - dy * (1 - part) * (1 - part);
                float shade = step % 2 == band ? 0.7F : 1;
                tessellator.setBrightness(mix(startLight, endLight, part));
                tessellator.setColorOpaque_F(0.5F * shade, 0.4F * shade, 0.3F * shade);
                double px = x + tie.xCoord + dx * part;
                double py = y + tie.yCoord + height;
                double pz = z + tie.zCoord + dz * part;
                tessellator.addVertex(px - sideX, py + low, pz + sideZ);
                tessellator.addVertex(px + sideX, py + WIDTH - low, pz - sideZ);
            }
            tessellator.draw();
        }
    }

    private static int mix(int from, int to, float part) {
        int sky = (int) lerp(from >> 16 & 0xFFFF, to >> 16 & 0xFFFF, part);
        int block = (int) lerp(from & 0xFFFF, to & 0xFFFF, part);
        return sky << 16 | block;
    }
}
