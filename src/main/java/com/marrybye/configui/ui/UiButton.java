package com.marrybye.configui.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

public final class UiButton extends UiComponent {

    private String label;
    private Runnable onPress;
    private boolean selected;
    private boolean pressed;
    private boolean centered = true;

    public UiButton(String label) {
        this.label = label == null ? "" : label;
    }

    public UiButton setLabel(String label) {
        this.label = label == null ? "" : label;
        return this;
    }

    public UiButton setOnPress(Runnable onPress) {
        this.onPress = onPress;
        return this;
    }

    public UiButton setSelected(boolean selected) {
        this.selected = selected;
        return this;
    }

    public boolean isSelected() {
        return selected;
    }

    public UiButton setCentered(boolean centered) {
        this.centered = centered;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        int background = !enabled ? UiTheme.BUTTON_BG_DISABLED
            : pressed ? UiTheme.BUTTON_BG_PRESSED : hovered ? UiTheme.BUTTON_BG_HOVER : UiTheme.BUTTON_BG;
        int border = selected ? UiTheme.BUTTON_BORDER_SELECTED
            : hovered ? UiTheme.BUTTON_BORDER_HOVER : UiTheme.BUTTON_BORDER;

        Gui.drawRect(x, y, x + width, y + height, background);
        Gui.drawRect(x, y, x + width, y + 1, border);
        Gui.drawRect(x, y + height - 1, x + width, y + height, border);
        Gui.drawRect(x, y, x + 1, y + height, border);
        Gui.drawRect(x + width - 1, y, x + width, y + height, border);

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int textColor = enabled ? UiTheme.TEXT : UiTheme.TEXT_DISABLED;
        int textY = y + (height - 8) / 2 + 1;
        if (centered) {
            int textX = x + (width - font.getStringWidth(label)) / 2;
            font.drawString(label, textX, textY, textColor, false);
        } else {
            font.drawString(label, x + 7, textY, textColor, false);
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0 || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        pressed = true;
        return true;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (!pressed || button == -1) {
            return;
        }
        pressed = false;
        if (button == 0 && enabled && inside(mouseX, mouseY, x, y, width, height) && onPress != null) {
            onPress.run();
        }
    }
}
