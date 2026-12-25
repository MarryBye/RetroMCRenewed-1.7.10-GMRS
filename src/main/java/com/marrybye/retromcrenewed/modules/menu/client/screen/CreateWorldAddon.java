package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldType;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.gui.MenuTextures;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;
import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiCreateWorldAccessor;

/** CreateWorldScreen of 26.4 with its three tabs. The buttons of 1.7.10 still do the work. */
final class CreateWorldAddon extends ScreenAddon {

    private static final int GAME = 0;
    private static final int WORLD = 1;
    private static final int MORE = 2;
    private static final String[] TABS = { "game", "world", "more" };

    private static final int CREATE = 0;
    private static final int CANCEL = 1;
    private static final int GAME_MODE = 2;
    private static final int MORE_OPTIONS = 3;
    private static final int STRUCTURES = 4;
    private static final int TYPE = 5;
    private static final int COMMANDS = 6;
    private static final int BONUS_CHEST = 7;
    private static final int CUSTOMIZE = 8;
    private static final int OWN = 7240;
    private static final int DIFFICULTY = OWN + 3;
    private static final int RULES = OWN + 4;

    private static final int FOOTER = 33;
    private static final ResourceLocation HEADER = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/gui/tab_header_background.png");

    private final GuiCreateWorldAccessor world;
    private final TabButton[] tabs = new TabButton[TABS.length];
    /** Those that other mods have added have no place in 26.4. */
    private final List<GuiButton> foreign = new ArrayList<>();
    private final GuiButton difficulty;
    private final GuiButton rulesButton;
    private final int gameTop;
    private final int worldTop;
    private final int moreTop;
    private GameRules rules;
    private int tab;

    CreateWorldAddon(GuiCreateWorld screen, List<GuiButton> buttons, ScreenAddon old) {
        super(screen, buttons);
        this.world = (GuiCreateWorldAccessor) screen;
        for (GuiButton button : buttons) {
            if (button.id < CREATE || button.id > CUSTOMIZE) this.foreign.add(button);
        }

        int tabsWidth = Math.min(400, this.width) - 28;
        int tabWidth = tabsWidth / TABS.length / 2 * 2;
        int left = (this.width - tabsWidth) / 2 / 2 * 2;
        for (int index = 0; index < TABS.length; index++) {
            this.tabs[index] = new TabButton(
                OWN + index,
                left + index * tabWidth,
                tabWidth,
                text("createWorld.tab." + TABS[index] + ".title"));
            buttons.add(this.tabs[index]);
        }
        place(CREATE, this.center - 154, this.height - 26, 150, text("selectWorld.create"));
        place(CANCEL, this.center + 4, this.height - 26, 150, null);

        this.gameTop = top(117);
        int y = this.gameTop;
        resize(this.world.menu$getName(), this.center - 104, y + 13, 208);
        place(GAME_MODE, this.center - 105, y + 41, 210, null);
        buttons.add(this.difficulty = new GuiButton(DIFFICULTY, this.center - 105, y + 69, 210, 20, ""));
        place(COMMANDS, this.center - 105, y + 97, 210, null);

        this.worldTop = top(113);
        y = this.worldTop;
        place(TYPE, this.center - 155, y, 150, null);
        place(CUSTOMIZE, this.center + 5, y, 150, text("selectWorld.customizeType"));
        resize(this.world.menu$getSeed(), this.center - 154, y + 41, 308);
        place(STRUCTURES, this.center + 111, y + 69, 44, null);
        place(BONUS_CHEST, this.center + 111, y + 93, 44, null);

        this.moreTop = top(20 + 28 * this.foreign.size());
        y = this.moreTop;
        buttons
            .add(this.rulesButton = new GuiButton(RULES, this.center - 105, y, 210, 20, text("selectWorld.gameRules")));
        for (GuiButton button : this.foreign) {
            y += 28;
            button.xPosition = this.center - button.width / 2;
            button.yPosition = y;
        }

        this.rules = old instanceof CreateWorldAddon addon ? addon.rules : NewWorldRules.copied(screen);
        select(old instanceof CreateWorldAddon addon ? addon.tab : GAME);
    }

    /** A tab is a sixth of the free place away from the header. */
    private int top(int contentHeight) {
        int free = this.height - FOOTER - TabButton.HEIGHT - contentHeight;
        return TabButton.HEIGHT + Math.max(4, free / 6);
    }

    private static void resize(GuiTextField field, int x, int y, int width) {
        field.xPosition = x + 1;
        field.yPosition = y + 1;
        field.width = width - 2;
        field.height = 18;
    }

    private void select(int index) {
        this.tab = index;
        this.world.menu$setMoreOptions(index == WORLD);
        this.world.menu$getName()
            .setFocused(index == GAME);
        this.world.menu$getSeed()
            .setFocused(index == WORLD);
        refresh();
    }

    /** The screen itself also changes texts and hides buttons, whenever one is pressed. */
    private void refresh() {
        for (int index = 0; index < this.tabs.length; index++) this.tabs[index].selected = index == this.tab;
        boolean hardcore = this.world.menu$isHardcore();
        String mode = this.world.menu$getGameMode();
        show(GAME_MODE, GAME, named("selectWorld.gameMode", text("selectWorld.gameMode." + mode)));
        show(
            COMMANDS,
            GAME,
            named("selectWorld.allowCommands", onOff(this.world.menu$areCommandsAllowed() && !hardcore)));
        show(TYPE, WORLD, named("selectWorld.mapType", I18n.format(type().getTranslateName())));
        show(STRUCTURES, WORLD, onOff(this.world.menu$hasStructures()));
        show(BONUS_CHEST, WORLD, onOff(this.world.menu$hasBonusChest() && !hardcore));
        GuiButton customize = show(CUSTOMIZE, WORLD, null);
        if (customize != null) customize.enabled = type().isCustomizable();
        hide(MORE_OPTIONS);

        this.difficulty.visible = this.tab == GAME;
        this.difficulty.enabled = !hardcore;
        this.difficulty.displayString = named("options.difficulty", text(difficultyKey()));
        this.rulesButton.visible = this.tab == MORE;
        for (GuiButton button : this.foreign) button.visible = this.tab == MORE;
        if (this.tab == MORE) {
            this.world.menu$getName()
                .setFocused(false);
        }
    }

