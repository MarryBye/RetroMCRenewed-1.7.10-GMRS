package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The file icon.png in the folder of a world: a picture of what the player saw first in it. */
public final class WorldIcons {

    private static final Logger LOG = LogManager.getLogger("WorldIcons");

    private static final String FILE = "icon.png";
    private static final int SIZE = 64;
    /** So long the client may take to draw what is around the player. 26.4 knows when it has drawn everything. */
    private static final int DELAY = 100;
    static final ResourceLocation MISSING = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/misc/unknown_server.png");
    private static final Map<String, ResourceLocation> ICONS = new HashMap<>();

    private WorldServer checked;

    static File file(String folder) {
        return new File(new File(new File(Minecraft.getMinecraft().mcDataDir, "saves"), folder), FILE);
    }

    static ResourceLocation get(String folder) {
        return ICONS.computeIfAbsent(folder, WorldIcons::load);
    }

    private static ResourceLocation load(String folder) {
        File file = file(folder);
        if (!file.isFile()) return MISSING;
        try {
            BufferedImage image = ImageIO.read(file);
            if (image == null || image.getWidth() != SIZE || image.getHeight() != SIZE) return MISSING;
            return Minecraft.getMinecraft()
                .getTextureManager()
                .getDynamicTextureLocation("retromcrenewed_world", new DynamicTexture(image));
        } catch (IOException e) {
            LOG.warn("Could not read the icon of the world {}", folder, e);
            return MISSING;
        }
    }

    /** They are read again, because they may have changed. */
    static void forget() {
        for (ResourceLocation icon : ICONS.values()) {
            if (icon != MISSING) Minecraft.getMinecraft()
                .getTextureManager()
                .deleteTexture(icon);
        }
        ICONS.clear();
    }

    /** The world and the hand are drawn at this moment, the interface is not. */
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !MenuConfig.modernScreens) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        IntegratedServer server = minecraft.getIntegratedServer();
        if (server == null || minecraft.thePlayer.ticksExisted < DELAY) return;
        WorldServer world = server.worldServers.length == 0 ? null : server.worldServers[0];
        if (world == null || world == this.checked) return;
        this.checked = world;
        File file = new File(
            world.getSaveHandler()
                .getWorldDirectory(),
            FILE);
        if (!file.exists()) capture(file, minecraft.displayWidth, minecraft.displayHeight);
    }

    private static void capture(File file, int width, int height) {
        int size = Math.min(width, height);
        IntBuffer pixels = BufferUtils.createIntBuffer(size * size);
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glReadPixels(
            (width - size) / 2,
            (height - size) / 2,
            size,
            size,
            GL12.GL_BGRA,
            GL12.GL_UNSIGNED_INT_8_8_8_8_REV,
            pixels);
        int[] colors = new int[size * size];
        pixels.get(colors);
        Thread thread = new Thread(() -> save(file, colors, size), "World icon");
        thread.setDaemon(true);
        thread.start();
    }

    private static void save(File file, int[] colors, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        // OpenGL begins at the bottom.
        for (int row = 0; row < size; row++) image.setRGB(0, size - 1 - row, size, 1, colors, row * size, size);
        while (image.getWidth() > SIZE) image = scale(image, Math.max(SIZE, image.getWidth() / 2));
        if (image.getWidth() < SIZE) image = scale(image, SIZE);
        try {
            ImageIO.write(image, "png", file);
        } catch (IOException e) {
            LOG.warn("Could not save the icon of the world", e);
        }
    }

    /** In steps of a half, so that every pixel counts. */
    private static BufferedImage scale(BufferedImage image, int size) {
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = result.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(image, 0, 0, size, size, null);
        graphics.dispose();
        return result;
    }
}
