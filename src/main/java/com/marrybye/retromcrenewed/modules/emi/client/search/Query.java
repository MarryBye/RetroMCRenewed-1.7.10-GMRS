package com.marrybye.retromcrenewed.modules.emi.client.search;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

public abstract class Query {

    public boolean negated;

    public abstract boolean matches(EmiStack stack);

    public boolean matchesUnbaked(EmiStack stack) {
        return matches(stack);
    }
}
