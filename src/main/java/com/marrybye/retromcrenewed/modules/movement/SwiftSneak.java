package com.marrybye.retromcrenewed.modules.movement;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.enchantment.EnchantmentIds;

/**
 * The enchantment swift_sneak of 26.4. There only ancient cities have it, which do not exist here: librarians sell it,
 * and it is among the books in the chests of 1.7.10.
 */
public final class SwiftSneak {

    /** Speed while sneaking, as a part of the speed while walking. */
    private static final double SPEED = 0.3D;
    private static final double SPEED_PER_LEVEL = 0.15D;
    private static final int LEGGINGS = 2;

    private static Enchantment enchantment;

    private SwiftSneak() {}

    static void init() {
        int id = EnchantmentIds.allocate(MovementConfig.swiftSneakId);
        if (id < 0) return;
        MovementConfig.swiftSneakId = id;
        MovementConfig.save();
        enchantment = new Enchantment(id, 1, EnumEnchantmentType.armor_legs) {

            @Override
            public int getMaxLevel() {
                return 3;
            }

            @Override
            public int getMinEnchantability(int level) {
                return 25 * level;
            }

            @Override
            public int getMaxEnchantability(int level) {
                return getMinEnchantability(level) + 50;
            }

            /** A treasure: never from the enchanting table. */
            @Override
            public boolean canApplyAtEnchantingTable(ItemStack stack) {
                return false;
            }

            @Override
            public boolean isAllowedOnBooks() {
                return false;
            }
        }.setName("retromcrenewed.swift_sneak");
        Enchantment.addToBookList(enchantment);
    }

    /** The attribute sneaking_speed. */
    public static double getSpeed(EntityLivingBase entity) {
        ItemStack leggings = entity.getEquipmentInSlot(LEGGINGS);
        int level = enchantment == null || leggings == null ? 0
            : EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, leggings);
        return Math.min(1, SPEED + SPEED_PER_LEVEL * level);
    }
}
