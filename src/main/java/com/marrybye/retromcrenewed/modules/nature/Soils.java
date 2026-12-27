package com.marrybye.retromcrenewed.modules.nature;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSand;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

/** The tags supports_* of 26.4. */
public final class Soils {

    private Soils() {}

    /** Ground of flowers: also the one of other mods that carries flowers of 1.7.10. */
    public static boolean supportsPlants(World world, int x, int y, int z, Block ground) {
        return ground == WetlandBlocks.mud || ground == WetlandBlocks.muddyMangroveRoots
            || ground == CaveBlocks.mossBlock
            || ground == CaveBlocks.rootedDirt
            || ground == Blocks.mycelium
            || ground.canSustainPlant(world, x, y, z, ForgeDirection.UP, Blocks.yellow_flower);
    }

    public static boolean supportsBamboo(World world, int x, int y, int z, Block ground) {
        return ground instanceof BlockSand || ground == Blocks.gravel
            || ground == NatureBlocks.bamboo
            || ground == NatureBlocks.bambooSapling
            || ground != Blocks.farmland && supportsPlants(world, x, y, z, ground);
    }

    public static boolean supportsWitherRose(World world, int x, int y, int z, Block ground) {
        return ground == Blocks.netherrack || ground == Blocks.soul_sand
            || ground == ModernItems.getBlock("soul_soil")
            || supportsPlants(world, x, y, z, ground);
    }

    public static boolean supportsDryPlants(World world, int x, int y, int z, Block ground) {
        return ground instanceof BlockSand || ground == Blocks.hardened_clay
            || ground == Blocks.stained_hardened_clay
            || supportsPlants(world, x, y, z, ground);
    }
}
