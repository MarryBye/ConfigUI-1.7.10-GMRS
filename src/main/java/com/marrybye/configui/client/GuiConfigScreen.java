package com.marrybye.configui.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.marrybye.configui.api.ConfigCategory;
import com.marrybye.configui.api.ConfigEntry;
import com.marrybye.configui.api.ConfigScreenBuilder;
import com.marrybye.configui.api.ConfigScreenProvider;
import com.marrybye.configui.api.ConfigUiRegistry;

public class GuiConfigScreen extends GuiScreen {

    private static final int X_SIZE = 320;
    private static final int Y_SIZE = 240;
    private static final int ROW_HEIGHT = 24;
    private static final int CATEGORY_WIDTH = 88;

    private final GuiScreen parentScreen;
    private final String modId;

    private ConfigScreenProvider provider;
    private ConfigScreenBuilder builder;
    private int selectedCategory;
    private int scroll;
    private int guiLeft;
    private int guiTop;

    private final Map<ConfigEntry, GuiTextField> textFields = new HashMap<ConfigEntry, GuiTextField>();
    private ConfigEntry draggingSlider;
    private GuiTextField focusedField;

    public GuiConfigScreen(GuiScreen parentScreen, String modId) {
        this.parentScreen = parentScreen;
        this.modId = modId;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        guiLeft = (width - X_SIZE) / 2;
        guiTop = (height - Y_SIZE) / 2;

        provider = ConfigUiRegistry.get(modId);
        if (provider != null) {
            builder = new ConfigScreenBuilder(provider.getModId(), provider.getTitleKey());
            provider.build(builder);
        }

        int categoryCount = builder == null ? 0
            : builder.categories()
                .size();
        for (int i = 0; i < categoryCount; i++) {
            buttonList.add(
                new GuiButton(
                    100 + i,
                    guiLeft + 8,
                    guiTop + 24 + i * ROW_HEIGHT,
                    CATEGORY_WIDTH,
                    20,
                    translate(
                        builder.categories()
                            .get(i)
                            .labelKey())));
        }

        buttonList.add(new GuiButton(1, guiLeft + X_SIZE - 78, guiTop + Y_SIZE - 26, 70, 20, translate("gui.done")));
        buttonList.add(new GuiButton(2, guiLeft + 8, guiTop + Y_SIZE - 26, 70, 20, translate("configui.gui.reset")));

        rebuildContent();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (builder != null) {
            builder.save();
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 1) {
            mc.displayGuiScreen(parentScreen);
            return;
        }
        if (button.id == 2) {
            if (builder != null) {
                builder.resetAll();
                builder.save();
            }
            rebuildContent();
            return;
        }
        if (button.id >= 100 && builder != null
            && button.id - 100 < builder.categories()
                .size()) {
            selectedCategory = button.id - 100;
            scroll = 0;
            rebuildContent();
        }
    }

    private void rebuildContent() {
        textFields.clear();
        focusedField = null;
        draggingSlider = null;
        if (builder == null || builder.categories()
            .isEmpty()) {
            return;
        }
        if (selectedCategory >= builder.categories()
            .size()) {
            selectedCategory = 0;
        }
        ConfigCategory category = builder.categories()
            .get(selectedCategory);
        for (ConfigEntry entry : category.entries()) {
            if (entry.kind() == ConfigEntry.Kind.STRING) {
                GuiTextField field = new GuiTextField(fontRendererObj, 0, 0, 100, 18);
                field.setMaxStringLength(256);
                field.setText(entry.textValue());
                textFields.put(entry, field);
            }
        }
        updateTextFieldPositions();
    }

    private int contentX() {
        return guiLeft + 104;
    }

    private int contentTop() {
        return guiTop + 24;
    }

    private int contentWidth() {
        return X_SIZE - 112;
    }

    private int contentBottom() {
        return guiTop + Y_SIZE - 34;
    }

    private int contentHeight() {
        return contentBottom() - contentTop();
    }

    private int maxScroll() {
        if (builder == null || builder.categories()
            .isEmpty()) {
            return 0;
        }
        int count = builder.categories()
            .get(selectedCategory)
            .entries()
            .size();
        return Math.max(0, count * ROW_HEIGHT - contentHeight());
    }

    private int rowY(int index) {
        return contentTop() + index * ROW_HEIGHT - scroll;
    }

