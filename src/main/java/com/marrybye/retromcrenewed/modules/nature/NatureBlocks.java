package com.marrybye.retromcrenewed.modules.nature;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.modules.animals.BeeFlowers;
import com.marrybye.retromcrenewed.modules.boats.BoatWoods;
import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockPillar;
import com.marrybye.retromcrenewed.modules.nature.block.BlockAmethyst;
import com.marrybye.retromcrenewed.modules.nature.block.BlockAmethystCrystal;
import com.marrybye.retromcrenewed.modules.nature.block.BlockBamboo;
import com.marrybye.retromcrenewed.modules.nature.block.BlockBambooFence;
import com.marrybye.retromcrenewed.modules.nature.block.BlockBambooFenceGate;
import com.marrybye.retromcrenewed.modules.nature.block.BlockBarrier;
import com.marrybye.retromcrenewed.modules.nature.block.BlockCandle;
import com.marrybye.retromcrenewed.modules.nature.block.BlockCandleCake;
import com.marrybye.retromcrenewed.modules.nature.block.BlockCherryLeaves;
import com.marrybye.retromcrenewed.modules.nature.block.BlockCherrySapling;
import com.marrybye.retromcrenewed.modules.nature.block.BlockLight;
import com.marrybye.retromcrenewed.modules.nature.block.BlockNaturePlant;
import com.marrybye.retromcrenewed.modules.nature.block.BlockPoplarLeaves;
import com.marrybye.retromcrenewed.modules.nature.block.BlockPoplarSapling;
import com.marrybye.retromcrenewed.modules.nature.block.BlockScaffolding;
import com.marrybye.retromcrenewed.modules.nature.block.BlockSegments;
import com.marrybye.retromcrenewed.modules.nature.block.BlockShelfMushroom;
import com.marrybye.retromcrenewed.modules.nature.block.BlockTintedGlass;
import com.marrybye.retromcrenewed.modules.nature.block.TileEntityCandle;
import com.marrybye.retromcrenewed.modules.nature.item.ItemBamboo;
import com.marrybye.retromcrenewed.modules.nature.item.ItemCandle;
import com.marrybye.retromcrenewed.modules.nature.item.ItemLight;
import com.marrybye.retromcrenewed.modules.nature.item.ItemScaffolding;
import com.marrybye.retromcrenewed.modules.nature.item.ItemTinted;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

public final class NatureBlocks {

    /** A plain block of planks; its constructor is not public in 1.7.10. */
    public static Block bamboo;
    public static Block bambooSapling;
    public static Block cherryLeaves;
    public static Block cherrySapling;
    /** All three colours. */
    public static Block poplarLeaves;
    public static Block poplarSapling;
    public static Block shelfMushroom;
    public static Block redShrub;
    public static Block pinkPetals;
    public static Block wildflowers;
    public static Block leafLitter;
    public static Block witherRose;
    public static Block cornflower;
    public static Block lilyOfTheValley;
    public static Block bush;
    public static Block fireflyBush;
    public static Block shortDryGrass;
    public static Block tallDryGrass;
    public static Block cactusFlower;
    public static Block amethystBlock;
    public static Block buddingAmethyst;
    public static Block candle;
    public static Block candleCake;
    public static Block scaffolding;
    /** From the small bud to the cluster. */
    public static Block[] amethystCrystals;

    private NatureBlocks() {}

    public static Block findBlock(String name) {
        return ModernBlocks.findBlock(name);
    }

    static void init() {
        addWoods();
        bamboo = add("bamboo", new BlockBamboo(), ItemBamboo.class);
        bambooSapling = add("bamboo_sapling", new BlockBamboo.Shoot(), null);
        cherryLeaves = add("cherry_leaves", new BlockCherryLeaves());
        cherrySapling = add("cherry_sapling", new BlockCherrySapling());
        poplarLeaves = GameRegistry.registerBlock(new BlockPoplarLeaves(), ItemBlockVariants.class, "poplar_leaves");
        for (int color = 0; color < BlockPoplarLeaves.NAMES.length; color++)
            ModernBlocks.addVariant(BlockPoplarLeaves.NAMES[color], poplarLeaves, color);
        poplarSapling = add("poplar_sapling", new BlockPoplarSapling());
        shelfMushroom = add("shelf_mushroom", new BlockShelfMushroom());
        redShrub = add("red_shrub", new BlockNaturePlant.RedShrub());
        pinkPetals = add("pink_petals", new BlockSegments.FlowerBed("pink_petals"));
        wildflowers = add("wildflowers", new BlockSegments.FlowerBed("wildflowers"));
        leafLitter = add("leaf_litter", new BlockSegments.LeafLitter());
        witherRose = add("wither_rose", new BlockNaturePlant.WitherRose());
        cornflower = add("cornflower", new BlockNaturePlant("cornflower"));
        lilyOfTheValley = add("lily_of_the_valley", new BlockNaturePlant("lily_of_the_valley"));
        bush = add("bush", new BlockNaturePlant.Bush(), ItemTinted.class);
        fireflyBush = add("firefly_bush", new BlockNaturePlant.FireflyBush());
        shortDryGrass = add("short_dry_grass", new BlockNaturePlant.DryGrass(false));
        tallDryGrass = add("tall_dry_grass", new BlockNaturePlant.DryGrass(true));
        cactusFlower = add("cactus_flower", new BlockNaturePlant.CactusFlower());
        amethystBlock = add("amethyst_block", new BlockAmethyst("amethyst_block"));
        buddingAmethyst = add("budding_amethyst", new BlockAmethyst.Budding());
        amethystCrystals = new Block[] {
            add("small_amethyst_bud", new BlockAmethystCrystal("small_amethyst_bud", 1, 3, 8)),
            add("medium_amethyst_bud", new BlockAmethystCrystal("medium_amethyst_bud", 2, 4, 10)),
            add("large_amethyst_bud", new BlockAmethystCrystal("large_amethyst_bud", 4, 5, 10)),
            add("amethyst_cluster", new BlockAmethystCrystal("amethyst_cluster", 5, 7, 10)) };
        addCandles();
        scaffolding = add("scaffolding", new BlockScaffolding(), ItemScaffolding.class);
        add("tinted_glass", new BlockTintedGlass());
        add("light", new BlockLight(), ItemLight.class);
        add("barrier", new BlockBarrier());
        for (Block flower : new Block[] { cherryLeaves, pinkPetals, wildflowers, witherRose, cornflower,
            lilyOfTheValley, cactusFlower }) BeeFlowers.add(flower);
        setFireInfo();
    }

