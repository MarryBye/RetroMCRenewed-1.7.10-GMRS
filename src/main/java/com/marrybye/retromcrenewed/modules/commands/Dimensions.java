package com.marrybye.retromcrenewed.modules.commands;

import java.util.Set;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import com.marrybye.retromcrenewed.common.registry.IdTable;

/** Dimensions by names like those of 26.4. The numbers of 1.7.10 work too. */
public final class Dimensions {

    private Dimensions() {}

    public static String id(World world) {
        return switch (world.provider.dimensionId) {
            case 0 -> "minecraft:overworld";
            case -1 -> "minecraft:the_nether";
            case 1 -> "minecraft:the_end";
            default -> table().id((WorldServer) world);
        };
    }

    private static IdTable<WorldServer> table() {
        IdTable<WorldServer> table = new IdTable<>();
        for (WorldServer world : DimensionManager.getWorlds()) {
            int number = world.provider.dimensionId;
            String id = number >= -1 && number <= 1 ? id(world) : IdTable.snakeCase(world.provider.getDimensionName());
            table.add(id, world, String.valueOf(number));
        }
        return table;
    }

    public static WorldServer get(String id) {
        return table().get(id);
    }

    public static Set<String> ids() {
        return table().ids();
    }
}
