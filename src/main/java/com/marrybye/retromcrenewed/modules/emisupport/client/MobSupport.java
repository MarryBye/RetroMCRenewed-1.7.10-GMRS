package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.MobHome;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.MobLoot;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.MobSample;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.MobLootEmiRecipe;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.MobSpawnEmiRecipe;

/** What mobs drop and where they live. */
final class MobSupport {

    private MobSupport() {}

    /** By their names in the language of the player. */
    private static List<MobLoot.Table> getTables() {
        List<MobLoot.Table> tables = new ArrayList<>(MobLoot.getTables());
        tables.sort(Comparator.comparing(table -> table.sample.getName(table.mob)));
        return tables;
    }

    /** The egg of a mob, which stands for it in other recipes. */
    static ItemStack findEgg(String id) {
        for (MobLoot.Table table : MobLoot.getTables()) if (table.sample.getId()
            .equals(id)) return MobSample.getEgg(table.mob);
        return null;
    }

    static void registerLoot(EmiRegistry registry) {
        EmiRecipeCategory category = Emi.pages("mob_loot", new ItemStack(Items.bone));
        registry.addCategory(category);
        for (MobLoot.Table table : getTables()) if (!table.drops.isEmpty()) registry.addRecipe(
            MobLootEmiRecipe
                .create(category, Emi.id("mob_loot", table.sample.getId()), table.sample, table.mob, table.drops));
    }

    static void registerSpawns(EmiRegistry registry) {
        EmiRecipeCategory category = Emi
            .category("retromcrenewed", "mob_spawns", new ItemStack(Items.spawn_egg, 1, 50));
        registry.addCategory(category);
        Map<Class<?>, List<MobHome>> natural = MobHome.findNatural();
        for (MobLoot.Table table : getTables()) {
            List<MobHome> homes = new ArrayList<>();
            // The lists know nothing of the kinds of one class.
            if (!table.sample.isKind())
                homes.addAll(natural.getOrDefault(table.mob.getClass(), Collections.emptyList()));
            homes.addAll(MobHome.findDeclared(table.mob));
            for (int i = 0; i < homes.size(); i++) add(registry, category, table.sample, table.mob, homes.get(i), i);
        }
    }

    private static void add(EmiRegistry registry, EmiRecipeCategory category, MobSample sample, EntityLiving mob,
        MobHome home, int number) {
        registry
            .addRecipe(new MobSpawnEmiRecipe(category, Emi.id("mob_spawn", sample.getId(), number), sample, mob, home));
    }
}
