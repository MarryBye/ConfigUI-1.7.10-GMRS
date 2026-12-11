package com.marrybye.configui.ui;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;

public final class UiTextField extends UiComponent {

    private final GuiTextField field;
    private Consumer<String> onChange;

    public UiTextField() {
        this.field = new GuiTextField(Minecraft.getMinecraft().fontRenderer, 0, 0, 100, 12);
        this.field.setEnableBackgroundDrawing(false);
        this.field.setTextColor(UiTheme.TEXT);
        this.field.setDisabledTextColour(UiTheme.TEXT_MUTED);
        this.field.setMaxStringLength(256);
        this.height = UiTheme.TEXT_FIELD_HEIGHT;
    }

    public UiTextField setText(String text) {
        this.field.setText(text == null ? "" : text);
        return this;
    }

    public String getText() {
        return field.getText();
    }

    public boolean isFocused() {
        return field.isFocused();
    }

    public void setFocused(boolean focused) {
        field.setFocused(focused);
    }

    public UiTextField setOnChange(Consumer<String> onChange) {
        this.onChange = onChange;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        int border = !enabled ? UiTheme.TEXT_DISABLED
            : field.isFocused() ? UiTheme.FIELD_BORDER_FOCUSED : UiTheme.FIELD_BORDER;
        Gui.drawRect(x, y, x + width, y + height, UiTheme.FIELD_BG);
        Gui.drawRect(x, y, x + width, y + 1, border);
        Gui.drawRect(x, y + height - 1, x + width, y + height, border);
        Gui.drawRect(x, y, x + 1, y + height, border);
        Gui.drawRect(x + width - 1, y, x + width, y + height, border);

        field.xPosition = x + 4;
        field.yPosition = y + (height - 8) / 2;
        field.width = Math.max(1, width - 8);
        UiSprites.enableBlend();
        field.drawTextBox();
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0) {
            return false;
        }
        if (inside(mouseX, mouseY, x, y, width, height)) {
            field.mouseClicked(mouseX, mouseY, button);
            field.setFocused(true);
            return true;
        }
        field.setFocused(false);
        return false;
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        if (field.isFocused() && field.textboxKeyTyped(typedChar, keyCode)) {
            if (onChange != null) {
                onChange.accept(field.getText());
            }
        }
    }

    @Override
    public void tick() {
        field.updateCursorCounter();
    }
}
