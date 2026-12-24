package com.marrybye.retromcrenewed.modules.commands.nbt;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.brigadier.LiteralMessage;
import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.CommandsModule;
import com.marrybye.retromcrenewed.modules.commands.GameIds;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;

/**
 * Suggests the keys of NBT, which 26.4 does not do. The keys come from what the game itself writes for such an entity,
 * block or item, so they are right for mods as well.
 */
public final class NbtHints {

    private static final Map<String, NBTTagCompound> ENTITIES = new HashMap<>();
    private static final Map<String, NBTTagCompound> BLOCKS = new HashMap<>();

    /** Keys that are only written if they are set. */
    private static final String ANY_ENTITY = "{Tags:[\"\"],Riding:{id:\"\"},Invulnerable:0b}";
    private static final String ANY_MOB = "{CustomName:\"\",CustomNameVisible:0b,PersistenceRequired:0b,"
        + "Leashed:0b,ActiveEffects:[{Id:1b,Amplifier:0b,Duration:600,Ambient:0b}]}";
    private static final String ITEM = "{display:{Name:\"\",Lore:[\"\"],color:0},ench:[{id:16s,lvl:1s}],"
        + "StoredEnchantments:[{id:16s,lvl:1s}],RepairCost:0,"
        + "AttributeModifiers:[{AttributeName:\"generic.attackDamage\",Name:\"\",Amount:1.0d,Operation:0,"
        + "UUIDMost:1L,UUIDLeast:1L}],CustomPotionEffects:[{Id:1b,Amplifier:0b,Duration:600,Ambient:0b}],"
        + "SkullOwner:\"\",title:\"\",author:\"\",pages:[\"\"],"
        + "Fireworks:{Flight:1b,Explosions:[{Type:0b,Flicker:0b,Trail:0b,Colors:[I;0],FadeColors:[I;0]}]},"
        + "Explosion:{Type:0b,Flicker:0b,Trail:0b,Colors:[I;0],FadeColors:[I;0]}}";
    private static NBTTagCompound item;

    private NbtHints() {}

    private static NBTTagCompound parse(String text) {
        try {
            return SnbtReader.readCompound(new StringReader(text));
        } catch (CommandSyntaxException e) {
            throw new IllegalArgumentException(text, e);
        }
    }

    public static NBTTagCompound item() {
        if (item == null) item = parse(ITEM);
        return item;
    }

    public static NBTTagCompound entity(String id) {
        return ENTITIES.computeIfAbsent(id == null ? "" : id, key -> {
            NBTTagCompound result = parse(ANY_ENTITY);
            Class<?> type = GameIds.entities()
                .get(key.isEmpty() ? "minecraft:pig" : key);
            if (type == null) return result;
            if (EntityLiving.class.isAssignableFrom(type)) NbtTools.merge(result, parse(ANY_MOB));
            try {
                Entity entity = (Entity) type.getConstructor(World.class)
                    .newInstance(MinecraftServer.getServer().worldServers[0]);
                NbtTools.merge(result, EntityData.read(entity));
            } catch (ReflectiveOperationException | RuntimeException e) {
                // Some entities of mods cannot be written before they are in a world.
                CommandsModule.LOG.debug("No NBT suggestions for {}", key, e);
            }
            return result;
        });
    }

    public static NBTTagCompound block(Block block, int metadata) {
        String key = Block.blockRegistry.getNameForObject(block) + "/" + metadata;
        return BLOCKS.computeIfAbsent(key, k -> {
            NBTTagCompound result = new NBTTagCompound();
            if (!block.hasTileEntity(metadata)) return result;
            try {
                TileEntity tile = block.createTileEntity(MinecraftServer.getServer().worldServers[0], metadata);
                if (tile != null) tile.writeToNBT(result);
            } catch (RuntimeException e) {
                CommandsModule.LOG.debug("No NBT suggestions for {}", key, e);
            }
            return result;
        });
    }

    public static CompletableFuture<Suggestions> suggest(SuggestionContext source, CommandContext<?> context,
        SnbtReader open, SuggestionsBuilder builder, Supplier<NBTTagCompound> example) {
        if (!(source instanceof CommandSource)) return source.customSuggestion(context);
        return suggest(open, builder, example.get());
    }

    static CompletableFuture<Suggestions> suggest(SnbtReader open, SuggestionsBuilder builder, NBTTagCompound example) {
        SuggestionsBuilder rest = builder.createOffset(open.getExpectedAt());
        NBTBase at = find(example, open.getPath());
        String typed = rest.getRemaining();
        switch (open.getExpected()) {
            case KEY -> {
                if (at instanceof NBTTagCompound compound) suggestKeys(compound, open.getUsedKeys(), rest, typed);
                if (typed.isEmpty()) rest.suggest("}");
            }
            case VALUE -> {
                if (typed.isEmpty()) suggestValue(at, open.getPath(), rest);
            }
            case NEXT -> {
                if (typed.isEmpty()) rest.suggest(",")
                    .suggest(String.valueOf(open.getClosing()));
            }
            default -> {}
        }
        return rest.buildFuture();
    }

    private static NBTBase find(NBTBase root, List<String> path) {
        NBTBase at = root;
        for (String key : path) {
            if (at instanceof NBTTagCompound compound) at = compound.getTag(key);
            else if (at instanceof NBTTagList list && list.tagCount() > 0) at = NbtTools.elements(list)
                .get(0);
            else return null;
        }
        return at;
    }

    private static void suggestKeys(NBTTagCompound compound, Set<String> used, SuggestionsBuilder builder,
        String typed) {
        String start = (typed.startsWith("\"") ? typed.substring(1) : typed).toLowerCase(Locale.ROOT);
        for (String key : new TreeSet<>(NbtTools.keys(compound))) {
            if (used.contains(key) || !key.toLowerCase(Locale.ROOT)
                .startsWith(start)) continue;
            String name = key.matches("[A-Za-z0-9_.+-]+") ? key : '"' + key + '"';
            builder.suggest(name + ":", new LiteralMessage(NbtTools.typeName(compound.getTag(key))));
        }
    }

    private static void suggestValue(NBTBase example, List<String> path, SuggestionsBuilder builder) {
        if (example instanceof NBTTagByte) builder.suggest("0b")
            .suggest("1b");
        else if (example instanceof NBTTagString) builder.suggest("\"");
        else if (example instanceof NBTTagCompound || example == null && path.isEmpty()) builder.suggest("{");
        else if (example instanceof NBTTagIntArray) builder.suggest("[I;");
        else if (example instanceof NBTTagByteArray) builder.suggest("[B;");
        else if (example instanceof NBTTagList) builder.suggest("[");
        else if (example != null)
            builder.suggest(NbtText.plain(example), new LiteralMessage(NbtTools.typeName(example)));
    }
}
