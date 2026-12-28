package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.compat.Reading;

/** Which aspects things and mobs have. */
final class ItemAspects {

    private static final String MANAGER = "thaumcraft.common.lib.crafting.ThaumcraftCraftingManager";
    private static final int COLUMNS = 8;
    private static final int ROWS = 4;
    private static final int SLOT = 18;

    private ItemAspects() {}

    static List<AspectStack> find(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return Collections.emptyList();
        Object aspects = Reading.callStatic(MANAGER, "getObjectTags", stack);
        // The book of Thaumcraft shows these, not only what the material has.
        aspects = Reading.callStatic(MANAGER, "getBonusTags", stack, aspects);
        return Magic.toStacks(aspects);
    }

    /** With the same key as in the inventory, where Thaumcraft draws them itself. */
    static List<TooltipComponent> describe(EmiStack stack) {
        boolean isInverted = Reading.<Boolean>getStatic("thaumcraft.common.config.Config", "showTags");
        if (GuiScreen.isShiftKeyDown() == isInverted) return Collections.emptyList();
        return Magic.toRow(find(stack.getItemStack()));
    }

    static void addPages(EmiRegistry registry, EmiRecipeCategory sources, EmiRecipeCategory contents,
        Collection<Object> aspects) {
        Map<Object, List<EmiStack>> items = new HashMap<>();
        Set<ResourceLocation> known = new HashSet<>();
        for (EmiStack stack : new ArrayList<>(EmiApi.getIndexStacks())) {
            ItemStack item = stack.getItemStack();
            if (item == null || item.getItem() == null) continue;
            List<AspectStack> found = find(item);
            if (found.isEmpty()) continue;
            for (AspectStack aspect : found) items.computeIfAbsent(aspect.getAspect(), key -> new ArrayList<>())
                .add(
                    EmiStack.of(item)
                        .setAmount(aspect.getAmount()));
            MagicEmiRecipe content = createContent(contents, item, found);
            if (known.add(content.getId())) registry.addRecipe(content);
        }
        Map<Object, Map<String, long[]>> mobs = findMobs();
        for (Object aspect : aspects) {
            addItems(
                registry,
                sources,
                new AspectStack(aspect, 1),
                items.getOrDefault(aspect, Collections.emptyList()));
            addMobs(registry, sources, new AspectStack(aspect, 1), mobs.getOrDefault(aspect, Collections.emptyMap()));
        }
    }

    private static MagicEmiRecipe createContent(EmiRecipeCategory category, ItemStack item, List<AspectStack> found) {
        String name = ("" + Item.itemRegistry.getNameForObject(item.getItem())).replace(':', '_') + "_"
            + item.getItemDamage()
            + (item.hasTagCompound() ? "_" + Integer.toHexString(
                item.getTagCompound()
                    .hashCode())
                : "");
        MagicEmiRecipe page = new MagicEmiRecipe(
            category,
            new ResourceLocation(AspectStack.MOD, "/content/" + name.toLowerCase(Locale.ROOT)),
            COLUMNS * SLOT);
        page.input(EmiStack.of(item), 0, 0);
        for (int i = 0; i < found.size(); i++)
            page.show(found.get(i), 2 * SLOT + i % (COLUMNS - 2) * SLOT, i / (COLUMNS - 2) * SLOT);
        return page.information();
    }

    /** Those with the most of it first. The number at each thing says how much it is. */
    private static void addItems(EmiRegistry registry, EmiRecipeCategory category, AspectStack aspect,
        List<EmiStack> items) {
        items.sort((first, second) -> Long.compare(second.getAmount(), first.getAmount()));
        int size = COLUMNS * ROWS;
        for (int start = 0; start < items.size(); start += size) {
            MagicEmiRecipe page = start(category, aspect, "items_" + start / size);
            for (int i = start; i < Math.min(items.size(), start + size); i++)
                page.show(items.get(i), (i - start) % COLUMNS * SLOT, SLOT + 10 + (i - start) / COLUMNS * SLOT);
            registry.addRecipe(page.information());
        }
    }

    private static MagicEmiRecipe start(EmiRecipeCategory category, AspectStack aspect, String name) {
        return new MagicEmiRecipe(
            category,
            new ResourceLocation(
                AspectStack.MOD,
                "/source/" + aspect.getTag()
                    .toLowerCase(Locale.ROOT) + "/" + name),
            COLUMNS * SLOT).output(aspect, (COLUMNS * SLOT - 26) / 2, 0);
    }

    /** The names of the mobs that have an aspect, with the least and the most of it: their kinds differ. */
    private static Map<Object, Map<String, long[]>> findMobs() {
        Map<Object, Map<String, long[]>> mobs = new HashMap<>();
        for (Object entry : Reading.<List<Object>>getStatic("thaumcraft.api.ThaumcraftApi", "scanEntities")) {
            String key = "entity." + Reading.<String>get(entry, "entityName") + ".name";
            String name = StatCollector.translateToLocal(key);
            // What cannot be seen in the game has no name.
            if (name.equals(key)) continue;
            for (AspectStack aspect : Magic.toStacks(Reading.get(entry, "aspects"))) {
                long[] amount = mobs.computeIfAbsent(aspect.getAspect(), unused -> new LinkedHashMap<>())
                    .computeIfAbsent(name, unused -> new long[] { Long.MAX_VALUE, 0 });
                amount[0] = Math.min(amount[0], aspect.getAmount());
                amount[1] = Math.max(amount[1], aspect.getAmount());
            }
        }
        return mobs;
    }

    private static void addMobs(EmiRegistry registry, EmiRecipeCategory category, AspectStack aspect,
        Map<String, long[]> mobs) {
        if (mobs.isEmpty()) return;
        MagicEmiRecipe page = start(category, aspect, "mobs").line(Text.translatable("emi.retromcrenewed.aspect.mobs"));
        mobs.forEach(
            (name, amount) -> page
                .line(Text.literal(name + ": " + amount[0] + (amount[0] == amount[1] ? "" : "-" + amount[1]))));
        registry.addRecipe(page.information());
    }
}
