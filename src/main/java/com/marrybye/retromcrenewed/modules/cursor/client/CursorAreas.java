package com.marrybye.retromcrenewed.modules.cursor.client;

import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.Sliders;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiScreenAccessor;

/** Which cursor the elements of 1.7.10 have, whichever mod they belong to. */
public final class CursorAreas {

    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private static final ResourceLocation BUTTONS = new ResourceLocation("textures/gui/widgets.png");
    private static final float BUTTON_RIGHT = 200.0F / 256.0F;
    private static final float BUTTON_TOP = 86.0F / 256.0F;
    private static final float BUTTON_BOTTOM = 106.0F / 256.0F;
    /** Numbers of a vertex and a rectangle in the buffer of the tessellator. */
    private static final int VERTEX = 8;
    private static final int QUAD = 4 * VERTEX;

    static boolean screenIsDrawn;

    private CursorAreas() {}

    /** AbstractWidget and AbstractSliderButton. */
    public static void button(GuiButton button, int mouseX, int mouseY) {
        if (!button.visible) return;
        if (Sliders.isDragged(button) && Sliders.isSlider(button)) Cursors.request(CursorType.RESIZE_EW);
        else if (inside(mouseX, mouseY, button.xPosition, button.yPosition, button.width, button.height)) {
            Cursors.requestClickable(button.enabled);
        }
    }

    /** Some buttons of mods draw themselves completely. */
    static void buttonsOf(GuiScreen screen) {
        if (Cursors.isRequested()) return;
        int mouseX = Cursors.mouseX();
        int mouseY = Cursors.mouseY();
        for (GuiButton button : ((GuiScreenAccessor) screen).retromc$getButtons()) {
            if (button != null) button(button, mouseX, mouseY);
        }
    }

    /** EditBox. It does not know the mouse, and screens often draw it relative to their window. */
    public static void textField(int x, int y, int width, int height, boolean enabled) {
        if (screenIsDrawn && isMouseIn(x, y, x + width, y + height)) {
            Cursors.request(enabled ? CursorType.IBEAM : CursorType.NOT_ALLOWED);
        }
    }

    /**
     * Buttons of mods that are no GuiButton, but have the texture of one. A highlighted button is one under the mouse.
     * Gets every rectangle that is drawn while a screen is open.
     */
    public static void drawn(int[] vertices, int count) {
        if (!screenIsDrawn) return;
        for (int quad = 0; quad + QUAD <= count * VERTEX; quad += QUAD) {
            float u = Float.intBitsToFloat(vertices[quad + 3]);
            float v = Float.intBitsToFloat(vertices[quad + 4]);
            // The first corner may be any of the four.
            float oppositeV = Float.intBitsToFloat(vertices[quad + 2 * VERTEX + 4]);
            if (u > BUTTON_RIGHT || Math.min(v, oppositeV) < BUTTON_TOP || Math.max(v, oppositeV) > BUTTON_BOTTOM) {
                return;
            }
            if (quad == 0 && !isButtonTextureBound()) return;
            float x = Float.intBitsToFloat(vertices[quad]);
            float y = Float.intBitsToFloat(vertices[quad + 1]);
            float oppositeX = Float.intBitsToFloat(vertices[quad + 2 * VERTEX]);
            float oppositeY = Float.intBitsToFloat(vertices[quad + 2 * VERTEX + 1]);
            if (isMouseIn(
                Math.min(x, oppositeX),
                Math.min(y, oppositeY),
                Math.max(x, oppositeX),
                Math.max(y, oppositeY))) {
                Cursors.requestClickable(true);
                return;
            }
        }
    }

    private static boolean isButtonTextureBound() {
        ITextureObject texture = Minecraft.getMinecraft()
            .getTextureManager()
            .getTexture(BUTTONS);
        return texture != null && texture.getGlTextureId() == GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
    }

    /** For a rectangle in the coordinates in which it is drawn now. */
    private static boolean isMouseIn(float left, float top, float right, float bottom) {
        MATRIX.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MATRIX);
        // The middle of the pixel.
        float mouseX = Cursors.mouseX() + 0.5F - MATRIX.get(12);
        float mouseY = Cursors.mouseY() + 0.5F - MATRIX.get(13);
        float scaleX = MATRIX.get(0);
        float scaleY = MATRIX.get(5);
        return mouseX >= left * scaleX && mouseX < right * scaleX && mouseY >= top * scaleY && mouseY < bottom * scaleY;
    }

    /** AbstractScrollArea. */
    public static void scrollbar(int mouseX, int mouseY, int x, int top, int bottom, boolean scrolling) {
        if (inside(mouseX, mouseY, x, top, 6, bottom - top)) {
            Cursors.request(scrolling ? CursorType.RESIZE_NS : CursorType.POINTING_HAND);
        }
    }

    public static boolean inside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
