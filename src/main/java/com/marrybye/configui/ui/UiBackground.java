package com.marrybye.configui.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

public final class UiBackground extends UiComponent {

    private static final int TILE = 32;

    private final Gui gui = new Gui();
    private int topBar = UiTheme.TOP_BAR;
    private int bottomBar = UiTheme.BOTTOM_BAR;
    private int overlay = UiTheme.CONTENT_OVERLAY;

    public UiBackground setBars(int topBar, int bottomBar) {
        this.topBar = topBar;
        this.bottomBar = bottomBar;
        return this;
    }

    public UiBackground setOverlay(int overlay) {
        this.overlay = overlay;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(Gui.optionsBackground);
        for (int drawX = x; drawX < x + width; drawX += TILE) {
            for (int drawY = y; drawY < y + height; drawY += TILE) {
                int tileWidth = Math.min(TILE, x + width - drawX);
                int tileHeight = Math.min(TILE, y + height - drawY);
                gui.drawTexturedModalRect(drawX, drawY, 0, 0, tileWidth, tileHeight);
            }
        }
        Gui.drawRect(x, y + topBar, x + width, y + height - bottomBar, overlay);
    }
}
