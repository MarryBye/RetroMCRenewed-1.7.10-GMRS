package com.marrybye.retromcrenewed.modules.depths;

import net.minecraft.block.Block;
import net.minecraft.block.Block.SoundType;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernBlocks.Variant;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.depths.block.BlockDeepslate;

/** Deepslate and everything that is made of it, of tuff and of calcite. */
public final class DepthsBlocks {

    public static Block deepslate;

    private DepthsBlocks() {}

    static void init() {
        deepslate = ModernBlocks.registerPillar(new BlockDeepslate());
        ModernItems.add("infested_deepslate", new ItemStack(deepslate, 1, BlockDeepslate.INFESTED));
        SoundType stone = deepslate.stepSound;
        SoundType bricks = new ModernSound("deepslate_bricks");
        SoundType tiles = new ModernSound("deepslate_tiles");
        BuildingParts.addStone("cobbled_deepslate", deepslate("cobbled_deepslate", stone));
        BuildingParts
            .addStone("polished_deepslate", deepslate("polished_deepslate", new ModernSound("polished_deepslate")));
        BuildingParts.addStone("deepslate_brick", deepslate("deepslate_bricks", bricks));
        BuildingParts.addStone("deepslate_tile", deepslate("deepslate_tiles", tiles));
        deepslate("cracked_deepslate_bricks", bricks);
        deepslate("cracked_deepslate_tiles", tiles);
        deepslate("chiseled_deepslate", bricks);

        SoundType tuffBricks = new ModernSound("tuff_bricks");
        BuildingParts.addStone("tuff", new Variant(CaveBlocks.tuff, 0));
        BuildingParts.addStone("polished_tuff", tuff("polished_tuff", new ModernSound("polished_tuff")));
        BuildingParts.addStone("tuff_brick", tuff("tuff_bricks", tuffBricks));
        chiseledTuff("chiseled_tuff", CaveBlocks.tuff.stepSound);
        chiseledTuff("chiseled_tuff_bricks", tuffBricks);

        BuildingParts.addStone("calcite", new Variant(CaveBlocks.calcite, 0));
        BuildingParts.addStone("polished_calcite", calcite("polished_calcite"));
        BuildingParts.addStone("polished_calcite_brick", calcite("polished_calcite_bricks"));
    }

    private static Variant deepslate(String name, SoundType sound) {
        return ModernBlocks.addCube(BlockCubes.add(name, 3.5F, 6, sound));
    }

    private static Variant tuff(String name, SoundType sound) {
        return ModernBlocks.addCube(BlockCubes.add(name, 1.5F, 6, sound));
    }

    private static void chiseledTuff(String name, SoundType sound) {
        String texture = RetroMCRenewed.MODID + ":" + name;
        ModernBlocks.addCube(BlockCubes.add(name, 1.5F, 6, sound, texture, texture + "_top"));
    }

    private static Variant calcite(String name) {
        return ModernBlocks.addCube(BlockCubes.add(name, 0.75F, 0.75F, CaveBlocks.calcite.stepSound));
    }
}
