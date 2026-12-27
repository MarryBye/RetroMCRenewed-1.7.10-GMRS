package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Reflection handle to Thaumcraft 4's API, looked up once. */
final class AspectApi {

    private final Method getAspect;
    private final Method getTag;
    private final Constructor<?> newAspectList;
    private final Method addAspect;
    private final Method getAspects;
    private final Method getAmount;
    private final Method registerItemTag;
    private final Method registerOreTag;
    private final Method registerEntityTag;
    private final Method getObjectAspects;
    private final Object emptyEntityTagsNbt;
    private final Method exists;

    AspectApi() throws ReflectiveOperationException {
        Class<?> aspectClass = Class.forName("thaumcraft.api.aspects.Aspect");
        Class<?> listClass = Class.forName("thaumcraft.api.aspects.AspectList");
        Class<?> apiClass = Class.forName("thaumcraft.api.ThaumcraftApi");
        Class<?> entityNbtClass = Class.forName("thaumcraft.api.ThaumcraftApi$EntityTagsNBT");
        Class<?> entityNbtArrayClass = Array.newInstance(entityNbtClass, 0)
            .getClass();

        this.getAspect = aspectClass.getMethod("getAspect", String.class);
        this.getTag = aspectClass.getMethod("getTag");
        this.newAspectList = listClass.getConstructor();
        this.addAspect = listClass.getMethod("add", aspectClass, int.class);
        this.getAspects = listClass.getMethod("getAspects");
        this.getAmount = listClass.getMethod("getAmount", aspectClass);
        this.registerItemTag = apiClass.getMethod("registerObjectTag", ItemStack.class, listClass);
        this.registerOreTag = apiClass.getMethod("registerObjectTag", String.class, listClass);
        this.registerEntityTag = apiClass.getMethod("registerEntityTag", String.class, listClass, entityNbtArrayClass);
        this.getObjectAspects = findGetObjectTags();
        this.exists = apiClass.getMethod("exists", Item.class, int.class);
        this.emptyEntityTagsNbt = Array.newInstance(entityNbtClass, 0);
    }

    private static Method findGetObjectTags() {
        try {
            return Class.forName("thaumcraft.common.lib.crafting.ThaumcraftCraftingManager")
                .getMethod("getObjectTags", ItemStack.class);
        } catch (Throwable ignored) {}
        try {
            return Class.forName("thaumcraft.api.ThaumcraftApiHelper")
                .getMethod("getObjectAspects", ItemStack.class);
        } catch (Throwable ignored) {}
        return null;
    }

    private Object toList(Map<String, Integer> aspects) throws ReflectiveOperationException {
        Object list = this.newAspectList.newInstance();
        int count = 0;
        for (Map.Entry<String, Integer> entry : aspects.entrySet()) {
            if (entry.getValue() <= 0) continue;
            Object aspect = this.getAspect.invoke(null, entry.getKey());
            if (aspect != null) {
                this.addAspect.invoke(list, aspect, entry.getValue());
                count++;
            }
        }
        return count == 0 ? null : list;
    }

    /**
     * Whether something is registered already. Asking for the aspects themselves makes Thaumcraft calculate and keep
     * them.
     */
    boolean isKnown(Item item, int damage) {
        try {
            return (Boolean) this.exists.invoke(null, item, damage);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    Map<String, Integer> getAspects(ItemStack stack) {
        if (this.getObjectAspects == null || stack == null || stack.getItem() == null) return Collections.emptyMap();
        try {
            Object list = this.getObjectAspects.invoke(null, stack);
            if (list == null) return Collections.emptyMap();
            Object[] aspects = (Object[]) this.getAspects.invoke(list);
            if (aspects == null || aspects.length == 0) return Collections.emptyMap();
            Map<String, Integer> out = new LinkedHashMap<>();
            for (Object aspect : aspects) {
                if (aspect == null) continue;
                int amount = (Integer) this.getAmount.invoke(list, aspect);
                if (amount > 0) out.put((String) this.getTag.invoke(aspect), amount);
            }
            return out;
        } catch (Throwable e) {
            return Collections.emptyMap();
        }
    }

    void registerOre(String ore, Map<String, Integer> aspects) {
        try {
            Object list = toList(aspects);
            if (list != null) this.registerOreTag.invoke(null, ore, list);
        } catch (Throwable ignored) {}
    }

    boolean registerItem(ItemStack stack, Map<String, Integer> aspects) {
        if (stack == null || stack.getItem() == null || aspects == null || aspects.isEmpty()) return false;
        try {
            Object list = toList(aspects);
            if (list != null) {
                this.registerItemTag.invoke(null, stack, list);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    boolean registerEntity(String name, Map<String, Integer> aspects) {
        if (aspects == null || aspects.isEmpty()) return false;
        try {
            Object list = toList(aspects);
            if (list != null) {
                this.registerEntityTag.invoke(null, name, list, this.emptyEntityTagsNbt);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }
}
