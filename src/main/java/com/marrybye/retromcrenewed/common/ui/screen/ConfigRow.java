package com.marrybye.retromcrenewed.common.ui.screen;

import java.util.Locale;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.ui.config.MbConfigEntry;
import com.marrybye.retromcrenewed.common.ui.config.MbKeyEntry;
import com.marrybye.retromcrenewed.common.ui.widget.UiButton;
import com.marrybye.retromcrenewed.common.ui.widget.UiComponent;
import com.marrybye.retromcrenewed.common.ui.widget.UiKeyField;
import com.marrybye.retromcrenewed.common.ui.widget.UiNumberField;
import com.marrybye.retromcrenewed.common.ui.widget.UiOptionRow;
import com.marrybye.retromcrenewed.common.ui.widget.UiTextField;
import com.marrybye.retromcrenewed.common.ui.widget.UiTheme;
import com.marrybye.retromcrenewed.common.ui.widget.UiToggle;

/** One option of the config screen with the control for its kind of value. */
final class ConfigRow {

    final UiOptionRow row;
    private final MbConfigEntry entry;
    /** Shows the value of the option in the control. */
    private Runnable update = () -> {};
    private Runnable blur = () -> {};
    /** Null if the entry is no key. */
    private UiKeyField key;

    ConfigRow(MbConfigEntry entry, Runnable onChange) {
        this.entry = entry;
        this.row = new UiOptionRow("").setTooltip(tooltip(entry));
        switch (entry.kind()) {
            case BOOLEAN -> {
                UiToggle toggle = new UiToggle(entry.booleanValue());
                toggle.setOnChange(value -> {
                    if (entry.booleanValue() != value) entry.toggle();
                    onChange.run();
                });
                this.update = () -> toggle.setValue(entry.booleanValue());
                control(toggle, UiTheme.TOGGLE_WIDTH);
            }
            case INTEGER, DECIMAL -> {
                UiNumberField field = new UiNumberField().setRange(entry.minValue(), entry.maxValue())
                    .setAllowDecimals(entry.allowsDecimals())
                    .setValue(entry.numericValue());
                field.setOnChange(value -> {
                    entry.numericValue(value);
                    onChange.run();
                });
                this.update = () -> { if (!field.isFocused()) field.setValue(entry.numericValue()); };
                this.blur = () -> field.setFocused(false);
                control(field, UiTheme.NUMBER_FIELD_WIDTH);
            }
            case STRING -> {
                UiTextField field = new UiTextField();
                field.setText(entry.textValue());
                field.setOnChange(value -> {
                    entry.textValue(value);
                    onChange.run();
                });
                this.update = () -> { if (!field.isFocused()) field.setText(entry.textValue()); };
                this.blur = () -> field.setFocused(false);
                control(field, UiTheme.STRING_FIELD_WIDTH);
            }
            case ENUM -> {
                UiButton button = new UiButton(entry.valueText());
                button.setOnPress(() -> {
                    entry.toggle();
                    onChange.run();
                });
                this.update = () -> button.setLabel(entry.valueText());
                control(button, UiTheme.CHOICE_WIDTH);
            }
            case KEY -> {
                this.key = new UiKeyField((MbKeyEntry<?>) entry, onChange);
                this.update = this.key::refresh;
                this.blur = this.key::stop;
                control(this.key, UiTheme.CHOICE_WIDTH);
            }
        }
        refresh();
    }

    /** The field that waits for a key, or null. */
    UiKeyField getWaiting() {
        return this.key != null && this.key.isWaiting() ? this.key : null;
    }

    private void control(UiComponent control, int width) {
        this.row.setControl(control)
            .setControlWidth(width);
    }

    void refresh() {
        String label = StatCollector.translateToLocal(this.entry.labelKey());
        this.row.setLabel(
            this.entry.isDirty()
                ? EnumChatFormatting.YELLOW + "* " + EnumChatFormatting.RESET + EnumChatFormatting.ITALIC + label
                : label);
        this.update.run();
    }

    void blur() {
        this.blur.run();
    }

    private static String tooltip(MbConfigEntry entry) {
        String comment = StatCollector.translateToLocal(entry.commentKey());
        if (comment.equals(entry.commentKey())) comment = "";
        if (!entry.isNumeric()) return comment;
        String range = StatCollector.translateToLocalFormatted(
            entry.allowsDecimals() ? "gui.retromcrenewed.range.decimal" : "gui.retromcrenewed.range.integer",
            formatNumber(entry.minValue()),
            formatNumber(entry.maxValue()));
        return comment.isEmpty() ? range : comment + "\n" + range;
    }

    private static String formatNumber(double value) {
        if (value == Math.rint(value)) return String.valueOf((long) value);
        return String.format(Locale.ROOT, "%.2f", value)
            .replaceAll("\\.?0+$", "");
    }
}
