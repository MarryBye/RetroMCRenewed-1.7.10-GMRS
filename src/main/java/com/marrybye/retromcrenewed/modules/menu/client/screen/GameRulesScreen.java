package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.GameRules;

/** AbstractGameRulesScreen of 26.4 with the rules of 1.7.10, which are all on or off. */
class GameRulesScreen extends GuiScreen {

    private static final int DONE = 0;
    private static final int CANCEL = 1;
    private static final int HEADER = 36;
    private static final int FOOTER = 33;

    private final GuiScreen parent;
    private final Consumer<GameRules> result;
    private final GameRules rules;
    private SearchField search;
    private RuleList list;
    private Rule hovered;

    GameRulesScreen(GuiScreen parent, GameRules rules, Consumer<GameRules> result) {
        this.parent = parent;
        this.result = result;
        this.rules = NewWorldRules.copy(rules);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        String text = this.search == null ? "" : this.search.getText();
        this.search = new SearchField(
            this.width / 2 - 100,
            17,
            200,
            15,
            ScreenAddon.text("gui.game_rule.search"),
            text,
            this::filter);
        this.search.setFocused(true);
        this.buttonList
            .add(new GuiButton(DONE, this.width / 2 - 154, this.height - 26, 150, 20, I18n.format("gui.done")));
        this.buttonList
            .add(new GuiButton(CANCEL, this.width / 2 + 4, this.height - 26, 150, 20, I18n.format("gui.cancel")));
        filter();
    }

    private void filter() {
        this.list = new RuleList();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == DONE) this.result.accept(this.rules);
        this.mc.displayGuiScreen(this.parent);
    }

    @Override
    protected void keyTyped(char character, int key) {
        if (key == 1) this.mc.displayGuiScreen(this.parent);
        else this.search.type(character, key);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0 || !this.list.func_148179_a(mouseX, mouseY, button)) super.mouseClicked(mouseX, mouseY, button);
        this.search.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        if (button != 0 || !this.list.func_148181_b(mouseX, mouseY, button)) {
            super.mouseMovedOrUp(mouseX, mouseY, button);
        }
    }

    @Override
    public void updateScreen() {
        this.search.updateCursorCounter();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.hovered = null;
        drawDefaultBackground();
        this.list.drawScreen(mouseX, mouseY, partialTicks);
        drawCenteredString(this.fontRendererObj, ScreenAddon.text("editGamerule.title"), this.width / 2, 4, 0xFFFFFF);
        this.search.draw();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (this.hovered != null) Tooltips.draw(this, this.hovered.tooltip(), mouseX, mouseY);
    }

    private static String category(String rule) {
        return switch (rule) {
            case "commandBlockOutput" -> "chat";
            case "doMobLoot", "doTileDrops" -> "drops";
            case "mobGriefing" -> "mobs";
            case "keepInventory", "naturalRegeneration" -> "player";
            case "doMobSpawning" -> "spawning";
            case "doFireTick", "doDaylightCycle" -> "updates";
            default -> "misc";
        };
    }

    private final class RuleList extends GuiListExtended {

        private final List<IGuiListEntry> entries = new ArrayList<>();

        RuleList() {
            super(
                GameRulesScreen.this.mc,
                GameRulesScreen.this.width,
                GameRulesScreen.this.height,
                HEADER,
                GameRulesScreen.this.height - FOOTER,
                24);
            this.field_148163_i = false;
            Map<String, Map<String, Rule>> categories = new TreeMap<>();
            for (String name : GameRulesScreen.this.rules.getRules()) {
                Rule rule = new Rule(name);
                String category = ScreenAddon.text("gamerule.category." + category(name));
                if (!GameRulesScreen.this.search.matches(name, rule.title, category, rule.description)) continue;
                categories.computeIfAbsent(category, key -> new TreeMap<>())
                    .put(rule.title, rule);
            }
            categories.forEach((category, rules) -> {
                this.entries.add(new Category(category));
                this.entries.addAll(rules.values());
            });
        }

        @Override
        protected int getSize() {
            return this.entries.size();
        }

        @Override
        public IGuiListEntry getListEntry(int index) {
            return this.entries.get(index);
        }
    }

    private final class Category implements GuiListExtended.IGuiListEntry {

        private final String title;

        Category(String title) {
            this.title = EnumChatFormatting.YELLOW.toString() + EnumChatFormatting.BOLD
                + EnumChatFormatting.UNDERLINE
                + title;
        }

        @Override
        public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX,
            int mouseY, boolean hovered) {
            drawCenteredString(
                GameRulesScreen.this.fontRendererObj,
                this.title,
                GameRulesScreen.this.width / 2,
                y + 6,
                0xFFFFFF);
        }

        @Override
        public boolean mousePressed(int index, int x, int y, int button, int relativeX, int relativeY) {
            return false;
        }

        @Override
        public void mouseReleased(int index, int x, int y, int button, int relativeX, int relativeY) {}
    }

    private final class Rule implements GuiListExtended.IGuiListEntry {

        private final String name;
        private final String title;
        private final String description;
        private final List<String> label;
        private final GuiButton button = new GuiButton(0, 0, 0, 44, 20, "");

        @SuppressWarnings("unchecked")
        Rule(String name) {
            this.name = name;
            String key = "retromcrenewed.gamerule." + name;
            this.title = StatCollector.canTranslate(key) ? I18n.format(key) : name;
            this.description = StatCollector.canTranslate(key + ".description") ? I18n.format(key + ".description")
                : "";
            this.label = GameRulesScreen.this.mc.fontRenderer.listFormattedStringToWidth(this.title, 170);
        }

        private boolean isOn() {
            return GameRulesScreen.this.rules.getGameRuleBooleanValue(this.name);
        }

        String tooltip() {
            String text = EnumChatFormatting.YELLOW + this.name + "\n";
            if (!this.description.isEmpty()) text += EnumChatFormatting.WHITE + this.description + "\n";
            return text + EnumChatFormatting.GRAY
                + ScreenAddon.text("editGamerule.default", new GameRules().getGameRuleStringValue(this.name));
        }

        @Override
        public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX,
            int mouseY, boolean hovered) {
            if (this.label.size() == 1) {
                drawString(GameRulesScreen.this.fontRendererObj, this.label.get(0), x, y + 5, 0xFFFFFF);
            } else {
                drawString(GameRulesScreen.this.fontRendererObj, this.label.get(0), x, y, 0xFFFFFF);
                drawString(GameRulesScreen.this.fontRendererObj, this.label.get(1), x, y + 10, 0xFFFFFF);
            }
            this.button.xPosition = x + width - 4 - 45;
            this.button.yPosition = y;
            this.button.displayString = I18n.format(isOn() ? "options.on" : "options.off");
            this.button.drawButton(GameRulesScreen.this.mc, mouseX, mouseY);
            if (hovered && mouseY >= HEADER && mouseY < GameRulesScreen.this.height - FOOTER) {
                GameRulesScreen.this.hovered = this;
            }
        }

        @Override
        public boolean mousePressed(int index, int x, int y, int mouseButton, int relativeX, int relativeY) {
            if (!this.button.mousePressed(GameRulesScreen.this.mc, x, y)) return false;
            this.button.func_146113_a(GameRulesScreen.this.mc.getSoundHandler());
            GameRulesScreen.this.rules.setOrCreateGameRule(this.name, String.valueOf(!isOn()));
            return true;
        }

        @Override
        public void mouseReleased(int index, int x, int y, int button, int relativeX, int relativeY) {
            this.button.mouseReleased(x, y);
        }
    }
}
