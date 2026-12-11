package com.marrybye.configui.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.marrybye.configui.api.ConfigCategory;
import com.marrybye.configui.api.ConfigEntry;
import com.marrybye.configui.api.ConfigScreenBuilder;
import com.marrybye.configui.api.ConfigScreenProvider;
import com.marrybye.configui.api.ConfigUiRegistry;
import com.marrybye.configui.ui.UiBackground;
import com.marrybye.configui.ui.UiButton;
import com.marrybye.configui.ui.UiComponent;
import com.marrybye.configui.ui.UiModal;
import com.marrybye.configui.ui.UiOptionRow;
import com.marrybye.configui.ui.UiScrollList;
import com.marrybye.configui.ui.UiSlider;
import com.marrybye.configui.ui.UiText;
import com.marrybye.configui.ui.UiTextField;
import com.marrybye.configui.ui.UiTheme;
import com.marrybye.configui.ui.UiToggle;

public class GuiConfigScreen extends GuiScreen {

    private final GuiScreen parentScreen;
    private final String modId;

    private ConfigScreenProvider provider;
    private ConfigScreenBuilder builder;
    private int selectedCategory;

    private final UiBackground background = new UiBackground();
    private final UiText title = new UiText("").setShadow(true);
    private final List<UiButton> categoryButtons = new ArrayList<UiButton>();
    private final UiScrollList list = new UiScrollList();
    private final UiButton resetButton = new UiButton("");
    private final UiButton applyButton = new UiButton("");
    private final UiButton closeButton = new UiButton("");
    private final UiText changedText = new UiText("");
    private final UiModal modal = new UiModal();

    private final List<UiOptionRow> rows = new ArrayList<UiOptionRow>();

