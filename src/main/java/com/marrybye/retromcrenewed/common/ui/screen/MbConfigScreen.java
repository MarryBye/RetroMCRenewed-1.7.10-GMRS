package com.marrybye.retromcrenewed.common.ui.screen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.client.input.gamepad.FocusTarget;
import com.marrybye.retromcrenewed.common.client.input.gamepad.IGamepadNavigable;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigEntry;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.widget.UiAccordion;
import com.marrybye.retromcrenewed.common.ui.widget.UiBreadcrumb;
import com.marrybye.retromcrenewed.common.ui.widget.UiButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiComponent;
import com.marrybye.retromcrenewed.common.ui.widget.UiConfigLayout;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.common.ui.widget.UiKeyField;
import com.marrybye.retromcrenewed.common.ui.widget.UiModal;
import com.marrybye.retromcrenewed.common.ui.widget.UiOptionRow;
import com.marrybye.retromcrenewed.common.ui.widget.UiPanel;
import com.marrybye.retromcrenewed.common.ui.widget.UiScrollList;
import com.marrybye.retromcrenewed.common.ui.widget.UiSectionRow;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.retromcrenewed.common.ui.widget.UiTooltip;

/**
 * The options of all modules. On the left is the tree of categories, on the right everything that is below the selected
 * one, with a heading for each category.
 */
public class MbConfigScreen extends GuiScreen implements IGamepadNavigable {

    private final GuiScreen parentScreen;
    private final MbConfigScreenProvider provider;
    private MbConfigScreenBuilder builder;
    private UiConfigLayout layout;

    private MbConfigCategory selectedCategory;
    /** Whether there is room for the hints of the gamepad at the bottom. */
    private boolean hasPrompts;
    private final Set<String> expandedCategoryIds = new HashSet<String>();

    private final UiBreadcrumb breadcrumb = new UiBreadcrumb();
    private final UiPanel leftPanel = new UiPanel();
    private final UiPanel rightPanel = new UiPanel();
    private final UiAccordion categoryAccordion = new UiAccordion().setRowHeight(UiTheme.CATEGORY_HEIGHT)
        .setGap(UiTheme.CATEGORY_GAP)
        .setIndent(10)
        .setPadding(2);
    private final UiScrollList optionList = new UiScrollList().setRowHeight(UiTheme.ROW_HEIGHT);
    private final UiText hint = new UiText("").setShadow(true)
        .setColor(UiTheme.TEXT_MUTED);
    private final UiButton resetButton = new UiButton("").setIcon(UiIcons.REFRESH);
    private final UiButton applyButton = new UiButton("").setIcon(UiIcons.CHECK);
    private final UiButton closeButton = new UiButton("").setIcon(UiIcons.CROSS);
    private final UiText changedText = new UiText("").setShadow(true);
    private final UiModal modal = new UiModal();

    private final List<ConfigRow> rows = new ArrayList<ConfigRow>();
    /** Active gamepad panel: 0 = categories, 1 = options, 2 = footer buttons. */
    private int gamepadPanel = 1;

    public MbConfigScreen(GuiScreen parentScreen) {
        this(parentScreen, null);
    }

