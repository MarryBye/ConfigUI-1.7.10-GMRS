package com.marrybye.configui.api;

/**
 * One row in a configuration category. Values are read and written through the
 * suppliers and consumers supplied by the owning mod, so the screen never owns
 * the configuration state itself.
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

    /** Text shown on the control, already formatted by the entry. */
    public abstract String valueText();

    /** Restore the default value. */
    public abstract void reset();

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