    public GuiConfigScreen(GuiScreen parentScreen, String modId) {
        this.parentScreen = parentScreen;
        this.modId = modId;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();

        provider = ConfigUiRegistry.get(modId);
        if (builder == null && provider != null) {
            builder = new ConfigScreenBuilder(provider.getModId(), provider.getTitleKey());
            provider.build(builder);
        }

        title.setText(provider == null ? translate("configui.gui.not_registered") : translate(provider.getTitleKey()));

        int margin = UiTheme.MARGIN;
        int top = UiTheme.TOP_BAR;
        int bottom = height - UiTheme.BOTTOM_BAR;

        background.setBars(top, UiTheme.BOTTOM_BAR);
        background.x = 0;
        background.y = 0;
        background.width = width;
        background.height = height;

        title.x = margin;
        title.y = 12;
        title.width = width - margin * 2;
        title.height = 10;

        categoryButtons.clear();
        if (builder != null) {
            for (int i = 0; i < builder.categories()
                .size(); i++) {
                ConfigCategory category = builder.categories()
                    .get(i);
                final int index = i;
                UiButton button = new UiButton(translate(category.labelKey()));
                button.x = margin;
                button.y = top + 8 + i * (UiTheme.CATEGORY_HEIGHT + UiTheme.CATEGORY_GAP);
                button.width = UiTheme.CATEGORY_WIDTH;
                button.height = UiTheme.CATEGORY_HEIGHT;
                button.setOnPress(new Runnable() {

                    @Override
                    public void run() {
                        selectedCategory = index;
                        rebuildRows();
                    }
                });
                categoryButtons.add(button);
            }
        }

        int rightX = margin + UiTheme.CATEGORY_WIDTH + 12;
        int rightWidth = width - rightX - margin;
        list.x = rightX;
        list.y = top + 8;
        list.width = rightWidth;
        list.height = bottom - list.y - 8;

        int buttonY = height - UiTheme.BOTTOM_BAR + 14;
        int buttonHeight = UiTheme.BUTTON_HEIGHT;
        int closeWidth = 72;
        int applyWidth = 88;
        int resetWidth = 76;
        int gap = 6;
        closeButton.x = width - margin - closeWidth;
        closeButton.y = buttonY;
        closeButton.width = closeWidth;
        closeButton.height = buttonHeight;
        closeButton.setLabel(translate("configui.gui.close"));
        closeButton.setOnPress(new Runnable() {

            @Override
            public void run() {
                requestClose();
            }
        });

        applyButton.x = closeButton.x - gap - applyWidth;
        applyButton.y = buttonY;
        applyButton.width = applyWidth;
        applyButton.height = buttonHeight;
        applyButton.setLabel(translate("configui.gui.apply"));
        applyButton.setOnPress(new Runnable() {

            @Override
            public void run() {
                blurTextFields();
                builder.apply();
                refreshRows();
            }
        });

        resetButton.x = applyButton.x - gap - resetWidth;
        resetButton.y = buttonY;
        resetButton.width = resetWidth;
        resetButton.height = buttonHeight;
        resetButton.setLabel(translate("configui.gui.reset"));
        resetButton.setOnPress(new Runnable() {

            @Override
            public void run() {
                blurTextFields();
                builder.resetAll();
                refreshRows();
            }
        });

        changedText.x = margin;
        changedText.y = buttonY + 6;
        changedText.width = resetButton.x - margin - 8;
        changedText.height = 10;

        modal.setPanelSize(Math.min(320, width - 40), 130);
        modal.setTitle(translate("configui.gui.unsaved.title"));
        modal.setMessage(translate("configui.gui.unsaved.message"));
        modal.setStayLabel(translate("configui.gui.unsaved.stay"));
        modal.setLeaveLabel(translate("configui.gui.unsaved.leave"));
        modal.setOnLeave(new Runnable() {

            @Override
            public void run() {
                builder.revertAll();
                mc.displayGuiScreen(parentScreen);
            }
        });

        rebuildRows();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    private void rebuildRows() {
        rows.clear();
        list.setChildren(new ArrayList<UiComponent>(rows));
        if (builder == null || builder.categories()
            .isEmpty()) {
            refreshRows();
            return;
        }
        if (selectedCategory >= builder.categories()
            .size()) {
            selectedCategory = 0;
        }
        for (int i = 0; i < categoryButtons.size(); i++) {
            categoryButtons.get(i)
                .setSelected(i == selectedCategory);
        }
        ConfigCategory category = builder.categories()
            .get(selectedCategory);
        for (ConfigEntry entry : category.entries()) {
            rows.add(buildRow(entry));
        }
        list.setChildren(new ArrayList<UiComponent>(rows));
        refreshRows();
    }

    private UiOptionRow buildRow(final ConfigEntry entry) {
        final UiOptionRow row = new UiOptionRow(labelFor(entry));
        row.setControlWidth(controlWidthFor(entry));
        String comment = translate(entry.commentKey());
        if (!comment.equals(entry.commentKey())) {
            row.setTooltip(comment);
        }

        switch (entry.kind()) {
            case BOOLEAN: {
                final UiToggle toggle = new UiToggle(entry.booleanValue());
                toggle.setOnChange(value -> {
                    if (entry.booleanValue() != value) {
                        entry.toggle();
                    }
                    refreshRows();
                });
                row.setControl(toggle);
                break;
            }
            case INTEGER:
            case DECIMAL: {
                final UiSlider slider = new UiSlider(entry.sliderValue());
                slider.setValueLabel(entry.valueText());
                slider.setOnChange(value -> {
                    entry.sliderValue(value);
                    slider.setValueLabel(entry.valueText());
                    refreshRows();
                });
                row.setControl(slider);
                break;
            }
            case STRING: {
                final UiTextField field = new UiTextField();
                field.setText(entry.textValue());
                field.setOnChange(value -> {
                    entry.textValue(value);
                    refreshRows();
                });
                row.setControl(field);
                break;
            }
            case ENUM: {
                final UiButton button = new UiButton(entry.valueText());
                button.setOnPress(() -> {
                    entry.toggle();
                    button.setLabel(entry.valueText());
                    refreshRows();
                });
                row.setControl(button);
                break;
            }
            default:
                break;
        }
        return row;
    }

    private int controlWidthFor(ConfigEntry entry) {
        switch (entry.kind()) {
            case BOOLEAN:
                return UiTheme.TOGGLE_WIDTH;
            case ENUM:
                return 120;
            case STRING:
                return 180;
            case INTEGER:
            case DECIMAL:
            default:
                return 190;
        }
    }

    private String labelFor(ConfigEntry entry) {
        String label = translate(entry.labelKey());
        if (entry.isDirty()) {
            return EnumChatFormatting.YELLOW + "* " + EnumChatFormatting.RESET + EnumChatFormatting.ITALIC + label;
        }
        return label;
    }

    private void refreshRows() {
        if (builder == null) {
            applyButton.enabled = false;
            resetButton.enabled = false;
            changedText.setText(translate("configui.gui.no_changes"));
            return;
        }
        if (!builder.categories()
            .isEmpty()) {
            selectedCategory = Math.max(
                0,
                Math.min(
                    selectedCategory,
                    builder.categories()
                        .size() - 1));
            ConfigCategory category = builder.categories()
                .get(selectedCategory);
            List<ConfigEntry> entries = category.entries();
            for (int i = 0; i < rows.size() && i < entries.size(); i++) {
                ConfigEntry entry = entries.get(i);
                UiOptionRow row = rows.get(i);
                row.setLabel(labelFor(entry));
                updateControl(row, entry);
            }
        }

        int changes = builder.changedCount();
        applyButton.enabled = changes > 0;
        resetButton.enabled = true;
        changedText.setText(
            changes == 0 ? translate("configui.gui.no_changes")
                : StatCollector.translateToLocalFormatted("configui.gui.changed", changes));
    }

    private void updateControl(UiOptionRow row, ConfigEntry entry) {
        if (row.getControl() instanceof UiToggle) {
            ((UiToggle) row.getControl()).setValue(entry.booleanValue());
        } else if (row.getControl() instanceof UiSlider) {
            UiSlider slider = (UiSlider) row.getControl();
            slider.setValue(entry.sliderValue());
            slider.setValueLabel(entry.valueText());
        } else if (row.getControl() instanceof UiTextField) {
            UiTextField field = (UiTextField) row.getControl();
            if (!field.isFocused()) {
                field.setText(entry.textValue());
            }
        } else if (row.getControl() instanceof UiButton) {
            ((UiButton) row.getControl()).setLabel(entry.valueText());
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        background.render(mouseX, mouseY);
        Gui.drawRect(0, UiTheme.TOP_BAR - 1, width, UiTheme.TOP_BAR, 0x40FFFFFF);
        Gui.drawRect(0, height - UiTheme.BOTTOM_BAR, width, height - UiTheme.BOTTOM_BAR + 1, 0x40FFFFFF);
        title.render(mouseX, mouseY);

        for (UiButton button : categoryButtons) {
            button.render(mouseX, mouseY);
        }
        list.render(mouseX, mouseY);

        resetButton.render(mouseX, mouseY);
        applyButton.render(mouseX, mouseY);
        closeButton.render(mouseX, mouseY);
        changedText.render(mouseX, mouseY);

        UiOptionRow hovered = hoveredRow(mouseX, mouseY);
        if (hovered != null && !hovered.getTooltip()
            .isEmpty() && !modal.isOpen()) {
            drawHoveringText(
                fontRendererObj.listFormattedStringToWidth(hovered.getTooltip(), 220),
                mouseX,
                mouseY,
                fontRendererObj);
        }

        modal.width = width;
        modal.height = height;
        modal.render(mouseX, mouseY);
    }

    private UiOptionRow hoveredRow(int mouseX, int mouseY) {
        if (!list.visible || mouseX < list.x
            || mouseX >= list.x + list.width
            || mouseY < list.y
            || mouseY >= list.y + list.height) {
            return null;
        }
        for (UiOptionRow row : rows) {
            if (row.isHovered(mouseX, mouseY)) {
                return row;
            }
        }
        return null;
    }

    @Override
    public void updateScreen() {
        list.tick();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (modal.isOpen()) {
            modal.mouseClicked(mouseX, mouseY, button);
            return;
        }
        blurTextFields();
        if (list.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        for (UiButton category : categoryButtons) {
            if (category.mouseClicked(mouseX, mouseY, button)) {
                return;
            }
        }
        if (resetButton.mouseClicked(mouseX, mouseY, button) || applyButton.mouseClicked(mouseX, mouseY, button)
            || closeButton.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        if (modal.isOpen()) {
            modal.mouseReleased(mouseX, mouseY, button);
            return;
        }
        list.mouseReleased(mouseX, mouseY, button);
        for (UiButton category : categoryButtons) {
            category.mouseReleased(mouseX, mouseY, button);
        }
        resetButton.mouseReleased(mouseX, mouseY, button);
        applyButton.mouseReleased(mouseX, mouseY, button);
        closeButton.mouseReleased(mouseX, mouseY, button);
        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (!modal.isOpen()) {
            list.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
        }
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        if (!modal.isOpen()) {
            int wheel = Mouse.getEventDWheel();
            if (wheel != 0) {
                list.mouseScrolled(wheel);
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (modal.isOpen()) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                modal.close();
            }
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            requestClose();
            return;
        }
        list.keyTyped(typedChar, keyCode);
    }

    private void requestClose() {
        if (builder != null && builder.hasChanges()) {
            modal.open();
        } else {
            mc.displayGuiScreen(parentScreen);
        }
    }

    private void blurTextFields() {
        for (UiOptionRow row : rows) {
            if (row.getControl() instanceof UiTextField) {
                ((UiTextField) row.getControl()).setFocused(false);
            }
        }
    }

    private String translate(String key) {
        return StatCollector.translateToLocal(key);
    }
}
