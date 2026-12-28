package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.EmiInitRegistry;
import com.marrybye.retromcrenewed.api.emi.EmiPlugin;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeSorting;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.common.compat.Reading;

/** Tells EMI everything about Thaumcraft: recipes, aspects and researches, also those of its addons. */
final class Magic implements EmiPlugin {

    static final String ASPECT = "thaumcraft.api.aspects.Aspect";
    private static final String API = "thaumcraft.api.ThaumcraftApi";
    private static final String WORKBENCH = "thaumcraft.common.tiles.TileMagicWorkbench";
    private static final int SLOT = MagicEmiRecipe.SLOT;
    private static final int GRID = 3;
    private static final int GRID_SIZE = GRID * SLOT;
    private static final int ARROW = 24;
    private static final int ARCANE_WIDTH = GRID_SIZE + ARROW + 40;
    /** The items around an infusion altar. */
    private static final int RING = 96;
    private static final int RADIUS = 38;
    /** Beside the ring, for the result and three aspects in a row. */
    private static final int BESIDE = 58;
    private static final int INFUSION_WIDTH = RING + 4 + BESIDE;
    private static final int CRUCIBLE_WIDTH = 108;

    private static final String UTILS = "thaumcraft.common.lib.utils.Utils";
    private static final float MINING_CHANCE = 0.2F;
    private static final int PHIAL = 8;
    /** Between the grid and the result. */
    private static final Bounds TABLE_AREA = new Bounds(112, 58, 40, 28);

    private EmiRegistry registry;
    private final Map<ResourceLocation, Integer> ids = new HashMap<>();

    static Item getItem(String name) {
        return (Item) Item.itemRegistry.getObject("Thaumcraft:" + name);
    }

    static Block getBlock(String name) {
        return (Block) Block.blockRegistry.getObject("Thaumcraft:" + name);
    }

    static List<AspectStack> toStacks(Object aspectList) {
        if (aspectList == null) return Collections.emptyList();
        List<AspectStack> stacks = new ArrayList<>();
        Map<Object, Integer> amounts = Reading.get(aspectList, "aspects");
        amounts.forEach(
            (aspect, amount) -> {
                if (aspect != null && amount != null && amount > 0) stacks.add(new AspectStack(aspect, amount));
            });
        stacks.sort((first, second) -> Long.compare(second.getAmount(), first.getAmount()));
        return stacks;
    }

    static String describe(Object aspectList) {
        List<String> parts = new ArrayList<>();
        for (AspectStack stack : toStacks(aspectList)) parts.add(
            stack.getName()
                .asString() + " "
                + stack.getAmount());
        return parts.isEmpty() ? "-" : String.join(", ", parts);
    }

    /** Everything that recipes of Thaumcraft have as an ingredient. */
    static EmiIngredient toIngredient(Object object) {
        if (object instanceof String ore) return toIngredient(OreDictionary.getOres(ore));
        if (object instanceof Collection<?>all) {
            List<EmiIngredient> kinds = new ArrayList<>();
            for (Object entry : all) kinds.add(toIngredient(entry));
            return EmiIngredient.of(kinds);
        }
        if (object instanceof Item item) return EmiStack.of(new ItemStack(item));
        if (object instanceof Block block) return EmiStack.of(new ItemStack(block));
        return object instanceof ItemStack stack && stack.getItem() != null ? EmiStack.ofPotentialTag(stack)
            : EmiStack.EMPTY;
    }

    @Override
    public void initialize(EmiInitRegistry registry) {
        registry.addIngredientSerializer(AspectStack.class, new AspectStack.Serializer());
    }

    @Override
    public void register(EmiRegistry registry) {
        this.registry = registry;
        this.ids.clear();
        Collection<Object> aspects = Reading.<Map<String, Object>>getStatic(ASPECT, "aspects")
            .values();
        for (Object aspect : aspects) registry.addEmiStack(new AspectStack(aspect, 1));
        registry.addStackTooltip(ItemAspects::describe);
        this.run("the arcane worktable", this::addArcane);
        this.run("the crucible", this::addCrucible);
        this.run("infusions", this::addInfusion);
        this.run("the infernal furnace", this::addBonus);
        this.run("clusters", this::addClusters);
        this.run("phials", () -> this.addPhials(aspects));
        this.run("aspects", () -> this.addCombinations(aspects));
        this.run("things with aspects", () -> this.addSources(aspects));
        this.run("researches", this::addResearch);
    }

