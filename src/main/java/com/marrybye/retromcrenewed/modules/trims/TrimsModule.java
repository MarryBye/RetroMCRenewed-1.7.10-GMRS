package com.marrybye.retromcrenewed.modules.trims;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.recipe.SmithingRecipes;
import com.marrybye.retromcrenewed.common.world.ChestLoot;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Armour trims of 26.4. */
public class TrimsModule extends Module {

    public static Item template;

    public TrimsModule() {
        super("trims");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        TrimsConfig.FILE.load(event.getModConfigurationDirectory());
        template = new ItemTrimTemplate().setUnlocalizedName("retromcrenewed.armor_trim_smithing_template")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(template, "armor_trim_smithing_template");
        for (TrimPattern pattern : TrimPattern.values()) ModernItems.add(pattern.getItemName(), get(pattern, 1));
    }

    public static ItemStack get(TrimPattern pattern, int count) {
        return new ItemStack(template, count, pattern.number);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        SmithingRecipes.add(new TrimRecipe());
        for (TrimPattern pattern : TrimPattern.values()) {
            ItemStack stone = pattern.getCopiedWith();
            if (stone != null) GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    get(pattern, 2),
                    "#S#",
                    "#C#",
                    "###",
                    '#',
                    "gemDiamond",
                    'C',
                    stone,
                    'S',
                    get(pattern, 1)));
        }
        // Shipwrecks, outposts, mansions, bastions and End cities have their own tables.
        ChestLoot.addToChests(ChestGenHooks.PYRAMID_DESERT_CHEST, get(TrimPattern.DUNE, 2), 2, 1 / 7.0D);
        ChestLoot.addToChests(ChestGenHooks.PYRAMID_JUNGLE_CHEST, get(TrimPattern.WILD, 2), 2, 1 / 3.0D);
        ChestLoot.addToChests(ChestGenHooks.STRONGHOLD_CORRIDOR, get(TrimPattern.EYE, 1), 1, 1 / 10.0D);
        ChestLoot.addToChests(ChestGenHooks.STRONGHOLD_LIBRARY, get(TrimPattern.EYE, 1), 1, 1);
        ChestLoot.addToChests(ChestLoot.NETHER_FORTRESS, get(TrimPattern.RIB, 1), 1, 1 / 15.0D);
    }

}
