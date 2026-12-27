package com.marrybye.retromcrenewed.common.ui.widget;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.gui.Gui;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;

public final class UiModal extends UiComponent {

    private final UiText title = new UiText("").setCentered(true)
        .setShadow(true)
        .setColor(UiTheme.TEXT);
    private final UiText message = new UiText("").setCentered(true)
        .setShadow(true)
        .setColor(UiTheme.TEXT_MUTED);
    private final UiButton stayButton = new UiButton("").setIcon(UiIcons.CHECK)
        .setOnPress(new Runnable() {

            @Override
            public void run() {
                visible = false;
            }
        });
    private final UiButton leaveButton = new UiButton("").setIcon(UiIcons.CROSS);
    private int panelWidth = 300;
    private int panelHeight = 120;

    public UiModal() {
        visible = false;
    }

    public UiModal setTitle(String title) {
        this.title.setText(title);
        return this;
    }

    public UiModal setMessage(String message) {
        this.message.setText(message);
        return this;
    }

    public UiModal setStayLabel(String label) {
        this.stayButton.setLabel(label);
        return this;
    }

    public UiModal setLeaveLabel(String label) {
        this.leaveButton.setLabel(label);
        return this;
    }

    public UiModal setOnLeave(Runnable onLeave) {
        this.leaveButton.setOnPress(onLeave);
        return this;
    }

    public UiModal setPanelSize(int width, int height) {
        this.panelWidth = width;
        this.panelHeight = height;
        return this;
    }

    public void open() {
        visible = true;
    }

    public void close() {
        visible = false;
    }

    /** The dialog and its buttons. */
    public List<UiComponent> getRaisedComponents() {
        UiRect panel = new UiRect(UiTheme.DIALOG_BG);
        panel.width = panelWidth;
        panel.height = panelHeight;
        panel.x = (width - panelWidth) / 2;
        panel.y = (height - panelHeight) / 2;
        return Arrays.asList(panel, stayButton, leaveButton);
    }

    public boolean isOpen() {
        return visible;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        Cursors.request(CursorType.ARROW);
        Gui.drawRect(0, 0, width, height, UiTheme.OVERLAY);
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;
        Gui.drawRect(panelX, panelY, panelX + panelWidth, panelY + panelHeight, UiTheme.DIALOG_BG);
        Gui.drawRect(panelX, panelY, panelX + panelWidth, panelY + 1, 0xFF000000);
        Gui.drawRect(panelX, panelY + panelHeight - 1, panelX + panelWidth, panelY + panelHeight, 0xFF000000);
        Gui.drawRect(panelX, panelY, panelX + 1, panelY + panelHeight, 0xFF000000);
        Gui.drawRect(panelX + panelWidth - 1, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF000000);
        Gui.drawRect(panelX + 1, panelY + 1, panelX + panelWidth - 1, panelY + 2, UiTheme.PANEL_BORDER);

        title.x = panelX + 12;
        title.y = panelY + 14;
        title.width = panelWidth - 24;
        title.render(mouseX, mouseY);

        message.x = panelX + 16;
        message.y = panelY + 36;
        message.width = panelWidth - 32;
        message.setWrapWidth(panelWidth - 32);
        message.render(mouseX, mouseY);

        int gap = 6;
        int stayWidth = Math.max(60, stayButton.preferredWidth());
        int leaveWidth = Math.max(60, leaveButton.preferredWidth());
        int startX = panelX + (panelWidth - stayWidth - leaveWidth - gap) / 2;
        int buttonY = panelY + panelHeight - 32;
        stayButton.x = startX;
        stayButton.y = buttonY;
        stayButton.width = stayWidth;
        stayButton.height = UiTheme.BUTTON_HEIGHT;
        stayButton.render(mouseX, mouseY);

        leaveButton.x = startX + stayWidth + gap;
        leaveButton.y = buttonY;
        leaveButton.width = leaveWidth;
        leaveButton.height = UiTheme.BUTTON_HEIGHT;
        leaveButton.render(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible) {
            return false;
        }
        stayButton.mouseClicked(mouseX, mouseY, button);
        leaveButton.mouseClicked(mouseX, mouseY, button);
        return true;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        stayButton.mouseReleased(mouseX, mouseY, button);
        leaveButton.mouseReleased(mouseX, mouseY, button);
    }

    public UiButton stayButton() {
        return stayButton;
    }

    public UiButton leaveButton() {
        return leaveButton;
    }
}
