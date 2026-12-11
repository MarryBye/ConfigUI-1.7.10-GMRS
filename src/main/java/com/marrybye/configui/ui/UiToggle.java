package com.marrybye.configui.ui;

import java.util.function.Consumer;

import net.minecraft.client.gui.Gui;

public final class UiToggle extends UiComponent {

    private boolean value;
    private Consumer<Boolean> onChange;

    public UiToggle(boolean value) {
        this.value = value;
        this.width = UiTheme.TOGGLE_WIDTH;
        this.height = UiTheme.TOGGLE_HEIGHT;
    }

    public UiToggle setValue(boolean value) {
        this.value = value;
        return this;
    }

    public boolean getValue() {
        return value;
    }

    public UiToggle setOnChange(Consumer<Boolean> onChange) {
        this.onChange = onChange;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        int track = !enabled ? UiTheme.BUTTON_BG_DISABLED : value ? UiTheme.ACCENT_DIM : UiTheme.BUTTON_BG;
        int border = hovered ? UiTheme.BUTTON_BORDER_HOVER : UiTheme.BUTTON_BORDER;
        Gui.drawRect(x, y, x + width, y + height, track);
        Gui.drawRect(x, y, x + width, y + 1, border);
        Gui.drawRect(x, y + height - 1, x + width, y + height, border);
        Gui.drawRect(x, y, x + 1, y + height, border);
        Gui.drawRect(x + width - 1, y, x + width, y + height, border);

        int knobX = value ? x + width - height + 1 : x + 1;
        int knobColor = value ? UiTheme.ACCENT : UiTheme.TEXT_MUTED;
        Gui.drawRect(knobX, y + 1, knobX + height - 2, y + height - 1, knobColor);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0 || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        value = !value;
        if (onChange != null) {
            onChange.accept(value);
        }
        return true;
    }
}
