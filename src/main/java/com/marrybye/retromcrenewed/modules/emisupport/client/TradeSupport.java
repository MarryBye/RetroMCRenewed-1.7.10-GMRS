package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.village.VillagerProfession;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.TradeTable;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.TradeEmiRecipe;
import com.marrybye.retromcrenewed.modules.village.trade.WorkstationRegistry;

/** What villagers and wandering traders buy and sell. */
final class TradeSupport {

    private TradeSupport() {}

    static void register(EmiRegistry registry) {
        EmiRecipeCategory category = Emi.pages("trades", new ItemStack(Items.emerald));
        registry.addCategory(category);
        Map<VillagerProfession, List<ItemStack>> stations = findStations();
        Map<String, Integer> numbers = new HashMap<>();
        for (TradeTable.Offer offer : TradeTable.getAll()) {
            String name = offer.trader != null ? offer.trader.getId()
                : offer.profession == null ? "wandering" : offer.profession.name();
            String id = name + "/" + offer.level;
            registry.addRecipe(
                new TradeEmiRecipe(
                    category,
                    Emi.id("trade", id, numbers.merge(id, 1, Integer::sum)),
                    offer,
                    stations.getOrDefault(offer.profession, new ArrayList<>())));
        }
    }

    /** The blocks that villagers work at, with the changes of the options. */
    private static Map<VillagerProfession, List<ItemStack>> findStations() {
        Map<VillagerProfession, List<ItemStack>> stations = new HashMap<>();
        for (ItemStack stack : KnownItems.find(stack -> stack.getItem() instanceof ItemBlock)) {
            Block block = Block.getBlockFromItem(stack.getItem());
            VillagerProfession profession = WorkstationRegistry.getProfession(
                block,
                stack.getItem()
                    .getMetadata(stack.getItemDamage()));
            if (profession != null) stations.computeIfAbsent(profession, key -> new ArrayList<>())
                .add(stack);
        }
        return stations;
    }
}
