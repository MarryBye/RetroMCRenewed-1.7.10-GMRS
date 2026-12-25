package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.BonemealEvent;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** NetherrackBlock of 26.4: bone meal spreads nylium that is near. */
public final class NetherrackBonemeal {

    @SubscribeEvent
    public void onBonemeal(BonemealEvent event) {
        World world = event.world;
        if (event.block != Blocks.netherrack || world.getBlock(event.x, event.y + 1, event.z)
            .isOpaqueCube()) return;
        boolean crimson = false;
        boolean warped = false;
        for (int x = -1; x <= 1; ++x) {
            for (int y = -1; y <= 1; ++y) {
                for (int z = -1; z <= 1; ++z) {
                    Block block = world.getBlock(event.x + x, event.y + y, event.z + z);
                    crimson |= block == NetherBlocks.crimsonNylium;
                    warped |= block == NetherBlocks.warpedNylium;
                }
            }
        }
        if (!crimson && !warped) return;
        event.setResult(Event.Result.ALLOW);
        if (world.isRemote) return;
        boolean first = crimson && (!warped || world.rand.nextBoolean());
        world.setBlock(event.x, event.y, event.z, first ? NetherBlocks.crimsonNylium : NetherBlocks.warpedNylium);
    }
}
