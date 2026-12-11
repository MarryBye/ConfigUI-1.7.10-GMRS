package com.marrybye.configui.api;

/**
 * One row in a configuration category. Values are read through the supplier
 * once, then staged until {@link ConfigScreenBuilder#apply()} is called. The
 * screen never writes to the mod config directly.
 */
public abstract class ConfigEntry {

    public enum Kind {
        BOOLEAN,
        INTEGER,
        DECIMAL,
        STRING,
        ENUM
    }

    private final String labelKey;
    private final String commentKey;

    protected ConfigEntry(String labelKey, String commentKey) {
        this.labelKey = labelKey;
        this.commentKey = commentKey;
    }

    public final String labelKey() {
        return labelKey;
    }

    public final String commentKey() {
        return commentKey;
    }

    public abstract Kind kind();

    /** Text shown on the control, built from the staged value. */
    public abstract String valueText();

    /** True when the staged value differs from the value the screen opened with. */
    public abstract boolean isDirty();

    /** Stage the default value. Does not write to the mod config. */
    public abstract void resetToDefault();

    /** Discard the staged value and return to the value the screen opened with. */
    public abstract void revert();

    /** Write the staged value to the mod config. */
    public abstract void apply();

    public boolean booleanValue() {
        return false;
    }

    public void toggle() {}

    public float sliderValue() {
        return 0.0F;
    }

    public void sliderValue(float value) {}

    public String textValue() {
        return "";
    }

    public void textValue(String value) {}
}
