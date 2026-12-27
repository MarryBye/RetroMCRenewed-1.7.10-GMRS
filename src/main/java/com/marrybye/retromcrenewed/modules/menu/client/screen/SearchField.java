package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.input.Keyboard;

/** A text field with a hint while it is empty, see EditBox. Its size includes the border. */
class SearchField extends GuiTextField {

    private final String hint;
    private final Runnable listener;

    SearchField(int x, int y, int width, int height, String hint, String text, Runnable listener) {
        super(Minecraft.getMinecraft().fontRenderer, x + 1, y + 1, width - 2, height - 2);
        this.hint = hint;
        setMaxStringLength(128);
        setText(text);
        this.listener = listener;
        Keyboard.enableRepeatEvents(true);
    }

    final boolean type(char character, int key) {
        String before = getText();
        if (!textboxKeyTyped(character, key)) return false;
        if (!before.equals(getText())) this.listener.run();
        return true;
    }

    final void draw() {
        drawTextBox();
        drawHint(this, this.hint);
    }

    static void drawHint(GuiTextField field, String hint) {
        if (!field.getText()
            .isEmpty() || field.isFocused()) return;
        net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int maxW = Math.max(0, field.width - 8);
        String shown = hint;
        if (font.getStringWidth(shown) > maxW) {
            int dots = font.getStringWidth("...");
            shown = font.trimStringToWidth(shown, Math.max(0, maxW - dots)) + "...";
        }
        font.drawStringWithShadow(
            EnumChatFormatting.GRAY.toString() + EnumChatFormatting.ITALIC + shown,
            field.xPosition + 4,
            field.yPosition + (field.height - 8) / 2,
            0xFFFFFF);
    }

    final boolean matches(String... texts) {
        String wanted = getText().toLowerCase(Locale.ROOT);
        for (String text : texts) {
            if (text.toLowerCase(Locale.ROOT)
                .contains(wanted)) return true;
        }
        return false;
    }
}
