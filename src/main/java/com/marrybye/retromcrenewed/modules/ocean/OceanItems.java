package com.marrybye.retromcrenewed.modules.ocean;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityAquaFish;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemDriedKelp;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemFishBucket;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemTreasureMap;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemTrident;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemTurtleHelmet;

import cpw.mods.fml.common.registry.GameRegistry;

/** The items of the oceans. */
public final class OceanItems {

    public static Item prismarineShard;
    public static Item prismarineCrystals;
    public static Item nautilusShell;
    public static Item heartOfTheSea;
    public static Item trident;
    public static Item driedKelp;
    public static Item kelp;
    public static Item seagrass;
    public static Item seaPickle;
    public static Item codBucket;
    public static Item salmonBucket;
    public static Item pufferfishBucket;
    public static Item tropicalFishBucket;
    public static Item treasureMap;
    public static Item turtleScute;
    public static Item turtleHelmet;

    private OceanItems() {}

    public static void register() {
        prismarineShard = simple("prismarine_shard");
        prismarineCrystals = simple("prismarine_crystals");
        nautilusShell = simple("nautilus_shell");
        heartOfTheSea = simple("heart_of_the_sea");

        trident = new ItemTrident();
        GameRegistry.registerItem(trident, "trident");
        driedKelp = new ItemDriedKelp().setCreativeTab(CreativeTabs.tabFood);
        GameRegistry.registerItem(driedKelp, "dried_kelp");

        kelp = Item.getItemFromBlock(OceanBlocks.kelp);
        seagrass = Item.getItemFromBlock(OceanBlocks.seagrass);
        seaPickle = Item.getItemFromBlock(OceanBlocks.seaPickle);

        codBucket = fishBucket(EntityAquaFish.TYPE_COD, 0);
        salmonBucket = fishBucket(EntityAquaFish.TYPE_SALMON, 1);
        pufferfishBucket = fishBucket(EntityAquaFish.TYPE_PUFFERFISH, 2);
        tropicalFishBucket = fishBucket(EntityAquaFish.TYPE_TROPICAL, 3);

        treasureMap = new ItemTreasureMap();
        GameRegistry.registerItem(treasureMap, "treasure_map");
        turtleScute = simple("turtle_scute");
        turtleHelmet = new ItemTurtleHelmet();
        GameRegistry.registerItem(turtleHelmet, "turtle_helmet");
    }

    private static Item simple(String name) {
        Item item = new ItemSimple(name, CreativeTabs.tabMaterials);
        GameRegistry.registerItem(item, name);
        return item;
    }

    private static Item fishBucket(int type, int name) {
        Item item = new ItemFishBucket(type);
        GameRegistry.registerItem(item, ItemFishBucket.NAMES[name]);
        return item;
    }
}
