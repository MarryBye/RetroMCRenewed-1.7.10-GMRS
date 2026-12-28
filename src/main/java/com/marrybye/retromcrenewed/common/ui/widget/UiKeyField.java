package com.marrybye.retromcrenewed.common.ui.widget;

import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.common.ui.config.IKeyReader;
import com.marrybye.retromcrenewed.common.ui.config.MbKeyEntry;

/** Waits after a click for the key that the player wants. Escape takes the key away. */
public final class UiKeyField extends UiComponent {

    private final MbKeyEntry<?> entry;
    private final Runnable onChange;
    private final UiButton button = new UiButton("");
    private boolean isWaiting;
    /** Ctrl, Alt or Shift, which is only the key itself if nothing follows. */
    private int modifier;

    public UiKeyField(MbKeyEntry<?> entry, Runnable onChange) {
        this.entry = entry;
        this.onChange = onChange;
        this.height = this.button.height;
        this.button.setOnPress(() -> {
            this.isWaiting = true;
            this.modifier = 0;
            this.refresh();
        });
        this.refresh();
    }

    public void refresh() {
        String text = this.entry.valueText();
        this.button.setLabel(
            this.isWaiting ? "> " + EnumChatFormatting.YELLOW + text + EnumChatFormatting.RESET + " <" : text);
    }

    public boolean isWaiting() {
        return this.isWaiting;
    }

    public void stop() {
        this.isWaiting = false;
        this.refresh();
    }

    private static int getMask(int keyCode) {
        return switch (keyCode) {
            case Keyboard.KEY_LCONTROL, Keyboard.KEY_RCONTROL, Keyboard.KEY_LMETA, Keyboard.KEY_RMETA -> IKeyReader.CONTROL;
            case Keyboard.KEY_LMENU, Keyboard.KEY_RMENU -> IKeyReader.ALT;
            case Keyboard.KEY_LSHIFT, Keyboard.KEY_RSHIFT -> IKeyReader.SHIFT;
            default -> 0;
        };
    }

    private static int getHeld() {
        int held = 0;
        for (int key : new int[] { Keyboard.KEY_LCONTROL, Keyboard.KEY_RCONTROL, Keyboard.KEY_LMENU, Keyboard.KEY_RMENU,
            Keyboard.KEY_LSHIFT, Keyboard.KEY_RSHIFT }) if (Keyboard.isKeyDown(key)) held |= getMask(key);
        return held;
    }

    private void finish() {
        this.stop();
        this.onChange.run();
    }

    /** @return whether it was waiting for it */
    public boolean readKey(int keyCode) {
        if (!this.isWaiting) return false;
        if (getMask(keyCode) != 0) {
            this.modifier = keyCode;
            return true;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) this.entry.clear();
        else this.entry.setKey(keyCode, getHeld());
        this.finish();
        return true;
    }

    /** @return whether it was waiting for it */
    public boolean readMouse(int mouseButton) {
        if (!this.isWaiting) return false;
        this.entry.setMouse(mouseButton, getHeld());
        this.finish();
        return true;
    }

    @Override
    public void tick() {
        if (!this.isWaiting || this.modifier == 0 || Keyboard.isKeyDown(this.modifier)) return;
        this.entry.setKey(this.modifier, getHeld());
        this.finish();
    }

    @Override
    public void render(int mouseX, int mouseY) {
        this.button.x = this.x;
        this.button.y = this.y;
        this.button.width = this.width;
        this.button.enabled = this.enabled;
        this.button.visible = this.visible;
        this.button.render(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
        return this.button.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        this.button.mouseReleased(mouseX, mouseY, mouseButton);
    }
}
