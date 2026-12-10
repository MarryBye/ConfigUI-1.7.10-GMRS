package com.marrybye.configui.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class EnumEntry<E extends Enum<E>> extends ConfigEntry {

    private final Supplier<E> getter;
    private final Consumer<E> setter;
    private final E defaultValue;
    private final E[] values;

    EnumEntry(String labelKey, String commentKey, Supplier<E> getter, Consumer<E> setter, E defaultValue, E[] values) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue;
        this.values = values.clone();
    }

    @Override
    public Kind kind() {
        return Kind.ENUM;
    }

    @Override
    public void toggle() {
        E current = getter.get();
        int index = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                index = i;
                break;
            }
        }
        setter.accept(values[(index + 1) % values.length]);
    }

    @Override
    public String valueText() {
        E value = getter.get();
        return value == null ? "" : value.name();
    }

    @Override
    public void reset() {
        setter.accept(defaultValue);
    }
}
