package com.marrybye.retromcrenewed.modules.emi.client.stack.serializer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import net.minecraft.util.ResourceLocation;

import org.junit.Test;

import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.TagKey;

public class TagEmiIngredientSerializerTest {

    @Test
    public void readsWhatItWrites() {
        for (TagKey.Type type : TagKey.Type.values()) {
            TagKey<?> key = new TagKey<>(new ResourceLocation("forge", "plank/wood"), type);
            TagKey<?> read = TagEmiIngredientSerializer.parse(TagEmiIngredientSerializer.write(key));
            assertEquals(type, read.getType());
            assertEquals(key.id(), read.id());
        }
    }

    @Test
    public void otherTextIsNoTag() {
        assertNull(TagEmiIngredientSerializer.parse("item:minecraft:stone"));
    }
}
