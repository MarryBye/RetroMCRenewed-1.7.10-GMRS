package com.marrybye.retromcrenewed.modules.emi.client.screen;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.Drawable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.Element;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.ParentElement;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ClickableWidget;
import com.marrybye.retromcrenewed.api.emi.shim.client.renderer.GlStateManager;
import com.marrybye.retromcrenewed.api.emi.shim.input.GLFW;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.common.client.input.gamepad.FocusTarget;
import com.marrybye.retromcrenewed.common.client.input.gamepad.IGamepadTargets;
import com.marrybye.retromcrenewed.modules.emi.client.input.EmiGamepad;
import com.marrybye.retromcrenewed.modules.emi.client.input.EmiInput;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config.ListWidget;

public class REMIScreen extends GuiScreen implements ParentElement, IGamepadTargets {

    private static final int LIST_STEP = 24;
    protected final Minecraft client = Minecraft.getMinecraft();
    private int mouseDown = -1;
    private int lastMouseX, lastMouseY;

    protected final Text title;
    private final List<Element> children = Lists.newArrayList();
    private final List<Drawable> drawables = Lists.newArrayList();

    public REMIScreen(Text title) {
        this.title = title;
    }

    @Override
    public void initGui() {
        mouseDown = -1;
        super.initGui();
        children.clear();
        drawables.clear();
        init();
    }

    @Override
    public final void drawScreen(int var1, int var2, float var3) {
        GlStateManager.enableRescaleNormal();
        render(DrawContext.INSTANCE, var1, var2, var3);
        super.drawScreen(var1, var2, var3);
        if (mouseDown != -1) {
            mouseDragged(var1, var2, mouseDown, var1 - lastMouseX, var2 - lastMouseY);
        }
        lastMouseX = var1;
        lastMouseY = var2;
        GlStateManager.disableRescaleNormal();
    }

    @Override
    public void handleKeyboardInput() {
        super.handleKeyboardInput();
        int k = Keyboard.getEventKey();
        char c = Keyboard.getEventCharacter();
        int mod = EmiInput.getCurrentModifiers();
        if (!Keyboard.getEventKeyState() && k == 0 && !Character.isISOControl(c)) {
            charTyped(c, mod);
        }
        if (k == 0 || !Keyboard.getEventKeyState()) {
            keyReleased(k, 0, mod);
        }
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        if (Mouse.getEventDWheel() != 0) {
            double factor = 1D;
            if (!EmiAgnos.isModLoaded("lwjgl3ify")) factor = 120D;
            mouseScrolled(lastMouseX, lastMouseY, Mouse.getEventDWheel() / factor);
        }
    }

    @Override
    public final void keyTyped(char c, int k) {
        if (k == GLFW.GLFW_KEY_ESCAPE && shouldCloseOnEsc()) {
            close();
            return;
        }
        int mod = EmiInput.getCurrentModifiers();
        keyPressed(k, 0, mod);
        if (c != 0 && !Character.isISOControl(c)) {
            charTyped(c, mod);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        mouseClicked((double) mouseX, (double) mouseY, mouseButton);
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        mouseDown = mouseButton;
    }

    @Override
    public final void mouseMovedOrUp(int mouseX, int mouseY, int mouseButton) {
        mouseReleased((double) mouseX, (double) mouseY, mouseButton);
        if (mouseButton == mouseDown) {
            mouseDown = -1;
        }
    }

    @Override
    public final boolean doesGuiPauseGame() {
        return shouldPause();
    }

    @Override
    public final void onGuiClosed() {
        mouseDown = -1;
    }

    @Override
    public void addGamepadTargets(List<FocusTarget> targets) {
        addWidgets("widget", this.children(), targets);
    }

    private static void addWidgets(String id, List<? extends Element> elements, List<FocusTarget> targets) {
        for (int i = 0; i < elements.size(); i++) {
            Element element = elements.get(i);
            if (element instanceof ListWidget list) list.addGamepadTargets(targets);
            else if (element instanceof ClickableWidget widget) EmiGamepad.add(id + ":" + i, widget, targets);
            else if (element instanceof ParentElement parent) addWidgets(id + ":" + i, parent.children(), targets);
        }
    }

    @Override
    public boolean gamepadMove(int dx, int dy) {
        if (dy == 0) return false;
        for (Element element : this.children()) if (element instanceof ListWidget list) {
            double before = list.getScrollAmount();
            list.setScrollAmount(before + dy * LIST_STEP);
            return list.getScrollAmount() != before;
        }
        return false;
    }

    protected boolean shouldCloseOnEsc() {
        return true;
    }

    protected void init() {

    }

    protected boolean shouldPause() {
        return super.doesGuiPauseGame();
    }

    protected void render(DrawContext raw, int mouseX, int mouseY, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        for (Drawable drawable : this.drawables) {
            context.push();
            context.resetColor();
            drawable.render(raw, mouseX, mouseY, delta);
            context.pop();
        }
    }

    protected void renderBackgroundTexture(DrawContext ctx) {
        drawBackground(0);
    }

    protected void renderBackground(DrawContext ctx) {
        drawDefaultBackground();
    }

    protected void close() {
        super.onGuiClosed();
        client.displayGuiScreen(null);
    }

    private Element focused;
    private boolean dragging;

    @Override
    public final boolean isDragging() {
        return this.dragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.dragging = dragging;
    }

    @Override
    public Element getFocused() {
        return this.focused;
    }

    @Override
    public void setFocused(Element focused) {
        if (this.focused != null) {
            this.focused.setFocused(false);
        }
        if (focused != null) {
            focused.setFocused(true);
        }
        this.focused = focused;
    }

    @Override
    public List<? extends Element> children() {
        return children;
    }

    protected <T extends Element & Drawable> T addDrawableChild(T drawableElement) {
        this.drawables.add(drawableElement);
        return this.addSelectableChild(drawableElement);
    }

    protected <T extends Drawable> T addDrawable(T drawable) {
        this.drawables.add(drawable);
        return drawable;
    }

    protected <T extends Element> T addSelectableChild(T child) {
        this.children.add(child);
        return child;
    }

    protected void remove(Element child) {
        if (child instanceof Drawable) {
            this.drawables.remove((Drawable) child);
        }
        this.children.remove(child);
    }
}
