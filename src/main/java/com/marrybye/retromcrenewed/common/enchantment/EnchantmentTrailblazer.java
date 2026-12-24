package com.marrybye.retromcrenewed.common.enchantment;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.EntityLivingBase;

/** Chestplate enchantment that takes away a part of the slowdown in leaves and powder snow. */
public final class EnchantmentTrailblazer extends Enchantment {

    public static final int DEFAULT_ID = 120;

    private static final int CHESTPLATE_SLOT = 3;
    /** Share of the slowdown every level removes. */
    private static final double REDUCTION_PER_LEVEL = 0.25D;
    /** Null while the enchantment is not registered. */
    private static Enchantment instance;

    private EnchantmentTrailblazer(int id) {
        super(id, 2, EnumEnchantmentType.armor_torso);
        setName("trailblazer");
    }

    /** A negative id turns the enchantment off. Returns the id in use, or -1. */
    public static int register(int id) {
        if (id < 0) return -1;
        int freeId = EnchantmentIds.allocate(id);
        if (freeId >= 0) {
            instance = new EnchantmentTrailblazer(freeId);
            addToBookList(instance);
        }
        return freeId;
    }

    /** Motion multiplier for an entity in leaves or powder snow; 1 means no slowdown. */
    public static double easeSlowdown(EntityLivingBase entity, double multiplier) {
        if (instance == null) return multiplier;
        int level = EnchantmentHelper
            .getEnchantmentLevel(instance.effectId, entity.getEquipmentInSlot(CHESTPLATE_SLOT));
        return 1.0D - (1.0D - multiplier) * Math.max(0.0D, 1.0D - REDUCTION_PER_LEVEL * level);
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinEnchantability(int level) {
        return 10 * level;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return getMinEnchantability(level) + 30;
    }
}
