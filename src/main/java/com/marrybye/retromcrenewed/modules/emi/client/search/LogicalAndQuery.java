package com.marrybye.retromcrenewed.modules.emi.client.search;

import java.util.List;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

public class LogicalAndQuery extends Query {

    private final List<Query> queries;

    public LogicalAndQuery(List<Query> queries) {
        this.queries = queries;
    }

    @Override
    public boolean matches(EmiStack stack) {
        for (int i = 0; i < queries.size(); i++) {
            Query q = queries.get(i);
            boolean failure = q.negated;
            if (q.matches(stack) == failure) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean matchesUnbaked(EmiStack stack) {
        for (int i = 0; i < queries.size(); i++) {
            Query q = queries.get(i);
            boolean failure = q.negated;
            if (q.matchesUnbaked(stack) == failure) {
                return false;
            }
        }
        return true;
    }
}