    private void updateTextFieldPositions() {
        if (builder == null || builder.categories()
            .isEmpty()) {
            return;
        }
        List<ConfigEntry> entries = builder.categories()
            .get(selectedCategory)
            .entries();
        for (int i = 0; i < entries.size(); i++) {
            ConfigEntry entry = entries.get(i);
            GuiTextField field = textFields.get(entry);
            if (field != null) {
                field.xPosition = contentX() + 104;
                field.yPosition = rowY(i) + 3;
                field.width = contentWidth() - 108;
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        Gui.drawRect(guiLeft - 2, guiTop - 2, guiLeft + X_SIZE + 2, guiTop + Y_SIZE + 2, 0xFF000000);
        Gui.drawRect(guiLeft, guiTop, guiLeft + X_SIZE, guiTop + Y_SIZE, 0xFFC6C6C6);
        Gui.drawRect(guiLeft + 3, guiTop + 20, guiLeft + 100, guiTop + Y_SIZE - 32, 0xFFA8A8A8);
        Gui.drawRect(
            contentX() - 4,
            contentTop() - 4,
            contentX() + contentWidth() + 4,
            contentBottom() + 4,
            0xFFB0B0B0);

        if (builder == null) {
            drawCenteredString(
                fontRendererObj,
                translate("configui.gui.not_registered"),
                width / 2,
                guiTop + 100,
                0xAA0000);
        } else {
            drawCenteredString(fontRendererObj, translate(provider.getTitleKey()), width / 2, guiTop + 7, 0x404040);

            int categoryCount = builder.categories()
                .size();
            for (int i = 0; i < categoryCount; i++) {
                if (i == selectedCategory) {
                    Gui.drawRect(
                        guiLeft + 6,
                        guiTop + 22 + i * ROW_HEIGHT,
                        guiLeft + 100,
                        guiTop + 46 + i * ROW_HEIGHT,
                        0xFF7A7A7A);
                }
            }

            ConfigCategory category = builder.categories()
                .get(selectedCategory);
            List<ConfigEntry> entries = category.entries();
            int hoveredIndex = -1;
            for (int i = 0; i < entries.size(); i++) {
                int y = rowY(i);
                if (y + ROW_HEIGHT < contentTop() || y > contentBottom()) {
                    continue;
                }
                ConfigEntry entry = entries.get(i);
                drawEntry(entry, i, y, mouseX, mouseY);
                if (mouseX >= contentX() && mouseX <= contentX() + contentWidth()
                    && mouseY >= y
                    && mouseY < y + ROW_HEIGHT) {
                    hoveredIndex = i;
                }
            }

            if (hoveredIndex >= 0) {
                ConfigEntry entry = entries.get(hoveredIndex);
                String comment = translate(entry.commentKey());
                if (!comment.isEmpty() && !comment.equals(entry.commentKey())) {
                    drawHoveringText(
                        fontRendererObj.listFormattedStringToWidth(comment, 210),
                        mouseX,
                        mouseY,
                        fontRendererObj);
                }
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawEntry(ConfigEntry entry, int index, int y, int mouseX, int mouseY) {
        drawString(fontRendererObj, translate(entry.labelKey()), contentX(), y + 7, 0x303030);
        int controlX = contentX() + 104;
        int controlWidth = contentWidth() - 104;

        switch (entry.kind()) {
            case BOOLEAN:
            case ENUM:
                drawControlButton(controlX, y + 2, controlWidth, 18, controlText(entry));
                break;
            case INTEGER:
            case DECIMAL:
                drawSlider(entry, controlX, y + 8, controlWidth);
                break;
            case STRING:
                GuiTextField field = textFields.get(entry);
                if (field != null) {
                    field.updateCursorCounter();
                    field.drawTextBox();
                }
                break;
            default:
                break;
        }
    }

    private String controlText(ConfigEntry entry) {
        if (entry.kind() == ConfigEntry.Kind.BOOLEAN) {
            return translate(entry.booleanValue() ? "configui.gui.on" : "configui.gui.off");
        }
        return entry.valueText();
    }

    private void drawControlButton(int x, int y, int width, int height, String text) {
        Gui.drawRect(x, y, x + width, y + height, 0xFF373737);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF8B8B8B);
        drawCenteredString(fontRendererObj, text, x + width / 2, y + (height - 8) / 2, 0xFFFFFF);
    }

    private void drawSlider(ConfigEntry entry, int x, int y, int width) {
        int valueWidth = 36;
        int trackWidth = width - valueWidth - 4;
        Gui.drawRect(x, y + 4, x + trackWidth, y + 8, 0xFF373737);
        int knobX = x + Math.round(entry.sliderValue() * (trackWidth - 6));
        Gui.drawRect(knobX, y, knobX + 6, y + 12, 0xFF373737);
        Gui.drawRect(knobX + 1, y + 1, knobX + 5, y + 11, 0xFFC6C6C6);
        drawString(fontRendererObj, entry.valueText(), x + trackWidth + 6, y + 2, 0x303030);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (button != 0 || builder == null
            || builder.categories()
                .isEmpty()) {
            return;
        }

        boolean fieldClicked = false;
        for (Map.Entry<ConfigEntry, GuiTextField> mapEntry : textFields.entrySet()) {
            GuiTextField field = mapEntry.getValue();
            if (field.getVisible() && mouseX >= field.xPosition
                && mouseX < field.xPosition + field.width
                && mouseY >= field.yPosition
                && mouseY < field.yPosition + field.height) {
                field.mouseClicked(mouseX, mouseY, button);
                setFocusedField(field);
                fieldClicked = true;
                break;
            }
        }
        if (!fieldClicked) {
            setFocusedField(null);
        }

        ConfigCategory category = builder.categories()
            .get(selectedCategory);
        List<ConfigEntry> entries = category.entries();
        for (int i = 0; i < entries.size(); i++) {
            int y = rowY(i);
            if (mouseX < contentX() || mouseX > contentX() + contentWidth() || mouseY < y || mouseY >= y + ROW_HEIGHT) {
                continue;
            }
            ConfigEntry entry = entries.get(i);
            int controlX = contentX() + 104;
            int controlWidth = contentWidth() - 104;
            if (entry.kind() == ConfigEntry.Kind.BOOLEAN || entry.kind() == ConfigEntry.Kind.ENUM) {
                if (mouseX >= controlX && mouseX <= controlX + controlWidth) {
                    entry.toggle();
                    builder.save();
                }
            } else if (entry.kind() == ConfigEntry.Kind.INTEGER || entry.kind() == ConfigEntry.Kind.DECIMAL) {
                if (mouseX >= controlX && mouseX <= controlX + controlWidth) {
                    draggingSlider = entry;
                    updateSlider(entry, mouseX, controlX, controlWidth);
                    builder.save();
                }
            }
            break;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (draggingSlider != null && button == 0) {
            int controlX = contentX() + 104;
            int controlWidth = contentWidth() - 104;
            updateSlider(draggingSlider, mouseX, controlX, controlWidth);
        }
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        super.mouseMovedOrUp(mouseX, mouseY, button);
        if (button == 0) {
            draggingSlider = null;
            if (builder != null) {
                builder.save();
            }
        }
    }

    private void updateSlider(ConfigEntry entry, int mouseX, int controlX, int controlWidth) {
        int valueWidth = 36;
        int trackWidth = controlWidth - valueWidth - 4;
        float normalized = (mouseX - controlX) / (float) (trackWidth - 6);
        entry.sliderValue(Math.max(0.0F, Math.min(1.0F, normalized)));
    }

    private void setFocusedField(GuiTextField field) {
        if (focusedField != null && focusedField != field) {
            focusedField.setFocused(false);
        }
        focusedField = field;
        if (focusedField != null) {
            focusedField.setFocused(true);
        }
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scroll -= Integer.signum(wheel) * ROW_HEIGHT;
            scroll = Math.max(0, Math.min(maxScroll(), scroll));
            updateTextFieldPositions();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (focusedField != null) {
            if (focusedField.textboxKeyTyped(typedChar, keyCode)) {
                for (Map.Entry<ConfigEntry, GuiTextField> mapEntry : textFields.entrySet()) {
                    if (mapEntry.getValue() == focusedField) {
                        mapEntry.getKey()
                            .textValue(focusedField.getText());
                        if (builder != null) {
                            builder.save();
                        }
                        break;
                    }
                }
                return;
            }
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
                setFocusedField(null);
                return;
            }
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parentScreen);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private String translate(String key) {
        return StatCollector.translateToLocal(key);
    }
}
