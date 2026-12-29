package com.marrybye.retromcrenewed.modules.carry;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockFurnace;
import net.minecraft.block.BlockHopper;

import com.marrybye.retromcrenewed.api.carry.CarriableBlocks;

/** What can be carried. A client has those of the server it plays on. */
public final class CarryRules {

    /** Of the server, or null while the client is not on one. */
    private static CarryRules received;
    private static boolean isTurnedOff;

    public final boolean isEnabled;
    /** Furnaces, dispensers, hoppers and brewing stands as well. */
    public final boolean machines;
    public final String[] others;
    public final String[] forbidden;

    public CarryRules(boolean isEnabled, boolean machines, String[] others, String[] forbidden) {
        this.isEnabled = isEnabled;
        this.machines = machines;
        this.others = others;
        this.forbidden = forbidden;
    }

    /** Those of the config of this side. */
    public static CarryRules own() {
        return new CarryRules(
            CarryConfig.carryChests && !isTurnedOff,
            CarryConfig.carryMachines,
            CarryConfig.otherBlocks,
            CarryConfig.forbiddenBlocks);
    }

    /** Another mod does the same. What somebody carries already can still be put down. */
    public static void turnOff() {
        isTurnedOff = true;
    }

    public static void receive(CarryRules rules) {
        received = rules;
    }

    /** What the client may ask for. */
    public static boolean canAsk(Block block) {
        return received != null && received.allows(block, Block.blockRegistry.getNameForObject(block));
    }

    public boolean allows(Block block, String name) {
        if (!this.isEnabled || contains(this.forbidden, name)) return false;
        return block instanceof BlockChest || this.machines && isMachine(block)
            || CarriableBlocks.contains(block)
            || contains(this.others, name);
    }

    /** Those of the game with things in them. Whatever mods derive from these works alike. */
    private static boolean isMachine(Block block) {
        return block instanceof BlockFurnace || block instanceof BlockDispenser
            || block instanceof BlockHopper
            || block instanceof BlockBrewingStand;
    }

    private static boolean contains(String[] names, String name) {
        return name != null && Arrays.stream(names)
            .anyMatch(other -> isSame(other, name));
    }

    /** Names of the game itself may be without "minecraft:". */
    private static boolean isSame(String written, String name) {
        return written.equalsIgnoreCase(name) || written.indexOf(':') < 0 && ("minecraft:" + written).equals(name);
    }
}