    /** Only the options of one provider, which can also be another mod. */
    public MbConfigScreen(GuiScreen parentScreen, MbConfigScreenProvider provider) {
        this.parentScreen = parentScreen;
        this.provider = provider;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();

        if (builder == null) {
            builder = provider == null ? MbUiRegistry.build() : MbUiRegistry.build(provider);
        }
        layout = UiConfigLayout.compute(width, height);

        breadcrumb.x = layout.margin;
        breadcrumb.y = layout.breadcrumbY;
        breadcrumb.width = width - layout.margin * 2;
        breadcrumb.height = 12;

        hasPrompts = InputModeManager.isGamepadMode();
        int padBottom = hasPrompts ? 18 : 0;
        leftPanel.x = layout.leftX;
        leftPanel.y = layout.leftY;
        leftPanel.width = layout.leftWidth;
        leftPanel.height = Math.max(40, layout.leftHeight - padBottom);
        leftPanel.clearChildren()
            .add(categoryAccordion);

        rightPanel.x = layout.rightX;
        rightPanel.y = layout.rightY;
        rightPanel.width = layout.rightWidth;
        rightPanel.height = Math.max(40, layout.rightHeight - padBottom);
        rightPanel.clearChildren()
            .add(optionList);

        categoryAccordion.x = leftPanel.contentX();
        categoryAccordion.y = leftPanel.contentY();
        categoryAccordion.width = leftPanel.contentWidth();
        categoryAccordion.height = leftPanel.contentHeight();

        optionList.x = rightPanel.contentX();
        optionList.y = rightPanel.contentY();
        optionList.width = rightPanel.contentWidth();
        optionList.height = rightPanel.contentHeight();

        hint.setText(translate("gui.retromcrenewed.empty_category"));
        hint.x = rightPanel.contentX() + 2;
        hint.y = rightPanel.contentY() + 4;
        hint.width = Math.max(0, rightPanel.contentWidth() - 4);
        hint.setWrapWidth(hint.width);

        int buttonY = layout.buttonY - padBottom;
        closeButton.height = UiTheme.BUTTON_HEIGHT;
        closeButton.setLabel(translate("gui.retromcrenewed.close"));
        closeButton.setOnPress(() -> { requestClose(); });

        applyButton.height = UiTheme.BUTTON_HEIGHT;
        applyButton.setLabel(translate("gui.retromcrenewed.apply"));
        applyButton.setOnPress(() -> {
            blurTextFields();
            builder.apply();
            reload();
        });

        resetButton.height = UiTheme.BUTTON_HEIGHT;
        resetButton.setLabel(translate("gui.retromcrenewed.reset"));
        resetButton.setOnPress(() -> {
            blurTextFields();
            builder.resetAll();
            refreshRows();
        });

        int gap = 4;
        int closeWidth = closeButton.preferredWidth();
        int applyWidth = applyButton.preferredWidth();
        int resetWidth = resetButton.preferredWidth();
        closeButton.x = width - layout.margin - closeWidth;
        closeButton.y = buttonY;
        closeButton.width = closeWidth;
        applyButton.x = closeButton.x - gap - applyWidth;
        applyButton.y = buttonY;
        applyButton.width = applyWidth;
        resetButton.x = applyButton.x - gap - resetWidth;
        resetButton.y = buttonY;
        resetButton.width = resetWidth;

        changedText.x = layout.margin;
        changedText.y = buttonY + 6;
        changedText.width = Math.max(0, resetButton.x - layout.margin - 8);
        changedText.height = 10;
        changedText.setTrimWidth(changedText.width);

        modal.setPanelSize(Math.min(310, width - 30), 122);
        modal.setTitle(translate("gui.retromcrenewed.unsaved.title"));
        modal.setMessage(translate("gui.retromcrenewed.unsaved.message"));
        modal.setStayLabel(translate("gui.retromcrenewed.unsaved.stay"));
        modal.setLeaveLabel(translate("gui.retromcrenewed.unsaved.leave"));
        modal.setOnLeave(() -> {
            builder.revertAll();
            mc.displayGuiScreen(parentScreen);
        });

        if (selectedCategory == null && !builder.categories()
            .isEmpty()) {
            selectedCategory = builder.categories()
                .get(0);
            expandedCategoryIds.add(selectedCategory.id());
        }
        categoryAccordion.clearItems();
        for (MbConfigCategory category : builder.categories()) {
            addCategoryItem(null, category);
        }
        selectCategory(selectedCategory);
    }

