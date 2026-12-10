package com.marrybye.configui.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class StringEntry extends ConfigEntry {

    private final Supplier<String> getter;
    private final Consumer<String> setter;
    private final String defaultValue;

    StringEntry(String labelKey, String commentKey, Supplier<String> getter, Consumer<String> setter,
        String defaultValue) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue == null ? "" : defaultValue;
    }

    @Override
    public Kind kind() {
        return Kind.STRING;
    }

    @Override
    public String textValue() {
        String value = getter.get();
        return value == null ? "" : value;
    }

    @Override
    public void textValue(String value) {
        setter.accept(value == null ? "" : value);
    }

    @Override
    public String valueText() {
        return textValue();
    }

    @Override
    public void reset() {
        setter.accept(defaultValue);
    }
}
