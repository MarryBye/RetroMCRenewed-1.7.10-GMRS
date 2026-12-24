package com.marrybye.retromcrenewed.common.ui.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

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
    private Runnable saveAction = new Runnable() {

        @Override
        public void run() {}
    };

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

    /** Adds the options of another builder below one category, which is left out where it would hold only one. */
    void include(MbConfigScreenBuilder module, UiIcon icon) {
        MbConfigCategory category = new MbConfigCategory(module.modId, module.titleKey, icon);
        for (MbConfigCategory child : module.categories) {
            if (module.categories.size() > 1) {
                category.addChild(child);
                continue;
            }
            child.entries()
                .forEach(category::add);
            child.children()
                .forEach(category::addChild);
        }
        categories.add(category);
        included.add(module);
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

    public MbConfigScreenBuilder onSave(Runnable action) {
        this.saveAction = action == null ? new Runnable() {

            @Override
            public void run() {}
        } : action;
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
        for (MbConfigCategory category : categories) {
            apply(category);
        }
        saveAction.run();
    }

    private void apply(MbConfigCategory category) {
        for (MbConfigEntry entry : category.entries()) {
            entry.apply();
        }
        for (MbConfigCategory child : category.children()) {
            apply(child);
        }
    }

    /** Discard staged values. */
    public void revertAll() {
        for (MbConfigCategory category : categories) {
            revert(category);
        }
    }

    private void revert(MbConfigCategory category) {
        for (MbConfigEntry entry : category.entries()) {
            entry.revert();
        }
        for (MbConfigCategory child : category.children()) {
            revert(child);
        }
    }

    /** Stage the default value for every entry. Does not write the config. */
    public void resetAll() {
        for (MbConfigCategory category : categories) {
            reset(category);
        }
    }

    private void reset(MbConfigCategory category) {
        for (MbConfigEntry entry : category.entries()) {
            entry.resetToDefault();
        }
        for (MbConfigCategory child : category.children()) {
            reset(child);
        }
    }

    public boolean hasChanges() {
        return changedCount() > 0;
    }

    public int changedCount() {
        int count = 0;
        for (MbConfigCategory category : categories) {
            count += changedCount(category);
        }
        return count;
    }

    private int changedCount(MbConfigCategory category) {
        int count = 0;
        for (MbConfigEntry entry : category.entries()) {
            if (entry.isDirty()) {
                count++;
            }
        }
        for (MbConfigCategory child : category.children()) {
            count += changedCount(child);
        }
        return count;
    }
}
