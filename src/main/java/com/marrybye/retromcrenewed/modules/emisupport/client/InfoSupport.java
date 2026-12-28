package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiInfoRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.item.ModernItems;

/** How to get what is neither made nor dropped: a text for each group of things. */
final class InfoSupport {

    private static final String[] FOUND = { "crimson_stem", "warped_stem", "basalt", "scorched_stone", "cinnabar",
        "brittle_ice", "powder_snow", "mud", "brittle_crust", "soul_soil", "warped_nylium", "crimson_nylium",
        "shroomlight", "warped_wart_block", "azalea", "flowering_azalea", "mangrove_leaves", "cherry_leaves",
        "pale_oak_leaves", "mangrove_roots", "warped_fungus", "crimson_fungus", "short_dry_grass", "tall_dry_grass",
        "bush", "red_shrub", "cactus_flower", "spore_blossom", "pink_petals", "big_dripleaf", "bamboo", "hanging_roots",
        "weeping_vines", "twisting_vines", "warped_roots", "crimson_roots", "nether_sprouts", "chorus_plant",
        "chorus_flower", "bee_nest", "small_amethyst_bud", "medium_amethyst_bud", "large_amethyst_bud",
        "amethyst_cluster", "pointed_red_dripstone", "ember_crystal", "sulfur_crystal" };
    /** Dead ones come after the living. */
    private static final int CORALS = 5;
    private static final int PLAYER_HEAD = 3;
    private static final int KINDS_OF_LEAVES = 4;

    private final EmiRegistry registry;

    private InfoSupport(EmiRegistry registry) {
        this.registry = registry;
    }

    static void register(EmiRegistry registry) {
        InfoSupport support = new InfoSupport(registry);
        support.addFound();
        support.addCorals();
        support.add("wither_rose", find("wither_rose"));
        support.add("turtle_egg", find("turtle_egg"));
        support.add("turtle_scute", find("turtle_scute"));
        support.add("armadillo_scute", find("armadillo_scute"));
        support.add("frogspawn", find("frogspawn"));
        support.add("dragon_breath", find("dragon_breath"));
        support.add("dragon_head", find("dragon_head"));
        support.add("enchanted_book", getBooks());
        support.add("anvil", Arrays.asList(new ItemStack(Blocks.anvil, 1, 1), new ItemStack(Blocks.anvil, 1, 2)));
        List<ItemStack> infested = getKinds(Item.getItemFromBlock(Blocks.monster_egg));
        infested.addAll(find("infested_deepslate"));
        support.add("infested", infested);
        List<ItemStack> raw = new ArrayList<>();
        // Those of metals are crafted.
        for (String name : OreDictionary.getOreNames()) if (name.startsWith("blockRaw"))
            for (ItemStack block : OreDictionary.getOres(name)) if (!isCrafted(block)) raw.add(block);
        support.add("raw_block", raw);
    }

    private static boolean isCrafted(ItemStack stack) {
        for (Object recipe : CraftingManager.getInstance()
            .getRecipeList()) {
            ItemStack result = ((IRecipe) recipe).getRecipeOutput();
            if (result != null && result.isItemEqual(stack)) return true;
        }
        return false;
    }

    private static List<ItemStack> getKinds(String name) {
        return getKinds(ModernItems.getItem(name));
    }

    private static List<ItemStack> getKinds(Item item) {
        return KnownItems.find(stack -> stack.getItem() == item);
    }

    private static List<ItemStack> getBooks() {
        List<ItemStack> books = new ArrayList<>();
        for (Enchantment enchantment : Enchantment.enchantmentsList) if (enchantment != null)
            for (int level = enchantment.getMinLevel(); level <= enchantment.getMaxLevel(); level++)
                books.add(Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(enchantment, level)));
        return books;
    }

    private static List<ItemStack> find(String... names) {
        List<ItemStack> found = new ArrayList<>();
        for (String name : names) {
            ItemStack stack = ModernItems.find(name, 1);
            if (stack != null && stack.getItem() != null) found.add(stack);
        }
        return found;
    }

    private void addFound() {
        List<ItemStack> found = find(FOUND);
        for (int kind = 0; kind < KINDS_OF_LEAVES; kind++) found.add(new ItemStack(Blocks.leaves, 1, kind));
        found.add(new ItemStack(Blocks.leaves2, 1, 0));
        found.add(new ItemStack(Blocks.leaves2, 1, 1));
        for (Block block : new Block[] { Blocks.netherrack, Blocks.end_stone, Blocks.ice, Blocks.grass,
            Blocks.mycelium }) found.add(new ItemStack(block));
        for (String name : new String[] { "poplar_leaves", "azalea_leaves", "eyeblossom" })
            found.addAll(getKinds(name));
        for (ItemStack stack : found) this.add("found", Collections.singletonList(stack));
        this.add("creative", Arrays.asList(new ItemStack(Blocks.bedrock), new ItemStack(Blocks.end_portal_frame)));
        List<ItemStack> never = find("flow_armor_trim_smithing_template", "bolt_armor_trim_smithing_template");
        never.add(new ItemStack(Items.skull, 1, PLAYER_HEAD));
        this.add("never", never);
        this.registry.addRecipe(
            new EmiInfoRecipe(
                Collections.singletonList(EmiStack.of(FluidRegistry.LAVA)),
                Collections.singletonList(Text.translatable("emi.retromcrenewed.info.lava")),
                Emi.id("info/lava")));
    }

    private void addCorals() {
        for (String shape : new String[] { "coral_plant", "coral_fan" }) {
            List<ItemStack> kinds = getKinds(shape);
            this.add(
                "coral",
                kinds.stream()
                    .filter(coral -> coral.getItemDamage() < CORALS)
                    .collect(Collectors.toList()));
            this.add(
                "dead_coral",
                kinds.stream()
                    .filter(coral -> coral.getItemDamage() >= CORALS)
                    .collect(Collectors.toList()));
        }
    }

    /** @param key the text is {@code emi.retromcrenewed.info.<key>} */
    private void add(String key, List<ItemStack> stacks) {
        if (stacks.isEmpty()) return;
        List<EmiIngredient> shown = new ArrayList<>();
        // One slot that goes through all of them, if there are many.
        if (stacks.size() > 5) shown.add(Emi.any(stacks));
        else for (ItemStack stack : stacks) shown.add(EmiStack.of(stack));
        this.registry.addRecipe(
            new EmiInfoRecipe(
                shown,
                Collections.singletonList(Text.translatable("emi.retromcrenewed.info." + key)),
                Emi.id("info/" + key, stacks.get(0))));
    }
}
