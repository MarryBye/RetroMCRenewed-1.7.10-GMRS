package com.marrybye.retromcrenewed.modules.village.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;

import com.marrybye.retromcrenewed.common.registry.PotionIds;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;
import com.marrybye.retromcrenewed.modules.village.VillageModule;

/**
 * Registers the Bad Omen and Hero of the Village potion effects with safe, configurable free slot allocation. The
 * 1.7.10 potion array has 32 slots; a free slot is picked first and the array is expanded only if every slot is used.
 */
public final class VillagePotions {

    public static PotionBadOmen badOmen;
    public static PotionHeroOfTheVillage heroOfVillage;

    private static boolean initialized;

    private VillagePotions() {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            int badId = PotionIds.allocate("badOmen", VillageConfig.badOmenPotionId);
            if (badId >= 0) {
                badOmen = new PotionBadOmen(badId);
                VillageConfig.badOmenPotionId = badId;
            } else {
                VillageModule.LOG.error("Could not allocate a potion id for Bad Omen");
            }
            int heroId = PotionIds.allocate("heroOfTheVillage", VillageConfig.heroOfVillagePotionId);
            if (heroId >= 0) {
                heroOfVillage = new PotionHeroOfTheVillage(heroId);
                VillageConfig.heroOfVillagePotionId = heroId;
            } else {
                VillageModule.LOG.error("Could not allocate a potion id for Hero of the Village");
            }
            VillageConfig.saveAllocatedIds();
            VillageModule.LOG.debug(
                "Registered potions: badOmen={}, heroOfVillage={}",
                badOmen != null ? badOmen.id : -1,
                heroOfVillage != null ? heroOfVillage.id : -1);
        } catch (Throwable t) {
            VillageModule.LOG.error("Failed to register mod potions", t);
        }
    }

    public static double getHeroOfVillageModifier(EntityPlayer player) {
        if (player == null || heroOfVillage == null) {
            return 0.0D;
        }
        PotionEffect effect = player.getActivePotionEffect(heroOfVillage);
        if (effect == null) {
            return 0.0D;
        }
        return 0.3D + 0.0625D * effect.getAmplifier();
    }

    public static boolean hasHeroOfTheVillage(EntityLivingBase entity) {
        return entity != null && heroOfVillage != null && entity.isPotionActive(heroOfVillage);
    }

    public static int getBadOmenLevel(EntityLivingBase entity) {
        if (entity == null || badOmen == null) {
            return 0;
        }
        PotionEffect effect = entity.getActivePotionEffect(badOmen);
        return effect == null ? 0 : effect.getAmplifier() + 1;
    }

    public static void applyBadOmen(EntityPlayer player) {
        if (player == null || badOmen == null) {
            return;
        }
        int amplifier = 0;
        PotionEffect existing = player.getActivePotionEffect(badOmen);
        if (existing != null) {
            amplifier = Math.min(4, existing.getAmplifier() + 1);
        }
        player.addPotionEffect(new PotionEffect(badOmen.id, 120000, amplifier));
    }

    public static void applyHeroOfTheVillage(EntityPlayer player, int level) {
        if (player == null || heroOfVillage == null) {
            return;
        }
        int amplifier = Math.max(0, Math.min(4, level - 1));
        player.addPotionEffect(new PotionEffect(heroOfVillage.id, 48000, amplifier));
    }
}
