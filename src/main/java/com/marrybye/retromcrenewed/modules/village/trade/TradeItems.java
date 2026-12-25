package com.marrybye.retromcrenewed.modules.village.trade;

import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.banners.Banners;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.combat.CombatModule;
import com.marrybye.retromcrenewed.modules.potions.PotionItems;
import com.marrybye.retromcrenewed.modules.potions.PotionType;
import com.marrybye.retromcrenewed.modules.village.item.VillageItems;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;

/**
 * Items of newer versions that villagers trade. What the mod does not have yet is replaced by a similar item of 1.7.10,
 * and the replacement here is all that has to change once it does.
 */
public final class TradeItems {

    private TradeItems() {}

    /** Item of a newer version, or the fallback. */
    public static ItemStack getModern(String name, int count, ItemStack fallback) {
        ItemStack own = ModernBlocks.getStack(name, count);
        return own != null ? own : fallback;
    }

    public static ItemStack getSweetBerries(int count) {
        return getModern("sweet_berries", count, new ItemStack(Items.apple, count));
    }

    public static ItemStack getSuspiciousStew(int count) {
        return new ItemStack(Items.mushroom_stew, count);
    }

    public static ItemStack getRawRabbit(int count) {
        return new ItemStack(AnimalItems.rabbit, count);
    }

    public static ItemStack getRabbitFoot(int count) {
        return new ItemStack(AnimalItems.rabbitFoot, count);
    }

    public static ItemStack getRabbitHide(int count) {
        return new ItemStack(AnimalItems.rabbitHide, count);
    }

    public static ItemStack getRabbitStew(int count) {
        return new ItemStack(AnimalItems.rabbitStew, count);
    }

    public static ItemStack getRawMutton(int count) {
        return new ItemStack(AnimalItems.mutton, count);
    }

    public static ItemStack getCookedMutton(int count) {
        return new ItemStack(AnimalItems.cookedMutton, count);
    }

    public static ItemStack getLantern(int count) {
        return getModern("lantern", count, new ItemStack(Blocks.torch, count * 4));
    }

    public static ItemStack getCampfire(int count) {
        return getModern("campfire", count, new ItemStack(Blocks.torch, count * 4));
    }

    public static ItemStack getCrossbow(int count) {
        return VillageItems.createCrossbow(count);
    }

    public static ItemStack getBell(int count) {
        return new ItemStack(WorkstationBlocks.bell != null ? WorkstationBlocks.bell : Blocks.gold_block, count);
    }

    public static ItemStack getBanner(int count, int colorMeta) {
        return new ItemStack(Banners.getItem(), count, colorMeta);
    }

    public static ItemStack getShield(int count) {
        return CombatModule.shield != null ? new ItemStack(CombatModule.shield, count)
            : new ItemStack(Items.iron_chestplate, count);
    }

    public static ItemStack getGranite(int count) {
        return getModern("granite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getDiorite(int count) {
        return getModern("diorite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getAndesite(int count) {
        return getModern("andesite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getPolishedGranite(int count) {
        return getModern("polished_granite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getPolishedDiorite(int count) {
        return getModern("polished_diorite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getPolishedAndesite(int count) {
        return getModern("polished_andesite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getBeetroot(int count) {
        return getModern("beetroot", count, new ItemStack(Items.carrot, count));
    }

    public static ItemStack getLeatherHorseArmor(int count) {
        return new ItemStack(Items.lead, 2);
    }

    public static ItemStack getTippedArrow(int count) {
        List<ItemStack> all = PotionType.all(PotionItems.tippedArrow);
        ItemStack arrow = all.get((int) (Math.random() * all.size()));
        arrow.stackSize = count;
        return arrow;
    }
}
