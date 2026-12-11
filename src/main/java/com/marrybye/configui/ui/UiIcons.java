package com.marrybye.configui.ui;

/**
 * Reusable icons taken from existing Minecraft GUI, item, and block textures.
 * Resource packs can override every one of them.
 */
public final class UiIcons {

    private UiIcons() {}

    public static final UiIcon CHECK = UiIcon.gui("textures/gui/container/beacon.png", 91, 224, 14, 12);
    public static final UiIcon CROSS = UiIcon.gui("textures/gui/container/beacon.png", 114, 223, 13, 13);
    public static final UiIcon ARROW_LEFT = UiIcon.gui("textures/gui/resource_packs.png", 34, 5, 14, 22);
    public static final UiIcon ARROW_RIGHT = UiIcon.gui("textures/gui/resource_packs.png", 10, 5, 14, 22);

    public static final UiIcon BOOK = UiIcon.item("book_normal");
    public static final UiIcon BOOK_ENCHANTED = UiIcon.item("book_enchanted");
    public static final UiIcon COMPASS = UiIcon.item("compass");
    public static final UiIcon FEATHER = UiIcon.item("feather");
    public static final UiIcon BUCKET_WATER = UiIcon.item("bucket_water");
    public static final UiIcon PAPER = UiIcon.item("paper");
    public static final UiIcon HOPPER = UiIcon.item("hopper");
    public static final UiIcon DIAMOND_SWORD = UiIcon.item("diamond_sword");
    public static final UiIcon PORKCHOP = UiIcon.item("porkchop_cooked");
    public static final UiIcon EMERALD = UiIcon.item("emerald");
    public static final UiIcon NETHER_WART = UiIcon.item("nether_wart");
    public static final UiIcon MAP = UiIcon.item("map_empty");

    public static final UiIcon DIAMOND_ORE = UiIcon.block("diamond_ore");
    public static final UiIcon CRAFTING_TABLE = UiIcon.block("crafting_table_top");
    public static final UiIcon LEAVES = UiIcon.block("leaves_oak");
    public static final UiIcon NOTEBLOCK = UiIcon.block("noteblock");
    public static final UiIcon GRASS = UiIcon.block("grass_top");
    public static final UiIcon SAPLING = UiIcon.block("sapling_oak");
    public static final UiIcon REDSTONE_TORCH = UiIcon.block("redstone_torch_on");
}
