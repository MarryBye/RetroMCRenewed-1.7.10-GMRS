package com.marrybye.retromcrenewed.modules.emi.client.config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.marrybye.retromcrenewed.api.emi.shim.client.util.InputUtil;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.common.ui.config.IKeyReader;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;
import com.marrybye.retromcrenewed.modules.emi.client.config.qdcss.QDCSS;
import com.marrybye.retromcrenewed.modules.emi.client.input.EmiBind;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;
import com.marrybye.retromcrenewed.modules.emi.client.search.EmiSearch;

/** Lists the options of EMI in the screen of all our options. They stay in the file and format of EMI. */
public final class EmiOptions implements MbConfigScreenProvider {

    private static final int MOST_PIXELS = 4096;
    private static final int MOST_PAGES = 5;
    private static final int MOST_KEYS = 3;

    private static final IKeyReader<EmiBind.ModifiedKey> KEYS = new IKeyReader<EmiBind.ModifiedKey>() {

        @Override
        public EmiBind.ModifiedKey readKey(int keyCode, int held) {
            return EmiBind.ModifiedKey.of(keyCode, held);
        }

        @Override
        public EmiBind.ModifiedKey readMouse(int button, int held) {
            return new EmiBind.ModifiedKey(InputUtil.Type.MOUSE.createFromCode(button), held);
        }

        @Override
        public EmiBind.ModifiedKey readNothing() {
            return new EmiBind.ModifiedKey(InputUtil.UNKNOWN_KEY, 0);
        }
    };

    /** What is written after all entries have told their values. */
    private final List<Runnable> last = new ArrayList<>();
    private MbConfigScreenBuilder builder;

    @Override
    public String getModule() {
        return "emi";
    }

    @Override
    public String getTitleKey() {
        return "config.retromcrenewed.emi.title";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.CRAFTING_TABLE;
    }

    @Override
    public void build(MbConfigScreenBuilder screen) {
        this.builder = screen;
        this.last.clear();
        QDCSS defaults = QDCSS.load("defaults", EmiConfig.DEFAULT_CONFIG);
        Map<String, MbConfigCategory> categories = new HashMap<>();
        String group = null;
        for (Field field : EmiConfig.class.getFields()) {
            EmiConfig.ConfigValue value = field.getAnnotation(EmiConfig.ConfigValue.class);
            if (value == null) continue;
            String main = value.value()
                .split("\\.")[0];
            MbConfigCategory parent = categories
                .computeIfAbsent(main, id -> screen.category(id, "config.emi.group." + id));
            EmiConfig.ConfigGroup start = field.getAnnotation(EmiConfig.ConfigGroup.class);
            if (start != null) group = start.value();
            MbConfigCategory category = group == null ? parent
                : categories.computeIfAbsent(
                    group,
                    id -> screen.category(parent, id, "config.emi.group." + id.replace('-', '_')));
            if (field.getAnnotation(EmiConfig.ConfigDisabled.class) == null) try {
                this.add(category, field, value.value(), defaults);
            } catch (IllegalAccessException e) {
                EmiLog.error("An option of EMI cannot be shown", e);
            }
            if (field.getAnnotation(EmiConfig.ConfigGroupEnd.class) != null) group = null;
        }
        this.addPresets(categories.get("general"));
        screen.onSave(() -> {
            this.last.forEach(Runnable::run);
            EmiConfig.writeConfig();
            EmiSearch.update();
        });
    }

    private void addPresets(MbConfigCategory category) {
        String[] chosen = { "" };
        List<String> presets = new ArrayList<>(Collections.singletonList(""));
        presets.addAll(ConfigPresets.getIds());
        this.builder.choice(
            category,
            "screen.emi.presets",
            "",
            () -> "",
            preset -> chosen[0] = preset,
            "",
            presets,
            preset -> preset.isEmpty() ? "-" : RetroEMI.translate("config.emi." + preset.replace('-', '_')));
        this.last.add(() -> ConfigPresets.run(chosen[0]));
        boolean[] isGlobal = { EmiConfig.useGlobalConfig };
        this.builder.bool(
            category,
            "config.emi.global",
            "tooltip.emi.config.global",
            () -> EmiConfig.useGlobalConfig,
            value -> isGlobal[0] = value,
            false);
        this.last.add(() -> { if (isGlobal[0] != EmiConfig.useGlobalConfig) EmiConfig.setGlobalState(isGlobal[0]); });
    }

