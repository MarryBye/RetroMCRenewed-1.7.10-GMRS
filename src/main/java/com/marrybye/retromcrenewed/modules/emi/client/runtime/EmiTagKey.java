package com.marrybye.retromcrenewed.modules.emi.client.runtime;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.util.RegistryNamespaced;
import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Maps;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.TagKey;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;

import cpw.mods.fml.common.registry.FMLControlledNamespacedRegistry;

public class EmiTagKey<T> {

    public static final Map<TagKey<?>, EmiTagKey<?>> CACHE = Maps.newHashMap();
    private final TagKey<T> raw;
    private List<T> cached;

    private EmiTagKey(TagKey<T> raw) {
        this.raw = raw;
        recalculate();
    }

    public void recalculate() {
        cached = stream().collect(Collectors.toList());
    }

    public TagKey<T> raw() {
        return raw;
    }

    public boolean isOf(RegistryNamespaced registry) {
        return raw.isOf(registry);
    }

    public ResourceLocation id() {
        return raw.id();
    }

    public TagKey.Type registry() {
        return raw.getType();
    }

    public Stream<T> stream() {
        return raw.getAll()
            .stream();
    }

    public List<T> getList() {
        return cached;
    }

    public Set<T> getSet() {
        return stream().collect(Collectors.toSet());
    }

    public Text getTagName() {
        String s = getTagTranslationKey();
        if (s == null) {
            return EmiPort.literal("#" + this.id());
        } else {
            return EmiPort.translatable(s);
        }
    }

    public boolean hasTranslation() {
        return getTagTranslationKey() != null;
    }

    private String getTagTranslationKey() {
        ResourceLocation registry = raw.registry();
        if (registry.getResourceDomain()
            .equals("minecraft")) {
            String s = translatePrefix(
                "tag." + registry.getResourcePath()
                    .replace("/", ".") + ".",
                this.id());
            if (s != null) {
                return s;
            }
        } else {
            String s = translatePrefix(
                "tag." + registry.getResourceDomain()
                    + "."
                    + registry.getResourcePath()
                        .replace("/", ".")
                    + ".",
                this.id());
            if (s != null) {
                return s;
            }
        }
        return translatePrefix("tag.", this.id());
    }

    private static String translatePrefix(String prefix, ResourceLocation id) {
        String s = EmiUtil.translateId(prefix, id);
        if (RetroEMI.hasTranslation(s)) {
            return s;
        }
        if (id.getResourceDomain()
            .equals("forge")) {
            s = EmiUtil.translateId(prefix, EmiPort.id("c", id.getResourcePath()));
            if (RetroEMI.hasTranslation(s)) {
                return s;
            }
        }
        return null;
    }

    @Override
    public int hashCode() {
        return raw().hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof EmiTagKey other && raw().equals(other.raw());
    }

    @SuppressWarnings("unchecked")
    public static <T> EmiTagKey<T> of(TagKey<T> raw) {
        return (EmiTagKey<T>) CACHE.computeIfAbsent(raw, EmiTagKey::new);
    }

    public static <T> EmiTagKey<T> of(TagKey.Type registry, ResourceLocation id) {
        return of(TagKey.of(registry, id));
    }

    public static <T> Stream<EmiTagKey<T>> fromRegistry(Class<T> type, FMLControlledNamespacedRegistry<T> registry) {
        return registry.getKeys()
            .stream()
            .map(key -> of(TagKey.of(type, EmiPort.id(registry.getNameForObject(key)))));
    }

    public static void reload() {
        for (EmiTagKey<?> key : CACHE.values()) {
            key.recalculate();
        }
    }

    public List<T> getAll() {
        return raw.getAll();
    }
}
