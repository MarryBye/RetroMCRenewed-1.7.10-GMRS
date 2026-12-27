package com.marrybye.retromcrenewed.common.ui.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;

/**
 * A configuration category with options of its own, categories below it, or both. Selecting it shows everything that
 * is below it.
 */
public final class MbConfigCategory {

    private final String id;
    private final String labelKey;
    private final UiIcon icon;
    private final List<MbConfigEntry> entries = new ArrayList<MbConfigEntry>();
    private final List<MbConfigCategory> children = new ArrayList<MbConfigCategory>();

    MbConfigCategory(String id, String labelKey, UiIcon icon) {
        this.id = id;
        this.labelKey = labelKey;
        this.icon = icon;
    }

    public String id() {
        return id;
    }

    public String labelKey() {
        return labelKey;
    }

    public UiIcon icon() {
        return icon;
    }

    public List<MbConfigEntry> entries() {
        return Collections.unmodifiableList(entries);
    }

    /** Its own ones, then those of the categories below it. */
    public Stream<MbConfigEntry> allEntries() {
        return Stream.concat(
            entries.stream(),
            children.stream()
                .flatMap(MbConfigCategory::allEntries));
    }

    public List<MbConfigCategory> children() {
        return Collections.unmodifiableList(children);
    }

    public boolean hasChildren() {
        return !children.isEmpty();
    }

    void add(MbConfigEntry entry) {
        entries.add(entry);
    }

    void addChild(MbConfigCategory child) {
        children.add(child);
    }

    /** Takes what the only category below this one has, so that there is no level with a single choice. */
    void skipOnlyChild() {
        if (children.size() != 1 || !entries.isEmpty()) return;
        MbConfigCategory child = children.remove(0);
        entries.addAll(child.entries);
        children.addAll(child.children);
    }
}
