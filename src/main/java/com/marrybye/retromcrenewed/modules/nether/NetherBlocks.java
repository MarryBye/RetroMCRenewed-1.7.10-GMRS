package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.FireproofItems;
import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.WoodenBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockCampfire;
import com.marrybye.retromcrenewed.modules.building.block.BlockChain;
import com.marrybye.retromcrenewed.modules.building.block.BlockLantern;
import com.marrybye.retromcrenewed.modules.building.block.BlockPillar;
import com.marrybye.retromcrenewed.modules.nether.block.BlockCryingObsidian;
import com.marrybye.retromcrenewed.modules.nether.block.BlockDriedGhast;
import com.marrybye.retromcrenewed.modules.nether.block.BlockGildedBlackstone;
import com.marrybye.retromcrenewed.modules.nether.block.BlockLodestone;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNether;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNetherGoldOre;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNetherPlant;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNetherVines;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNylium;
import com.marrybye.retromcrenewed.modules.nether.block.BlockPolishedButton;
import com.marrybye.retromcrenewed.modules.nether.block.BlockPolishedPlate;
import com.marrybye.retromcrenewed.modules.nether.block.BlockRespawnAnchor;
import com.marrybye.retromcrenewed.modules.nether.block.BlockSoulFire;
import com.marrybye.retromcrenewed.modules.nether.block.BlockSoulTorch;
import com.marrybye.retromcrenewed.modules.nether.item.ItemFungusOnAStick;
import com.marrybye.retromcrenewed.modules.nether.item.ItemHarness;
import com.marrybye.retromcrenewed.modules.nether.item.ItemLodestoneCompass;
import com.marrybye.retromcrenewed.modules.nether.world.HugeFungus;
import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

/** The blocks of the Nether since 1.10. The hardness and the resistance are those of 26.4. */
public final class NetherBlocks {

    private static final int DIAMOND = 3;

    public static Block netherGoldOre;
    public static Block ancientDebris;
    public static Block netheriteBlock;

    public static Block blackstone;
    public static Block gildedBlackstone;
    public static Block basalt;
    public static Block smoothBasalt;
    public static Block soulSoil;
    public static Block soulFire;
    public static Block soulTorch;
    public static Block netherWartBlock;
    public static Block warpedWartBlock;
    public static Block shroomlight;
    public static Block crimsonNylium;
    public static Block warpedNylium;
    public static Block crimsonPlanks;
    public static Block warpedPlanks;
    public static Block crimsonFungus;
    public static Block warpedFungus;
    public static Block crimsonRoots;
    public static Block warpedRoots;
    public static Block netherSprouts;
    public static Block weepingVines;
    public static Block weepingVinesPlant;
    public static Block twistingVines;
    public static Block twistingVinesPlant;
    public static Block cryingObsidian;
    public static Block respawnAnchor;
    public static Block lodestone;
    public static Block ironChain;
    public static Block driedGhast;
    public static Item harness;
    public static Item lodestoneCompass;
    public static Item warpedFungusOnAStick;

    private NetherBlocks() {}

    static void init() {
        netherGoldOre = add(new BlockNetherGoldOre());
        ancientDebris = add(
            stone("ancient_debris", 30, 1200).tool("pickaxe", DIAMOND)
                .sound("ancient_debris")
                .textures("ancient_debris_top", "ancient_debris_side", "ancient_debris_top"));
        netheriteBlock = add(new BlockNether("netherite_block", Material.iron, 50, 1200) {

            @Override
            public boolean isBeaconBase(IBlockAccess world, int x, int y, int z, int beaconX, int beaconY,
                int beaconZ) {
                return true;
            }
        }.tool("pickaxe", DIAMOND));
        FireproofItems.add(Item.getItemFromBlock(ancientDebris), Item.getItemFromBlock(netheriteBlock));
        // Not oreGold: the ores module would replace it with its own gold ore, which does not drop nuggets.
        OreDictionary.registerOre("oreNetherGold", netherGoldOre);
        OreDictionary.registerOre("blockNetherite", netheriteBlock);

        addStones();
        addPlants();
        addSoulBlocks();
        ironChain = register("iron_chain", new BlockChain("iron_chain"));
        cryingObsidian = add(new BlockCryingObsidian());
        respawnAnchor = add(new BlockRespawnAnchor());
        lodestone = add(new BlockLodestone());
        driedGhast = register("dried_ghast", new BlockDriedGhast());
        harness = new ItemHarness();
        GameRegistry.registerItem(harness, "harness");
        lodestoneCompass = new ItemLodestoneCompass();
        GameRegistry.registerItem(lodestoneCompass, "lodestone_compass");
        warpedFungusOnAStick = new ItemFungusOnAStick();
        GameRegistry.registerItem(warpedFungusOnAStick, "warped_fungus_on_a_stick");
    }