    private String difficultyKey() {
        EnumDifficulty value = this.world.menu$isHardcore() ? EnumDifficulty.HARD
            : this.minecraft.gameSettings.difficulty;
        return value.getDifficultyResourceKey();
    }

    private WorldType type() {
        return WorldType.worldTypes[this.world.menu$getWorldType()];
    }

    private static String named(String key, String value) {
        return text(key) + ": " + value;
    }

    private static String onOff(boolean on) {
        return I18n.format(on ? "options.on" : "options.off");
    }

    private GuiButton show(int id, int tab, String text) {
        GuiButton button = button(id);
        if (button != null) {
            button.visible = tab == this.tab;
            if (text != null) button.displayString = text;
        }
        return button;
    }

    @Override
    public boolean draw(int mouseX, int mouseY) {
        refresh();
        this.screen.drawDefaultBackground();
        MenuTextures.tile(HEADER, 0, 0, this.width, TabButton.HEIGHT, 0, 32);
        if (ModernGui.hasWidgets()) {
            TabButton last = this.tabs[TABS.length - 1];
            MenuTextures.drawHeaderSeparator(0, this.tabs[0].xPosition, TabButton.HEIGHT);
            MenuTextures.drawHeaderSeparator(last.xPosition + last.width, this.width, TabButton.HEIGHT);
            MenuTextures.drawFooterSeparator(0, this.width, this.height - FOOTER - 2);
        }
        if (this.tab == GAME) {
            label("selectWorld.enterName", this.center - 104, this.gameTop);
            this.world.menu$getName()
                .drawTextBox();
        } else if (this.tab == WORLD) {
            GuiTextField seed = this.world.menu$getSeed();
            label("selectWorld.enterSeed", this.center - 154, this.worldTop + 28);
            seed.drawTextBox();
            SearchField.drawHint(seed, text("selectWorld.seedInfo"));
            label("selectWorld.mapFeatures", this.center - 155, this.worldTop + 75);
            label("selectWorld.bonusItems", this.center - 155, this.worldTop + 99);
        }
        drawButtons(mouseX, mouseY);
        String tooltip = tooltip(mouseX, mouseY);
        if (tooltip != null) Tooltips.draw(this.screen, tooltip, mouseX, mouseY);
        return true;
    }

    private void label(String key, int x, int y) {
        this.font.drawStringWithShadow(text(key), x, y, 0xFFFFFF);
    }

    private String tooltip(int mouseX, int mouseY) {
        GuiTextField name = this.world.menu$getName();
        if (this.tab == GAME && mouseX >= name.xPosition
            && mouseY >= name.yPosition
            && mouseX < name.xPosition + name.width
            && mouseY < name.yPosition + name.height) {
            return text(
                "selectWorld.targetFolder",
                EnumChatFormatting.ITALIC + this.world.menu$getFolder() + EnumChatFormatting.RESET);
        }
        if (isOver(button(GAME_MODE), mouseX, mouseY)) {
            return text("selectWorld.gameMode." + this.world.menu$getGameMode() + ".info");
        }
        if (isOver(this.difficulty, mouseX, mouseY)) return text(difficultyKey() + ".info");
        if (isOver(button(COMMANDS), mouseX, mouseY)) return text("selectWorld.allowCommands.info");
        if (isOver(button(STRUCTURES), mouseX, mouseY)) return text("selectWorld.mapFeatures.info");
        if (isOver(button(TYPE), mouseX, mouseY) && type().showWorldInfoNotice()) {
            return I18n.format(type().func_151359_c());
        }
        return null;
    }

    @Override
    public boolean press(GuiButton button) {
        if (button instanceof TabButton) {
            select(button.id - OWN);
            return true;
        }
        if (button == this.difficulty) {
            this.minecraft.gameSettings.setOptionValue(GameSettings.Options.DIFFICULTY, 1);
            return true;
        }
        if (button == this.rulesButton) {
            if (this.rules == null) this.rules = new GameRules();
            this.minecraft.displayGuiScreen(new GameRulesScreen(this.screen, this.rules, rules -> this.rules = rules));
            return true;
        }
        if (button.id == CREATE) NewWorldRules.prepare(this.rules);
        return false;
    }

    /** Ctrl and Tab or a number change the tab, see TabNavigationBar.keyPressed. */
    @Override
    public boolean type(char character, int key) {
        if (!GuiScreen.isCtrlKeyDown()) return false;
        if (key == Keyboard.KEY_TAB) {
            select(Math.floorMod(this.tab + (GuiScreen.isShiftKeyDown() ? -1 : 1), TABS.length));
            return true;
        }
        if (key >= Keyboard.KEY_1 && key <= Keyboard.KEY_0) {
            select(Math.min(key - Keyboard.KEY_1, TABS.length - 1));
            return true;
        }
        return false;
    }

    @Override
    public int backButton() {
        return CANCEL;
    }
}
