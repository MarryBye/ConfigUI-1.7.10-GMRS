package com.marrybye.configui.client;

import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import cpw.mods.fml.client.IModGuiFactory;

/**
 * Base factory for the Forge mod-list "Config" button. Each mod supplies its id
 * and a tiny screen subclass:
 *
 * <pre>
 * public class GuiFactory extends ConfigUiFactory {
 * 
 *     public GuiFactory() {
 *         super(MyMod.MODID, MyConfigScreen.class);
 *     }
 * }
 * </pre>
 */
public class ConfigUiFactory implements IModGuiFactory {

    private final String modId;
    private final Class<? extends GuiScreen> screenClass;

    protected ConfigUiFactory(String modId, Class<? extends GuiScreen> screenClass) {
        this.modId = modId;
        this.screenClass = screenClass;
    }

    @Override
    public void initialize(Minecraft minecraftInstance) {}

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return screenClass;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public String modId() {
        return modId;
    }
}
