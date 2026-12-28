package com.marrybye.retromcrenewed.modules.emi.client.search;

import java.util.Set;

import com.google.common.collect.Sets;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

public class NameQuery extends Query {

    private final Set<EmiStack> valid = Sets.newIdentityHashSet();
    private final String name;

    public NameQuery(String name) {
        EmiSearch.names.findAll(name.toLowerCase())
            .forEach(s -> valid.add(s.stack));
        this.name = name.toLowerCase();
    }

    @Override
    public boolean matches(EmiStack stack) {
        return valid.contains(stack);
    }

    @Override
    public boolean matchesUnbaked(EmiStack stack) {
        return getText(stack).getString()
            .toLowerCase()
            .contains(name);
    }

    public static Text getText(EmiStack stack) {
        return stack.getName();
    }
}
