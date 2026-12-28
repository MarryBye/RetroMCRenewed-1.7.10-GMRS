package com.marrybye.retromcrenewed.modules.emi.client.search;

import java.util.Set;

import com.google.common.collect.Sets;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

public class AliasQuery extends Query {

    private final Set<EmiStack> valid;

    public AliasQuery(String name) {
        valid = Sets.newHashSet(EmiSearch.aliases.findAll(name.toLowerCase()));
    }

    @Override
    public boolean matches(EmiStack stack) {
        return valid.contains(stack);
    }
}
