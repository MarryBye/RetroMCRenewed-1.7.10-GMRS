package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.io.File;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiRenameWorld;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;

import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiRenameWorldAccessor;

/** EditWorldScreen of 26.4. Worlds of 1.7.10 cannot be optimised, so that button is missing. */
final class EditWorldAddon extends ScreenAddon {

    private static final int SAVE = 0;
    private static final int CANCEL = 1;
    private static final int RESET_ICON = 7240;
    private static final int FOLDER = 7241;
    private static final int BACKUP = 7242;
    private static final int BACKUP_FOLDER = 7243;

    private final GuiTextField name;
    private final String folder;
    private final int top;
    private final GuiButton backupButton;
    /** Set by the thread that makes the backup. */
    private volatile String message = "";
    private volatile boolean busy;

    EditWorldAddon(GuiRenameWorld screen, List<GuiButton> buttons) {
        super(screen, buttons);
        GuiRenameWorldAccessor accessor = (GuiRenameWorldAccessor) screen;
        this.name = accessor.menu$getName();
        this.folder = accessor.menu$getFolder();
        this.top = Math.max(28, (this.height - 209) / 2 + 25);
        this.name.xPosition = this.center - 99;
        this.name.yPosition = this.top + 15;
        this.name.width = 198;
        this.name.height = 18;
        int y = this.top + 39;
        GuiButton icon = add(RESET_ICON, y, "selectWorld.edit.resetIcon");
        icon.enabled = WorldIcons.file(this.folder)
            .isFile();
        add(FOLDER, y + 25, "selectWorld.edit.openFolder");
        this.backupButton = add(BACKUP, y + 50, "selectWorld.edit.backup");
        add(BACKUP_FOLDER, y + 75, "selectWorld.edit.backupFolder");
        y = Math.min(y + 125, this.height - 24);
        place(SAVE, this.center - 100, y, 98, text("selectWorld.edit.save"));
        place(CANCEL, this.center + 2, y, 98, null);
    }

    private GuiButton add(int id, int y, String key) {
        GuiButton button = new GuiButton(id, this.center - 100, y, 200, 20, text(key));
        this.buttons.add(button);
        return button;
    }

    @Override
    public boolean draw(int mouseX, int mouseY) {
        this.backupButton.enabled = !this.busy;
        this.screen.drawDefaultBackground();
        drawTitle(text("selectWorld.edit.title"), 15);
        this.font.drawStringWithShadow(I18n.format("selectWorld.enterName"), this.center - 100, this.top, 0xAAAAAA);
        this.name.drawTextBox();
        drawButtons(mouseX, mouseY);
        this.screen.drawCenteredString(this.font, this.message, this.center, this.top + 141, 0xFFFFFF);
        return true;
    }

    @Override
    public boolean press(GuiButton button) {
        switch (button.id) {
            case RESET_ICON:
                button.enabled = !WorldIcons.file(this.folder)
                    .delete();
                return true;
            case FOLDER:
                Folders.open(new File(WorldBackup.saves(), this.folder));
                return true;
            case BACKUP:
                backUp();
                return true;
            case BACKUP_FOLDER:
                Folders.open(WorldBackup.folder());
                return true;
            default:
                return false;
        }
    }

    private void backUp() {
        this.busy = true;
        this.message = text("selectWorld.waitingForBackup.title");
        String created = text("selectWorld.edit.backupCreated", "%1$s");
        String size = text("selectWorld.edit.backupSize", "%2$s");
        String failed = text("selectWorld.edit.backupFailed");
        new Thread(() -> {
            File file = WorldBackup.create(this.folder);
            this.message = file == null ? failed
                : String.format(created + " - " + size, file.getName(), (file.length() + (1 << 20) - 1) >> 20);
            this.busy = false;
        }, "World backup").start();
    }

    @Override
    public int backButton() {
        return CANCEL;
    }
}
