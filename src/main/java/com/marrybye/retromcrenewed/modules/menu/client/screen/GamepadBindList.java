package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadBinding;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadModifier;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadPrompts;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadState;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadStyle;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;

/**
 * Gamepad bindings list rendered inside the unified Key Binds screen ({@link KeyBindsAddon}) with the exact same
 * vanilla 26.4 layout, category headers, search/conflict/unbound filtering, and button geometry as
 * {@link net.minecraft.client.gui.GuiKeyBindingList}.
 */
final class GamepadBindList extends GuiListExtended {

    private static final int ICON = 12;

    private final List<IGuiListEntry> entries = new ArrayList<>();
    private GamepadAction rebinding;
    private boolean[] prevButtons = new boolean[GamepadButton.values().length];
    private String hoveredConflict;

    GamepadBindList(int width, int height, int top, int bottom) {
        super(Minecraft.getMinecraft(), width, height, top, bottom, 20);
        applyFilter("", KeyBindFilter.Mode.ALL);
    }

    GamepadAction rebinding() {
        return this.rebinding;
    }

    void cancelRebind() {
        this.rebinding = null;
    }

    boolean handleKey(int key) {
        if (this.rebinding == null) return false;
        if (key == Keyboard.KEY_ESCAPE) {
            this.rebinding = null;
            return true;
        }
        if (key == Keyboard.KEY_BACK || key == Keyboard.KEY_DELETE) {
            GamepadConfig.setBinding(this.rebinding, GamepadBinding.UNBOUND);
            this.rebinding = null;
            return true;
        }
        return false;
    }

    void tickRebind() {
        if (this.rebinding == null) return;
        GamepadState state = InputModeManager.state();
        GamepadButton[] all = GamepadButton.values();
        for (int i = 0; i < all.length; i++) {
            GamepadButton btn = all[i];
            boolean now = state.isDown(btn);
            boolean was = this.prevButtons[i];
            this.prevButtons[i] = now;
            if (now && !was) {
                GamepadModifier mod = detectHeldModifier(state, btn);
                GamepadConfig.setBinding(this.rebinding, GamepadBinding.chord(mod, btn));
                this.rebinding = null;
                return;
            }
        }
    }

    private static GamepadModifier detectHeldModifier(GamepadState state, GamepadButton pressed) {
        if (pressed != GamepadButton.LT && state.isDown(GamepadButton.LT)) return GamepadModifier.LT;
        if (pressed != GamepadButton.RT && state.isDown(GamepadButton.RT)) return GamepadModifier.RT;
        if (pressed != GamepadButton.LB && state.isDown(GamepadButton.LB)) return GamepadModifier.LB;
        if (pressed != GamepadButton.RB && state.isDown(GamepadButton.RB)) return GamepadModifier.RB;
        return GamepadModifier.NONE;
    }

    void beginFrame() {
        this.hoveredConflict = null;
    }

    String hoveredConflict() {
        return this.hoveredConflict;
    }

    void applyFilter(String rawQuery, KeyBindFilter.Mode mode) {
        this.entries.clear();
        String query = rawQuery == null ? "" : rawQuery.trim();
        Map<String, List<GamepadAction>> grouped = groupByCategory();
        GamepadStyle style = InputModeManager.activeStyle();

        for (Map.Entry<String, List<GamepadAction>> group : grouped.entrySet()) {
            String catTitle = I18n.format(group.getKey());
            List<GamepadAction> matched = new ArrayList<>();
            for (GamepadAction action : group.getValue()) {
                if (matches(action, catTitle, query, mode, style)) {
                    matched.add(action);
                }
            }
            if (!matched.isEmpty()) {
                this.entries.add(new CategoryRow(catTitle));
                for (GamepadAction action : matched) {
                    this.entries.add(new ActionRow(action));
                }
            }
        }
        scrollBy(-getAmountScrolled());
    }

