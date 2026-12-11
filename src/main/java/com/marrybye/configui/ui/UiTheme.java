package com.marrybye.configui.ui;

/**
 * Single source of truth for the shared screen style. Components read these
 * values and never hard-code their own palette.
 */
public final class UiTheme {

    private UiTheme() {}

    public static final int TEXT = 0xFFE8E8E8;
    public static final int TEXT_MUTED = 0xFFA8A8A8;
    public static final int TEXT_CHANGED = 0xFFFFD166;
    public static final int TEXT_DISABLED = 0xFF6E6E6E;

    public static final int ACCENT = 0xFF4C9AFF;
    public static final int ACCENT_DIM = 0xFF2F5F9E;

    public static final int BUTTON_BG = 0xFF2E2E2E;
    public static final int BUTTON_BG_HOVER = 0xFF3C3C3C;
    public static final int BUTTON_BG_PRESSED = 0xFF262626;
    public static final int BUTTON_BG_DISABLED = 0xFF222222;
    public static final int BUTTON_BORDER = 0xFF4A4A4A;
    public static final int BUTTON_BORDER_HOVER = 0xFF6A6A6A;
    public static final int BUTTON_BORDER_SELECTED = ACCENT;

    public static final int PANEL_BG = 0xC0181818;
    public static final int PANEL_BORDER = 0xFF3A3A3A;

    public static final int FIELD_BG = 0xFF1E1E1E;
    public static final int FIELD_BORDER = 0xFF4A4A4A;
    public static final int FIELD_BORDER_FOCUSED = ACCENT;

    public static final int OVERLAY = 0xB0000000;
    public static final int CONTENT_OVERLAY = 0x66000000;
    public static final int ROW_HOVER = 0x18FFFFFF;
    public static final int ROW_DIVIDER = 0x18FFFFFF;

    public static final int TOP_BAR = 44;
    public static final int BOTTOM_BAR = 48;
    public static final int MARGIN = 16;
    public static final int CATEGORY_WIDTH = 150;
    public static final int CATEGORY_HEIGHT = 22;
    public static final int CATEGORY_GAP = 4;
    public static final int ROW_HEIGHT = 26;
    public static final int CONTROL_HEIGHT = 18;
    public static final int BUTTON_HEIGHT = 20;
    public static final int TEXT_FIELD_HEIGHT = 18;
    public static final int TOGGLE_WIDTH = 36;
    public static final int TOGGLE_HEIGHT = 14;
    public static final int SLIDER_KNOB = 6;
}
