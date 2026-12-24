package com.marrybye.retromcrenewed.modules.textures.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.ResourceLocation;

import org.apache.commons.io.IOUtils;

import com.marrybye.retromcrenewed.common.client.gui.ModernGui;

/**
 * Turns on what is drawn differently in 26.4. A resource pack for 1.7.10 with other buttons or another background keeps
 * its look, because it cannot know the new textures.
 */
final class ModernGuiSwitch implements IResourceManagerReloadListener {

    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
    private static final ResourceLocation DIRT = new ResourceLocation("textures/gui/options_background.png");

    @Override
    public void onResourceManagerReload(IResourceManager resources) {
        ModernGui
            .setWidgets(TexturesConfig.modernTextures && isUsed(resources, WIDGETS, ModernTexturePack.path(WIDGETS)));
        ModernMenu.active = TexturesConfig.modernTextures
            && isUsed(resources, DIRT, "/assets/minecraft/" + DIRT.getResourcePath());
    }

    private static boolean isUsed(IResourceManager resources, ResourceLocation texture, String file) {
        try (InputStream used = resources.getResource(texture)
            .getInputStream(); InputStream expected = ModernGuiSwitch.class.getResourceAsStream(file)) {
            return expected != null && Arrays.equals(IOUtils.toByteArray(used), IOUtils.toByteArray(expected));
        } catch (IOException e) {
            return false;
        }
    }
}
