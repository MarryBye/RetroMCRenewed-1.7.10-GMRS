package com.marrybye.retromcrenewed.modules.emi.client.search;

import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiTags;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiTagKey;

public class RegexTagQuery extends Query {

    private final Set<Object> valid;

    public RegexTagQuery(String name) {
        Pattern p = null;
        try {
            p = Pattern.compile(name, Pattern.CASE_INSENSITIVE);
        } catch (Exception e) {}
        if (p == null) {
            valid = Immutable.setOf();
        } else {
            final Pattern pat = p;
            valid = Stream
                .<EmiTagKey<?>>concat(
                    EmiTags.TAGS.stream(),
                    EmiTagKey.fromRegistry(Block.class, EmiPort.getBlockRegistry()))
                .filter(t -> {
                    if (t.hasTranslation()) {
                        if (pat.matcher(
                            t.getTagName()
                                .getString()
                                .toLowerCase())
                            .find()) {
                            return true;
                        }
                    }
                    if (pat.matcher(
                        t.id()
                            .toString())
                        .find()) {
                        return true;
                    }
                    return false;
                })
                .flatMap(v -> v.stream())
                .collect(Collectors.toSet());
        }
    }

    @Override
    public boolean matches(EmiStack stack) {
        if (stack.getKey() instanceof ItemBlock bi && valid.contains(bi.field_150939_a)) {
            return true;
        }
        return valid.contains(stack.getKey());
    }
}