    private static void addCandles() {
        candle = add("candle", new BlockCandle(), ItemCandle.class);
        candleCake = add("candle_cake", new BlockCandleCake(), null);
        String tile = RetroMCRenewed.MODID + ":candle";
        GameRegistry.registerTileEntity(TileEntityCandle.class, tile);
        for (int color = 1; color < BlockCandle.COLORS; color++) {
            String name = BlockCandle.getCandleName(color);
            MergedBlocks.addColored(name, name, candle, Item.getItemFromBlock(candle), tile, color);
            ModernItems.add(name, new ItemStack(candle, 1, color));
            MergedBlocks.addColored(name + "_cake", name + "_cake", candleCake, null, tile, color);
        }
    }

    private static Block add(String name, Block block) {
        return add(name, block, ItemBlock.class);
    }

    private static Block add(String name, Block block, Class<? extends ItemBlock> item) {
        GameRegistry.registerBlock(block, item, name);
        ModernBlocks.add(name, block);
        return block;
    }

    private static void addWoods() {
        ModernBlocks.Variant cherry = addPlanks("cherry_planks", new ModernSound("cherry_wood"));
        BuildingParts.addWood("cherry", cherry, "log", "wood", new ModernSound("cherry_wood"));
        BoatWoods.add("cherry", false, cherry.toStack(1));

        ModernBlocks.Variant poplar = addPlanks("poplar_planks", Block.soundTypeWood);
        BuildingParts.addWood("poplar", poplar, "log", "wood", Block.soundTypeWood);
        BoatWoods.add("poplar", false, poplar.toStack(1));
        ModernSound bambooSound = new ModernSound("bamboo_wood");
        ModernBlocks.Variant planks = addPlanks("bamboo_planks", bambooSound);
        BuildingParts.addWood(
            "bamboo",
            planks,
            "block",
            null,
            bambooSound,
            new BlockBambooFence(planks),
            new BlockBambooFenceGate(planks));
        BoatWoods.add("bamboo", true, planks.toStack(1));
        ModernBlocks.Variant mosaic = addPlanks("bamboo_mosaic", bambooSound);
        BuildingParts.addStairs("bamboo_mosaic", mosaic);
        BuildingParts.addSlab("bamboo_mosaic", mosaic);

        // What the mangrove of the wetlands lacks.
        BuildingParts.addParts("mangrove", ModernBlocks.addCube(WetlandBlocks.mangrovePlanks));
        ModernBlocks.registerPillar(
            new BlockPillar(
                Material.wood,
                2,
                2,
                "axe",
                WetlandBlocks.mangroveLog.stepSound,
                new String[] { "mangrove_wood", "mangrove_log", "mangrove_log" },
                new String[] { "stripped_mangrove_wood", "stripped_mangrove_log", "stripped_mangrove_log" }));
    }

    private static ModernBlocks.Variant addPlanks(String name, Block.SoundType sound) {
        return ModernBlocks.addCube(BlockCubes.add(name, 2, 3, sound));
    }

    /** FireBlock.bootStrap. */
    private static void setFireInfo() {
        Blocks.fire.setFireInfo(findBlock("cherry_planks"), 5, 20);
        for (String part : new String[] { "bamboo_fence", "bamboo_fence_gate" })
            Blocks.fire.setFireInfo(findBlock(part), 5, 20);
        for (String log : new String[] { "cherry_log", "poplar_log", "bamboo_block", "mangrove_wood" })
            Blocks.fire.setFireInfo(findBlock(log), 5, 5);
        Blocks.fire.setFireInfo(cherryLeaves, 30, 60);
        Blocks.fire.setFireInfo(poplarLeaves, 30, 60);
        Blocks.fire.setFireInfo(bamboo, 60, 60);
        Blocks.fire.setFireInfo(scaffolding, 60, 60);
        for (Block plant : new Block[] { pinkPetals, wildflowers, leafLitter, witherRose, cornflower, lilyOfTheValley,
            bush, fireflyBush, shortDryGrass, tallDryGrass, cactusFlower, redShrub })
            Blocks.fire.setFireInfo(plant, 60, 100);
    }
}
