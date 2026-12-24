package com.marrybye.retromcrenewed.modules.ocean.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.enchantment.EnchantmentIds;
import com.marrybye.retromcrenewed.common.registry.ModTabs;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.OceanModule;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityAquaFish;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityGuardian;

public final class TridentEnchantments {

    public static Enchantment loyalty;
    public static Enchantment impaling;
    public static Enchantment riptide;
    public static Enchantment channeling;

    private TridentEnchantments() {}

    public static void init() {
        // Costs and weights match the modern enchantment data files.
        loyalty = create("loyalty", OceanConfig.loyaltyId, 5, 3, 12, 7, 50, 0);
        impaling = create("impaling", OceanConfig.impalingId, 2, 5, 1, 8, 21, 8);
        riptide = create("riptide", OceanConfig.riptideId, 2, 3, 17, 7, 50, 0);
        channeling = create("channeling", OceanConfig.channelingId, 1, 1, 25, 0, 50, 0);
        // The ids stay the same in the next start, whatever other mods register.
        if (loyalty != null) OceanConfig.loyaltyId = loyalty.effectId;
        if (impaling != null) OceanConfig.impalingId = impaling.effectId;
        if (riptide != null) OceanConfig.riptideId = riptide.effectId;
        if (channeling != null) OceanConfig.channelingId = channeling.effectId;
        OceanConfig.save();
    }

    private static Enchantment create(String name, int wantedId, int weight, int maxLevel, int minBase, int minStep,
        int maxBase, int maxStep) {
        int id = EnchantmentIds.allocate(wantedId);
        if (id < 0) {
            OceanModule.LOG.error("No free enchantment id for {}, the enchantment is not available.", name);
            return null;
        }
        if (wantedId >= 0 && id != wantedId) {
            OceanModule.LOG.warn("Enchantment id {} is taken, {} uses {}.", wantedId, name, id);
        }
        Enchantment enchantment = new EnchantmentTrident(
            id,
            weight,
            "retromcrenewed." + name,
            maxLevel,
            minBase,
            minStep,
            maxBase,
            maxStep);
        Enchantment.addToBookList(enchantment);
        ModTabs.NATURE.addBook(enchantment);
        return enchantment;
    }

    public static int level(Enchantment enchantment, ItemStack stack) {
        if (enchantment == null || stack == null) return 0;
        return EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, stack);
    }

    public static int loyalty(ItemStack stack) {
        return level(loyalty, stack);
    }

    public static int impaling(ItemStack stack) {
        return level(impaling, stack);
    }

    public static int riptide(ItemStack stack) {
        return level(riptide, stack);
    }

    public static int channeling(ItemStack stack) {
        return level(channeling, stack);
    }

    /**
     * 26.4's {@code #minecraft:aquatic} (the only entry in {@code #minecraft:sensitive_to_impaling}) covers water
     * mobs, fish and guardians, but not drowned. 1.7.10 has no entity tags, so the matching mod and vanilla classes
     * stand in for the tag.
     */
    public static boolean isAquatic(Entity entity) {
        return entity instanceof EntityWaterMob || entity instanceof EntityAquaFish || entity instanceof EntityGuardian;
    }

}
