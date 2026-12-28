package com.marrybye.retromcrenewed.modules.copper;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperChest;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperDoor;

/**
 * One kind of copper block in its eight states: four ages, and each of them with wax. The low bits of the state are in
 * the metadata, as many as the kind has left; the others tell which of its blocks it is.
 */
public final class CopperFamily {

    public static final int STATES = 8;
    /** The bit of the state for wax; the lower ones are the age. */
    public static final int WAXED = 4;
    public static final int OXIDIZED = 3;
    private static final String[] AGES = { "", "exposed_", "weathered_", "oxidized_" };
    private static final Map<Block, CopperFamily> FAMILIES = new LinkedHashMap<>();

    private final Block[] blocks;
    private final int mask;

    /** @param blocks one, two or eight blocks */
    CopperFamily(Block... blocks) {
        this.blocks = blocks;
        this.mask = STATES / blocks.length - 1;
        for (Block block : blocks) FAMILIES.put(block, this);
    }

    /** The name of 26.4 for a state. Only the full block is called differently when it is new. */
    public static String getName(String kind, int state) {
        String wax = (state & WAXED) != 0 ? "waxed_" : "";
        int age = state & OXIDIZED;
        return wax + AGES[age] + ("copper".equals(kind) && age == 0 ? "copper_block" : kind);
    }

    /** Wax is not to be seen. */
    public static String getTexture(String kind, int state) {
        return getName(kind, state & OXIDIZED);
    }

    public static Set<CopperFamily> all() {
        return new LinkedHashSet<>(FAMILIES.values());
    }

    /** The family of a block, or null when it is not made of copper. */
    public static CopperFamily of(Block block) {
        return FAMILIES.get(block);
    }

    public int getState(Block block, int meta) {
        for (int i = 0; i < this.blocks.length; i++)
            if (this.blocks[i] == block) return i * (this.mask + 1) | meta & this.mask;
        return 0;
    }

    public ItemStack getStack(int state, int count) {
        Block block = this.blocks[state / (this.mask + 1)];
        if (block instanceof BlockCopperDoor) return ModernBlocks.getStack(getName(BlockCopperDoor.KIND, state), count);
        return new ItemStack(Item.getItemFromBlock(block), count, state & this.mask);
    }

    /** Changes the age or the wax and nothing else. */
    public void setState(World world, int x, int y, int z, int state) {
        Block block = this.blocks[state / (this.mask + 1)];
        int meta = world.getBlockMetadata(x, y, z) & ~this.mask | state & this.mask;
        if (block instanceof BlockCopperChest chest) {
            chest.replace(world, x, y, z);
        } else if (block instanceof BlockCopperDoor) {
            int other = (meta & BlockCopperDoor.UPPER) != 0 ? y - 1 : y + 1;
            int otherMeta = world.getBlockMetadata(x, other, z);
            // Without telling the neighbours, since half a door falls apart.
            world.setBlock(x, y, z, block, meta, 2);
            world.setBlock(x, other, z, block, otherMeta, 2);
        } else world.setBlock(x, y, z, block, meta, 3);
    }

    /** ChangeOverTimeBlock.changeOverTime of 26.4, for the random ticks of all kinds. */
    public static void age(World world, int x, int y, int z) {
        if (world.isRemote || !CopperConfig.oxidation || world.rand.nextFloat() >= 0.05688889F) return;
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        CopperFamily family = of(block);
        if (family == null || block instanceof BlockCopperDoor && (meta & BlockCopperDoor.UPPER) != 0) return;
        int age = family.getState(block, meta);
        if (age >= OXIDIZED) return;
        int same = 0;
        int older = 0;
        for (int dx = -4; dx <= 4; dx++) for (int dy = Math.abs(dx) - 4; dy <= 4 - Math.abs(dx); dy++) {
            int left = 4 - Math.abs(dx) - Math.abs(dy);
            for (int dz = -left; dz <= left; dz++) {
                if (dx == 0 && dy == 0 && dz == 0 || !world.blockExists(x + dx, y + dy, z + dz)) continue;
                Block other = world.getBlock(x + dx, y + dy, z + dz);
                if (other == Blocks.air) continue;
                CopperFamily otherFamily = of(other);
                if (otherFamily == null) continue;
                int state = otherFamily.getState(other, world.getBlockMetadata(x + dx, y + dy, z + dz));
                if ((state & WAXED) != 0) continue;
                // Newer copper nearby keeps it from getting older.
                if (state < age) return;
                if (state > age) older++;
                else same++;
            }
        }
        float chance = (float) (older + 1) / (older + same + 1);
        if (world.rand.nextFloat() < chance * chance * (age == 0 ? 0.75F : 1)) family.setState(world, x, y, z, age + 1);
    }
}
