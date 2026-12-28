package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import java.util.List;

import net.minecraft.client.Minecraft;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.Element;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config.ListWidget.Entry;

public class GroupNameWidget extends Entry {

    protected static final Minecraft CLIENT = Minecraft.getMinecraft();
    public final String id;
    public final Text text;
    public final List<ConfigEntryWidget> children = Lists.newArrayList();
    public boolean collapsed = false;

    public GroupNameWidget(String id, Text text) {
        this.id = id;
        this.text = text;
    }

    @Override
    public void render(DrawContext raw, int index, int y, int x, int width, int height, int mouseX, int mouseY,
        boolean hovered, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        context.drawCenteredTextWithShadow(text, x + width / 2, y + 3, -1);
        if (hovered || collapsed) {
            String collapse = "[-]";
            int cx = x + width / 2 - CLIENT.fontRenderer.getStringWidth(text.asString()) / 2 - 20;
            if (collapsed) {
                collapse = "[+]";
            }
            context.drawTextWithShadow(EmiPort.literal(collapse), cx, y + 3, -1);
        }
    }

    @Override
    public int getHeight() {
        for (ConfigEntryWidget w : children) {
            if (w.isVisible()) {
                return 20;
            }
        }
        return 0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isMouseOver(mouseX, mouseY)) {
            collapsed = !collapsed;
            EmiPort.playClickSound();
            return true;
        }
        return false;
    }

    @Override
    public List<? extends Element> children() {
        return Immutable.listOf();
    }
}
