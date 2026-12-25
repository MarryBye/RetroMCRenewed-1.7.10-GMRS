package com.marrybye.retromcrenewed.modules.nether.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.SoulSpeed;
import com.marrybye.retromcrenewed.modules.potions.PotionItems;
import com.marrybye.retromcrenewed.modules.spears.SpearsModule;

/** What piglins think of items: the item tags of 26.4 and the table of what they give for gold. */
public final class PiglinItems {

    private static final int FIRE_RESISTANCE = 8195;
    private static final int SPLASH_FIRE_RESISTANCE = 16387;

    private static final Set<Block> GUARDED = new HashSet<>();

    private PiglinItems() {}

    public static boolean isCurrency(ItemStack stack) {
        return stack != null && stack.getItem() == Items.gold_ingot;
    }

    /** The tag piglin_loved. Whatever other mods call gold in the ore dictionary counts as well. */
    public static boolean isLoved(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        if (item == Items.gold_ingot || item == Items.clock
            || item == Items.golden_carrot
            || item == Items.speckled_melon
            || item == Items.golden_apple
            || item == Items.golden_horse_armor
            || item == SpearsModule.golden
            || item == Items.golden_sword
            || item == Items.golden_pickaxe
            || item == Items.golden_shovel
            || item == Items.golden_axe
            || item == Items.golden_hoe
            || item == Item.getItemFromBlock(Blocks.gold_block)
            || item == Item.getItemFromBlock(Blocks.light_weighted_pressure_plate)
            || item == Item.getItemFromBlock(NetherBlocks.gildedBlackstone)
            || isGoldArmor(stack)) return true;
        for (int id : OreDictionary.getOreIDs(stack)) {
            String name = OreDictionary.getOreName(id);
            if (name.equals("ingotGold") || name.equals("oreGold")
                || name.equals("oreNetherGold")
                || name.equals("blockGold")
                || name.equals("rawGold")) return true;
        }
        return false;
    }

    public static boolean isGoldArmor(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemArmor armor
            && armor.getArmorMaterial() == ItemArmor.ArmorMaterial.GOLD;
    }

    public static boolean wearsGold(EntityLivingBase entity) {
        for (int slot = 1; slot < 5; ++slot) if (isGoldArmor(entity.getEquipmentInSlot(slot))) return true;
        return false;
    }

    static boolean isFood(ItemStack stack) {
        return stack.getItem() == Items.porkchop || stack.getItem() == Items.cooked_porkchop;
    }

    static boolean isRepellent(ItemStack stack) {
        return isRepellent(Block.getBlockFromItem(stack.getItem()));
    }

    /** The block tag piglin_repellents. */
    static boolean isRepellent(Block block) {
        return block == NetherBlocks.soulFire || block == NetherBlocks.soulTorch
            || block == ModernBlocks.findBlock("soul_lantern")
            || block == ModernBlocks.findBlock("soul_campfire");
    }

    /** For chests of other modules. */
    public static void addGuarded(Block block) {
        GUARDED.add(block);
    }

    /** The block tag guarded_by_piglins, without what 1.7.10 does not have. */
    public static boolean isGuarded(Block block, int meta) {
        if (block == Blocks.gold_block || block == Blocks.gold_ore
            || block == Blocks.chest
            || block == Blocks.trapped_chest
            || block == Blocks.ender_chest
            || block == NetherBlocks.netherGoldOre
            || block == NetherBlocks.gildedBlackstone
            || GUARDED.contains(block)) return true;
        Item item = Item.getItemFromBlock(block);
        return item != null && isLoved(new ItemStack(item, 1, block.damageDropped(meta)))
            && block != Blocks.light_weighted_pressure_plate;
    }

    /** gameplay/piglin_bartering of 26.4 with its weights. */
    static List<ItemStack> barter(Random random) {
        List<ItemStack> items = new ArrayList<>();
        int weight = random.nextInt(469);
        if ((weight -= 5) < 0) items.add(enchant(new ItemStack(Items.enchanted_book), random));
        else if ((weight -= 8) < 0) items.add(enchant(new ItemStack(Items.iron_boots), random));
        else if ((weight -= 8) < 0) items.add(new ItemStack(Items.potionitem, 1, FIRE_RESISTANCE));
        else if ((weight -= 8) < 0) items.add(new ItemStack(Items.potionitem, 1, SPLASH_FIRE_RESISTANCE));
        else if ((weight -= 10) < 0) items.add(new ItemStack(Items.potionitem));
        else if ((weight -= 10) < 0) items.add(some(MaterialItems.ironNugget, random, 10, 36));
        else if ((weight -= 10) < 0) items.add(some(Items.ender_pearl, random, 2, 4));
        else if ((weight -= 10) < 0) items.add(new ItemStack(NetherBlocks.driedGhast));
        else if ((weight -= 20) < 0) items.add(some(Items.string, random, 3, 9));
        else if ((weight -= 20) < 0) items.add(some(Items.quartz, random, 5, 12));
        else if ((weight -= 40) < 0) items.add(new ItemStack(Blocks.obsidian));
        else if ((weight -= 40) < 0) items.add(some(NetherBlocks.cryingObsidian, random, 1, 3));
        else if ((weight -= 40) < 0) items.add(new ItemStack(Items.fire_charge));
        else if ((weight -= 40) < 0) items.add(some(Items.leather, random, 2, 4));
        else if ((weight -= 40) < 0) items.add(some(Blocks.soul_sand, random, 2, 8));
        else if ((weight -= 40) < 0) items.add(some(Items.netherbrick, random, 2, 8));
        else if ((weight -= 40) < 0) items.add(some(PotionItems.spectralArrow, random, 6, 12));
        else if (weight < 40) items.add(some(Blocks.gravel, random, 8, 16));
        else items.add(some(NetherBlocks.blackstone, random, 8, 16));
        return items;
    }

    private static ItemStack some(Item item, Random random, int min, int max) {
        return new ItemStack(item, min + random.nextInt(max - min + 1));
    }

    private static ItemStack some(Block block, Random random, int min, int max) {
        return some(Item.getItemFromBlock(block), random, min, max);
    }

    private static ItemStack enchant(ItemStack stack, Random random) {
        if (SoulSpeed.enchantment == null) return new ItemStack(Items.iron_boots);
        int level = 1 + random.nextInt(SoulSpeed.enchantment.getMaxLevel());
        if (stack.getItem() == Items.enchanted_book)
            Items.enchanted_book.addEnchantment(stack, new EnchantmentData(SoulSpeed.enchantment, level));
        else stack.addEnchantment(SoulSpeed.enchantment, level);
        return stack;
    }
}
