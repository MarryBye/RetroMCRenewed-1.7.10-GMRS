package com.marrybye.retromcrenewed.bridges.mods.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.emi.EmiPlugin;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeSorting;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.info.MobDrop;
import com.marrybye.retromcrenewed.api.info.MobDrops;
import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.common.compat.Reading;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.emisupport.client.EmiSupportConfig;

/** The rites of Witchery, which its plugin for recipes leaves out. */
final class WitcheryPages implements IBridge, EmiPlugin {

    static final String MOD = "witchery";
    private static final String RITES = "com.emoniph.witchery.ritual.RiteRegistry";
    /** Damage values of the ingredients. */
    private static final int DEMON_HEART = 23;
    private static final int BAT_WOOL = 24;
    private static final int DOG_TONGUE = 25;
    private static final int SPECTRAL_DUST = 66;
    private static final int CREEPER_HEART = 74;
    private static final int OWLETS_WING = 89;
    private static final int TOE_OF_FROG = 90;
    private static final int MELLIFLUOUS_HUNGER = 103;
    private static final int MUTTON = 158;
    private static final int HEART_OF_GOLD = 165;

    private static final String[] CHALKS = { "Ritual", "Otherwhere", "Infernal" };

    @Override
    public void connect() {
        if (EmiSupportConfig.modPages) EmiAgnos.addPlugin(this, MOD);
    }

    /** GenericEvents.onLivingDeath. The knife of the witches finds more in some mobs. */
    @Override
    public void complete() {
        if (!EmiSupportConfig.modPages) return;
        describe(EntityCreeper.class, CREEPER_HEART, 0.02F, 0.08F);
        describe(EntityBat.class, BAT_WOOL, 0.33F, 0.75F);
        describe(EntityWolf.class, DOG_TONGUE, 0.33F, 0.75F);
        describe(find("EntityOwl"), OWLETS_WING, 0.2F, 0.5F);
        describe(find("EntityToad"), TOE_OF_FROG, 0.2F, 0.5F);
        describe(find("EntityDemon"), DEMON_HEART, 0, 0.33F);
        describe(EntitySkeleton.class, SPECTRAL_DUST, 0, 0.04F);
        describe(EntityZombie.class, SPECTRAL_DUST, 0, 0.03F);
        describe(EntityWitch.class, getItem("witchhand", 1), 0.33F, 0.5F);
        MobDrops.describe(
            EntityWolf.class,
            MobDrop.of(getItem("wolfhead", 1))
                .chance(1F / 12));
        MobDrops.describe(
            EntitySheep.class,
            MobDrop.of(getIngredient(MUTTON))
                .chance(0.75F)
                .when("emi.retromcrenewed.drop.werewolf", event -> true));
        MobDrops.describe(
            find("EntityNightmare"),
            MobDrop.of(getIngredient(MELLIFLUOUS_HUNGER))
                .count(1, 2)
                .when("emi.retromcrenewed.drop.dream", event -> true));
        MobDrops.describe(find("EntityFollower"), MobDrop.of(getIngredient(HEART_OF_GOLD)));
    }

    private static Class<? extends EntityLivingBase> find(String name) {
        return Reading.find("com.emoniph.witchery.entity." + name)
            .asSubclass(EntityLivingBase.class);
    }

    private static void describe(Class<? extends EntityLivingBase> mob, int ingredient, float chance, float byKnife) {
        describe(mob, getIngredient(ingredient), chance, byKnife);
    }

    private static void describe(Class<? extends EntityLivingBase> mob, ItemStack item, float chance, float byKnife) {
        if (chance > 0) MobDrops.describe(
            mob,
            MobDrop.of(item)
                .chance(chance));
        MobDrops.describe(
            mob,
            MobDrop.of(item)
                .chance(byKnife)
                .when("emi.retromcrenewed.drop.arthana", event -> true));
    }

    private static ItemStack getIngredient(int damage) {
        ItemStack stack = getItem("ingredient", 1);
        stack.setItemDamage(damage);
        return stack;
    }

    @Override
    public void register(EmiRegistry registry) {
        registerBrazier(registry);
        EmiStack station = EmiStack.of(getItem("circle", 1));
        EmiRecipeCategory category = new EmiRecipeCategory(
            new ResourceLocation(MOD, "rites"),
            station,
            station,
            EmiRecipeSorting.none());
        registry.addCategory(category);
        registry.addWorkstation(category, station);
        for (Object ritual : Reading.<List<?>>call(Reading.callStatic(RITES, "instance"), "getRituals"))
            registry.addRecipe(read(category, ritual));
    }

