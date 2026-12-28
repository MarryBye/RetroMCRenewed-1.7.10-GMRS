package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.Fluid;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.marrybye.retromcrenewed.api.emi.shim.item.ItemStacks;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.ItemKey;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.TagKey;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.config.IndexSource;
import com.marrybye.retromcrenewed.modules.emi.client.data.EmiAlias;
import com.marrybye.retromcrenewed.modules.emi.client.data.EmiData;
import com.marrybye.retromcrenewed.modules.emi.client.data.IndexStackData;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiHidden;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;
import com.marrybye.retromcrenewed.modules.emi.client.util.StackMap;

public class EmiStackList {

    private static final TagKey<ItemKey> ITEM_HIDDEN = TagKey.of(ItemKey.class, EmiTags.HIDDEN_FROM_RECIPE_VIEWERS);
    private static final TagKey<Block> BLOCK_HIDDEN = TagKey.of(Block.class, EmiTags.HIDDEN_FROM_RECIPE_VIEWERS);
    private static final TagKey<Fluid> FLUID_HIDDEN = TagKey.of(Fluid.class, EmiTags.HIDDEN_FROM_RECIPE_VIEWERS);
    public static List<EmiAlias.Baked> registryAliases = Lists.newArrayList();
    public static List<Predicate<EmiStack>> invalidators = Lists.newArrayList();
    public static List<EmiStack> stacks = Collections.emptyList();
    public static List<EmiStack> filteredStacks = Collections.emptyList();
    private static Map<EmiStack, Integer> strictIndices = new StackMap<>(new StrictHashStrategy());
    private static Map<Object, Integer> keyIndices = new HashMap<>();

    public static void clear() {
        invalidators.clear();
        registryAliases.clear();
        stacks = Collections.emptyList();
        strictIndices.clear();
        keyIndices.clear();
    }

    public static void reload() {
        List<IndexGroup> groups = Lists.newArrayList();
        Map<String, IndexGroup> namespaceGroups = new LinkedHashMap<>();
        IndexGroup creative = new IndexGroup();
        Map<String, Integer> creativeCounts = new HashMap<>();
        for (Item item : (Iterable<Item>) EmiPort.getItemRegistry()) {
            String itemName = "null";
            try {
                itemName = item.toString();
                EmiStack stack = EmiStack.of(item);
                namespaceGroups.computeIfAbsent(
                    stack.getId()
                        .getResourceDomain(),
                    (k) -> new IndexGroup()).stacks.add(stack);
            } catch (Exception e) {
                EmiLog.error(
                    "Item " + itemName
                        + " threw while EMI was attempting to construct the index, items may be missing.",
                    e);
            }
        }
        // In the order of the creative inventory, which puts new things next to those they belong to.
        for (CreativeTabs tab : CreativeTabs.creativeTabArray) {
            if (tab == null || tab == CreativeTabs.tabAllSearch || tab == CreativeTabs.tabInventory) {
                continue;
            }
            List<ItemStack> itemStacks = new ArrayList<>();
            try {
                tab.displayAllReleventItems(itemStacks);
            } catch (RuntimeException e) {
                EmiLog.error(
                    "Creative tab " + tab.getTabLabel()
                        + " threw while EMI was attempting to construct the index, items may be missing.",
                    e);
            }
            for (ItemStack stack : itemStacks) {
                if (ItemStacks.isEmpty(stack)) {
                    continue;
                }
                EmiStack found = EmiStack.of(stack);
                creative.stacks.add(found);
                creativeCounts.merge(
                    found.getId()
                        .getResourceDomain(),
                    1,
                    Integer::sum);
            }
        }
        if (EmiConfig.indexSource == IndexSource.CREATIVE) {
            namespaceGroups.forEach((namespace, group) -> {
                if (creativeCounts.getOrDefault(namespace, 0) * 3 >= group.stacks.size()) {
                    group.suppressedBy.add(creative);
                }
            });
        }
        if (EmiConfig.indexSource != IndexSource.REGISTERED) {
            groups.add(creative);
        }
        groups.addAll(namespaceGroups.values());
        IndexGroup fluidGroup = new IndexGroup();
        for (Fluid fluid : EmiPort.getFluidRegistry()
            .values()) {
            String fluidName = null;
            try {
                fluidName = fluid.toString();
                EmiStack fs = EmiStack.of(fluid);
                fluidGroup.stacks.add(fs);
            } catch (Exception e) {
                EmiLog.error(
                    "Fluid  " + fluidName
                        + " threw while EMI was attempting to construct the index, stack may be missing.",
                    e);
            }
        }
        groups.add(fluidGroup);

        Set<EmiStack> added = Collections.newSetFromMap(new StackMap<>(new StrictHashStrategy()));

        stacks = Lists.newLinkedList();
        for (IndexGroup group : groups) {
            if (group.shouldDisplay()) {
                for (EmiStack stack : group.stacks) {
                    if (!added.contains(stack)) {
                        stacks.add(stack);
                        added.add(stack);
                    }
                }
            }
        }
    }

    @SuppressWarnings({ "deprecation", "unchecked" })
    private static <T> boolean isHiddenFromRecipeViewers(T key) {
        if (key instanceof Item i) {
            if (i instanceof ItemBlock bi && BLOCK_HIDDEN.contains(bi.field_150939_a)) {
                return true;
            } else if (ITEM_HIDDEN.contains(ItemKey.of(new ItemStack(i)))) {
                return true;
            }
        } else if (key instanceof Fluid f) {
            if (FLUID_HIDDEN.contains(f)) {
                return true;
            }
        }
        return false;
    }