    /** Some options change others, or limit what they get. */
    private void reload() {
        int scroll = optionList.getScroll();
        String selected = selectedCategory == null ? null : selectedCategory.id();
        builder = null;
        selectedCategory = null;
        initGui();
        MbConfigCategory category = find(builder.categories(), selected);
        if (category != null || selected == null) selectCategory(category);
        optionList.setScroll(scroll);
    }

    private static MbConfigCategory find(List<MbConfigCategory> categories, String id) {
        for (MbConfigCategory category : categories) {
            if (category.id()
                .equals(id)) return category;
            MbConfigCategory below = find(category.children(), id);
            if (below != null) return below;
        }
        return null;
    }

    /** The field that waits for a key, or null. */
    private UiKeyField getWaiting() {
        for (ConfigRow row : rows) if (row.getWaiting() != null) return row.getWaiting();
        return null;
    }

    private void addCategoryItem(UiAccordion.Item parent, final MbConfigCategory category) {
        final UiAccordion.Item item = parent == null
            ? categoryAccordion.addItem(category.id(), translate(category.labelKey()), category.icon())
            : categoryAccordion.addChild(parent, category.id(), translate(category.labelKey()), category.icon());
        item.setExpanded(expandedCategoryIds.contains(category.id()));
        item.setOnPress(() -> {
            // The first click on an open category only selects it.
            if (selectedCategory != category) item.setExpanded(true);
            if (item.isExpanded()) expandedCategoryIds.add(category.id());
            else expandedCategoryIds.remove(category.id());
            selectCategory(category);
        });
        for (MbConfigCategory child : category.children()) {
            addCategoryItem(item, child);
        }
    }

    private void selectCategory(MbConfigCategory category) {
        selectedCategory = category;
        categoryAccordion.setSelected(category == null ? "" : category.id());
        rebuildBreadcrumb();
        rebuildRows();
        updateStatus();
    }

    private void rebuildBreadcrumb() {
        List<UiBreadcrumb.Segment> segments = new ArrayList<UiBreadcrumb.Segment>();
        segments.add(new UiBreadcrumb.Segment(translate(builder.titleKey()), () -> selectCategory(null)));
        List<MbConfigCategory> path = new ArrayList<MbConfigCategory>();
        findPath(builder.categories(), selectedCategory, path);
        for (MbConfigCategory category : path) {
            segments.add(
                new UiBreadcrumb.Segment(
                    translate(category.labelKey()),
                    category == selectedCategory ? null : () -> selectCategory(category)));
        }
        breadcrumb.setSegments(segments);
    }

    private boolean findPath(List<MbConfigCategory> categories, MbConfigCategory target, List<MbConfigCategory> path) {
        for (MbConfigCategory category : categories) {
            path.add(category);
            if (category == target) {
                return true;
            }
            if (category.hasChildren() && findPath(category.children(), target, path)) {
                return true;
            }
            path.remove(path.size() - 1);
        }
        return false;
    }

    private void rebuildRows() {
        rows.clear();
        List<UiComponent> list = new ArrayList<UiComponent>();
        if (selectedCategory == null) {
            for (MbConfigCategory category : builder.categories())
                addRows(list, category, translate(category.labelKey()));
        } else addRows(list, selectedCategory, "");
        hint.visible = list.isEmpty();
        optionList.setItems(list);
    }

    /** @param title the way from the selected category to this one, empty for the selected one itself */
    private void addRows(List<UiComponent> list, MbConfigCategory category, String title) {
        if (!title.isEmpty() && !category.entries()
            .isEmpty()) list.add(new UiSectionRow(title));
        for (MbConfigEntry entry : category.entries()) {
            ConfigRow row = new ConfigRow(entry, this::refreshRows);
            rows.add(row);
            list.add(row.row);
        }
        for (MbConfigCategory child : category.children()) {
            String name = translate(child.labelKey());
            addRows(list, child, title.isEmpty() ? name : title + " \u203a " + name);
        }
    }

    private void refreshRows() {
        rows.forEach(ConfigRow::refresh);
        updateStatus();
    }

