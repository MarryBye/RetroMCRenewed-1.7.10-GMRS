package com.marrybye.retromcrenewed.modules.emisupport.client;

import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.ANVIL_REPAIRING;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.repair.RepairLevel;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.emisupport.client.handler.StationHandler;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.MatchedEmiRecipe;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;
import com.marrybye.retromcrenewed.modules.workstations.anvil.AnvilWork;
import com.marrybye.retromcrenewed.modules.workstations.anvil.RepairKit;
import com.marrybye.retromcrenewed.modules.workstations.anvil.RepairLevels;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerGrindstone;

/** Repairs of this mod: kits on the anvil instead of materials, and the grindstone. */
final class RepairSupport {

    /** Of what is mended: nearly broken, half worn, a bit worn. */
    private static final float[] WEAR = { 0.9F, 0.5F, 0.2F };

    private final EmiRegistry registry;

    private RepairSupport(EmiRegistry registry) {
        this.registry = registry;
    }

    static void register(EmiRegistry registry) {
        // Materials repair only what no kit is for.
        registry.removeRecipes(
            recipe -> recipe.getCategory() == ANVIL_REPAIRING && recipe.getId() != null
                && recipe.getId()
                    .getResourcePath()
                    .startsWith("/anvil/repairing/material")
                && RepairLevels.of(
                    recipe.getOutputs()
                        .get(0)
                        .getItemStack())
                    != null);
        RepairSupport support = new RepairSupport(registry);
        EmiRecipeCategory grinding = Emi.category("emi", "grinding", new ItemStack(WorkstationBlocks.grindstone));
        registry.addCategory(grinding);
        registry.addWorkstation(grinding, EmiStack.of(WorkstationBlocks.grindstone));
        registry
            .addRecipeHandler(ContainerGrindstone.class, new StationHandler<ContainerGrindstone>(2, true, grinding));
        for (Object entry : Item.itemRegistry) {
            Item item = (Item) entry;
            ItemStack stack = new ItemStack(item);
            if (!stack.isItemStackDamageable()) continue;
            RepairLevel level = RepairLevels.of(stack);
            if (level != null) support.mend(stack, level);
            support.join(grinding, stack);
            support.disenchant(grinding, stack);
        }
    }

    private static ItemStack wear(ItemStack stack, float share) {
        ItemStack worn = stack.copy();
        worn.setItemDamage(Math.max(1, Math.round(stack.getMaxDamage() * share)));
        return worn;
    }

    private void mend(ItemStack stack, RepairLevel level) {
        List<ItemStack> worn = new ArrayList<>();
        List<ItemStack> kits = new ArrayList<>();
        List<ItemStack> results = new ArrayList<>();
        int least = Integer.MAX_VALUE;
        int most = 0;
        for (RepairKit kind : RepairKit.values()) {
            ItemStack kit = ModernItems.find(kind.getItemName(), 1);
            if (kit == null || !kind.repairs(level)) continue;
            for (float share : WEAR) {
                ItemStack broken = wear(stack, share);
                AnvilWork work = AnvilWork.plan(broken, kit, null, 0, false);
                if (work.output == null) continue;
                worn.add(broken);
                kits.add(kit);
                results.add(work.output);
                least = Math.min(least, work.cost);
                most = Math.max(most, work.cost);
            }
        }
        if (results.isEmpty()) return;
        this.registry.addRecipe(
            new MatchedEmiRecipe(ANVIL_REPAIRING, Emi.id("anvil/kit", stack), Arrays.asList(worn, kits), results)
                .withNote(
                    Text.translatable("emi.retromcrenewed.levels", least == most ? "" + least : least + "-" + most)));
    }

    /** ContainerGrindstone: what is left of both and a twentieth more. */
    private void join(EmiRecipeCategory category, ItemStack stack) {
        if (!stack.getItem()
            .isRepairable()) return;
        List<ItemStack> first = new ArrayList<>();
        List<ItemStack> second = new ArrayList<>();
        List<ItemStack> results = new ArrayList<>();
        for (float share : WEAR) for (float other : WEAR) {
            ItemStack left = wear(stack, share);
            ItemStack right = wear(stack, other);
            ItemStack result = stack.copy();
            int most = stack.getMaxDamage();
            result
                .setItemDamage(Math.max(0, left.getItemDamage() + right.getItemDamage() - most - (int) (most * 0.05F)));
            first.add(left);
            second.add(right);
            results.add(result);
        }
        this.registry.addRecipe(
            new MatchedEmiRecipe(category, Emi.id("grinding/repair", stack), Arrays.asList(first, second), results));
    }

    private void disenchant(EmiRecipeCategory category, ItemStack stack) {
        List<ItemStack> enchanted = new ArrayList<>();
        for (Enchantment enchantment : Enchantment.enchantmentsList) {
            if (enchantment == null || !enchantment.canApply(stack)) continue;
            ItemStack one = stack.copy();
            EnchantmentHelper
                .setEnchantments(Collections.singletonMap(enchantment.effectId, enchantment.getMaxLevel()), one);
            enchanted.add(one);
        }
        if (enchanted.isEmpty()) return;
        ItemStack result = stack.getItem() == Items.enchanted_book ? new ItemStack(Items.book) : stack;
        this.registry.addRecipe(
            new MatchedEmiRecipe(
                category,
                Emi.id("grinding/disenchant", stack),
                Collections.singletonList(enchanted),
                Collections.nCopies(enchanted.size(), result))
                    .withNote(Text.translatable("emi.retromcrenewed.disenchant")));
    }
}
