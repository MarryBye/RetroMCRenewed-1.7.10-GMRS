package com.marrybye.retromcrenewed.modules.end.client;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.end.EndConfig;

/** The violet flashes in the sky of the End: EndFlashState and SkyRenderer.renderEndFlash of 26.4. */
public final class EndFlash {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "retromcrenewed",
        "textures/environment/end_flash.png");
    private static final ResourceLocation SOUND = new ResourceLocation("retromcrenewed", "weather.end_flash");
    private static final int INTERVAL = 600;
    private static final int SOUND_DELAY = 30;

    private static long seed = -1;
    private static int offset;
    private static int duration;
    private static float pitch;
    private static float yaw;
    private static float intensity;
    private static float oldIntensity;

    private EndFlash() {}

    static void tick() {
        Minecraft mc = Minecraft.getMinecraft();
        oldIntensity = intensity;
        if (!isActive(mc.theWorld)) {
            intensity = 0;
            return;
        }
        long time = mc.theWorld.getTotalWorldTime();
        if (time / INTERVAL != seed) roll(time / INTERVAL);
        long now = time % INTERVAL - offset;
        intensity = now < 0 || now > duration ? 0 : MathHelper.sin((float) now * (float) Math.PI / duration);
        if (intensity > 0 && oldIntensity <= 0 && !(mc.currentScreen instanceof GuiWinGame)) mc.getSoundHandler()
            .playDelayedSound(new Thunder(pitch, yaw), SOUND_DELAY);
    }

    private static boolean isActive(World world) {
        return EndConfig.endFlashes && world != null && world.provider instanceof WorldProviderEnd;
    }

    private static void roll(long newSeed) {
        seed = newSeed;
        Random random = new Random(newSeed);
        random.nextFloat();
        offset = random.nextInt(201);
        duration = 100 + random.nextInt(Math.min(380, INTERVAL - offset) - 99);
        pitch = -60 + random.nextFloat() * 70;
        yaw = -180 + random.nextFloat() * 360;
    }

    private static float getIntensity(float partialTicks) {
        return oldIntensity + (intensity - oldIntensity) * partialTicks;
    }

    /**
     * What the flash adds to the light of every block. 1.7.10 stores no sky light in the End, so caves of its islands
     * are lit as well.
     */
    public static float getLight(float partialTicks) {
        boolean bossFog = BossStatus.bossName != null && BossStatus.statusBarTime > 0;
        return getIntensity(partialTicks) / (bossFog ? 3 : 1);
    }

    /** Called when the sky of the End has been drawn. */
    public static void render(float partialTicks) {
        float light = getIntensity(partialTicks);
        if (light <= 1.0E-5F || !isActive(Minecraft.getMinecraft().theWorld)) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TEXTURE);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);
        GL11.glRotatef(180 - yaw, 0, 1, 0);
        GL11.glRotatef(-90 - pitch, 1, 0, 0);
        GL11.glTranslatef(0, 100, 0);
        GL11.glScalef(60, 1, 60);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_F(light, light, light, light);
        tessellator.addVertexWithUV(-1, 0, -1, 0, 0);
        tessellator.addVertexWithUV(1, 0, -1, 1, 0);
        tessellator.addVertexWithUV(1, 0, 1, 1, 1);
        tessellator.addVertexWithUV(-1, 0, 1, 0, 1);
        tessellator.draw();
        GL11.glPopMatrix();
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** DirectionalSoundInstance: always from the direction of the flash, however far one walks. */
    private static final class Thunder extends MovingSound {

        private final double x;
        private final double y;
        private final double z;

        private Thunder(float pitch, float yaw) {
            super(SOUND);
            float radians = (float) Math.PI / 180;
            this.x = -MathHelper.sin(yaw * radians) * MathHelper.cos(pitch * radians) * 10;
            this.y = -MathHelper.sin(pitch * radians) * 10;
            this.z = MathHelper.cos(yaw * radians) * MathHelper.cos(pitch * radians) * 10;
            this.field_147666_i = AttenuationType.NONE;
            this.update();
        }

        @Override
        public void update() {
            Entity viewer = Minecraft.getMinecraft().renderViewEntity;
            if (viewer == null) return;
            this.xPosF = (float) (viewer.posX + this.x);
            this.yPosF = (float) (viewer.posY + this.y);
            this.zPosF = (float) (viewer.posZ + this.z);
        }
    }
}