    /** An addon with a strange recipe leaves the others there. */
    private void run(String what, Runnable support) {
        try {
            support.run();
        } catch (RuntimeException | LinkageError e) {
            LogManager.getLogger("RetroMC Renewed")
                .error("EMI does not show {} of Thaumcraft", what, e);
        }
    }

    private EmiRecipeCategory add(String name, ItemStack... stations) {
        EmiRecipeCategory category = new EmiRecipeCategory(
            new ResourceLocation(AspectStack.MOD, name),
            EmiStack.of(stations[0]),
            EmiStack.of(stations[0]),
            EmiRecipeSorting.compareOutputThenInput());
        this.registry.addCategory(category);
        for (ItemStack station : stations) this.registry.addWorkstation(category, EmiStack.of(station));
        return category;
    }

    private static ItemStack station(String block, int damage) {
        return new ItemStack(getBlock(block), 1, damage);
    }

    /** The research tells recipes apart that make the same; if that is not enough, their order does. */
    private ResourceLocation id(String kind, String research, ItemStack made) {
        String path = "/" + kind
            + "/"
            + (made == null || made.getItem() == null ? ""
                : ("" + Item.itemRegistry.getNameForObject(made.getItem())).replace(':', '_') + "_"
                    + made.getItemDamage()
                    + "_")
            + research;
        ResourceLocation id = new ResourceLocation(AspectStack.MOD, path.toLowerCase(Locale.ROOT));
        int number = this.ids.merge(id, 1, Integer::sum);
        return number == 1 ? id : new ResourceLocation(AspectStack.MOD, id.getResourcePath() + "_" + number);
    }

    private static List<Object> getRecipes(String type) {
        Class<?> wanted = Reading.find(type);
        List<Object> found = new ArrayList<>();
        for (Object recipe : Reading.<List<Object>>callStatic(API, "getCraftingRecipes"))
            if (wanted.isInstance(recipe)) found.add(recipe);
        return found;
    }

    private void addArcane() {
        EmiRecipeCategory category = this.add("arcane_crafting", station("blockTable", 15));
        this.addTable(category);
        for (Object recipe : getRecipes("thaumcraft.api.crafting.IArcaneRecipe")) {
            String type = recipe.getClass()
                .getSimpleName();
            if (type.equals("ArcaneWandRecipe")) this.addWands(category, recipe, false);
            else if (type.equals("ArcaneSceptreRecipe")) this.addWands(category, recipe, true);
            else this.run("a recipe of " + recipe.getClass(), () -> this.addArcane(category, recipe));
        }
    }

    @SuppressWarnings("unchecked")
    private void addTable(EmiRecipeCategory category) {
        this.registry.addRecipeHandler(
            (Class<Container>) Reading.find("thaumcraft.common.container.ContainerArcaneWorkbench"),
            new ArcaneHandler(category));
        this.registry.addRecipeArea(
            (Class<? extends GuiContainer>) Reading.find("thaumcraft.client.gui.GuiArcaneWorkbench"),
            TABLE_AREA,
            category);
    }

    private void addArcane(EmiRecipeCategory category, Object recipe) {
        ItemStack made = Reading.call(recipe, "getRecipeOutput");
        // What only depends on the things on the table has nothing to show.
        if (made == null || made.getItem() == null) return;
        Object input = Reading.call(recipe, "getInput");
        Object[] items = input instanceof List<?>list ? list.toArray() : (Object[]) input;
        int width = input instanceof List ? GRID : Reading.<Integer>get(recipe, "width");
        this.registry.addRecipe(
            this.createArcane(
                category,
                items,
                width,
                made,
                Reading.call(recipe, "getAspects"),
                Reading.call(recipe, "getResearch")));
    }

    private EmiRecipe createArcane(EmiRecipeCategory category, Object[] items, int width, ItemStack made, Object vis,
        String research) {
        MagicEmiRecipe page = new MagicEmiRecipe(category, this.id("arcane", research, made), ARCANE_WIDTH);
        for (int i = 0; i < GRID * GRID; i++) {
            int x = i % GRID;
            int index = i / GRID * width + x;
            EmiIngredient item = x < width && index < items.length ? toIngredient(items[index]) : EmiStack.EMPTY;
            page.input(item, x * SLOT, i / GRID * SLOT);
        }
        return page.arrow(GRID_SIZE + 5, SLOT)
            .output(EmiStack.of(made), GRID_SIZE + ARROW + 12, SLOT - 4)
            .aspects(toStacks(vis), false)
            .research(research);
    }

