package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.config;

/** An option of a mod in the config of Not Enough Items. There is no such file here, so it keeps its usual value. */
public class ConfigTag extends ConfigTagParent {

    private String value;

    public ConfigTag setComment(String comment) {
        return this;
    }

    public ConfigTag setDefaultValue(String value) {
        if (this.value == null) this.value = value;
        return this;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void setIntValue(int value) {
        this.setValue(Integer.toString(value));
    }

    public void setBooleanValue(boolean value) {
        this.setValue(Boolean.toString(value));
    }

    public String getValue() {
        return this.value;
    }

    public String getValue(String usual) {
        return this.setDefaultValue(usual).value;
    }

    public int getIntValue() {
        return this.getIntValue(0);
    }

    public int getIntValue(int usual) {
        try {
            return Integer.parseInt(this.getValue(Integer.toString(usual)));
        } catch (NumberFormatException e) {
            return usual;
        }
    }

    public boolean getBooleanValue() {
        return this.getBooleanValue(false);
    }

    public boolean getBooleanValue(boolean usual) {
        return Boolean.parseBoolean(this.getValue(Boolean.toString(usual)));
    }
}
