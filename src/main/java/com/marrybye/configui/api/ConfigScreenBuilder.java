package com.marrybye.configui.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.marrybye.configui.ui.UiIcon;

/**
 * Collects the categories and options a mod wants to expose. The mod owns all
 * values through suppliers and consumers; the screen stages changes and applies
 * them only when the player presses Apply.
 */
public final class ConfigScreenBuilder {

    private final String modId;
    private final String titleKey;
    private final List<ConfigCategory> categories = new ArrayList<ConfigCategory>();
    private Runnable saveAction = new Runnable() {

        @Override
        public void run() {}
    };

    public ConfigScreenBuilder(String modId, String titleKey) {
        this.modId = modId;
        this.titleKey = titleKey;
    }

    public String modId() {
        return modId;
    }

    public String titleKey() {
        return titleKey;
    }

    public List<ConfigCategory> categories() {
        return Collections.unmodifiableList(categories);
    }

    public ConfigCategory category(String id, String labelKey) {
        return category(id, labelKey, null);
    }

    public ConfigCategory category(String id, String labelKey, UiIcon icon) {
        ConfigCategory category = new ConfigCategory(id, labelKey, icon);
        categories.add(category);
        return category;
    }

    public ConfigCategory category(ConfigCategory parent, String id, String labelKey) {
        return category(parent, id, labelKey, null);
    }

    public ConfigCategory category(ConfigCategory parent, String id, String labelKey, UiIcon icon) {
        ConfigCategory category = new ConfigCategory(id, labelKey, icon);
        if (parent != null) {
            parent.addChild(category);
        } else {
            categories.add(category);
        }
        return category;
    }

    public BooleanEntry bool(ConfigCategory category, String labelKey, String commentKey, Supplier<Boolean> getter,
        Consumer<Boolean> setter, boolean defaultValue) {
        BooleanEntry entry = new BooleanEntry(labelKey, commentKey, getter, setter, defaultValue);
        category.add(entry);
        return entry;
    }

    public IntEntry integer(ConfigCategory category, String labelKey, String commentKey, Supplier<Integer> getter,
        Consumer<Integer> setter, int defaultValue, int min, int max) {
        return integer(category, labelKey, commentKey, getter, setter, defaultValue, min, max, 1);
    }

    public IntEntry integer(ConfigCategory category, String labelKey, String commentKey, Supplier<Integer> getter,
        Consumer<Integer> setter, int defaultValue, int min, int max, int step) {
        IntEntry entry = new IntEntry(labelKey, commentKey, getter, setter, defaultValue, min, max, step);
        category.add(entry);
        return entry;
    }

    public FloatEntry decimal(ConfigCategory category, String labelKey, String commentKey, Supplier<Float> getter,
        Consumer<Float> setter, float defaultValue, float min, float max) {
        return decimal(category, labelKey, commentKey, getter, setter, defaultValue, min, max, 0.01F);
    }

    public FloatEntry decimal(ConfigCategory category, String labelKey, String commentKey, Supplier<Float> getter,
        Consumer<Float> setter, float defaultValue, float min, float max, float step) {
        FloatEntry entry = new FloatEntry(labelKey, commentKey, getter, setter, defaultValue, min, max, step);
        category.add(entry);
        return entry;
    }

    public StringEntry string(ConfigCategory category, String labelKey, String commentKey, Supplier<String> getter,
        Consumer<String> setter, String defaultValue) {
        StringEntry entry = new StringEntry(labelKey, commentKey, getter, setter, defaultValue);
        category.add(entry);
        return entry;
    }

    public <E extends Enum<E>> EnumEntry<E> enumCycle(ConfigCategory category, String labelKey, String commentKey,
        Supplier<E> getter, Consumer<E> setter, E defaultValue, E[] values) {
        EnumEntry<E> entry = new EnumEntry<E>(labelKey, commentKey, getter, setter, defaultValue, values);
        category.add(entry);
        return entry;
    }

    public ConfigScreenBuilder onSave(Runnable action) {
        this.saveAction = action == null ? new Runnable() {

            @Override
            public void run() {}
        } : action;
        return this;
    }

    /** Write every staged value and persist the mod config once. */
    public void apply() {
        for (ConfigCategory category : categories) {
            apply(category);
        }
        saveAction.run();
    }

    private void apply(ConfigCategory category) {
        for (ConfigEntry entry : category.entries()) {
            entry.apply();
        }
        for (ConfigCategory child : category.children()) {
            apply(child);
        }
    }

    /** Discard staged values. */
    public void revertAll() {
        for (ConfigCategory category : categories) {
            revert(category);
        }
    }

    private void revert(ConfigCategory category) {
        for (ConfigEntry entry : category.entries()) {
            entry.revert();
        }
        for (ConfigCategory child : category.children()) {
            revert(child);
        }
    }

    /** Stage the default value for every entry. Does not write the config. */
    public void resetAll() {
        for (ConfigCategory category : categories) {
            reset(category);
        }
    }

    private void reset(ConfigCategory category) {
        for (ConfigEntry entry : category.entries()) {
            entry.resetToDefault();
        }
        for (ConfigCategory child : category.children()) {
            reset(child);
        }
    }

    public boolean hasChanges() {
        return changedCount() > 0;
    }

    public int changedCount() {
        int count = 0;
        for (ConfigCategory category : categories) {
            count += changedCount(category);
        }
        return count;
    }

    private int changedCount(ConfigCategory category) {
        int count = 0;
        for (ConfigEntry entry : category.entries()) {
            if (entry.isDirty()) {
                count++;
            }
        }
        for (ConfigCategory child : category.children()) {
            count += changedCount(child);
        }
        return count;
    }
}
