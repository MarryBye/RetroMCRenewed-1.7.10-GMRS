package com.marrybye.retromcrenewed.modules.textures.client;

import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Set;

import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

/** The textures of 26.4 under the names of 1.7.10, which tools/ModernTextures.java writes to modern_textures. */
final class ModernTexturePack implements IResourcePack {

    private static String path(ResourceLocation location) {
        return "/modern_textures/assets/" + location.getResourceDomain() + "/" + location.getResourcePath();
    }

    @Override
    public InputStream getInputStream(ResourceLocation location) throws IOException {
        InputStream stream = ModernTexturePack.class.getResourceAsStream(path(location));
        if (stream == null) throw new FileNotFoundException(location.toString());
        return stream;
    }

    /** False for everything while the option is off, so the pack can stay in the list. */
    @Override
    public boolean resourceExists(ResourceLocation location) {
        return TexturesConfig.modernTextures && ModernTexturePack.class.getResource(path(location)) != null;
    }

    @Override
    public Set<String> getResourceDomains() {
        return Collections.singleton("minecraft");
    }

    @Override
    public IMetadataSection getPackMetadata(IMetadataSerializer serializer, String section) {
        return null;
    }

    @Override
    public BufferedImage getPackImage() {
        return null;
    }

    @Override
    public String getPackName() {
        return "RetroMC Renewed: textures of 26.4";
    }
}
