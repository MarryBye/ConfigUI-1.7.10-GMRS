package com.marrybye.configui.ui;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

public final class UiSlider extends UiComponent {

    private static final int VALUE_WIDTH = 38;

    private float value;
    private String valueLabel = "";
    private Consumer<Float> onChange;
    private boolean dragging;

    public UiSlider(float value) {
        this.value = clamp(value);
        this.height = UiTheme.CONTROL_HEIGHT;
    }

    public UiSlider setValue(float value) {
        this.value = clamp(value);
        return this;
    }

    public float getValue() {
        return value;
    }

    public UiSlider setValueLabel(String valueLabel) {
        this.valueLabel = valueLabel == null ? "" : valueLabel;
        return this;
    }

    public UiSlider setOnChange(Consumer<Float> onChange) {
        this.onChange = onChange;
        return this;
    }

    private int trackWidth() {
        return Math.max(8, width - VALUE_WIDTH);
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        int trackY = y + height / 2 - 2;
        int trackWidth = trackWidth();
        Gui.drawRect(x, trackY, x + trackWidth, trackY + 4, UiTheme.BUTTON_BG);
        Gui.drawRect(x, trackY, x + Math.round(trackWidth * value), trackY + 4, UiTheme.ACCENT_DIM);

        int knobX = x + Math.round((trackWidth - UiTheme.SLIDER_KNOB) * value);
        Gui.drawRect(knobX, y + 2, knobX + UiTheme.SLIDER_KNOB, y + height - 2, UiTheme.BUTTON_BG);
        Gui.drawRect(
            knobX,
            y + 2,
            knobX + UiTheme.SLIDER_KNOB,
            y + 3,
            hovered || dragging ? UiTheme.ACCENT : UiTheme.BUTTON_BORDER_HOVER);
        Gui.drawRect(
            knobX,
            y + 2,
            knobX + 1,
            y + height - 2,
            hovered || dragging ? UiTheme.ACCENT : UiTheme.BUTTON_BORDER_HOVER);
        Gui.drawRect(
            knobX + UiTheme.SLIDER_KNOB - 1,
            y + 2,
            knobX + UiTheme.SLIDER_KNOB,
            y + height - 2,
            hovered || dragging ? UiTheme.ACCENT : UiTheme.BUTTON_BORDER_HOVER);

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        font.drawString(valueLabel, x + trackWidth + 6, y + 5, UiTheme.TEXT, false);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0 || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        dragging = true;
        update(mouseX);
        return true;
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (dragging && button == 0) {
            update(mouseX);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }
    }

    private void update(int mouseX) {
        int trackWidth = trackWidth();
        float next = (mouseX - x) / (float) Math.max(1, trackWidth - UiTheme.SLIDER_KNOB);
        value = clamp(next);
        if (onChange != null) {
            onChange.accept(value);
        }
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