    private void updateStatus() {
        int changes = builder.changedCount();
        applyButton.enabled = changes > 0;
        changedText.setText(
            changes == 0 ? translate("gui.retromcrenewed.no_changes")
                : StatCollector.translateToLocalFormatted("gui.retromcrenewed.changed", changes));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackground(0);
        breadcrumb.render(mouseX, mouseY);
        leftPanel.render(mouseX, mouseY);
        rightPanel.render(mouseX, mouseY);
        if (hint.visible) {
            hint.render(mouseX, mouseY);
        }

        resetButton.render(mouseX, mouseY);
        applyButton.render(mouseX, mouseY);
        closeButton.render(mouseX, mouseY);
        changedText.render(mouseX, mouseY);

        UiOptionRow hovered = hoveredRow(mouseX, mouseY);
        if (hovered != null && !modal.isOpen()) drawTooltip(hovered, mouseX, mouseY);

        modal.width = width;
        modal.height = height;
        modal.render(mouseX, mouseY);
    }

    private void drawTooltip(UiOptionRow row, int mouseX, int mouseY) {
        if (row.getTooltip()
            .isEmpty()) return;
        List<String> lines = Arrays.asList(
            row.getTooltip()
                .split("\n"));
        if (hasPrompts) {
            // The mouse stands on the control here, so the text goes above or below the row instead.
            int count = 0;
            for (String line : lines) count += fontRendererObj.listFormattedStringToWidth(line, 200)
                .size();
            int boxHeight = count * 10 + 8;
            int below = row.y + row.height + 2;
            mouseX = row.x - 12;
            mouseY = 12 + (below + boxHeight <= height - 24 ? below : row.y - boxHeight - 2);
        }
        UiTooltip.draw(lines, mouseX, mouseY, 200);
    }

    private UiOptionRow hoveredRow(int mouseX, int mouseY) {
        if (!optionList.contains(mouseX, mouseY)) {
            return null;
        }
        for (ConfigRow row : rows) {
            if (row.row.isHovered(mouseX, mouseY)) {
                return row.row;
            }
        }
        return null;
    }