    public static void bake() {
        stacks.removeIf(s -> {
            try {
                if (s.isEmpty()) {
                    return true;
                }
                for (Predicate<EmiStack> invalidator : invalidators) {
                    if (invalidator.test(s)) {
                        return true;
                    }
                }
                if (isHiddenFromRecipeViewers(s.getKey())) {
                    return true;
                }
                return false;
            } catch (Throwable t) {
                EmiLog.error("Stack threw error while baking", t);
                return true;
            }
        });
        for (Supplier<IndexStackData> supplier : EmiData.stackData) {
            IndexStackData ssd = supplier.get();
            if (!ssd.removed()
                .isEmpty()) {
                Set<EmiStack> removed = Sets.newHashSet();
                for (EmiIngredient invalidator : ssd.removed()) {
                    for (EmiStack stack : invalidator.getEmiStacks()) {
                        removed.add(
                            stack.copy()
                                .comparison(c -> EmiPort.compareStrict()));
                    }
                }
                stacks.removeAll(removed);
            }
            if (!ssd.filters()
                .isEmpty()) {
                stacks.removeIf(s -> {
                    String id = "" + s.getId();
                    for (IndexStackData.Filter filter : ssd.filters()) {
                        if (filter.filter()
                            .test(id)) {
                            return true;
                        }
                    }
                    return false;
                });
            }
            for (IndexStackData.Added added : ssd.added()) {
                if (added.added()
                    .isEmpty()) {
                    continue;
                }
                if (added.after()
                    .isEmpty()) {
                    stacks.add(
                        added.added()
                            .getEmiStacks()
                            .get(0));
                } else {
                    int i = stacks.indexOf(added.after());
                    if (i == -1) {
                        i = stacks.size() - 1;
                    }
                    stacks.add(
                        i + 1,
                        added.added()
                            .getEmiStacks()
                            .get(0));
                }
            }
        }
        stacks = stacks.stream()
            .filter(stack -> {
                String name = "Unknown";
                String id = "unknown";
                try {
                    if (stack.isEmpty()) {
                        return false;
                    }
                    name = stack.toString();
                    id = stack.getId()
                        .toString();
                    if (name != null && stack.getKey() != null && stack.getName() != null) {
                        return true;
                    }
                    EmiLog.warn(
                        "Hiding stack " + name + " with id " + id + " from index due to returning dangerous values");
                    return false;
                } catch (Throwable t) {
                    EmiLog.error("Hiding stack " + name + " with id " + id + " from index due to throwing errors", t);
                    return false;
                }
            })
            .collect(Collectors.toList());
        for (int i = 0; i < stacks.size(); i++) {
            EmiStack stack = stacks.get(i);
            strictIndices.put(stack, i);
            keyIndices.put(stack.getKey(), i);
        }
        bakeFiltered();
    }

    public static void bakeFiltered() {
        filteredStacks = stacks.stream()
            .filter(s -> !EmiHidden.isDisabled(s) && !EmiHidden.isHidden(s))
            .collect(Collectors.toList());
    }

    public static int getIndex(EmiIngredient ingredient) {
        EmiStack stack = ingredient.getEmiStacks()
            .get(0);
        int ret = strictIndices.getOrDefault(stack, Integer.MAX_VALUE);
        if (ret == Integer.MAX_VALUE) {
            ret = keyIndices.getOrDefault(stack, ret);
        }
        return ret;
    }

    public static class IndexGroup {

        public List<EmiStack> stacks = Lists.newArrayList();
        public Set<IndexGroup> suppressedBy = Sets.newHashSet();

        public boolean shouldDisplay() {
            for (IndexGroup suppressor : suppressedBy) {
                if (suppressor.shouldDisplay()) {
                    return false;
                }
            }
            return true;
        }
    }

    public static class StrictHashStrategy implements StackMap.Strategy {

        @Override
        public boolean equals(EmiStack a, EmiStack b) {
            if (a == b) {
                return true;
            } else if (a == null || b == null) {
                return false;
            } else if (a.isEmpty() && b.isEmpty()) {
                return true;
            }
            return a.isEqual(b, EmiPort.compareStrict());
        }

        @Override
        public int hashCode(EmiStack stack) {
            if (stack != null) {
                NBTTagCompound changes = stack.getNbt();
                int i = 31 + stack.getKey()
                    .hashCode();
                return 31 * i + (changes == null ? 0 : changes.hashCode());
            }
            return 0;
        }
    }

    public static class ComparisonHashStrategy implements StackMap.Strategy {

        @Override
        public boolean equals(EmiStack a, EmiStack b) {
            if (a == b) {
                return true;
            } else if (a == null || b == null) {
                return false;
            } else if (a.isEmpty() && b.isEmpty()) {
                return true;
            }
            return a.isEqual(b, EmiComparisonDefaults.get(a.getKey()));
        }

        @Override
        public int hashCode(EmiStack stack) {
            if (stack != null) {
                int i = 31 + stack.getKey()
                    .hashCode();
                return 31 * i + EmiComparisonDefaults.get(stack.getKey())
                    .getHash(stack);
            }
            return 0;
        }
    }
}
