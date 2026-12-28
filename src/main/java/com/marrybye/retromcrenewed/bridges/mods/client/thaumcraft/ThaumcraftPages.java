package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.api.info.LootSources;
import com.marrybye.retromcrenewed.api.info.MobDrop;
import com.marrybye.retromcrenewed.api.info.MobDrops;
import com.marrybye.retromcrenewed.api.info.Multiblocks;
import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.common.compat.Reading;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.emisupport.client.EmiSupportConfig;
import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiPluginsClientModule;

/** Shows Thaumcraft and its addons in EMI. */
public final class ThaumcraftPages implements IBridge {

    private static final String[] BAGS = { "common", "uncommon", "rare" };
    private static final int LEAST_ITEMS = 8;
    private static final int MORE_ITEMS = 5;

    @Override
    public void connect() {
        if (!EmiSupportConfig.modPages) return;
        EmiAgnos.addPlugin(new Magic(), AspectStack.MOD);
        // It shows the same, only without the aspects as things of their own.
        NeiPluginsClientModule.skip("thaumcraftneiplugin");
        Multiblocks.add(MagicStructures::getAll);
        for (int i = 0; i < BAGS.length; i++) {
            int bag = i;
            LootSources.add(
                LootSource.of(
                    "thaumcraft." + BAGS[bag],
                    () -> new ItemStack(Magic.getItem("ItemLootBag"), 1, bag),
                    random -> roll(bag, LEAST_ITEMS + random.nextInt(MORE_ITEMS), random)));
        }
    }

    /** A wisp gets its aspect only while it lives, so what it leaves cannot be tried out. */
    @Override
    public void complete() {
        MobDrops.describe(
            Reading.find("thaumcraft.common.entities.monster.EntityWisp")
                .asSubclass(EntityLivingBase.class),
            MobDrop.of(() -> new ItemStack(Magic.getItem("ItemWispEssence"))));
        PechTrades.add();
    }

    /** ItemLootBag.onItemRightClick */
    private static List<ItemStack> roll(int kind, int count, Random random) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ItemStack stack = Reading.callStatic("thaumcraft.common.lib.utils.Utils", "generateLoot", kind, random);
            if (stack != null) items.add(stack);
        }
        return items;
    }
}
