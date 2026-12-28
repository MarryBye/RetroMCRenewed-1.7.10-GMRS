package com.marrybye.retromcrenewed.modules.village.trade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import com.marrybye.retromcrenewed.modules.village.world.VillageLoot;

/**
 * What the wandering trader has in 26.4: the trade sets buying, uncommon and common of
 * {@code trade_set/wandering_trader}.
 */
public final class WanderingTrades {

    /** One part of the offers. */
    public enum Pool {

        BUYING(2),
        UNCOMMON(2),
        COMMON(5);

        /** How many different offers of it a trader has. */
        public final int count;

        Pool(int count) {
            this.count = count;
        }

        /** Everything that it may be. */
        public List<MerchantRecipe> getAll(Random random) {
            switch (this) {
                case BUYING:
                    return createBuying();
                case UNCOMMON: {
                    List<MerchantRecipe> uncommon = read(UNCOMMON_OFFERS);
                    uncommon.add(sell(5, new ItemStack(Items.potionitem, 1, LONG_INVISIBILITY), 1));
                    uncommon.add(createPickaxe(random));
                    return uncommon;
                }
                default:
                    return read(COMMON_OFFERS);
            }
        }
    }

    private static final float MULTIPLIER = 0.05F;

    /** Per line: emeralds, number of items, how often, then the items. */
    private static final String[] COMMON_OFFERS = {
        "1 3 12 white_dye orange_dye magenta_dye light_blue_dye yellow_dye lime_dye pink_dye gray_dye light_gray_dye "
            + "cyan_dye purple_dye blue_dye brown_dye green_dye red_dye black_dye shelf_mushroom",
        "1 1 12 fern dandelion poppy allium azure_bluet red_tulip orange_tulip white_tulip pink_tulip oxeye_daisy "
            + "cornflower wheat_seeds beetroot_seeds pumpkin_seeds melon_seeds wildflowers tall_dry_grass",
        "5 1 8 acacia_sapling birch_sapling dark_oak_sapling jungle_sapling oak_sapling spruce_sapling cherry_sapling "
            + "pale_oak_sapling mangrove_propagule poplar_sapling",
        "3 1 8 cactus brain_coral_block bubble_coral_block fire_coral_block horn_coral_block tube_coral_block",
        "1 2 5 small_dripleaf pointed_dripstone sulfur_spike icicle rooted_dirt moss_block pale_moss_block",
        "3 1 4 tropical_fish_bucket pufferfish_bucket", "2 1 5 sea_pickle glowstone ice_crystal", "4 1 5 slime_ball",
        "5 1 5 nautilus_shell", "1 1 8 sugar_cane blue_orchid", "1 1 4 pumpkin", "3 1 12 kelp firefly_bush",
        "1 1 7 lily_of_the_valley open_eyeblossom", "1 3 4 vine pale_hanging_moss brown_mushroom red_mushroom",
        "1 5 2 lily_pad", "1 8 8 sand", "1 4 6 red_sand", "2 1 12 golden_dandelion", "1 1 5 name_tag" };
    private static final String[] UNCOMMON_OFFERS = { "1 1 6 packed_ice", "6 1 6 blue_ice", "1 4 2 gunpowder",
        "3 3 6 podzol",
        "1 8 4 acacia_log birch_log dark_oak_log jungle_log oak_log spruce_log cherry_log mangrove_log pale_oak_log "
            + "poplar_log" };
    /** 8 minutes of invisibility. */
    private static final int LONG_INVISIBILITY = 8270;

    private WanderingTrades() {}

    @SuppressWarnings("unchecked")
    public static MerchantRecipeList create(Random random) {
        MerchantRecipeList offers = new MerchantRecipeList();
        for (Pool pool : Pool.values()) offers.addAll(pick(pool.getAll(random), pool.count, random));
        return offers;
    }

    private static List<MerchantRecipe> pick(List<MerchantRecipe> all, int count, Random random) {
        Collections.shuffle(all, random);
        return all.subList(0, Math.min(count, all.size()));
    }

    private static List<MerchantRecipe> createBuying() {
        List<MerchantRecipe> offers = new ArrayList<>();
        offers.add(buy(new ItemStack(Items.potionitem), 1));
        offers.add(buy(new ItemStack(Items.water_bucket), 2));
        offers.add(buy(new ItemStack(Items.milk_bucket), 2));
        offers.add(buy(new ItemStack(Items.fermented_spider_eye), 3));
        offers.add(buy(new ItemStack(Items.baked_potato, 4), 1));
        offers.add(buy(new ItemStack(Blocks.hay_block), 1));
        return offers;
    }

    private static MerchantRecipe createPickaxe(Random random) {
        int level = 5 + random.nextInt(15);
        ItemStack pickaxe = EnchantmentHelper.addRandomEnchantment(random, new ItemStack(Items.iron_pickaxe), level);
        return TradeOfferFactory.buildRecipe(new ItemStack(Items.emerald, 1 + level), null, pickaxe, 1, 1, 0.2F);
    }

    private static List<MerchantRecipe> read(String[] lines) {
        List<MerchantRecipe> offers = new ArrayList<>();
        for (String line : lines) {
            String[] parts = line.split(" ");
            for (int i = 3; i < parts.length; i++) {
                ItemStack item = VillageLoot.findItem(parts[i]);
                if (item == null) continue;
                item = item.copy();
                item.stackSize = Integer.parseInt(parts[1]);
                offers.add(sell(Integer.parseInt(parts[0]), item, Integer.parseInt(parts[2])));
            }
        }
        return offers;
    }

    private static MerchantRecipe sell(int emeralds, ItemStack item, int uses) {
        return TradeOfferFactory.buildRecipe(new ItemStack(Items.emerald, emeralds), null, item, uses, 1, MULTIPLIER);
    }

    private static MerchantRecipe buy(ItemStack item, int emeralds) {
        return TradeOfferFactory.buildRecipe(item, null, new ItemStack(Items.emerald, emeralds), 2, 1, MULTIPLIER);
    }
}
