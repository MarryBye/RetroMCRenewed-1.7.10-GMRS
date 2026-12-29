package com.marrybye.retromcrenewed.modules.textures.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class TexturesConfig {

    public static final OptionFile FILE = new OptionFile("textures", TexturesConfig.class);

    @Option(
        comment = "Draw the blocks, items and screens of 1.7.10 with the textures of 26.4. Resource packs still replace them.")
    public static boolean modernTextures = true;

    @Option(
        comment = "Blurs the world behind the inventory, containers and recipes as it is behind menus. In 26.4 it only gets darker there.")
    public static boolean blurBehindWindows = false;

    private TexturesConfig() {}
}
