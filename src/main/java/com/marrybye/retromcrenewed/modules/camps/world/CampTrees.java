package com.marrybye.retromcrenewed.modules.camps.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenForest;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenSavannaTree;
import net.minecraft.world.gen.feature.WorldGenTaiga1;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTrees;

import com.marrybye.retromcrenewed.modules.animals.world.BeeNests;
import com.marrybye.retromcrenewed.modules.nature.block.BlockPoplarLeaves;
import com.marrybye.retromcrenewed.modules.nature.world.CherryTree;
import com.marrybye.retromcrenewed.modules.nature.world.NaturePlants;
import com.marrybye.retromcrenewed.modules.nature.world.PoplarTree;
import com.marrybye.retromcrenewed.modules.pale.world.PaleOakTree;
import com.marrybye.retromcrenewed.modules.village.VillageModule;

/** The features in the pools abandoned_camp/trees of 26.4, made by the trees of 1.7.10. */
final class CampTrees {

    /** Height of the trunk below the crown, where bees build their nests. */
    private static final int NEST_HEIGHT = 2;

    private CampTrees() {}

    static void grow(String name, World world, Random random, int x, int y, int z) {
        WorldGenAbstractTree tree;
        float bees = 0;
        switch (name) {
            case "acacia_checked":
                tree = new WorldGenSavannaTree(false);
                break;
            case "bamboo_in_structure":
                NaturePlants.growBamboo(world, random, x, y, z);
                return;
            case "birch_bees_002":
                bees = 0.02F;
            case "birch_checked":
                tree = new WorldGenForest(false, false);
                break;
            case "super_birch_bees_0002":
                bees = 0.002F;
                tree = new WorldGenForest(false, true);
                break;
            case "cherry_checked":
                tree = new CherryTree(false, false);
                break;
            case "cherry_bees_005":
                tree = new CherryTree(false, random.nextFloat() < 0.05F);
                break;
            case "fancy_oak_bees_002":
                bees = 0.02F;
            case "fancy_oak_checked":
                tree = new WorldGenBigTree(false);
                break;
            case "jungle_tree":
                tree = new WorldGenTrees(false, 4 + random.nextInt(7), 3, 3, true);
                break;
            case "mega_jungle_tree_checked":
                tree = new WorldGenMegaJungle(false, 10, 20, 3, 3);
                break;
            case "mega_pine_checked":
                tree = new WorldGenMegaPineTree(false, false);
                break;
            case "mega_spruce_checked":
                tree = new WorldGenMegaPineTree(false, true);
                break;
            case "oak_checked":
                tree = new WorldGenTrees(false);
                break;
            case "pine_checked":
                tree = new WorldGenTaiga1();
                break;
            case "spruce_checked":
                tree = new WorldGenTaiga2(false);
                break;
            case "spruce_on_snow":
                // It wants snow below, but the templates have dirt there, so it never grows in 26.4 either.
                return;
            case "pale_oak_checked":
                tree = PaleOakTree.natural(false);
                break;
            case "red_poplar":
            case "orange_poplar":
            case "yellow_poplar":
                tree = new PoplarTree(false, getPoplarColor(name + "_leaves"), false);
                break;
            default:
                VillageModule.LOG.error("Camps use the unknown feature {}", name);
                return;
        }
        if (tree.generate(world, random, x, y, z) && random.nextFloat() < bees)
            BeeNests.placeNest(world, random, x, y + NEST_HEIGHT, z);
    }

    static int getPoplarColor(String leaves) {
        for (int color = 0; color < BlockPoplarLeaves.NAMES.length; color++)
            if (BlockPoplarLeaves.NAMES[color].equals(leaves)) return color;
        return 0;
    }
}
