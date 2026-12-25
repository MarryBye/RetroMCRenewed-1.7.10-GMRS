package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.nether.NetherModule;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** CryingObsidianBlock of 26.4. */
public class BlockCryingObsidian extends BlockNether {

    public BlockCryingObsidian() {
        super("crying_obsidian", Material.rock, 50, 1200);
        this.light(10);
        this.tool("pickaxe", 3);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (random.nextInt(5) != 0) return;
        ForgeDirection side = ForgeDirection.getOrientation(random.nextInt(6));
        if (side == ForgeDirection.UP
            || world.isSideSolid(x + side.offsetX, y + side.offsetY, z + side.offsetZ, side.getOpposite(), true))
            return;
        NetherModule.get()
            .showTear(
                world,
                x + offset(side.offsetX, random),
                y + offset(side.offsetY, random),
                z + offset(side.offsetZ, random));
    }

    private static double offset(int side, Random random) {
        return side == 0 ? random.nextDouble() : 0.5D + side * 0.6D;
    }
}