    private static boolean matches(GamepadAction action, String catTitle, String query, KeyBindFilter.Mode mode,
        GamepadStyle style) {
        GamepadBinding binding = GamepadConfig.binding(action);
        if (mode == KeyBindFilter.Mode.CONFLICTS && !GamepadConfig.hasConflict(action)) return false;
        if (mode == KeyBindFilter.Mode.UNBOUND && !binding.isUnbound()) return false;
        if (query.isEmpty()) return true;

        String lower = query.toLowerCase(Locale.ROOT);
        String name = I18n.format(action.translationKey())
            .toLowerCase(Locale.ROOT);
        String cat = catTitle.toLowerCase(Locale.ROOT);
        String bindLabel = binding.format(style)
            .toLowerCase(Locale.ROOT);

        if (lower.startsWith("^")) {
            return cat.contains(
                lower.substring(1)
                    .trim());
        }
        if (lower.startsWith("@")) {
            return bindLabel.contains(
                lower.substring(1)
                    .trim());
        }
        return name.contains(lower) || cat.contains(lower) || bindLabel.contains(lower);
    }

    private static Map<String, List<GamepadAction>> groupByCategory() {
        Map<String, List<GamepadAction>> map = new LinkedHashMap<>();
        add(map, "key.categories.movement", GamepadAction.JUMP, GamepadAction.SNEAK, GamepadAction.SPRINT);
        add(map, "key.categories.gameplay", GamepadAction.ATTACK, GamepadAction.USE, GamepadAction.PICK_BLOCK);
        add(
            map,
            "key.categories.inventory",
            GamepadAction.INVENTORY,
            GamepadAction.SWAP_OFFHAND,
            GamepadAction.DROP,
            GamepadAction.HOTBAR_PREV,
            GamepadAction.HOTBAR_NEXT);
        add(
            map,
            "key.categories.misc",
            GamepadAction.PERSPECTIVE,
            GamepadAction.CHAT,
            GamepadAction.PAUSE,
            GamepadAction.PLAYER_LIST,
            GamepadAction.SCREENSHOT);
        return map;
    }

    private static void add(Map<String, List<GamepadAction>> map, String cat, GamepadAction... actions) {
        List<GamepadAction> list = map.computeIfAbsent(cat, k -> new ArrayList<>());
        for (GamepadAction a : actions) list.add(a);
    }

