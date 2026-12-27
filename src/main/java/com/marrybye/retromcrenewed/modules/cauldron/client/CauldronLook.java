package com.marrybye.retromcrenewed.modules.cauldron.client;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.Cauldrons;
import com.marrybye.retromcrenewed.common.client.render.TessellatorAccess;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.cauldron.TileEntityCauldron;

/** The surface of what a cauldron holds. */
public final class CauldronLook {

    private static final int FULL_BRIGHT = 0xF000F0;

    private CauldronLook() {}

    /** Sets the colour of the surface. @return its texture */
    public static IIcon prepare(IBlockAccess world, int x, int y, int z, IIcon water) {
        switch (Cauldrons.getContent(world.getBlockMetadata(x, y, z))) {
            case Cauldrons.LAVA:
                TessellatorAccess.current()
                    .setColorOpaque_I(0xFFFFFF);
                TessellatorAccess.current()
                    .setBrightness(FULL_BRIGHT);
                return Blocks.lava.getIcon(1, 0);
            case Cauldrons.POWDER_SNOW:
                TessellatorAccess.current()
                    .setColorOpaque_I(0xFFFFFF);
                return ModernItems.getBlock("powder_snow")
                    .getIcon(1, 0);
            case Cauldrons.POTION:
                if (world.getTileEntity(x, y, z) instanceof TileEntityCauldron tile) TessellatorAccess.current()
                    .setColorOpaque_I(tile.getColor());
                return water;
            default:
                return water;
        }
    }

    /** The swirls over a potion in Bedrock Edition. */
    public static void addParticles(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        if (Cauldrons.getLevel(meta) == 0 || Cauldrons.getContent(meta) != Cauldrons.POTION
            || !(world.getTileEntity(x, y, z) instanceof TileEntityCauldron tile)) return;
        int color = tile.getColor();
        world.spawnParticle(
            "mobSpell",
            x + 0.2D + random.nextDouble() * 0.6D,
            y + (6 + 3 * Cauldrons.getLevel(meta)) / 16.0D,
            z + 0.2D + random.nextDouble() * 0.6D,
            (color >> 16 & 255) / 255.0D,
            (color >> 8 & 255) / 255.0D,
            (color & 255) / 255.0D);
    }
}