    /** Every rod with every cap. Their recipe asks the table what lies on it. */
    private void addWands(EmiRecipeCategory category, Object recipe, boolean isSceptre) {
        IInventory table;
        try {
            table = (IInventory) Reading.find(WORKBENCH)
                .newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        Map<String, Object> rods = Reading.getStatic("thaumcraft.api.wands.WandRod", "rods");
        Map<String, Object> caps = Reading.getStatic("thaumcraft.api.wands.WandCap", "caps");
        ItemStack charm = new ItemStack(getItem("ItemResource"), 1, 15);
        for (Object rod : rods.values()) for (Object cap : caps.values()) {
            // Sceptres have no staff.
            if (isSceptre && Reading.find("thaumcraft.api.wands.StaffRod")
                .isInstance(rod)) continue;
            ItemStack capItem = Reading.call(cap, "getItem");
            ItemStack rodItem = Reading.call(rod, "getItem");
            if (capItem == null || rodItem == null) continue;
            Object[] items = new Object[GRID * GRID];
            if (isSceptre) {
                items[1] = capItem;
                items[2] = charm;
                items[4] = rodItem;
                items[5] = capItem;
                items[6] = capItem;
            } else {
                items[2] = capItem;
                items[4] = rodItem;
                items[6] = capItem;
            }
            for (int i = 0; i < items.length; i++) Reading.call(table, "setInventorySlotContentsSoftly", i, items[i]);
            ItemStack made = Reading.call(recipe, "getCraftingResult", table);
            if (made == null) continue;
            this.registry.addRecipe(
                this.createArcane(
                    category,
                    items,
                    GRID,
                    made,
                    Reading.call(recipe, "getAspects", table),
                    Reading.call(rod, "getResearch")));
        }
    }

    private void addCrucible() {
        EmiRecipeCategory category = this.add("crucible", station("blockMetalDevice", 0));
        for (Object recipe : getRecipes("thaumcraft.api.crafting.CrucibleRecipe")) {
            ItemStack made = Reading.call(recipe, "getRecipeOutput");
            if (made == null || made.getItem() == null) continue;
            String research = Reading.get(recipe, "key");
            this.registry.addRecipe(
                new MagicEmiRecipe(category, this.id("crucible", research, made), CRUCIBLE_WIDTH)
                    .input(toIngredient(Reading.get(recipe, "catalyst")), 14, 4)
                    .arrow(39, 5)
                    .output(EmiStack.of(made), 70, 0)
                    .aspects(toStacks(Reading.get(recipe, "aspects")), true)
                    .research(research));
        }
    }

    private void addInfusion() {
        EmiRecipeCategory category = this.add("infusion", station("blockStoneDevice", 2));
        for (Object recipe : getRecipes("thaumcraft.api.crafting.InfusionRecipe")) {
            ItemStack input = Reading.call(recipe, "getRecipeInput");
            Object made = Reading.call(recipe, "getRecipeOutput");
            if (input == null || made == null) continue;
            ItemStack result = made instanceof ItemStack stack ? stack : this.withTag(input, made);
            if (result == null || result.getItem() == null) continue;
            this.addInfusion(
                category,
                toIngredient(input),
                Reading.call(recipe, "getComponents"),
                result,
                recipe,
                Text.translatable("emi.retromcrenewed.instability", this.describeInstability(recipe)));
        }
        for (Object recipe : getRecipes("thaumcraft.api.crafting.InfusionEnchantmentRecipe")) {
            Enchantment enchantment = Reading.call(recipe, "getEnchantment");
            List<EmiIngredient> items = new ArrayList<>();
            ItemStack example = null;
            for (EmiStack stack : new ArrayList<>(EmiApi.getIndexStacks())) {
                ItemStack item = stack.getItemStack();
                if (item == null || item.getItem() == null
                    || item.getItem() == Items.book
                    || item.getItem() == Items.enchanted_book
                    || item.isItemEnchanted()
                    || !enchantment.canApply(item)) continue;
                items.add(EmiStack.of(item));
                if (example == null) example = item.copy();
            }
            if (example == null) continue;
            EnchantmentHelper.setEnchantments(Collections.singletonMap(enchantment.effectId, 1), example);
            this.addInfusion(
                category,
                EmiIngredient.of(items),
                Reading.get(recipe, "components"),
                example,
                recipe,
                Text.literal(enchantment.getTranslatedName(1)));
        }
    }

    private int describeInstability(Object recipe) {
        return Reading.<Integer>call(recipe, "getInstability");
    }

    /** Some infusions only write something on the item: the name of the tag and the tag. */
    private ItemStack withTag(ItemStack input, Object made) {
        if (!(made instanceof Object[]parts) || parts.length < 2
            || !(parts[0] instanceof String name)
            || !(parts[1] instanceof NBTBase tag)) return null;
        ItemStack result = input.copy();
        result.setTagInfo(name, tag.copy());
        return result;
    }

    private void addInfusion(EmiRecipeCategory category, EmiIngredient input, ItemStack[] around, ItemStack made,
        Object recipe, Text note) {
        String research = Reading.call(recipe, "getResearch");
        MagicEmiRecipe page = new MagicEmiRecipe(category, this.id("infusion", research, made), INFUSION_WIDTH);
        int middle = (RING - SLOT) / 2;
        page.input(input, middle, middle);
        for (int i = 0; i < around.length; i++) {
            double angle = 2 * Math.PI * i / around.length - Math.PI / 2;
            page.input(
                toIngredient(around[i]),
                middle + (int) Math.round(Math.cos(angle) * RADIUS),
                middle + (int) Math.round(Math.sin(angle) * RADIUS));
        }
        this.registry.addRecipe(
            page.arrow(RING + 4, 5)
                .output(EmiStack.of(made), INFUSION_WIDTH - 28, 0)
                .aspectsAt(toStacks(Reading.get(recipe, "aspects")), true, RING + 4, 36, BESIDE)
                .line(note)
                .research(research));
    }

    /** Nuggets that the infernal furnace gives besides what every furnace makes. */
    private void addBonus() {
        // Its own block has no picture as an item, because nobody can have it.
        ResourceLocation picture = Reading.get(Research.find("INFERNALFURNACE"), "icon_resource");
        EmiRecipeCategory category = new EmiRecipeCategory(
            new ResourceLocation(AspectStack.MOD, "infernal_furnace"),
            picture == null ? EmiStack.of(new ItemStack(Blocks.nether_brick))
                : new EmiTexture(picture, 0, 0, 16, 16, 16, 16, 16, 16));
        this.registry.addCategory(category);
        Map<Object, ItemStack> all = Reading.getStatic(API, "smeltingBonus");
        for (Map.Entry<Object, ItemStack> bonus : all.entrySet()) {
            Object key = bonus.getKey();
            ItemStack made = bonus.getValue()
                .copy();
            made.stackSize = Math.max(1, made.stackSize);
            Object input = key instanceof List<?>parts ? new ItemStack((Item) parts.get(0), 1, (Integer) parts.get(1))
                : key;
            EmiIngredient item = toIngredient(input);
            if (item.isEmpty()) continue;
            this.registry.addRecipe(
                new MagicEmiRecipe(
                    category,
                    this.id("bonus", key instanceof String ? key.toString() : "" + key.hashCode(), made),
                    CRUCIBLE_WIDTH).input(item, 14, 4)
                        .arrow(39, 5)
                        .output(
                            EmiStack.of(made)
                                .setChance(BONUS_CHANCE),
                            70,
                            0)
                        .line(Text.translatable("emi.retromcrenewed.bellows")));
        }
    }

    /** TileArcaneFurnace without bellows. */
    private static final float BONUS_CHANCE = 0.25F;

    /** What drops in place of an ore with the right tool: EventHandlerWorld.harvestEvent without Fortune. */
    private void addClusters() {
        EmiRecipeCategory category = this.add("special_mining", new ItemStack(getItem("ItemPickaxeElemental")));
        Map<Object, ItemStack> results = Reading.getStatic(UTILS, "specialMiningResult");
        Map<Object, Float> chances = Reading.getStatic(UTILS, "specialMiningChance");
        for (Map.Entry<Object, ItemStack> entry : results.entrySet()) {
            List<?> ore = (List<?>) entry.getKey();
            ItemStack item = new ItemStack((Item) ore.get(0), 1, (Integer) ore.get(1));
            this.registry.addRecipe(
                new MagicEmiRecipe(category, this.id("mining", "", item), CRUCIBLE_WIDTH)
                    .input(EmiStack.of(item), 14, 4)
                    .arrow(39, 5)
                    .output(
                        EmiStack.of(entry.getValue())
                            .setChance(MINING_CHANCE * chances.getOrDefault(ore, 1F)),
                        70,
                        0)
                    .line(Text.translatable("emi.retromcrenewed.special_mining")));
        }
    }

    /** From a jar into an empty phial. */
    private void addPhials(Collection<Object> aspects) {
        EmiRecipeCategory category = this.add("phials", new ItemStack(getItem("ItemEssence")));
        for (Object aspect : aspects) {
            ItemStack filled = new ItemStack(getItem("ItemEssence"), 1, 1);
            Object content = Reading.create("thaumcraft.api.aspects.AspectList");
            Reading.call(content, "add", aspect, PHIAL);
            Reading.call(filled.getItem(), "setAspects", filled, content);
            AspectStack essence = new AspectStack(aspect, PHIAL);
            this.registry.addRecipe(
                new MagicEmiRecipe(category, this.id("phial", essence.getTag(), null), CRUCIBLE_WIDTH)
                    .input(EmiStack.of(new ItemStack(getItem("ItemEssence"))), 2, 4)
                    .input(essence, 22, 4)
                    .arrow(47, 5)
                    .output(EmiStack.of(filled), 78, 0));
        }
    }

    private void addCombinations(Collection<Object> aspects) {
        EmiRecipeCategory category = this.add("aspects", new ItemStack(getItem("ItemThaumonomicon")));
        for (Object aspect : aspects) {
            AspectStack made = new AspectStack(aspect, 1);
            List<AspectStack> parts = made.getParts();
            if (parts.isEmpty()) continue;
            this.registry.addRecipe(
                new MagicEmiRecipe(category, this.id("aspect", made.getTag(), null), CRUCIBLE_WIDTH)
                    .input(parts.get(0), 2, 4)
                    .input(parts.get(1), 22, 4)
                    .arrow(47, 5)
                    .output(made, 78, 0)
                    .information());
        }
    }

    private void addSources(Collection<Object> aspects) {
        EmiRecipeCategory sources = this.add("aspect_sources", new ItemStack(getItem("ItemThaumometer")));
        EmiRecipeCategory contents = this.add("item_aspects", new ItemStack(getItem("ItemResearchNotes")));
        ItemAspects.addPages(this.registry, sources, contents, aspects);
    }

    private void addResearch() {
        EmiRecipeCategory category = new EmiRecipeCategory(
            new ResourceLocation(AspectStack.MOD, "research"),
            EmiStack.of(new ItemStack(getItem("ItemThaumonomicon"))),
            EmiStack.of(new ItemStack(getItem("ItemThaumonomicon"))),
            EmiRecipeSorting.none());
        this.registry.addCategory(category);
        this.registry.addWorkstation(category, EmiStack.of(new ItemStack(getItem("ItemThaumonomicon"))));
        this.registry.addWorkstation(category, EmiStack.of(station("blockTable", 0)));
        Map<String, EmiRecipe> pages = new HashMap<>();
        for (Object research : Research.getAll()) {
            this.run("a research", () -> {
                ResearchEmiRecipe page = new ResearchEmiRecipe(category, research, this.findTaught(research));
                pages.put(Reading.get(research, "key"), page);
                this.registry.addRecipe(page);
            });
        }
        Research.setPages(pages);
    }

    private List<EmiStack> findTaught(Object research) {
        List<EmiStack> taught = new ArrayList<>();
        Set<EmiStack> seen = new HashSet<>();
        for (Object recipe : Research.getRecipes(research)) {
            Object made = recipe instanceof ItemStack ? recipe : null;
            if (made == null && !(recipe instanceof List)
                && !recipe.getClass()
                    .getSimpleName()
                    .contains("Enchantment"))
                made = this.getMade(recipe);
            if (!(made instanceof ItemStack stack) || stack.getItem() == null) continue;
            EmiStack shown = EmiStack.of(stack);
            if (seen.add(shown)) taught.add(shown);
        }
        return taught;
    }

    private Object getMade(Object recipe) {
        if (recipe instanceof net.minecraft.item.crafting.IRecipe crafting) return crafting.getRecipeOutput();
        return Reading.call(recipe, "getRecipeOutput");
    }

    /** What is the same for everything that shows aspects in a tooltip. */
    static List<TooltipComponent> toRow(List<AspectStack> aspects) {
        return aspects.isEmpty() ? Collections.emptyList() : Collections.singletonList(new AspectRow(aspects));
    }
}
