package com.marrybye.retromcrenewed.modules.caves.block;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/** Belongs to {@code base_stone_overworld}: ores and caves of a special kind replace it like stone. */
class BlockTuff extends BlockCaveStone {

    BlockTuff() {
        super("tuff", CaveSound.TUFF, 1.5F, 6.0F);
    }

    @Override
    public boolean isReplaceableOreGen(World world, int x, int y, int z, Block target) {
        return target == Blocks.stone || target == this;
    }
}