    private static void addStones() {
        blackstone = add(stone("blackstone", 1.5F, 6).textures("blackstone_top", "blackstone", "blackstone_top"));
        BuildingParts.addStone("blackstone", full(blackstone));
        gildedBlackstone = add(new BlockGildedBlackstone());
        BuildingParts.addStone("polished_blackstone", cube("polished_blackstone", 2, 6, Block.soundTypeStone));
        BuildingParts
            .addStone("polished_blackstone_brick", cube("polished_blackstone_bricks", 1.5F, 6, Block.soundTypeStone));
        cube("cracked_polished_blackstone_bricks", 1.5F, 6, Block.soundTypeStone);
        cube("chiseled_polished_blackstone", 1.5F, 6, Block.soundTypeStone);
        register("polished_blackstone_button", new BlockPolishedButton());
        register("polished_blackstone_pressure_plate", new BlockPolishedPlate());

        basalt = ModernBlocks.registerPillar(
            new BlockPillar(
                Material.rock,
                1.25F,
                4.2F,
                "pickaxe",
                new ModernSound("basalt"),
                new String[] { "basalt", "basalt_side", "basalt_top" },
                new String[] { "polished_basalt", "polished_basalt_side", "polished_basalt_top" }));
        smoothBasalt = add(stone("smooth_basalt", 1.25F, 4.2F).sound("basalt"));

        ModernSound bricks = new ModernSound("nether_bricks");
        BuildingParts.addStone("red_nether_brick", cube("red_nether_bricks", 2, 6, bricks));
        cube("chiseled_nether_bricks", 2, 6, bricks);
        cube("cracked_nether_bricks", 2, 6, bricks);
        BuildingParts.addWall("nether_brick", full(Blocks.nether_brick));

        cube("quartz_bricks", 0.8F, 0.8F, Block.soundTypeStone);
        ModernBlocks.Variant smooth = ModernBlocks
            .addCube(BlockCubes.add("smooth_quartz", 2, 6, Block.soundTypeStone, "quartz_block_bottom"));
        BuildingParts.addStairs("smooth_quartz", smooth);
        BuildingParts.addSlab("smooth_quartz", smooth);
    }

    private static void addPlants() {
        netherWartBlock = add(soft("nether_wart_block").sound("wart_block"));
        warpedWartBlock = add(soft("warped_wart_block").sound("wart_block"));
        shroomlight = add(
            soft("shroomlight").sound("shroomlight")
                .light(15));
        crimsonNylium = add(new BlockNylium("crimson_nylium"));
        warpedNylium = add(new BlockNylium("warped_nylium"));
        crimsonPlanks = addWood("crimson");
        warpedPlanks = addWood("warped");
        crimsonFungus = register("crimson_fungus", new BlockNetherPlant.Fungus("crimson_fungus", true));
        warpedFungus = register("warped_fungus", new BlockNetherPlant.Fungus("warped_fungus", false));
        crimsonRoots = register("crimson_roots", new BlockNetherPlant("crimson_roots", "roots", 12, 13, 0.25D));
        warpedRoots = register("warped_roots", new BlockNetherPlant("warped_roots", "roots", 12, 13, 0.25D));
        netherSprouts = register("nether_sprouts", new BlockNetherPlant.Sprouts());
        BlockNetherVines[] weeping = addVines("weeping_vines", -1);
        weepingVines = weeping[0];
        weepingVinesPlant = weeping[1];
        BlockNetherVines[] twisting = addVines("twisting_vines", 1);
        twistingVines = twisting[0];
        twistingVinesPlant = twisting[1];
    }

    private static void addSoulBlocks() {
        soulSoil = add(
            new BlockNether("soul_soil", Material.ground, 0.5F, 0.5F).tool("shovel", 0)
                .sound("soul_soil"));
        soulFire = new BlockSoulFire();
        GameRegistry.registerBlock(soulFire, null, "soul_fire");
        ModernBlocks.add("soul_fire", soulFire);
        soulTorch = register("soul_torch", new BlockSoulTorch());
        register("soul_lantern", new BlockLantern("soul_lantern", 10));
        register("soul_campfire", new BlockCampfire("soul_campfire", 10, 2, new ItemStack(soulSoil)));
    }

    private static Block addWood(String wood) {
        BlockNether planks = new BlockNether(wood + "_planks", WoodenBlocks.NETHER_WOOD, 2, 3).tool("axe", 0)
            .sound("nether_wood");
        add(planks);
        BuildingParts.addWood(wood, planks, "stem", "hyphae", new ModernSound("stem"));
        return planks;
    }

    private static BlockNetherVines[] addVines(String name, int growth) {
        BlockNetherVines tip = new BlockNetherVines(name, growth, true);
        BlockNetherVines body = new BlockNetherVines(name, growth, false);
        BlockNetherVines.link(tip, body);
        register(name, tip);
        GameRegistry.registerBlock(body, null, name + "_plant");
        ModernBlocks.add(name + "_plant", body);
        return new BlockNetherVines[] { tip, body };
    }

    private static ModernBlocks.Variant cube(String name, float hardness, float resistance, Block.SoundType sound) {
        return ModernBlocks.addCube(BlockCubes.add(name, hardness, resistance, sound));
    }

    private static BlockNether stone(String name, float hardness, float resistance) {
        return new BlockNether(name, Material.rock, hardness, resistance);
    }

    private static BlockNether soft(String name) {
        return new BlockNether(name, Material.sponge, 1, 1).tool("hoe", 0);
    }

    static ModernBlocks.Variant full(Block block) {
        return new ModernBlocks.Variant(block, 0);
    }

    private static Block add(BlockNether block) {
        return register(block.getName(), block);
    }

    private static Block register(String name, Block block) {
        ModernBlocks.register(name, block);
        return block;
    }

    public static HugeFungus getHugeFungus(boolean crimson, boolean planted) {
        return crimson
            ? new HugeFungus(crimsonNylium, ModernBlocks.findBlock("crimson_stem"), netherWartBlock, true, planted)
            : new HugeFungus(warpedNylium, ModernBlocks.findBlock("warped_stem"), warpedWartBlock, false, planted);
    }

    /** Beside or above. */
    public static boolean touchesBlueIce(World world, int x, int y, int z) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (side != ForgeDirection.DOWN
                && world.getBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ) == OceanBlocks.blueIce)
                return true;
        }
        return false;
    }
}
