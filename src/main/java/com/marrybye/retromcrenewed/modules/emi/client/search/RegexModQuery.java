package com.marrybye.retromcrenewed.modules.emi.client.search;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;

public class RegexModQuery extends Query {

    private final Pattern pattern;

    public RegexModQuery(String name) {
        Pattern p = null;
        try {
            p = Pattern.compile(name, Pattern.CASE_INSENSITIVE);
        } catch (Exception e) {}
        pattern = p;
    }

    @Override
    public boolean matches(EmiStack stack) {
        if (pattern == null) {
            return false;
        }
        String namespace = stack.getId()
            .getResourceDomain();
        String mod = EmiUtil.getModName(namespace);
        Matcher m = pattern.matcher(mod);
        return m.find();
    }
}
