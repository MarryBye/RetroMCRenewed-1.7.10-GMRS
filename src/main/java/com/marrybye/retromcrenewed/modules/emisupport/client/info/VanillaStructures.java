package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySkull;

import com.marrybye.retromcrenewed.api.info.Multiblock;
import com.marrybye.retromcrenewed.api.info.Multiblock.State;
import com.marrybye.retromcrenewed.api.info.Multiblocks;

/** What players build in the game without any mod. */
final class VanillaStructures {

    private static final int WITHER_SKULL = 1;
    /** Standing on the block below. */
    private static final int ON_FLOOR = 1;
    private static final int PUMPKIN_TO_SOUTH = 0;
    private static final int BEACON_LEVELS = 4;

    private VanillaStructures() {}

    static void describe() {
        add(
            named("nether_portal", new ItemStack(Blocks.obsidian)).with(new ItemStack(Items.flint_and_steel))
                .where('O', Blocks.obsidian, 0)
                .where('P', State.appearing(Blocks.portal, 1))
                .layer(" OO ")
                .layer("OPPO")
                .layer("OPPO")
                .layer("OPPO")
                .layer(" OO "));
        add(
            named("end_portal", new ItemStack(Items.ender_eye)).with(new ItemStack(Items.ender_eye, 12))
                // The bits of the direction, and the eye.
                .where('S', Blocks.end_portal_frame, 4)
                .where('W', Blocks.end_portal_frame, 5)
                .where('N', Blocks.end_portal_frame, 6)
                .where('E', Blocks.end_portal_frame, 7)
                .layer(" SSS ", "E   W", "E   W", "E   W", " NNN "));
        for (int levels = 1; levels <= BEACON_LEVELS; levels++) add(beacon(levels));
        add(
            named("iron_golem", new ItemStack(Blocks.pumpkin)).where('I', Blocks.iron_block, 0)
                .where('P', pumpkins())
                .layer(" I ")
                .layer("III")
                .layer(" P "));
        add(
            named("snow_golem", new ItemStack(Blocks.pumpkin)).where('S', Blocks.snow, 0)
                .where('P', pumpkins())
                .layer("S")
                .layer("S")
                .layer("P"));
        ItemStack skull = new ItemStack(Items.skull, 1, WITHER_SKULL);
        add(
            named("wither", skull).makes(new ItemStack(Items.nether_star))
                .where('S', Blocks.soul_sand, 0)
                .where('H', new State(Blocks.skull, ON_FLOOR, skull))
                .tile('H', tile -> ((TileEntitySkull) tile).func_152107_a(WITHER_SKULL))
                .layer(" S ")
                .layer("SSS")
                .layer("HHH"));
        add(
            named("enchanting", new ItemStack(Blocks.enchanting_table)).where('B', Blocks.bookshelf, 0)
                .where('T', Blocks.enchanting_table, 0)
                .layer("BBBBB", "B   B", "B T B", "B   B", "     ")
                .layer("BB BB", "     ", "     ", "     ", "     "));
    }

    private static State[] pumpkins() {
        return new State[] { new State(Blocks.pumpkin, PUMPKIN_TO_SOUTH),
            new State(Blocks.lit_pumpkin, PUMPKIN_TO_SOUTH) };
    }

    private static Multiblock beacon(int levels) {
        Multiblock beacon = named("beacon", levels, new ItemStack(Blocks.beacon));
        State[] metals = { new State(Blocks.iron_block, 0), new State(Blocks.gold_block, 0),
            new State(Blocks.diamond_block, 0), new State(Blocks.emerald_block, 0) };
        for (int level = 0; level < levels; level++) {
            int reach = levels - level;
            for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) beacon.put(x, level, z, metals);
        }
        return beacon.put(0, levels, 0, new State(Blocks.beacon, 0));
    }

    private static Multiblock named(String id, ItemStack result) {
        return Multiblock.of("minecraft." + id, result)
            .name("multiblock.retromcrenewed." + id)
            .note("multiblock.retromcrenewed." + id + ".note");
    }

    private static Multiblock named(String id, int level, ItemStack result) {
        return Multiblock.of("minecraft." + id + level, result)
            .name("multiblock.retromcrenewed." + id, level)
            .note("multiblock.retromcrenewed." + id + ".note");
    }

    private static void add(Multiblock structure) {
        Multiblocks.add(structure);
    }
}
