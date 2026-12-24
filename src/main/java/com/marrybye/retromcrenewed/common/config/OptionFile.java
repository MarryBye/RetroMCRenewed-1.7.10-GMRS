package com.marrybye.retromcrenewed.common.config;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import com.marrybye.retromcrenewed.common.registry.LegacyNames;

/** The config file of a module whose options are the {@link Option} fields of one class. */
public final class OptionFile {

    /** One option with the default it had before the file was read. */
    public static final class Entry {

        public final Field field;
        public final Option option;
        public final Object defaultValue;

        private Entry(Field field, Option option) {
            this.field = field;
            this.option = option;
            this.defaultValue = get();
        }

        public Object get() {
            try {
                return this.field.get(null);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(this.field + " has to be public", e);
            }
        }

        public void set(Object value) {
            try {
                this.field.set(null, value);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(this.field + " has to be public", e);
            }
        }
    }

    private final String module;
    private final Class<?> owner;
    private String legacyModId;
    private List<Entry> entries;
    private Configuration configuration;

    public OptionFile(String module, Class<?> owner) {
        this.module = module;
        this.owner = owner;
    }

    /** The options start with the values of the file of this mod, which was merged into the module. */
    public OptionFile legacy(String modId) {
        this.legacyModId = modId;
        return this;
    }

    public String module() {
        return this.module;
    }

    /** In the order of the fields. The defaults are taken here, so {@link #load} has to run before any change. */
    public List<Entry> entries() {
        if (this.entries == null) {
            List<Entry> found = new ArrayList<>();
            for (Field field : this.owner.getFields()) {
                Option option = field.getAnnotation(Option.class);
                if (option != null) found.add(new Entry(field, option));
            }
            this.entries = Collections.unmodifiableList(found);
        }
        return this.entries;
    }

    public void load(File configDirectory) {
        entries();
        File file = ConfigFiles.file(configDirectory, this.module);
        File legacy = this.legacyModId == null ? null : ConfigFiles.legacyFile(configDirectory, this.legacyModId);
        if (!file.exists() && legacy != null && legacy.isFile()) readLegacy(new Configuration(legacy));
        this.configuration = new Configuration(file);
        for (Entry entry : this.entries) read(entry, property(entry));
        if (this.configuration.hasChanged()) this.configuration.save();
    }

    public void save() {
        if (this.configuration == null) return;
        for (Entry entry : this.entries) write(entry, property(entry));
        if (this.configuration.hasChanged()) this.configuration.save();
    }

    private void readLegacy(Configuration old) {
        for (Entry entry : this.entries) {
            String[] path = entry.option.legacy()
                .isEmpty() ? new String[] { entry.option.category(), entry.field.getName() }
                    : entry.option.legacy()
                        .split("\\.");
            if (old.hasCategory(path[0]) && old.getCategory(path[0])
                .containsKey(path[1])) {
                read(
                    entry,
                    old.getCategory(path[0])
                        .get(path[1]));
            }
        }
    }

    /** A property that is not in the file yet gets the current value. */
    private Property property(Entry entry) {
        String category = entry.option.category();
        String name = entry.field.getName();
        boolean known = this.configuration.hasCategory(category) && this.configuration.getCategory(category)
            .containsKey(name);
        Object value = entry.defaultValue;
        Property property;
        if (value instanceof Boolean bool) {
            property = this.configuration.get(category, name, bool);
        } else if (value instanceof Integer number) {
            property = this.configuration.get(category, name, number);
        } else if (value instanceof Double number) {
            property = this.configuration.get(category, name, number);
        } else if (value instanceof String[]texts) {
            property = this.configuration.get(category, name, texts);
        } else if (value instanceof Enum<?>constant) {
            property = this.configuration.get(category, name, constant.name());
        } else if (value instanceof String text) {
            property = this.configuration.get(category, name, text);
        } else {
            throw new IllegalStateException("Unsupported type of option " + entry.field);
        }
        property.comment = comment(entry);
        if (!known) write(entry, property);
        return property;
    }

    private static String comment(Entry entry) {
        Object value = entry.defaultValue;
        StringBuilder text = new StringBuilder(entry.option.comment()).append(" [");
        if (value instanceof Integer) {
            text.append("range: ")
                .append((int) entry.option.min())
                .append(" ~ ")
                .append((int) entry.option.max())
                .append(", ");
        } else if (value instanceof Double) {
            text.append("range: ")
                .append(entry.option.min())
                .append(" ~ ")
                .append(entry.option.max())
                .append(", ");
        }
        if (value instanceof Enum<?>constant) {
            text.append("values: ");
            for (Object other : constant.getDeclaringClass()
                .getEnumConstants()) {
                text.append(((Enum<?>) other).name())
                    .append(", ");
            }
            value = constant.name();
        }
        return text.append("default: ")
            .append(value instanceof String[]texts ? String.join(", ", texts) : value)
            .append(']')
            .toString();
    }

    private static void read(Entry entry, Property property) {
        Object value = entry.defaultValue;
        if (value instanceof Boolean bool) {
            entry.set(property.getBoolean(bool));
        } else if (value instanceof Integer number) {
            entry.set((int) clamp(entry, property.getInt(number)));
        } else if (value instanceof Double number) {
            entry.set(clamp(entry, property.getDouble(number)));
        } else if (value instanceof String[]) {
            entry.set(
                Arrays.stream(property.getStringList())
                    .map(LegacyNames::rewrite)
                    .toArray(String[]::new));
        } else if (value instanceof Enum<?>constant) {
            entry.set(constant(constant, property.getString()));
        } else {
            entry.set(property.getString());
        }
    }

    private static void write(Entry entry, Property property) {
        Object value = entry.get();
        if (value instanceof Boolean bool) {
            property.set(bool);
        } else if (value instanceof Integer number) {
            property.set(number);
        } else if (value instanceof Double number) {
            property.set(number);
        } else if (value instanceof String[]texts) {
            property.set(texts);
        } else if (value instanceof Enum<?>constant) {
            property.set(constant.name());
        } else {
            property.set((String) value);
        }
    }

    private static double clamp(Entry entry, double value) {
        return Math.max(entry.option.min(), Math.min(entry.option.max(), value));
    }

    private static Object constant(Enum<?> defaultValue, String name) {
        String wanted = name.trim()
            .toUpperCase(Locale.ROOT);
        for (Object constant : defaultValue.getDeclaringClass()
            .getEnumConstants()) {
            if (((Enum<?>) constant).name()
                .equals(wanted)) return constant;
        }
        return defaultValue;
    }
}
