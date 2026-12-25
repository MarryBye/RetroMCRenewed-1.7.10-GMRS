package com.marrybye.retromcrenewed.modules.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.commands.CommandsModule;

/** Looks through the eyes of another entity: Minecraft.setCameraEntity of 26.4. */
public final class ClientCamera {

    /** The id, as the entity itself may arrive later. */
    private static Integer watched;
    private static ShaderGroup effect;
    private static boolean effectsBroken;

    private ClientCamera() {}

    static void set(int entity) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null) return;
        if (entity == minecraft.thePlayer.getEntityId()) stop();
        else watched = entity;
    }

    static void stop() {
        watched = null;
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer != null) look(minecraft, minecraft.thePlayer);
    }

    /** Whether the entity is not the own player, but the one that is watched. */
    public static boolean isWatched(Entity entity) {
        return watched != null && entity != null && entity.getEntityId() == watched;
    }

    static boolean isWatching() {
        return watched != null;
    }

    static void tick() {
        if (watched == null) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityClientPlayerMP player = minecraft.thePlayer;
        if (player == null || !ClientSpectators.isSpectator()) {
            stop();
            return;
        }
        if (!(minecraft.theWorld.getEntityByID(watched) instanceof EntityLivingBase camera)) {
            look(minecraft, player);
            return;
        }
        look(minecraft, camera);
        // The world is drawn around the own player as well.
        player
            .setLocationAndAngles(camera.posX, camera.posY, camera.posZ, camera.rotationYawHead, camera.rotationPitch);
        player.setVelocity(0.0D, 0.0D, 0.0D);
    }

    private static void look(Minecraft minecraft, EntityLivingBase camera) {
        if (minecraft.renderViewEntity == camera) return;
        minecraft.renderViewEntity = camera;
        EntityRenderer renderer = minecraft.entityRenderer;
        // Effects of other mods stay.
        if (renderer.theShaderGroup != null && renderer.theShaderGroup == effect) renderer.deactivateShader();
        effect = null;
        String name = camera instanceof EntityCreeper ? "creeper"
            : camera instanceof EntitySpider ? "spider" : camera instanceof EntityEnderman ? "invert" : null;
        if (name == null || effectsBroken || !OpenGlHelper.shadersSupported || renderer.theShaderGroup != null) return;
        try {
            effect = new ShaderGroup(
                minecraft.getTextureManager(),
                minecraft.getResourceManager(),
                minecraft.getFramebuffer(),
                new ResourceLocation("shaders/post/" + name + ".json"));
            effect.createBindFramebuffers(minecraft.displayWidth, minecraft.displayHeight);
            renderer.theShaderGroup = effect;
        } catch (Exception e) {
            effectsBroken = true;
            CommandsModule.LOG.warn("The view of mobs is shown without their effects", e);
        }
    }
}
