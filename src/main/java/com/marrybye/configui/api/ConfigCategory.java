package com.marrybye.configui.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.marrybye.configui.ui.UiIcon;

/**
 * A configuration category. A category with children acts as a submenu; a
 * category with entries is a leaf that shows options in the right panel.
 */
public final class ConfigCategory {

    private final String id;
    private final String labelKey;
    private final UiIcon icon;
    private final List<ConfigEntry> entries = new ArrayList<ConfigEntry>();
    private final List<ConfigCategory> children = new ArrayList<ConfigCategory>();

    ConfigCategory(String id, String labelKey, UiIcon icon) {
        this.id = id;
        this.labelKey = labelKey;
        this.icon = icon;
    }

    public String id() {
        return id;
    }

    public String labelKey() {
        return labelKey;
    }

    public UiIcon icon() {
        return icon;
    }

    public List<ConfigEntry> entries() {
        return Collections.unmodifiableList(entries);
    }

    public List<ConfigCategory> children() {
        return Collections.unmodifiableList(children);
    }

    public boolean hasChildren() {
        return !children.isEmpty();
    }

    void add(ConfigEntry entry) {
        entries.add(entry);
    }

    void addChild(ConfigCategory child) {
        children.add(child);
    }
}
