package com.marrybye.retromcrenewed.common.ui.screen;

import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Opens a config screen from the mod list. Thaumic Yule and Neorism extend it as well: their screens are subclasses of
 * {@link MbConfigScreen} with a provider of their own.
 */
@SideOnly(Side.CLIENT)
public abstract class ConfigScreenFactory implements IModGuiFactory {

    private final Class<? extends GuiScreen> screen;

    /** @param screen has a constructor for the screen that it returns to */
    protected ConfigScreenFactory(Class<? extends GuiScreen> screen) {
        this.screen = screen;
    }

    @Override
    public void initialize(Minecraft minecraft) {}

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return this.screen;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }
}
