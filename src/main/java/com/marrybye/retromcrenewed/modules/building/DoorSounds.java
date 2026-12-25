package com.marrybye.retromcrenewed.modules.building;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.world.World;

/**
 * Doors of 26.4 sound by their material. The event of 1.7.10 only says that a door moved, so its unused number tells
 * how: 1 open, 2 closed.
 */
public final class DoorSounds {

    /** The number of the event in {@code World.playAuxSFX}. */
    public static final int EVENT = 1003;
    public static final int OPEN = 1;
    public static final int CLOSED = 2;
    private static final int OPEN_BIT = 4;
    private static final String PREFIX = "tile.retromcrenewed.";

    private DoorSounds() {}

    /** How the door stands, or 0 when it is none of this mod. */
    public static int getState(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (getEvent(block, true) == null) return 0;
        boolean open = block instanceof BlockDoor door ? door.func_150015_f(world, x, y, z)
            : (world.getBlockMetadata(x, y, z) & OPEN_BIT) != 0;
        return open ? OPEN : CLOSED;
    }

    /** The sound event, or null for doors of others. */
    public static String getEvent(Block block, boolean open) {
        String name = block.getUnlocalizedName();
        if (!name.startsWith(PREFIX)) return null;
        String kind = block instanceof BlockDoor ? "door"
            : block instanceof BlockTrapDoor ? "trapdoor" : block instanceof BlockFenceGate ? "fence_gate" : null;
        if (kind == null) return null;
        String material = name.contains("iron") ? "iron_"
            : name.contains("copper") ? "copper_"
                : name.contains("crimson") || name.contains("warped") ? "nether_wood_"
                    : name.contains("cherry") ? "cherry_wood_"
                        : name.contains("bamboo") ? "bamboo_wood_" : "fence_gate".equals(kind) ? "" : "wooden_";
        return "retromcrenewed:block." + material + kind + (open ? ".open" : ".close");
    }
}
