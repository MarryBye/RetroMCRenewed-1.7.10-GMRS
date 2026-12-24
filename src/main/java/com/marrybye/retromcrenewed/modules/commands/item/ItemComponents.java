package com.marrybye.retromcrenewed.modules.commands.item;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.GameIds;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.TextParser;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtHints;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtTools;

/**
 * The item components of 26.4 that 1.7.10 can express in the damage and the NBT of an item. Everything else, also of
 * mods, is written with custom_data, which is the NBT itself here.
 */
final class ItemComponents {

    interface Writer {

        void write(ItemStack stack, NBTBase value) throws CommandSyntaxException;
    }

    static final class Component {

        final String name;
        final Writer writer;
        final Predicate<ItemStack> present;
        final Supplier<NBTTagCompound> example;

        Component(String name, Writer writer, Predicate<ItemStack> present, Supplier<NBTTagCompound> example) {
            this.name = name;
            this.writer = writer;
            this.present = present;
            this.example = example;
        }
    }

    private static final Dynamic2CommandExceptionType ERROR_MALFORMED = Errors
        .dynamic2("arguments.item.component.malformed");
    private static final Map<String, Component> COMPONENTS = new TreeMap<>();

    private ItemComponents() {}

    private static void add(String name, Writer writer, Predicate<ItemStack> present,
        Supplier<NBTTagCompound> example) {
        COMPONENTS.put("minecraft:" + name, new Component(name, writer, present, example));
    }

    static {
        Supplier<NBTTagCompound> none = NBTTagCompound::new;
        add(
            "damage",
            (stack, value) -> stack.setItemDamage(integer("damage", value)),
            stack -> stack.getItemDamage() != 0,
            none);
        add(
            "custom_name",
            (stack, value) -> stack.setStackDisplayName(TextParser.toFormattedText(value)),
            ItemStack::hasDisplayName,
            ItemComponents::textExample);
        add("lore", (stack, value) -> {
            if (!(value instanceof NBTTagList lines)) throw malformed("lore", "Not a list");
            NBTTagList lore = new NBTTagList();
            for (NBTBase line : NbtTools.elements(lines))
                lore.appendTag(new NBTTagString(TextParser.toFormattedText(line)));
            display(stack).setTag("Lore", lore);
        }, stack -> hasDisplay(stack, "Lore"), none);
        add("dyed_color", (stack, value) -> {
            NBTBase color = value instanceof NBTTagCompound compound ? compound.getTag("rgb") : value;
            display(stack).setInteger("color", integer("dyed_color", color));
        }, stack -> hasDisplay(stack, "color"), none);
        add(
            "enchantments",
            (stack, value) -> writeEnchantments("enchantments", "ench", stack, value),
            stack -> has(stack, "ench"),
            ItemComponents::enchantmentExample);
        add(
            "stored_enchantments",
            (stack, value) -> writeEnchantments("stored_enchantments", "StoredEnchantments", stack, value),
            stack -> has(stack, "StoredEnchantments"),
            ItemComponents::enchantmentExample);
        add(
            "repair_cost",
            (stack, value) -> stack.setRepairCost(integer("repair_cost", value)),
            stack -> has(stack, "RepairCost"),
            none);
        add("profile", (stack, value) -> {
            NBTBase name = value instanceof NBTTagCompound compound ? compound.getTag("name") : value;
            if (!(name instanceof NBTTagString text)) throw malformed("profile", "Not a string");
            tag(stack).setString("SkullOwner", text.func_150285_a_());
        }, stack -> has(stack, "SkullOwner"), none);
        add("custom_data", (stack, value) -> {
            if (!(value instanceof NBTTagCompound data)) throw malformed("custom_data", "Not a map: " + value);
            NbtTools.merge(tag(stack), data);
        }, ItemStack::hasTagCompound, NbtHints::item);
    }

    static Component get(String id) {
        return COMPONENTS.get(Ids.withNamespace(id));
    }

    static Set<String> ids() {
        return COMPONENTS.keySet();
    }

    static CommandSyntaxException malformed(String component, String message) {
        return ERROR_MALFORMED.create("minecraft:" + component, message);
    }

    private static int integer(String component, NBTBase value) throws CommandSyntaxException {
        if (!(value instanceof NBTBase.NBTPrimitive number)) throw malformed(component, "Not a number: " + value);
        return number.func_150287_d();
    }

    private static NBTTagCompound tag(ItemStack stack) {
        if (stack.stackTagCompound == null) stack.stackTagCompound = new NBTTagCompound();
        return stack.stackTagCompound;
    }

    private static NBTTagCompound display(ItemStack stack) {
        NBTTagCompound tag = tag(stack);
        if (!tag.hasKey("display", 10)) tag.setTag("display", new NBTTagCompound());
        return tag.getCompoundTag("display");
    }

    private static boolean has(ItemStack stack, String key) {
        return stack.stackTagCompound != null && stack.stackTagCompound.hasKey(key);
    }

    private static boolean hasDisplay(ItemStack stack, String key) {
        return stack.stackTagCompound != null && stack.stackTagCompound.getCompoundTag("display")
            .hasKey(key);
    }

    private static void writeEnchantments(String component, String key, ItemStack stack, NBTBase value)
        throws CommandSyntaxException {
        if (!(value instanceof NBTTagCompound levels)) throw malformed(component, "Not a map: " + value);
        NBTTagList list = new NBTTagList();
        for (String name : NbtTools.keys(levels)) {
            Enchantment enchantment = GameIds.enchantments()
                .get(name);
            if (enchantment == null) throw malformed(component, "Unknown enchantment " + name);
            NBTTagCompound entry = new NBTTagCompound();
            entry.setShort("id", (short) enchantment.effectId);
            entry.setShort("lvl", (short) integer(component, levels.getTag(name)));
            list.appendTag(entry);
        }
        tag(stack).setTag(key, list);
    }

    private static NBTTagCompound enchantmentExample() {
        NBTTagCompound example = new NBTTagCompound();
        for (String id : GameIds.enchantments()
            .ids()) example.setInteger(id.replaceFirst("^minecraft:", ""), 1);
        return example;
    }

    private static NBTTagCompound textExample() {
        NBTTagCompound example = new NBTTagCompound();
        example.setString("text", "");
        example.setString("color", "");
        for (String flag : new String[] { "bold", "italic", "underlined", "strikethrough", "obfuscated" })
            example.setBoolean(flag, true);
        return example;
    }
}
