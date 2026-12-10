package com.marrybye.configui.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ConfigCategory {

    private final String id;
    private final String labelKey;
    private final List<ConfigEntry> entries = new ArrayList<ConfigEntry>();

    ConfigCategory(String id, String labelKey) {
        this.id = id;
        this.labelKey = labelKey;
    }

    public String id() {
        return id;
    }

    public String labelKey() {
        return labelKey;
    }

    public List<ConfigEntry> entries() {
        return Collections.unmodifiableList(entries);
    }

    void add(ConfigEntry entry) {
        entries.add(entry);
    }
}
