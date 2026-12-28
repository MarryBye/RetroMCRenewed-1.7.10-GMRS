package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.util.LangProxy;

public class NEIClientUtils extends NEIServerUtils {

    /** The place of something on a slot. */
    public enum Alignment {
        TopLeft,
        TopCenter,
        TopRight,
        CenterLeft,
        Center,
        CenterRight,
        BottomLeft,
        BottomCenter,
        BottomRight
    }

    public static LangProxy lang = new LangProxy("nei");

    public static Minecraft mc() {
        return Minecraft.getMinecraft();
    }

    public static String translate(String key, Object... params) {
        return StatCollector.translateToLocalFormatted("nei." + key, params);
    }

    public static boolean altKey() {
        return org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_LMENU)
            || org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_RMENU);
    }

    public static boolean shiftKey() {
        return GuiScreen.isShiftKeyDown();
    }

    public static boolean controlKey() {
        return GuiScreen.isCtrlKeyDown();
    }

    public static GuiContainer getGuiContainer() {
        return mc().currentScreen instanceof GuiContainer screen ? screen : null;
    }

    /** The item at the mouse. */
    public static ItemStack getHeldItem() {
        return mc().thePlayer.inventory.getItemStack();
    }

    public static void printChatMessage(IChatComponent message) {
        if (mc().ingameGUI != null) mc().ingameGUI.getChatGUI()
            .printChatMessage(message);
    }

    /** Draws something flat and leaves everything as it was. */
    public static void gl2DRenderContext(Runnable drawing) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        try {
            drawing.run();
        } finally {
            GL11.glPopAttrib();
        }
    }
}