    private static void registerBrazier(EmiRegistry registry) {
        EmiStack station = EmiStack.of(getItem("brazier", 1));
        EmiRecipeCategory category = new EmiRecipeCategory(
            new ResourceLocation(MOD, "brazier"),
            station,
            station,
            EmiRecipeSorting.none());
        registry.addCategory(category);
        registry.addWorkstation(category, station);
        for (Object burnt : Reading
            .<List<?>>get(Reading.callStatic("com.emoniph.witchery.crafting.BrazierRecipes", "instance"), "recipes")) {
            String key = Reading.get(burnt, "unlocalizedName");
            RiteEmiRecipe recipe = new RiteEmiRecipe(
                category,
                new ResourceLocation(MOD, "/brazier/" + key),
                StatCollector.translateToLocal(key + ".name"),
                StatCollector.canTranslate(key + ".desc") ? StatCollector.translateToLocal(key + ".desc") : "");
            for (ItemStack item : Reading.<ItemStack[]>get(burnt, "items")) recipe.addItem(EmiStack.of(item), false);
            registry.addRecipe(recipe);
        }
    }

    private static ItemStack getItem(String name, int count) {
        return new ItemStack((Item) Item.itemRegistry.getObject(MOD + ":" + name), count);
    }

    private static RiteEmiRecipe read(EmiRecipeCategory category, Object ritual) {
        // The rest of the text says what the rite does.
        String[] text = Reading.<String>call(ritual, "getLocalizedName")
            .split("\n", 2);
        RiteEmiRecipe recipe = new RiteEmiRecipe(
            category,
            new ResourceLocation(MOD, "/rite/" + (Reading.<Byte>get(ritual, "ritualID") & 0xFF)),
            text[0],
            text.length > 1 ? text[1].trim() : "");
        addSacrifice(recipe, Reading.get(ritual, "initialSacrifice"));
        for (Object circle : Reading.<Object[]>get(ritual, "circles")) for (String chalk : CHALKS) {
            int glyphs = Reading.<Integer>get(circle, "num" + chalk + "Glyphs");
            if (glyphs > 0) recipe.addCircle(EmiStack.of(getItem("chalk" + chalk.toLowerCase(Locale.ROOT), glyphs)));
        }
        List<String> times = new ArrayList<>();
        for (Object trait : Reading.<Iterable<?>>get(ritual, "traits")) times.add(
            StatCollector.translateToLocal(
                "emi.retromcrenewed.rite." + trait.toString()
                    .toLowerCase(Locale.ROOT)));
        for (String time : times) recipe.addLine(Text.literal(time));
        Object rite = Reading.get(ritual, "rite");
        if (rite.getClass()
            .getSimpleName()
            .equals("RiteSummonItem")) recipe.setResult(EmiStack.of(Reading.<ItemStack>get(rite, "itemToSummon")));
        return recipe;
    }

    /** The kinds of sacrifice are told apart by their fields, because some extend others. */
    private static void addSacrifice(RiteEmiRecipe recipe, Object sacrifice) {
        String kind = sacrifice.getClass()
            .getSimpleName();
        switch (kind) {
            case "SacrificeMultiple" -> {
                for (Object part : Reading.<Object[]>get(sacrifice, "sacrifices")) addSacrifice(recipe, part);
            }
            case "SacrificeItem", "SacrificeOptionalItem" -> {
                for (ItemStack item : Reading.<ItemStack[]>get(sacrifice, "itemstacks"))
                    recipe.addItem(EmiStack.of(item), kind.contains("Optional"));
            }
            case "SacrificePower" -> recipe.addLine(
                Text.translatable(
                    "emi.retromcrenewed.rite.power",
                    Math.round(Reading.<Float>get(sacrifice, "powerRequired"))));
            case "SacrificeLiving" -> {
                Class<? extends Entity> victim = Reading.get(sacrifice, "entityLivingClass");
                Object id = EntityList.classToStringMapping.get(victim);
                recipe.addLine(
                    Text.translatable(
                        "emi.retromcrenewed.rite.victim",
                        StatCollector.translateToLocal("entity." + id + ".name")));
            }
            default -> {}
        }
    }
}
