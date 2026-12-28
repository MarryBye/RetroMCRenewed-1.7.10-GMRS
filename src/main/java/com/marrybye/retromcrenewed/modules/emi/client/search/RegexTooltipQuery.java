package com.marrybye.retromcrenewed.modules.emi.client.search;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

public class RegexTooltipQuery extends Query {

    private final Pattern pattern;

    public RegexTooltipQuery(String name) {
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
        for (Text text : TooltipQuery.getText(stack)) {
            Matcher m = pattern.matcher(text.getString());
            if (m.find()) {
                return true;
            }
        }
        return false;
    }
}