    private static String conflictTooltip(GamepadAction target) {
        GamepadBinding targetBind = GamepadConfig.binding(target);
        if (targetBind == null || targetBind.isUnbound()) return null;
        StringBuilder sb = new StringBuilder();
        for (GamepadAction other : GamepadAction.values()) {
            if (other != target && targetBind.equals(GamepadConfig.binding(other))) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(I18n.format(other.translationKey()));
            }
        }
        if (sb.length() == 0) return null;
        return EnumChatFormatting.RED + I18n.format("retromcrenewed.controls.conflictsWith") + " " + sb;
    }

    @Override
    protected int getSize() {
        return this.entries.size();
    }

    @Override
    public IGuiListEntry getListEntry(int index) {
        return this.entries.get(index);
    }

    @Override
    public int getListWidth() {
        return KeyRows.WIDTH;
    }

    @Override
    protected int getScrollBarX() {
        return this.width / 2 + KeyRows.WIDTH / 2 + 8;
    }

    private static final class CategoryRow implements IGuiListEntry {

        private final String title;

        CategoryRow(String title) {
            this.title = title;
        }

        @Override
        public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX,
            int mouseY, boolean hovered) {
            KeyRows.drawCategory(Minecraft.getMinecraft().fontRenderer, this.title, y + 6);
        }

        @Override
        public boolean mousePressed(int index, int x, int y, int button, int relativeX, int relativeY) {
            return false;
        }

        @Override
        public void mouseReleased(int index, int x, int y, int button, int relativeX, int relativeY) {}
    }

    private final class ActionRow implements IGuiListEntry {

        private final GamepadAction action;
        private final GuiButton changeBtn;
        private final GuiButton resetBtn;

        ActionRow(GamepadAction action) {
            this.action = action;
            this.changeBtn = new GuiButton(0, 0, 0, 75, 20, "");
            this.resetBtn = new GuiButton(0, 0, 0, 50, 20, I18n.format("controls.reset"));
        }

        @Override
        public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX,
            int mouseY, boolean hovered) {
            Minecraft mc = Minecraft.getMinecraft();
            FontRenderer font = mc.fontRenderer;
            GamepadBinding binding = GamepadConfig.binding(this.action);
            boolean conflict = GamepadConfig.hasConflict(this.action);
            boolean chosen = GamepadBindList.this.rebinding == this.action;

            this.resetBtn.xPosition = x - 2 + KeyRows.WIDTH + 8 - 10 - 50;
            this.resetBtn.yPosition = y - 2;
            this.resetBtn.height = 20;
            this.resetBtn.enabled = !binding.equals(this.action.defaultBinding());
            this.resetBtn.drawButton(mc, mouseX, mouseY);

            this.changeBtn.xPosition = this.resetBtn.xPosition - 5 - this.changeBtn.width;
            this.changeBtn.yPosition = y - 2;
            this.changeBtn.height = 20;
            if (chosen) {
                this.changeBtn.displayString = EnumChatFormatting.YELLOW + "> ... <";
            } else if (binding.isUnbound()) {
                this.changeBtn.displayString = EnumChatFormatting.GRAY + ScreenAddon.text("controls.gamepad.unbound");
            } else {
                this.changeBtn.displayString = "";
            }
            this.changeBtn.drawButton(mc, mouseX, mouseY);

            if (!chosen && !binding.isUnbound()) {
                drawBindingIcons(
                    font,
                    binding,
                    this.changeBtn.xPosition,
                    this.changeBtn.yPosition,
                    this.changeBtn.width);
            }

            if (conflict && ScreenAddon.isOver(this.changeBtn, mouseX, mouseY)) {
                GamepadBindList.this.hoveredConflict = conflictTooltip(this.action);
            }

            String name = I18n.format(this.action.translationKey());
            int space = this.changeBtn.xPosition - 8 - x;
            if (font.getStringWidth(name) > space) {
                name = font.trimStringToWidth(name, Math.max(0, space - font.getStringWidth("..."))) + "...";
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            font.drawStringWithShadow(name, x, y + 4, 0xFFFFFF);
            if (conflict) {
                Gui.drawRect(this.changeBtn.xPosition - 6, y - 1, this.changeBtn.xPosition - 3, y + 16, 0xFFFFFF00);
            }
        }

        private void drawBindingIcons(FontRenderer font, GamepadBinding binding, int bx, int by, int bw) {
            GamepadStyle style = InputModeManager.activeStyle();
            GamepadButton modBtn = modifierButton(binding.modifier());
            int iy = by + (20 - ICON) / 2;
            if (modBtn != null) {
                int plusW = font.getStringWidth("+");
                int totalW = ICON + 3 + plusW + 3 + ICON;
                int sx = bx + (bw - totalW) / 2;
                GamepadPrompts.drawIcon(style, modBtn, sx, iy, ICON);
                font.drawStringWithShadow("+", sx + ICON + 3, by + 6, 0xFFE0E0E0);
                GamepadPrompts.drawIcon(style, binding.button(), sx + ICON + 3 + plusW + 3, iy, ICON);
            } else {
                int sx = bx + (bw - ICON) / 2;
                GamepadPrompts.drawIcon(style, binding.button(), sx, iy, ICON);
            }
        }

        private GamepadButton modifierButton(GamepadModifier mod) {
            if (mod == GamepadModifier.LT) return GamepadButton.LT;
            if (mod == GamepadModifier.RT) return GamepadButton.RT;
            if (mod == GamepadModifier.LB) return GamepadButton.LB;
            if (mod == GamepadModifier.RB) return GamepadButton.RB;
            return null;
        }

        @Override
        public boolean mousePressed(int index, int x, int y, int button, int relativeX, int relativeY) {
            Minecraft mc = Minecraft.getMinecraft();
            if (this.changeBtn.mousePressed(mc, x, y)) {
                this.changeBtn.func_146113_a(mc.getSoundHandler());
                GamepadBindList.this.rebinding = this.action;
                GamepadState state = InputModeManager.state();
                GamepadButton[] all = GamepadButton.values();
                GamepadBindList.this.prevButtons = new boolean[all.length];
                for (int i = 0; i < all.length; i++) {
                    GamepadBindList.this.prevButtons[i] = state.isDown(all[i]);
                }
                return true;
            }
            if (this.resetBtn.mousePressed(mc, x, y)) {
                this.resetBtn.func_146113_a(mc.getSoundHandler());
                GamepadConfig.setBinding(this.action, this.action.defaultBinding());
                if (GamepadBindList.this.rebinding == this.action) GamepadBindList.this.rebinding = null;
                return true;
            }
            return false;
        }

        @Override
        public void mouseReleased(int index, int x, int y, int button, int relativeX, int relativeY) {
            this.changeBtn.mouseReleased(x, y);
            this.resetBtn.mouseReleased(x, y);
        }
    }
}
