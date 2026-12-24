package com.marrybye.retromcrenewed.modules.menu.client;

/**
 * Backgrounds of the main menu, from the oldest to the newest. Every version but 1.7.10 has six pictures in
 * {@code textures/gui/panorama/<version>}. Its name in the config file must not change.
 */
public enum MenuBackground {

    /** Drawn by the game itself, so resource packs can replace it. */
    V1_7_10("1.7.10"),
    V1_21("1.21"),
    V26_1("26.1"),
    V26_4("26.4");

    private final String version;

    MenuBackground(String version) {
        this.version = version;
    }

    MenuBackground next() {
        return values()[(ordinal() + 1) % values().length];
    }

    @Override
    public String toString() {
        return this.version;
    }
}
