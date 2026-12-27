package com.marrybye.retromcrenewed.modules.carry;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;

import com.marrybye.retromcrenewed.api.carry.CarriableBlocks;

/** What can be carried. A client has those of the server it plays on. */
public final class CarryRules {

    /** Of the server, or null while the client is not on one. */
    private static CarryRules received;
    private static boolean isTurnedOff;

    public final boolean isEnabled;
    public final String[] others;
    public final String[] forbidden;

    public CarryRules(boolean isEnabled, String[] others, String[] forbidden) {
        this.isEnabled = isEnabled;
        this.others = others;
        this.forbidden = forbidden;
    }

    /** Those of the config of this side. */
    public static CarryRules own() {
        return new CarryRules(
            CarryConfig.carryChests && !isTurnedOff,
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
        return block instanceof BlockChest || CarriableBlocks.contains(block) || contains(this.others, name);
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
