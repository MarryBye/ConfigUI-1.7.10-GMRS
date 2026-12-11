package com.marrybye.configui.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

/**
 * A vanilla-style button. It can show a label, an icon, both, or neither. With
 * neither it renders as an empty vanilla button.
 */
public final class UiButton extends UiComponent {

    private String label;
    private UiIcon icon;
    private Runnable onPress;
    private boolean pressed;

    public UiButton(String label) {
        this.label = label == null ? "" : label;
        this.height = UiTheme.BUTTON_HEIGHT;
    }

    public UiButton setLabel(String label) {
        this.label = label == null ? "" : label;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public UiButton setIcon(UiIcon icon) {
        this.icon = icon;
        return this;
    }

    public UiButton setOnPress(Runnable onPress) {
        this.onPress = onPress;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        UiSprites.drawButton(x, y, width, height, hovered || pressed, enabled);

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int color = !enabled ? UiTheme.TEXT_DISABLED : hovered ? UiTheme.TEXT_HOVER : UiTheme.TEXT;
        int iconSize = UiTheme.ICON_SIZE;
        int textWidth = label.isEmpty() ? 0 : font.getStringWidth(label);
        int gap = !label.isEmpty() && icon != null ? 3 : 0;
        int totalWidth = (icon != null ? iconSize : 0) + gap + textWidth;
        int contentX = x + (width - totalWidth) / 2;
        int contentY = y + (height - 8) / 2;

        if (icon != null) {
            icon.render(contentX, y + (height - iconSize) / 2, iconSize, iconSize);
            contentX += iconSize + gap;
        }
        if (!label.isEmpty()) {
            UiSprites.enableBlend();
            font.drawStringWithShadow(label, contentX, contentY, color);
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
