package com.marrybye.retromcrenewed.common.ui.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;

/**
 * Lists every {@link Option} of a config file. The texts are {@code config.retromcrenewed.<module>.<option>}, the same
 * with {@code .tooltip}, and {@code config.retromcrenewed.<module>.category.<category>}.
 */
public final class OptionScreen implements MbConfigScreenProvider {

    private final OptionFile file;
    private final UiIcon icon;
    private Runnable onSave = () -> {};

    public OptionScreen(OptionFile file, UiIcon icon) {
        this.file = file;
        this.icon = icon;
    }

    /** Runs after the options have been changed and written to the file. */
    public OptionScreen onSave(Runnable action) {
        this.onSave = action;
        return this;
    }

    private String key(String name) {
        return "config.retromcrenewed." + this.file.module() + "." + name;
    }

    @Override
    public String getModule() {
        return this.file.module();
    }

    @Override
    public String getTitleKey() {
        return key("title");
    }

    @Override
    public UiIcon getIcon() {
        return this.icon;
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        Map<String, MbConfigCategory> categories = new HashMap<>();
        for (OptionFile.Entry entry : this.file.entries()) {
            String id = entry.option.category();
            add(
                builder,
                categories.computeIfAbsent(id, name -> builder.category(name, key("category." + name))),
                entry);
        }
        List<Object> drawn = redrawValues();
        builder.onSave(() -> {
            this.file.save();
            this.onSave.run();
            List<Object> now = redrawValues();
            if (now.equals(drawn)) return;
            drawn.clear();
            drawn.addAll(now);
            redrawWorld();
        });
    }

    private void add(MbConfigScreenBuilder builder, MbConfigCategory category, OptionFile.Entry entry) {
        String label = key(entry.field.getName());
        String tooltip = label + ".tooltip";
        Option option = entry.option;
        Object value = entry.defaultValue;
        if (value instanceof Boolean bool) {
            builder.bool(category, label, tooltip, () -> (Boolean) entry.get(), entry::set, bool);
        } else if (value instanceof Integer number) {
            builder.integer(
                category,
                label,
                tooltip,
                () -> (Integer) entry.get(),
                entry::set,
                number,
                (int) option.min(),
                (int) option.max());
        } else if (value instanceof Double number) {
            builder.decimal(
                category,
                label,
                tooltip,
                () -> ((Double) entry.get()).floatValue(),
                changed -> entry.set(changed.doubleValue()),
                number.floatValue(),
                (float) option.min(),
                (float) option.max(),
                (float) option.step());
        } else if (value instanceof String[]texts) {
            builder.string(
                category,
                label,
                tooltip,
                () -> join((String[]) entry.get()),
                changed -> entry.set(split(changed)),
                join(texts));
        } else if (value instanceof Enum<?>constant) {
            addEnum(builder, category, label, tooltip, entry, constant);
        } else {
            builder
                .string(category, label, tooltip, () -> (String) entry.get(), entry::set, (String) entry.defaultValue);
        }
    }

    @SuppressWarnings("unchecked")
    private static <E extends Enum<E>> void addEnum(MbConfigScreenBuilder builder, MbConfigCategory category,
        String label, String tooltip, OptionFile.Entry entry, Enum<?> defaultValue) {
        E value = (E) defaultValue;
        E[] constants = value.getDeclaringClass()
            .getEnumConstants();
        builder.enumCycle(category, label, tooltip, () -> (E) entry.get(), entry::set, value, constants);
    }

    private List<Object> redrawValues() {
        List<Object> values = new ArrayList<>();
        for (OptionFile.Entry entry : this.file.entries()) {
            if (!entry.option.redraw()) continue;
            Object value = entry.get();
            values.add(value instanceof String[]texts ? join(texts) : value);
        }
        return values;
    }

    private static void redrawWorld() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.renderGlobal != null) minecraft.renderGlobal.loadRenderers();
    }

    private static String join(String[] texts) {
        return String.join("; ", texts);
    }

    private static String[] split(String text) {
        return Arrays.stream(text.split(";"))
            .map(String::trim)
            .filter(part -> !part.isEmpty())
            .toArray(String[]::new);
    }
}
