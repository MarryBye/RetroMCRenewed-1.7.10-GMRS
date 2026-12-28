package com.marrybye.retromcrenewed.modules.emi.client.recipe.special;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiPatternCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.GeneratedSlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;

public class EmiBookCloningRecipe extends EmiPatternCraftingRecipe {

    // TODO more book stuff
    private static final List<String> AUTHORS = Immutable.listOf(
        "Emi",
        "A Rabbit",
        "[REDACTED]",
        "Jeb",
        "The Multiversal Author's Guild",
        "Another Book",
        "A Collection of Branches",
        "Unknown");
    private static final List<String> MOD_AUTHORS = EmiAgnos.getAllModAuthors();
    private static final List<String> MOD = EmiAgnos.getAllModNames();
    private static final List<String> NOUN = Immutable.listOf(
        "Bunnies",
        "Apples",
        "Rocks",
        "Antimemetics",
        "a Rabbit",
        "Deers",
        "Mice",
        "a Dog",
        "Bnuuy",
        "Kitties",
        "Reconstruction",
        "Dawn",
        "Time",
        "Night",
        "the Sky",
        "Diamonds",
        "Pickaxes",
        "Planks",
        "Stone",
        "Slime",
        "Creepers",
        "Iron",
        "Redstone",
        "Trinkets",
        "Fungiculture",
        "Floralisia",
        "Chime",
        "Yttr",
        "Mnemonics",
        "Quilt");
    private static final List<String> OBJECT = Stream.concat(
        Immutable.listOf("Fighting Monsters")
            .stream(),
        NOUN.stream())
        .collect(Collectors.toList());
    private static final List<String> ADJECTIVE = Immutable.listOf(
        "Cool",
        "Introductory",
        "Diffused",
        "Wooden",
        "Slimey",
        "Dark",
        "Antimemetic",
        "Fun",
        "Fuzzy",
        "Tall",
        "Rotund",
        "Jovial",
        "" // Lol blank adjective, leaving it
    );
    private static final List<String> IMPERATIVE = Immutable
        .listOf("A Guide to", "Introduction to", "Discussing", "The Making of");
    private static final List<Template> TEMPLATES = Immutable.listOf(
        Template.of(IMPERATIVE, ADJECTIVE, OBJECT),
        Template.of(ADJECTIVE, OBJECT, "101"),
        Template.of(IMPERATIVE, OBJECT),
        Template.of(NOUN, "and", NOUN),
        Template.of(NOUN, "1st Edition"),
        Template.of(IMPERATIVE, MOD));
    private static final EmiStack BOOK_AND_QUILL = EmiStack.of(Items.writable_book);
    private static final EmiStack WRITTEN_BOOK = EmiStack.of(Items.written_book);

    public EmiBookCloningRecipe(ResourceLocation id) {
        super(
            Immutable.listOf(WRITTEN_BOOK, BOOK_AND_QUILL),
            WRITTEN_BOOK.copy()
                .setAmount(2),
            id);
    }

    @Override
    public SlotWidget getInputWidget(int slot, int x, int y) {
        if (slot == 0) {
            return new GeneratedSlotWidget(r -> getWrittenBook(r, false), unique, x, y);
        } else if (slot == 1) {
            return new SlotWidget(BOOK_AND_QUILL, x, y);
        }
        return new SlotWidget(EmiStack.EMPTY, x, y);
    }

    @Override
    public SlotWidget getOutputWidget(int x, int y) {
        return new GeneratedSlotWidget(r -> getWrittenBook(r, true), unique, x, y);
    }

    private EmiStack getWrittenBook(Random random, boolean copy) {
        ItemStack stack = new ItemStack(Items.written_book);
        NBTTagCompound tag = new NBTTagCompound();
        String title = TEMPLATES.get(random.nextInt(TEMPLATES.size()))
            .resolve(random);
        if (title.length() > 0) {
            title = Character.toUpperCase(title.charAt(0)) + title.substring(1, title.length());
        }
        String author;
        if (random.nextInt(20) < 5) {
            author = MOD_AUTHORS.get(random.nextInt(MOD_AUTHORS.size()));
        } else {
            author = AUTHORS.get(random.nextInt(AUTHORS.size()));
        }
        tag.setString("title", title);
        tag.setString("author", author);
        tag.setTag("pages", new NBTTagList());
        stack.setTagCompound(tag);
        return EmiStack.of(stack);
    }

    public static class Template {

        private List<Object> parts;

        private Template(List<Object> parts) {
            this.parts = parts;
        }

        public static Template of(Object... parts) {
            return new Template(Arrays.asList(parts));
        }

        public String resolve(Random random) {
            String ret = resolvePart(random, parts.get(0));
            for (int i = 1; i < parts.size(); i++) {
                ret += " " + resolvePart(random, parts.get(i));
            }
            return ret;
        }

        private String resolvePart(Random random, Object part) {
            if (part instanceof String s) {
                return s;
            } else if (part instanceof List<?>l) {
                return (String) l.get(random.nextInt(l.size()));
            }
            return "";
        }
    }
}
