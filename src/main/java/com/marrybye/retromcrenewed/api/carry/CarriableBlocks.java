package com.marrybye.retromcrenewed.api.carry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;

/**
 * Blocks that a player can carry in the hands, with everything in them. Their tile entity has to be an inventory whose
 * content is in its NBT. All blocks that extend {@code BlockChest} are among them.
 */
public final class CarriableBlocks {

    private static final List<Predicate<Block>> BLOCKS = new ArrayList<>();

    private CarriableBlocks() {}

    public static void add(Block block) {
        add(other -> other == block);
    }

    /** Only while the game starts, on both sides. */
    public static void add(Predicate<Block> blocks) {
        BLOCKS.add(blocks);
    }

    public static boolean contains(Block block) {
        for (Predicate<Block> blocks : BLOCKS) if (blocks.test(block)) return true;
        return false;
    }
}
