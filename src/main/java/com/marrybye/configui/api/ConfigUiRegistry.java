package com.marrybye.configui.api;

import java.util.HashMap;
import java.util.Map;

public final class ConfigUiRegistry {

    private static final Map<String, ConfigScreenProvider> PROVIDERS = new HashMap<String, ConfigScreenProvider>();

    private ConfigUiRegistry() {}

    public static void register(ConfigScreenProvider provider) {
        if (provider == null || provider.getModId() == null
            || provider.getModId()
                .isEmpty()) {
            return;
        }
        PROVIDERS.put(provider.getModId(), provider);
    }

    public static ConfigScreenProvider get(String modId) {
        return PROVIDERS.get(modId);
    }
}
