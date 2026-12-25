package com.marrybye.retromcrenewed.modules.menu.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class MenuConfig {

    public static final OptionFile FILE = new OptionFile("menu", MenuConfig.class);

    @Option(comment = "Version of the game whose background the main menu shows.")
    public static MenuBackground background = MenuBackground.V26_4;

    @Option(comment = "Show the button in the main menu that changes the background.")
    public static boolean backgroundButton = true;

    @Option(
        comment = "Menus outside of worlds have more than 30 frames per second, and all screens react to the mouse and the keyboard in every frame.")
    public static boolean smoothMenus = true;

    private MenuConfig() {}
}
