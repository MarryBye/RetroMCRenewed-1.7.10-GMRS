package com.marrybye.retromcrenewed.common.ui.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;

/**
 * Collects the categories and options a module wants to expose. The module owns all
 * values through suppliers and consumers; the screen stages changes and applies
 * them only when the player presses Apply.
 */
public final class MbConfigScreenBuilder {

    private final String modId;
    private final String titleKey;
    private final List<MbConfigCategory> categories = new ArrayList<MbConfigCategory>();
    private final List<MbConfigScreenBuilder> included = new ArrayList<MbConfigScreenBuilder>();
    private final Map<OptionGroup, MbConfigCategory> groups = new EnumMap<OptionGroup, MbConfigCategory>(
        OptionGroup.class);
    private Runnable saveAction = () -> {};

    public MbConfigScreenBuilder(String modId, String titleKey) {
        this.modId = modId;
        this.titleKey = titleKey;
    }

    public String modId() {
        return modId;
    }

    public String titleKey() {
        return titleKey;
    }

    public List<MbConfigCategory> categories() {
        return Collections.unmodifiableList(categories);
    }

    public MbConfigCategory category(String id, String labelKey) {
        return category(id, labelKey, null);
    }

    public MbConfigCategory category(String id, String labelKey, UiIcon icon) {
        MbConfigCategory category = new MbConfigCategory(modId + "." + id, labelKey, icon);
        categories.add(category);
        return category;
    }

    public MbConfigCategory category(MbConfigCategory parent, String id, String labelKey) {
        return category(parent, id, labelKey, null);
    }

    public MbConfigCategory category(MbConfigCategory parent, String id, String labelKey, UiIcon icon) {
        MbConfigCategory category = new MbConfigCategory(modId + "." + id, labelKey, icon);
        if (parent != null) {
            parent.addChild(category);
        } else {
            categories.add(category);
        }
        return category;
    }

    /**
     * Adds the options of a module to a group. Its ids go to a group of their own, and a category is left out where it
     * would be the only one.
     */
    void include(OptionGroup group, MbConfigScreenBuilder module, UiIcon icon) {
        List<MbConfigCategory> parts = new ArrayList<MbConfigCategory>(module.categories);
        for (MbConfigCategory part : module.categories) {
            if (!part.id()
                .equals(module.modId + ".ids")) continue;
            parts.remove(part);
            addModule(OptionGroup.IDS, part.id(), module, Collections.singletonList(part), icon);
        }
        if (!parts.isEmpty()) addModule(group, module.modId, module, parts, icon);
        included.add(module);
    }

    /** After all modules have been included. */
    MbConfigScreenBuilder skipSingleModules() {
        categories.forEach(MbConfigCategory::skipOnlyChild);
        return this;
    }

    private void addModule(OptionGroup group, String id, MbConfigScreenBuilder module, List<MbConfigCategory> parts,
        UiIcon icon) {
        MbConfigCategory category = new MbConfigCategory(id, module.titleKey, icon);
        parts.forEach(category::addChild);
        category.skipOnlyChild();
        groups.computeIfAbsent(group, key -> new MbConfigCategory(key.id(), key.labelKey(), key.icon))
            .addChild(category);
        categories.clear();
        categories.addAll(groups.values());
    }

    public MbBoolEntry bool(MbConfigCategory category, String labelKey, String commentKey, Supplier<Boolean> getter,
        Consumer<Boolean> setter, boolean defaultValue) {
        MbBoolEntry entry = new MbBoolEntry(labelKey, commentKey, getter, setter, defaultValue);
        category.add(entry);
        return entry;
    }

    public MbIntEntry integer(MbConfigCategory category, String labelKey, String commentKey, Supplier<Integer> getter,
        Consumer<Integer> setter, int defaultValue, int min, int max) {
        return integer(category, labelKey, commentKey, getter, setter, defaultValue, min, max, 1);
    }

    public MbIntEntry integer(MbConfigCategory category, String labelKey, String commentKey, Supplier<Integer> getter,
        Consumer<Integer> setter, int defaultValue, int min, int max, int step) {
        MbIntEntry entry = new MbIntEntry(labelKey, commentKey, getter, setter, defaultValue, min, max, step);
        category.add(entry);
        return entry;
    }

    public MbDecimalEntry decimal(MbConfigCategory category, String labelKey, String commentKey, Supplier<Float> getter,
        Consumer<Float> setter, float defaultValue, float min, float max) {
        return decimal(category, labelKey, commentKey, getter, setter, defaultValue, min, max, 0.01F);
    }

    public MbDecimalEntry decimal(MbConfigCategory category, String labelKey, String commentKey, Supplier<Float> getter,
        Consumer<Float> setter, float defaultValue, float min, float max, float step) {
        MbDecimalEntry entry = new MbDecimalEntry(labelKey, commentKey, getter, setter, defaultValue, min, max, step);
        category.add(entry);
        return entry;
    }

    public MbStringEntry string(MbConfigCategory category, String labelKey, String commentKey, Supplier<String> getter,
        Consumer<String> setter, String defaultValue) {
        MbStringEntry entry = new MbStringEntry(labelKey, commentKey, getter, setter, defaultValue);
        category.add(entry);
        return entry;
    }

    public <E extends Enum<E>> MbEnumEntry<E> enumCycle(MbConfigCategory category, String labelKey, String commentKey,
        Supplier<E> getter, Consumer<E> setter, E defaultValue, E[] values) {
        MbEnumEntry<E> entry = new MbEnumEntry<E>(labelKey, commentKey, getter, setter, defaultValue, values);
        category.add(entry);
        return entry;
    }

    /** For things that are no enum, or have names of their own. */
    public <T> MbChoiceEntry<T> choice(MbConfigCategory category, String labelKey, String commentKey,
        Supplier<T> getter, Consumer<T> setter, T defaultValue, List<T> values, Function<T, String> label) {
        MbChoiceEntry<T> entry = new MbChoiceEntry<T>(
            labelKey,
            commentKey,
            getter,
            setter,
            defaultValue,
            values,
            label);
        category.add(entry);
        return entry;
    }

    public <T> MbKeyEntry<T> key(MbConfigCategory category, String labelKey, String commentKey, Supplier<T> getter,
        Consumer<T> setter, T defaultValue, IKeyReader<T> reader, Function<T, String> label) {
        MbKeyEntry<T> entry = new MbKeyEntry<T>(labelKey, commentKey, getter, setter, defaultValue, reader, label);
        category.add(entry);
        return entry;
    }

    public MbConfigScreenBuilder onSave(Runnable action) {
        this.saveAction = action == null ? () -> {} : action;
        return this;
    }

    /** Write every staged value and persist each config once. Included modules without a change are left alone. */
    public void apply() {
        if (!included.isEmpty()) {
            for (MbConfigScreenBuilder module : included) {
                if (module.hasChanges()) module.apply();
            }
            return;
        }
        entries().forEach(MbConfigEntry::apply);
        saveAction.run();
    }

    /** Discard staged values. */
    public void revertAll() {
        entries().forEach(MbConfigEntry::revert);
    }

    /** Stage the default value for every entry. Does not write the config. */
    public void resetAll() {
        entries().forEach(MbConfigEntry::resetToDefault);
    }

    public boolean hasChanges() {
        return entries().anyMatch(MbConfigEntry::isDirty);
    }

    public int changedCount() {
        return (int) entries().filter(MbConfigEntry::isDirty)
            .count();
    }

    private Stream<MbConfigEntry> entries() {
        return categories.stream()
            .flatMap(MbConfigCategory::allEntries);
    }
}