    /** The panels at the four sides have the same texts. */
    private static String getTooltip(String id) {
        return "config.emi.tooltip." + id.replace('-', '_')
            .replaceAll("ui\\.(left|right|top|bottom)_", "ui.");
    }

    private static void set(Field field, Object value) {
        try {
            field.set(null, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object get(Field field) {
        try {
            return field.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private void add(MbConfigCategory category, Field field, String id, QDCSS defaults) throws IllegalAccessException {
        String label = "config.emi." + id.replace('-', '_');
        String tooltip = getTooltip(id);
        Object value = field.get(null);
        String original = defaults.get(id)
            .orElse("");
        if (value instanceof Boolean) this.builder.bool(
            category,
            label,
            tooltip,
            () -> (Boolean) get(field),
            changed -> set(field, changed),
            Boolean.parseBoolean(original));
        else if (value instanceof Integer) this.builder.integer(
            category,
            label,
            tooltip,
            () -> (Integer) get(field),
            changed -> set(field, changed),
            Integer.parseInt(original),
            0,
            MOST_PIXELS);
        else if (value instanceof EmiBind bind) this.addKeys(category, tooltip, bind);
        else if (value instanceof ScreenAlign align) this.addAlign(category, label, tooltip, align, original);
        else if (value instanceof IntGroup group) this.addNumbers(category, label, tooltip, group, original);
        else if (value instanceof SidebarPages pages) this.addPages(category, label, tooltip, pages, original);
        else if (value instanceof SidebarSubpanels panels)
            this.addSubpanels(category, label, tooltip, panels, original);
        else if (value instanceof ConfigEnum) {
            @SuppressWarnings("unchecked")
            Predicate<ConfigEnum> filter = (Predicate<ConfigEnum>) EmiConfig.FILTERS.getOrDefault(id, all -> true);
            List<ConfigEnum> values = Arrays.stream(
                (ConfigEnum[]) field.getType()
                    .getEnumConstants())
                .filter(filter)
                .collect(Collectors.toList());
            this.addChoice(
                category,
                label,
                tooltip,
                (ConfigEnum) value,
                values,
                find(values, original),
                changed -> set(field, changed));
        }
    }

    private static <T extends ConfigEnum> T find(List<T> values, String name) {
        for (T value : values) if (value.getName()
            .equals(name.trim())) return value;
        return values.get(0);
    }

    private <T extends ConfigEnum> void addChoice(MbConfigCategory category, String label, String tooltip, T value,
        List<T> values, T original, java.util.function.Consumer<T> setter) {
        this.builder.choice(
            category,
            label,
            tooltip,
            () -> value,
            setter,
            original,
            values,
            choice -> choice.getText()
                .getString());
    }

    /** The name of the option and of a part of it. */
    private static String join(String label, String part) {
        return RetroEMI.translate(label) + ": " + part;
    }

    private void addKeys(MbConfigCategory category, String tooltip, EmiBind bind) {
        List<EmiBind.ModifiedKey> keys = bind.boundKeys.stream()
            .filter(key -> !key.isUnbound())
            .collect(Collectors.toCollection(ArrayList::new));
        int count = Math.min(MOST_KEYS, keys.size() + 1);
        while (keys.size() < count) keys.add(KEYS.readNothing());
        for (int i = 0; i < count; i++) {
            int index = i;
            this.builder.key(
                category,
                i == 0 ? bind.translationKey : "config.emi.another_key",
                tooltip,
                () -> keys.get(index),
                key -> keys.set(index, key),
                i < bind.defaultKeys.size() ? bind.defaultKeys.get(i) : KEYS.readNothing(),
                KEYS,
                key -> key.isUnbound() ? "-"
                    : key.getKeyText(Formatting.WHITE)
                        .getString());
        }
        this.last.add(() -> bind.setBinds(keys.toArray(new EmiBind.ModifiedKey[0])));
    }

    private void addAlign(MbConfigCategory category, String label, String tooltip, ScreenAlign align, String original) {
        String[] parts = (original + ",").split(",", -1);
        List<ScreenAlign.Horizontal> across = Arrays.asList(ScreenAlign.Horizontal.values());
        List<ScreenAlign.Vertical> along = Arrays.asList(ScreenAlign.Vertical.values());
        this.addChoice(
            category,
            label,
            tooltip,
            align.horizontal,
            across,
            find(across, parts[0]),
            value -> align.horizontal = value);
        this.addChoice(
            category,
            label,
            tooltip,
            align.vertical,
            along,
            find(along, parts[1]),
            value -> align.vertical = value);
    }

    private void addNumbers(MbConfigCategory category, String label, String tooltip, IntGroup group, String original) {
        String[] parts = original.split(",");
        for (int i = 0; i < group.size; i++) {
            int index = i;
            this.builder.integer(
                category,
                join(
                    label,
                    group.getValueTranslation(i)
                        .getString()),
                tooltip,
                () -> group.values.get(index),
                value -> group.values.set(index, value),
                i < parts.length ? Integer.parseInt(parts[i].trim()) : 0,
                0,
                MOST_PIXELS);
        }
    }

    private void addPages(MbConfigCategory category, String label, String tooltip, SidebarPages pages,
        String original) {
        List<SidebarType> types = pages.pages.stream()
            .map(page -> page.type)
            .collect(Collectors.toList());
        this.addTypes(category, label, tooltip, types, original.split(","), (index, type) -> {});
        this.last.add(() -> {
            pages.pages.clear();
            for (SidebarType type : types) pages.pages.add(new SidebarPages.SidebarPage(type));
            pages.unique();
        });
    }

    private void addSubpanels(MbConfigCategory category, String label, String tooltip, SidebarSubpanels panels,
        String original) {
        List<SidebarType> types = new ArrayList<>();
        List<Integer> rows = new ArrayList<>();
        for (SidebarSubpanels.Subpanel panel : panels.subpanels) {
            types.add(panel.type);
            rows.add(panel.rows);
        }
        this.addTypes(category, label, tooltip, types, original.split(","), (index, name) -> {
            if (rows.size() <= index) rows.add(1);
            this.builder.integer(
                category,
                join(name, RetroEMI.translate("emi.sidebar.size.rows")),
                tooltip,
                () -> rows.get(index),
                value -> rows.set(index, value),
                1,
                1,
                100);
        });
        this.last.add(() -> {
            panels.subpanels.clear();
            for (int i = 0; i < types.size(); i++)
                panels.subpanels.add(new SidebarSubpanels.Subpanel(types.get(i), rows.get(i)));
            panels.unique();
        });
    }

    /** One more than there are, so that there is always a place for the next one. */
    private void addTypes(MbConfigCategory category, String label, String tooltip, List<SidebarType> types,
        String[] original, BiConsumer<Integer, String> more) {
        List<SidebarType> all = Arrays.asList(SidebarType.values());
        int count = Math.min(MOST_PAGES, types.size() + 1);
        while (types.size() < count) types.add(SidebarType.NONE);
        for (int i = 0; i < count; i++) {
            int index = i;
            String name = join(label, String.valueOf(i + 1));
            this.addChoice(
                category,
                name,
                tooltip,
                types.get(i),
                all,
                i < original.length ? SidebarType.fromName(
                    original[i].trim()
                        .split(" ")[0])
                    : SidebarType.NONE,
                type -> types.set(index, type));
            more.accept(i, name);
        }
    }
}
