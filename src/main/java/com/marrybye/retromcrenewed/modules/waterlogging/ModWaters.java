package com.marrybye.retromcrenewed.modules.waterlogging;

import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fluids.IFluidBlock;

import cpw.mods.fml.common.registry.GameData;

/**
 * Fluids of other mods that are water. Honey, blood and poison of 1.7.10 mods are made of the material water as well,
 * so
 * the material alone does not tell. Fluids with "water" in their name are known by themselves and keep their look;
 * those
 * that the player lists in the options look like the water of 26.4.
 */
public final class ModWaters {

    /** The colour of the biome. */
    public static final int BIOME = -1;

    private static final class Look {

        private final boolean modern;
        private final int color;
        private final int fogColor;

        private Look(boolean modern, int color, int fogColor) {
            this.modern = modern;
            this.color = color;
            this.fogColor = fogColor;
        }
    }

    private static volatile Map<Block, Look> waters = new IdentityHashMap<>();
    private static volatile boolean hasColors;

    private ModWaters() {}

    /** After all mods have registered their blocks. The entries are {@code modname:block,color,fogcolor}. */
    public static void load(String[] entries) {
        Map<Block, Look> found = new IdentityHashMap<>();
        for (Object entry : Block.blockRegistry) {
            Block block = (Block) entry;
            if (block instanceof IFluidBlock && block.getMaterial() == Material.water
                && Block.blockRegistry.getNameForObject(block)
                    .toLowerCase(Locale.ROOT)
                    .contains("water"))
                found.put(block, new Look(false, BIOME, BIOME));
        }
        boolean colored = false;
        for (String entry : entries) {
            String[] fields = entry.split(",", -1);
            String name = fields[0].trim();
            if (name.isEmpty()) continue;
            if (!GameData.getBlockRegistry()
                .containsKey(name)) {
                // Lists are shared between packs, so a missing mod is no error.
                WaterloggingModule.LOG.info("There is no water \"{}\" from the options", name);
                continue;
            }
            Look look = new Look(true, getColor(fields, 1), getColor(fields, 2));
            colored |= look.color != BIOME;
            found.put(
                GameData.getBlockRegistry()
                    .getObject(name),
                look);
        }
        waters = found;
        hasColors = colored;
    }

    private static int getColor(String[] fields, int index) {
        String value = index < fields.length ? fields[index].trim() : "";
        try {
            return value.isEmpty() ? BIOME : Integer.decode(value) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            WaterloggingModule.LOG.warn("\"{}\" is no colour of the water \"{}\"", value, fields[0]);
            return BIOME;
        }
    }

    public static boolean contains(Block block) {
        return waters.containsKey(block);
    }

    /** Whether the block is drawn like the water of 26.4 instead of with the texture of its mod. */
    public static boolean isModern(Block block) {
        Look look = waters.get(block);
        return look != null && look.modern;
    }

    /** Or {@link #BIOME}. */
    public static int getColor(Block block) {
        Look look = waters.get(block);
        return look == null ? BIOME : look.color;
    }

    /** Or {@link #BIOME}. */
    public static int getFogColor(Block block) {
        Look look = waters.get(block);
        return look == null ? BIOME : look.fogColor;
    }

    /** The colour of water inside of a fence or a plant, that is of the water next to it. Or {@link #BIOME}. */
    public static int getColorAround(IBlockAccess world, int x, int y, int z) {
        if (!hasColors || world == null) return BIOME;
        Block water = findAround(world, x, y, z);
        return water == null ? BIOME : getColor(water);
    }

    /** One of these waters next to a block, or null. */
    static Block findAround(IBlockAccess world, int x, int y, int z) {
        if (waters.isEmpty()) return null;
        for (int side = 0; side < 6; side++) {
            Block block = world.getBlock(
                x + (side == 4 ? -1 : side == 5 ? 1 : 0),
                y + (side == 0 ? -1 : side == 1 ? 1 : 0),
                z + (side == 2 ? -1 : side == 3 ? 1 : 0));
            if (contains(block)) return block;
        }
        return null;
    }
}