    @Override
    public void updateScreen() {
        if (hasPrompts != InputModeManager.isGamepadMode()) {
            int scroll = optionList.getScroll();
            initGui();
            optionList.setScroll(scroll);
        }
        categoryAccordion.tick();
        optionList.tick();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (modal.isOpen()) {
            modal.mouseClicked(mouseX, mouseY, button);
            return;
        }
        UiKeyField waiting = getWaiting();
        if (waiting != null) {
            // The button of the gamepad that clicks is no mouse button.
            if (hasPrompts) waiting.stop();
            else waiting.readMouse(button);
            return;
        }
        blurTextFields();
        if (breadcrumb.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (leftPanel.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (rightPanel.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (resetButton.mouseClicked(mouseX, mouseY, button) || applyButton.mouseClicked(mouseX, mouseY, button)
            || closeButton.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        if (modal.isOpen()) {
            modal.mouseReleased(mouseX, mouseY, button);
            return;
        }
        leftPanel.mouseReleased(mouseX, mouseY, button);
        rightPanel.mouseReleased(mouseX, mouseY, button);
        resetButton.mouseReleased(mouseX, mouseY, button);
        applyButton.mouseReleased(mouseX, mouseY, button);
        closeButton.mouseReleased(mouseX, mouseY, button);
        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (!modal.isOpen()) {
            rightPanel.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
        }
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        if (modal.isOpen()) {
            return;
        }
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) {
            return;
        }
        int mouseX = Mouse.getEventX() * width / mc.displayWidth;
        int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        if (leftPanel.contains(mouseX, mouseY)) {
            categoryAccordion.mouseScrolled(wheel);
        } else if (rightPanel.contains(mouseX, mouseY)) {
            optionList.mouseScrolled(wheel);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (modal.isOpen()) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                modal.close();
            }
            return;
        }
        UiKeyField waiting = getWaiting();
        if (waiting != null) {
            waiting.readKey(keyCode);
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            requestClose();
            return;
        }
        optionList.keyTyped(typedChar, keyCode);
    }

    private void requestClose() {
        blurTextFields();
        if (builder.hasChanges()) {
            modal.open();
        } else {
            mc.displayGuiScreen(parentScreen);
        }
    }

    public boolean isModalOpen() {
        return modal.isOpen();
    }

    /** Everything that stands out of the background, for decorations on top of the screen. */
    public List<UiComponent> getRaisedComponents() {
        if (modal.isOpen()) {
            return modal.getRaisedComponents();
        }
        List<UiComponent> raised = new ArrayList<UiComponent>();
        for (UiComponent component : new UiComponent[] { leftPanel, rightPanel, resetButton, applyButton,
            closeButton }) {
            if (component.visible) {
                raised.add(component);
            }
        }
        for (ConfigRow row : rows) {
            UiComponent control = row.row.getControl();
            // Only controls whose top border is inside of the scrolled list.
            if (control != null && control.visible
                && control.height > 0
                && control.y >= optionList.y + 2
                && control.y + 4 <= optionList.y + optionList.height) {
                raised.add(control);
            }
        }
        return raised;
    }

    private void blurTextFields() {
        rows.forEach(ConfigRow::blur);
    }

    private String translate(String key) {
        return StatCollector.translateToLocal(key);
    }

    @Override
    public List<FocusTarget> gamepadFocusTargets() {
        List<FocusTarget> targets = new ArrayList<FocusTarget>();
        if (modal.isOpen()) {
            UiButton stay = modal.stayButton();
            UiButton leave = modal.leaveButton();
            targets.add(new FocusTarget("modal:stay", stay.x, stay.y, stay.width, stay.height));
            targets.add(new FocusTarget("modal:leave", leave.x, leave.y, leave.width, leave.height));
            return targets;
        }
        if (gamepadPanel == 0) {
            targets.addAll(categoryAccordion.focusTargets());
        } else if (gamepadPanel == 1) {
            for (int i = 0; i < rows.size(); i++) {
                UiComponent control = rows.get(i).row.getControl();
                if (control == null || !control.visible || control.height <= 0) continue;
                if (control.y < optionList.y || control.y + control.height > optionList.y + optionList.height) continue;
                targets.add(new FocusTarget("opt:" + i, control.x, control.y, control.width, control.height));
            }
        }
        if (gamepadPanel == 2 || targets.isEmpty()) {
            if (resetButton.enabled) {
                targets.add(
                    new FocusTarget("btn:reset", resetButton.x, resetButton.y, resetButton.width, resetButton.height));
            }
            if (applyButton.enabled) {
                targets.add(
                    new FocusTarget("btn:apply", applyButton.x, applyButton.y, applyButton.width, applyButton.height));
            }
            targets
                .add(new FocusTarget("btn:close", closeButton.x, closeButton.y, closeButton.width, closeButton.height));
        }
        return targets;
    }

    @Override
    public boolean gamepadHasSections() {
        return !modal.isOpen();
    }

    @Override
    public boolean gamepadSwitchSection(int direction) {
        if (modal.isOpen()) return false;
        gamepadPanel = (gamepadPanel + (direction >= 0 ? 1 : 2)) % 3;
        return true;
    }

    @Override
    public boolean gamepadScroll(int delta) {
        if (modal.isOpen()) return false;
        if (gamepadPanel == 0) categoryAccordion.mouseScrolled(delta);
        else optionList.mouseScrolled(delta);
        return true;
    }

    @Override
    public boolean gamepadBack() {
        if (modal.isOpen()) {
            modal.close();
            return true;
        }
        UiKeyField waiting = getWaiting();
        if (waiting != null) {
            waiting.stop();
            return true;
        }
        requestClose();
        return true;
    }
}
