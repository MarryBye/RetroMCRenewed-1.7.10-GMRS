package com.marrybye.retromcrenewed.modules.village.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.enchantment.EnchantmentIds;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;
import com.marrybye.retromcrenewed.modules.village.VillageModule;

/** Quick Charge and Multishot of the crossbow. Values are those of the 26.4 enchantment definitions. */
public final class CrossbowEnchantments {

    public static Enchantment quickCharge;
    public static Enchantment multishot;

    private CrossbowEnchantments() {}

    public static void init() {
        int quickChargeId = EnchantmentIds.allocate(VillageConfig.quickChargeEnchantmentId);
        if (quickChargeId > 0) {
            quickCharge = new CrossbowEnchantment(quickChargeId, "quick_charge", 5, 3, 12, 20);
            VillageConfig.quickChargeEnchantmentId = quickChargeId;
        }
        int multishotId = EnchantmentIds.allocate(VillageConfig.multishotEnchantmentId);
        if (multishotId > 0) {
            multishot = new CrossbowEnchantment(multishotId, "multishot", 2, 1, 20, 0);
            VillageConfig.multishotEnchantmentId = multishotId;
        }
        if (quickCharge == null || multishot == null) {
            VillageModule.LOG.error("No free enchantment id left for the crossbow enchantments");
        }
        VillageConfig.saveAllocatedIds();
    }

    /** Adds the enchantment unless it could not be registered. */
    public static void add(ItemStack stack, Enchantment enchantment, int level) {
        if (enchantment != null) {
            stack.addEnchantment(enchantment, level);
        }
    }

    private static final class CrossbowEnchantment extends Enchantment {

        private final int maxLevel;
        private final int minCost;
        private final int costPerLevel;

        CrossbowEnchantment(int id, String name, int weight, int maxLevel, int minCost, int costPerLevel) {
            super(id, weight, EnumEnchantmentType.bow);
            this.setName("retromcrenewed." + name);
            this.maxLevel = maxLevel;
            this.minCost = minCost;
            this.costPerLevel = costPerLevel;
        }

        @Override
        public int getMaxLevel() {
            return this.maxLevel;
        }

        @Override
        public int getMinEnchantability(int level) {
            return this.minCost + (level - 1) * this.costPerLevel;
        }

        @Override
        public int getMaxEnchantability(int level) {
            return 50;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return VillageItems.isCrossbow(stack);
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            return VillageItems.isCrossbow(stack);
        }
    }
}
