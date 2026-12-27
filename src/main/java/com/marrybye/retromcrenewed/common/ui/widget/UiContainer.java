package com.marrybye.retromcrenewed.common.ui.widget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.marrybye.retromcrenewed.common.client.gui.Clip;

/**
 * Generic dumb container. It lays out, clips and forwards input to children;
 * subclasses only decide how children are positioned.
 */
public class UiContainer extends UiComponent {

    protected final List<UiComponent> children = new ArrayList<UiComponent>();
    private boolean clip = true;

    public UiContainer add(UiComponent child) {
        if (child != null) {
            children.add(child);
        }
        return this;
    }

    public UiContainer clearChildren() {
        children.clear();
        return this;
    }

    public List<UiComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public UiContainer setClip(boolean clip) {
        this.clip = clip;
        return this;
    }

    protected void layoutChildren() {}

    protected boolean isShown(UiComponent child) {
        return child.visible;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        layoutChildren();
        if (clip) Clip.draw(x, y, Math.max(0, width), Math.max(0, height), () -> renderChildren(mouseX, mouseY));
        else renderChildren(mouseX, mouseY);
    }

    private void renderChildren(int mouseX, int mouseY) {
        for (UiComponent child : copy()) {
            if (isShown(child)) child.render(mouseX, mouseY);
        }
    }

    /** What a child does can change the children. */
    private List<UiComponent> copy() {
        return new ArrayList<UiComponent>(children);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        layoutChildren();
        for (int i = children.size() - 1; i >= 0; i--) {
            if (children.get(i)
                .mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return true;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        copy().forEach(child -> child.mouseReleased(mouseX, mouseY, button));
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        copy().forEach(child -> child.mouseDragged(mouseX, mouseY, button, timeSinceLastClick));
    }

    @Override
    public void mouseScrolled(int delta) {
        copy().forEach(child -> child.mouseScrolled(delta));
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        copy().forEach(child -> child.keyTyped(typedChar, keyCode));
    }

    @Override
    public void tick() {
        copy().forEach(UiComponent::tick);
    }
}
