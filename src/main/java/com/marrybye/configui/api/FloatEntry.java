package com.marrybye.configui.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class FloatEntry extends ConfigEntry {

    private final Supplier<Float> getter;
    private final Consumer<Float> setter;
    private final float defaultValue;
    private final float min;
    private final float max;
    private final float step;

    FloatEntry(String labelKey, String commentKey, Supplier<Float> getter, Consumer<Float> setter, float defaultValue,
        float min, float max, float step) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.step = Math.max(0.0001F, step);
    }

    @Override
    public Kind kind() {
        return Kind.DECIMAL;
    }

    @Override
    public float sliderValue() {
        float value = getter.get() == null ? defaultValue : getter.get();
        if (max == min) {
            return 0.0F;
        }
        return (value - min) / (max - min);
    }

    @Override
    public void sliderValue(float value) {
        float raw = min + value * (max - min);
        float snapped = min + Math.round((raw - min) / step) * step;
        setter.accept(Math.max(min, Math.min(max, snapped)));
    }

    @Override
    public String valueText() {
        return String.format(java.util.Locale.ROOT, "%.2f", getter.get() == null ? defaultValue : getter.get());
    }

    @Override
    public void reset() {
        setter.accept(defaultValue);
    }
}
