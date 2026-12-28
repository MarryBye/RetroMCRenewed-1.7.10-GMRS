package com.marrybye.retromcrenewed.modules.emi.client.search;

import java.util.List;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

public class LogicalOrQuery extends Query {

    private final List<Query> queries;

    public LogicalOrQuery(List<Query> queries) {
        this.queries = queries;
    }

    @Override
    public boolean matches(EmiStack stack) {
        for (int i = 0; i < queries.size(); i++) {
            Query q = queries.get(i);
            boolean success = !q.negated;
            if (q.matches(stack) == success) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean matchesUnbaked(EmiStack stack) {
        for (int i = 0; i < queries.size(); i++) {
            Query q = queries.get(i);
            boolean success = !q.negated;
            if (q.matchesUnbaked(stack) == success) {
                return true;
            }
        }
        return false;
    }
}
