package com.marrybye.configui;

import cpw.mods.fml.common.Mod;

@Mod(
    modid = ConfigUi.MODID,
    name = ConfigUi.NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib@[0.12.17,)",
    acceptableRemoteVersions = "*")
public class ConfigUi {

    public static final String MODID = "configui";
    public static final String NAME = "Config UI";
}
