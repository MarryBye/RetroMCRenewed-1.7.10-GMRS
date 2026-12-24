package com.marrybye.retromcrenewed.modules.commands.command;

import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

import com.marrybye.retromcrenewed.api.chat.ClickableText;
import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.GameIds;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.Structures;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.arguments.GameIdArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NameArgument;

/** Without points of interest, which 1.7.10 does not have. */
final class LocateCommand {

    private static final int BIOME_RADIUS = 6400;
    private static final int BIOME_STEP = 32;
    private static final DynamicCommandExceptionType ERROR_INVALID = Errors
        .dynamic("commands.locate.structure.invalid");
    private static final DynamicCommandExceptionType ERROR_NO_STRUCTURE = Errors
        .dynamic("commands.locate.structure.not_found");
    private static final DynamicCommandExceptionType ERROR_NO_BIOME = Errors.dynamic("commands.locate.biome.not_found");

    private LocateCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("locate", CommandSource.GAMEMASTERS)
                .then(
                    Commands.literal("structure")
                        .then(
                            Commands.argument("structure", new NameArgument(NameArgument.Kind.ID))
                                .suggests(
                                    (c, builder) -> Suggest.ids(
                                        Structures.ids(
                                            c.getSource()
                                                .getWorld()),
                                        builder))
                                .executes(LocateCommand::structure)))
                .then(
                    Commands.literal("biome")
                        .then(
                            Commands.argument("biome", new GameIdArgument(GameIdArgument.Kind.BIOME))
                                .executes(LocateCommand::biome))));
    }

    private static int structure(CommandContext<CommandSource> context) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        String id = Ids.withNamespace(NameArgument.get(context, "structure"));
        if (!Structures.ids(source.getWorld())
            .contains(id)) throw ERROR_INVALID.create(id);
        int x = MathHelper.floor_double(source.getPosition().xCoord);
        int z = MathHelper.floor_double(source.getPosition().zCoord);
        ChunkCoordIntPair found = Structures.find(source.getWorld(), id, x >> 4, z >> 4);
        if (found == null) throw ERROR_NO_STRUCTURE.create(id);
        return show(source, "structure", id, x, z, found.chunkXPos * 16 + 8, "~", found.chunkZPos * 16 + 8);
    }

    private static int biome(CommandContext<CommandSource> context) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        BiomeGenBase biome = (BiomeGenBase) context.getArgument("biome", Object.class);
        String id = GameIds.biomes()
            .id(biome);
        int x = MathHelper.floor_double(source.getPosition().xCoord);
        int y = MathHelper.floor_double(source.getPosition().yCoord);
        int z = MathHelper.floor_double(source.getPosition().zCoord);
        WorldChunkManager biomes = source.getWorld()
            .getWorldChunkManager();
        BiomeGenBase[] sample = null;
        for (int ring = 0; ring <= BIOME_RADIUS / BIOME_STEP; ring++) for (int dx = -ring; dx <= ring; dx++) {
            int step = Math.abs(dx) == ring || ring == 0 ? 1 : 2 * ring;
            for (int dz = -ring; dz <= ring; dz += step) {
                int blockX = x + dx * BIOME_STEP;
                int blockZ = z + dz * BIOME_STEP;
                sample = biomes.getBiomesForGeneration(sample, blockX >> 2, blockZ >> 2, 1, 1);
                if (sample[0] == biome) return show(source, "biome", id, x, z, blockX, String.valueOf(y), blockZ);
            }
        }
        throw ERROR_NO_BIOME.create(id);
    }

    private static int show(CommandSource source, String kind, String id, int fromX, int fromZ, int x, String y,
        int z) {
        double dx = x - fromX;
        double dz = z - fromZ;
        int distance = MathHelper.floor_double(Math.sqrt(dx * dx + dz * dz));
        source.sendSuccess(
            Texts.tr("commands.locate." + kind + ".success", id, ClickableText.coordinates(x, y, z), distance),
            false);
        return distance;
    }
}
