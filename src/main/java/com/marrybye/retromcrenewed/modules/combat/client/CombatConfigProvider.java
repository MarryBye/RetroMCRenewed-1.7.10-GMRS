package com.marrybye.retromcrenewed.modules.combat.client;

import java.util.ArrayList;
import java.util.List;

import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.combat.AttackIndicatorMode;
import com.marrybye.retromcrenewed.modules.combat.CombatConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class CombatConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModule() {
        return "combat";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.DIAMOND_SWORD;
    }

    @Override
    public String getTitleKey() {
        return "config.retromcrenewed.combat.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory client = builder
            .category("client", "config.retromcrenewed.combat.category.client", UiIcons.COMPASS);
        builder.enumCycle(
            client,
            "config.retromcrenewed.combat.attackIndicatorMode",
            "config.retromcrenewed.combat.attackIndicatorMode.tooltip",
            () -> CombatConfig.attackIndicatorMode,
            value -> CombatConfig.attackIndicatorMode = value,
            AttackIndicatorMode.CROSSHAIR,
            AttackIndicatorMode.values());
        builder.bool(
            client,
            "config.retromcrenewed.combat.enableModernHealthHud",
            "config.retromcrenewed.combat.enableModernHealthHud.tooltip",
            () -> CombatConfig.enableModernHealthHud,
            value -> CombatConfig.enableModernHealthHud = value,
            true);
        builder.bool(
            client,
            "config.retromcrenewed.combat.enableItemReequipAnimation",
            "config.retromcrenewed.combat.enableItemReequipAnimation.tooltip",
            () -> CombatConfig.enableItemReequipAnimation,
            value -> CombatConfig.enableItemReequipAnimation = value,
            true);
        builder.bool(
            client,
            "config.retromcrenewed.combat.enableDebugLogging",
            "config.retromcrenewed.combat.enableDebugLogging.tooltip",
            () -> CombatConfig.enableDebugLogging,
            value -> CombatConfig.enableDebugLogging = value,
            false);

        MbConfigCategory combat = builder
            .category("combat", "config.retromcrenewed.combat.category.combat", UiIcons.DIAMOND_SWORD);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableAttackCooldown",
            "config.retromcrenewed.combat.enableAttackCooldown.tooltip",
            () -> CombatConfig.enableAttackCooldown,
            value -> CombatConfig.enableAttackCooldown = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableSweepAttack",
            "config.retromcrenewed.combat.enableSweepAttack.tooltip",
            () -> CombatConfig.enableSweepAttack,
            value -> CombatConfig.enableSweepAttack = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableDamageScaling",
            "config.retromcrenewed.combat.enableDamageScaling.tooltip",
            () -> CombatConfig.enableDamageScaling,
            value -> CombatConfig.enableDamageScaling = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableKnockbackScaling",
            "config.retromcrenewed.combat.enableKnockbackScaling.tooltip",
            () -> CombatConfig.enableKnockbackScaling,
            value -> CombatConfig.enableKnockbackScaling = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableAirSwingCooldown",
            "config.retromcrenewed.combat.enableAirSwingCooldown.tooltip",
            () -> CombatConfig.enableAirSwingCooldown,
            value -> CombatConfig.enableAirSwingCooldown = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableItemSwitchCooldown",
            "config.retromcrenewed.combat.enableItemSwitchCooldown.tooltip",
            () -> CombatConfig.enableItemSwitchCooldown,
            value -> CombatConfig.enableItemSwitchCooldown = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableWeaponDamageRebalance",
            "config.retromcrenewed.combat.enableWeaponDamageRebalance.tooltip",
            () -> CombatConfig.enableWeaponDamageRebalance,
            value -> CombatConfig.enableWeaponDamageRebalance = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableModernArmorSystem",
            "config.retromcrenewed.combat.enableModernArmorSystem.tooltip",
            () -> CombatConfig.enableModernArmorSystem,
            value -> CombatConfig.enableModernArmorSystem = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.disableSwordBlocking",
            "config.retromcrenewed.combat.disableSwordBlocking.tooltip",
            () -> CombatConfig.disableSwordBlocking,
            value -> CombatConfig.disableSwordBlocking = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableModernSharpness",
            "config.retromcrenewed.combat.enableModernSharpness.tooltip",
            () -> CombatConfig.enableModernSharpness,
            value -> CombatConfig.enableModernSharpness = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableModernProtection",
            "config.retromcrenewed.combat.enableModernProtection.tooltip",
            () -> CombatConfig.enableModernProtection,
            value -> CombatConfig.enableModernProtection = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.enableSwingThroughGrass",
            "config.retromcrenewed.combat.enableSwingThroughGrass.tooltip",
            () -> CombatConfig.enableSwingThroughGrass,
            value -> CombatConfig.enableSwingThroughGrass = value,
            true);
        builder.bool(
            combat,
            "config.retromcrenewed.combat.swingThroughLeaves",
            "config.retromcrenewed.combat.swingThroughLeaves.tooltip",
            () -> CombatConfig.swingThroughLeaves,
            value -> CombatConfig.swingThroughLeaves = value,
            false);
        builder.string(
            combat,
            "config.retromcrenewed.combat.swingThroughCustomBlocks",
            "config.retromcrenewed.combat.swingThroughCustomBlocks.tooltip",
            () -> join(CombatConfig.swingThroughCustomBlocks),
            value -> CombatConfig.swingThroughCustomBlocks = split(value),
            "");

        MbConfigCategory shield = builder
            .category("shield", "config.retromcrenewed.combat.category.shield", UiIcons.CRAFTING_TABLE);
        builder.bool(
            shield,
            "config.retromcrenewed.combat.enableShield",
            "config.retromcrenewed.combat.enableShield.tooltip",
            () -> CombatConfig.enableShield,
            value -> CombatConfig.enableShield = value,
            true);
        builder.bool(
            shield,
            "config.retromcrenewed.combat.enableShieldTuckAway",
            "config.retromcrenewed.combat.enableShieldTuckAway.tooltip",
            () -> CombatConfig.enableShieldTuckAway,
            value -> CombatConfig.enableShieldTuckAway = value,
            true);
        builder.integer(
            shield,
            "config.retromcrenewed.combat.shieldBlockDelayTicks",
            "config.retromcrenewed.combat.shieldBlockDelayTicks.tooltip",
            () -> CombatConfig.shieldBlockDelayTicks,
            value -> CombatConfig.shieldBlockDelayTicks = value,
            5,
            0,
            40);
        builder.decimal(
            shield,
            "config.retromcrenewed.combat.shieldDamageReduction",
            "config.retromcrenewed.combat.shieldDamageReduction.tooltip",
            () -> CombatConfig.shieldDamageReduction,
            value -> CombatConfig.shieldDamageReduction = value,
            1.0F,
            0.0F,
            1.0F,
            0.05F);
        builder.integer(
            shield,
            "config.retromcrenewed.combat.shieldDisableDurationTicks",
            "config.retromcrenewed.combat.shieldDisableDurationTicks.tooltip",
            () -> CombatConfig.shieldDisableDurationTicks,
            value -> CombatConfig.shieldDisableDurationTicks = value,
            100,
            0,
            600);
        builder.bool(
            shield,
            "config.retromcrenewed.combat.axeAlwaysDisablesShield",
            "config.retromcrenewed.combat.axeAlwaysDisablesShield.tooltip",
            () -> CombatConfig.axeAlwaysDisablesShield,
            value -> CombatConfig.axeAlwaysDisablesShield = value,
            true);
        builder.string(
            shield,
            "config.retromcrenewed.combat.customTwoHandedWeapons",
            "config.retromcrenewed.combat.customTwoHandedWeapons.tooltip",
            () -> join(CombatConfig.customTwoHandedWeapons),
            value -> CombatConfig.customTwoHandedWeapons = split(value),
            "");
        builder.string(
            shield,
            "config.retromcrenewed.combat.customRangedWeapons",
            "config.retromcrenewed.combat.customRangedWeapons.tooltip",
            () -> join(CombatConfig.customRangedWeapons),
            value -> CombatConfig.customRangedWeapons = split(value),
            "");

        MbConfigCategory enchantments = builder
            .category("enchantments", "config.retromcrenewed.combat.category.enchantments", UiIcons.BOOK_ENCHANTED);
        builder.bool(
            enchantments,
            "config.retromcrenewed.combat.enableSweepingEdgeEnchantment",
            "config.retromcrenewed.combat.enableSweepingEdgeEnchantment.tooltip",
            () -> CombatConfig.enableSweepingEdgeEnchantment,
            value -> CombatConfig.enableSweepingEdgeEnchantment = value,
            true);
        builder.integer(
            enchantments,
            "config.retromcrenewed.combat.sweepingEdgeEnchantmentId",
            "config.retromcrenewed.combat.sweepingEdgeEnchantmentId.tooltip",
            () -> CombatConfig.sweepingEdgeEnchantmentId,
            value -> CombatConfig.sweepingEdgeEnchantmentId = value,
            74,
            0,
            CombatConfig.getMaxEnchantmentId());
        builder.bool(
            enchantments,
            "config.retromcrenewed.combat.enableMendingEnchantment",
            "config.retromcrenewed.combat.enableMendingEnchantment.tooltip",
            () -> CombatConfig.enableMendingEnchantment,
            value -> CombatConfig.enableMendingEnchantment = value,
            true);
        builder.integer(
            enchantments,
            "config.retromcrenewed.combat.mendingEnchantmentId",
            "config.retromcrenewed.combat.mendingEnchantmentId.tooltip",
            () -> CombatConfig.mendingEnchantmentId,
            value -> CombatConfig.mendingEnchantmentId = value,
            75,
            0,
            CombatConfig.getMaxEnchantmentId());

        MbConfigCategory hunger = builder
            .category("hunger", "config.retromcrenewed.combat.category.hunger", UiIcons.PORKCHOP);
        builder.bool(
            hunger,
            "config.retromcrenewed.combat.enableModernHungerRegen",
            "config.retromcrenewed.combat.enableModernHungerRegen.tooltip",
            () -> CombatConfig.enableModernHungerRegen,
            value -> CombatConfig.enableModernHungerRegen = value,
            true);
        builder.bool(
            hunger,
            "config.retromcrenewed.combat.enableModernHungerExhaustion",
            "config.retromcrenewed.combat.enableModernHungerExhaustion.tooltip",
            () -> CombatConfig.enableModernHungerExhaustion,
            value -> CombatConfig.enableModernHungerExhaustion = value,
            true);
        builder.integer(
            hunger,
            "config.retromcrenewed.combat.fastRegenTickInterval",
            "config.retromcrenewed.combat.fastRegenTickInterval.tooltip",
            () -> CombatConfig.fastRegenTickInterval,
            value -> CombatConfig.fastRegenTickInterval = value,
            10,
            1,
            1000);
        builder.integer(
            hunger,
            "config.retromcrenewed.combat.normalRegenTickInterval",
            "config.retromcrenewed.combat.normalRegenTickInterval.tooltip",
            () -> CombatConfig.normalRegenTickInterval,
            value -> CombatConfig.normalRegenTickInterval = value,
            80,
            1,
            1000);
        builder.integer(
            hunger,
            "config.retromcrenewed.combat.starveTickInterval",
            "config.retromcrenewed.combat.starveTickInterval.tooltip",
            () -> CombatConfig.starveTickInterval,
            value -> CombatConfig.starveTickInterval = value,
            80,
            1,
            1000);
        builder.decimal(
            hunger,
            "config.retromcrenewed.combat.fastRegenExhaustion",
            "config.retromcrenewed.combat.fastRegenExhaustion.tooltip",
            () -> CombatConfig.fastRegenExhaustion,
            value -> CombatConfig.fastRegenExhaustion = value,
            6.0F,
            0.1F,
            40.0F,
            0.1F);
        builder.decimal(
            hunger,
            "config.retromcrenewed.combat.normalRegenExhaustion",
            "config.retromcrenewed.combat.normalRegenExhaustion.tooltip",
            () -> CombatConfig.normalRegenExhaustion,
            value -> CombatConfig.normalRegenExhaustion = value,
            6.0F,
            0.1F,
            40.0F,
            0.1F);
        builder.integer(
            hunger,
            "config.retromcrenewed.combat.fastRegenMinFood",
            "config.retromcrenewed.combat.fastRegenMinFood.tooltip",
            () -> CombatConfig.fastRegenMinFood,
            value -> CombatConfig.fastRegenMinFood = value,
            20,
            1,
            20);
        builder.integer(
            hunger,
            "config.retromcrenewed.combat.normalRegenMinFood",
            "config.retromcrenewed.combat.normalRegenMinFood.tooltip",
            () -> CombatConfig.normalRegenMinFood,
            value -> CombatConfig.normalRegenMinFood = value,
            18,
            1,
            20);

        MbConfigCategory weapons = builder
            .category("weapons", "config.retromcrenewed.combat.category.weapons", UiIcons.DIAMOND_SWORD);
        builder.string(
            weapons,
            "config.retromcrenewed.combat.customWeaponSpeeds",
            "config.retromcrenewed.combat.customWeaponSpeeds.tooltip",
            () -> join(CombatConfig.customWeaponSpeeds),
            value -> CombatConfig.customWeaponSpeeds = split(value),
            "");
        builder.string(
            weapons,
            "config.retromcrenewed.combat.customWeaponDamages",
            "config.retromcrenewed.combat.customWeaponDamages.tooltip",
            () -> join(CombatConfig.customWeaponDamages),
            value -> CombatConfig.customWeaponDamages = split(value),
            "");
        builder.string(
            weapons,
            "config.retromcrenewed.combat.customSweepItems",
            "config.retromcrenewed.combat.customSweepItems.tooltip",
            () -> join(CombatConfig.customSweepItems),
            value -> CombatConfig.customSweepItems = split(value),
            "");

        builder.onSave(CombatConfig::saveConfig);
    }

    private static String join(String[] entries) {
        if (entries == null || entries.length == 0) return "";
        StringBuilder text = new StringBuilder();
        for (String entry : entries) {
            if (entry == null || entry.trim()
                .isEmpty()) continue;
            if (text.length() > 0) text.append("; ");
            text.append(entry.trim());
        }
        return text.toString();
    }

    private static String[] split(String text) {
        if (text == null || text.trim()
            .isEmpty()) {
            return new String[0];
        }

        String[] parts = text.split(";");
        List<String> entries = new ArrayList<String>();
        for (String part : parts) {
            String entry = part.trim();
            if (!entry.isEmpty()) entries.add(entry);
        }
        return entries.toArray(new String[0]);
    }
}
