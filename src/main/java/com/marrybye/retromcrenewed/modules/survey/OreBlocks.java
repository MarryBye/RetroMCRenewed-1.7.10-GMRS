package com.marrybye.retromcrenewed.modules.survey;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.block.BlockRedstoneOre;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.api.info.OreDeposits;

/** Which blocks are ores, for all mods: by the ore dictionary, the class, and what is declared. */
final class OreBlocks {

    private static final int METAS = 16;

    /** A bit for each metadata. */
    private final Map<Block, Integer> metas = new IdentityHashMap<>();

    OreBlocks() {
        for (Object entry : Block.blockRegistry)
            if (entry instanceof BlockOre || entry instanceof BlockRedstoneOre) add((Block) entry, -1);
        for (String name : OreDictionary.getOreNames())
            if (isOreName(name)) for (ItemStack stack : OreDictionary.getOres(name)) add(stack);
        for (OreDeposit deposit : OreDeposits.getAll()) for (ItemStack stack : deposit.getBlocks()) add(stack);
    }

    /** Names like oreIron, but not orebush. */
    static boolean isOreName(String name) {
        return name.length() > 3 && name.startsWith("ore") && Character.isUpperCase(name.charAt(3));
    }

    private void add(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return;
        Block block = Block.getBlockFromItem(stack.getItem());
        // Dirt and gravel are at the surface as well, which says nothing about their veins.
        if (block == null || block == Blocks.air || block.getMaterial() != Material.rock) return;
        int damage = stack.getItemDamage();
        // Damage values that no metadata has are in tile entities.
        add(block, damage < 0 || damage >= METAS || block.hasTileEntity(damage) ? -1 : 1 << damage);
    }

    private void add(Block block, int bits) {
        this.metas.merge(block, bits, (a, b) -> a | b);
    }

    boolean isOre(Block block, int meta) {
        Integer bits = this.metas.get(block);
        return bits != null && (bits >> meta & 1) != 0;
    }

    /** The damage value of the item for this block. */
    int getDamage(World world, Block block, int meta, int x, int y, int z) {
        return block.hasTileEntity(meta) ? block.getDamageValue(world, x, y, z) : meta;
    }

    static Block getUnlit(Block block) {
        return block == Blocks.lit_redstone_ore ? Blocks.redstone_ore : block;
    }
}
