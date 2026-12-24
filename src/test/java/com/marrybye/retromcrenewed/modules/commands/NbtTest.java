package com.marrybye.retromcrenewed.modules.commands;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;

import org.junit.Test;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtPath;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtText;
import com.marrybye.retromcrenewed.modules.commands.nbt.SnbtReader;

public class NbtTest {

    private static NBTTagCompound read(String text) throws CommandSyntaxException {
        return SnbtReader.readCompound(new StringReader(text));
    }

    private static NbtPath path(String text) throws CommandSyntaxException {
        return NbtPath.parse(new StringReader(text));
    }

    @Test
    public void readsNumbersOfAllTypes() throws CommandSyntaxException {
        NBTTagCompound tag = read("{a:1b,b:2s,c:3,d:4L,e:1.5f,f:2.5,g:true,h:0x1F,i:1_000,j:1e3}");
        assertEquals(
            1,
            tag.getTag("a")
                .getId());
        assertEquals(
            2,
            tag.getTag("b")
                .getId());
        assertEquals(
            3,
            tag.getTag("c")
                .getId());
        assertEquals(
            4,
            tag.getTag("d")
                .getId());
        assertEquals(
            5,
            tag.getTag("e")
                .getId());
        assertEquals(
            6,
            tag.getTag("f")
                .getId());
        assertEquals(1, tag.getByte("g"));
        assertEquals(31, tag.getInteger("h"));
        assertEquals(1000, tag.getInteger("i"));
        assertEquals(1000.0D, tag.getDouble("j"), 0.0D);
    }

    @Test
    public void readsStringsListsAndArrays() throws CommandSyntaxException {
        NBTTagCompound tag = read("{id:\"minecraft:pig\", 'my key': 'it\\'s', list:[{x:1},{x:2},], array:[I;1,2,3]}");
        assertEquals("minecraft:pig", tag.getString("id"));
        assertEquals("it's", tag.getString("my key"));
        assertEquals(
            2,
            tag.getTagList("list", 10)
                .tagCount());
        assertEquals(3, tag.getIntArray("array").length);
    }

    @Test
    public void refusesMistakes() {
        for (String text : new String[] { "", "{", "{a}", "{a:}", "{a:1,,b:2}", "{a:[I;1,x]}", "{a:\"open}", "[1]" })
            assertThrows(text, CommandSyntaxException.class, () -> read(text));
    }

    @Test
    public void writesWhatItReads() throws CommandSyntaxException {
        NBTTagCompound tag = read("{a:1b,text:\"a \\\"b\\\"\",deep:{x:1s,y:2.5d,array:[I;1,2]}}");
        assertEquals(tag, read(NbtText.plain(tag)));
    }

    /** Paths into lists need the mixin accessor of lists, which exists only in the game. */
    @Test
    public void findsAndChangesPaths() throws CommandSyntaxException {
        NBTTagCompound tag = read("{tag:{\"a b\":{c:5}}}");
        assertEquals(
            "5",
            path("tag.\"a b\".c").get(tag)
                .get(0)
                .toString());
        assertEquals(1, path("tag.new.value").set(tag, new NBTTagInt(7)));
        assertEquals(
            7,
            tag.getCompoundTag("tag")
                .getCompoundTag("new")
                .getInteger("value"));
        assertEquals(1, path("tag.new").remove(tag));
        assertThrows(CommandSyntaxException.class, () -> path("tag.new").get(tag));
    }
}
