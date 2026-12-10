package com.marrybye.configui.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class BooleanEntry extends ConfigEntry {

    private final Supplier<Boolean> getter;
    private final Consumer<Boolean> setter;
    private final boolean defaultValue;

    BooleanEntry(String labelKey, String commentKey, Supplier<Boolean> getter, Consumer<Boolean> setter,
        boolean defaultValue) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue;
    }

    @Override
    public Kind kind() {
        return Kind.BOOLEAN;
    }

    @Override
    public boolean booleanValue() {
        return Boolean.TRUE.equals(getter.get());
    }

    @Override
    public void toggle() {
        setter.accept(!booleanValue());
    }

    @Override
    public String valueText() {
        return booleanValue() ? "true" : "false";
    }

    @Override
    public void reset() {
        setter.accept(defaultValue);
    }
}
