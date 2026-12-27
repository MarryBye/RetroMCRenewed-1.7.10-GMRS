package com.marrybye.retromcrenewed.modules.skins.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.skins.SkinsModule;
import com.mojang.authlib.GameProfile;

/**
 * The 18 default skins of Minecraft 26.4 ({@code DefaultPlayerSkin}): nine characters in slim and wide models, chosen
 * deterministically from the player's UUID when they have no custom skin.
 */
public final class DefaultPlayerSkins {

    static final Entry[] SKINS = { entry("slim/alex", true), entry("slim/ari", true), entry("slim/efe", true),
        entry("slim/kai", true), entry("slim/makena", true), entry("slim/noor", true), entry("slim/steve", true),
        entry("slim/sunny", true), entry("slim/zuri", true), entry("wide/alex", false), entry("wide/ari", false),
        entry("wide/efe", false), entry("wide/kai", false), entry("wide/makena", false), entry("wide/noor", false),
        entry("wide/steve", false), entry("wide/sunny", false), entry("wide/zuri", false) };

    private static final PlayerSkin[] CACHE = new PlayerSkin[SKINS.length];

    private DefaultPlayerSkins() {}

    static final class Entry {

        final String name;
        final ResourceLocation texture;
        final boolean slim;

        Entry(String name, boolean slim) {
            this.name = name;
            this.texture = new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/player/" + name + ".png");
            this.slim = slim;
        }
    }

    private static Entry entry(String name, boolean slim) {
        return new Entry(name, slim);
    }

    /** Exact 26.4 {@code DefaultPlayerSkin.get(UUID)} index. */
    public static int indexFor(UUID id) {
        return id == null ? 6 : Math.floorMod(id.hashCode(), SKINS.length);
    }

    public static String nameFor(UUID id) {
        return SKINS[indexFor(id)].name;
    }

    public static boolean isSlimFor(UUID id) {
        return SKINS[indexFor(id)].slim;
    }

    public static int count() {
        return SKINS.length;
    }

    /** The default 26.4 skin for a player without a custom skin. Game thread only. */
    public static PlayerSkin of(AbstractClientPlayer player) {
        GameProfile profile = player.getGameProfile();
        UUID id = profile != null && profile.getId() != null ? profile.getId() : player.getUniqueID();
        int index = indexFor(id);
        PlayerSkin cached = CACHE[index];
        if (cached != null) return cached;
        Entry entry = SKINS[index];
        PlayerSkin loaded = load(entry);
        CACHE[index] = loaded;
        return loaded;
    }

    private static PlayerSkin load(Entry entry) {
        try (InputStream stream = Minecraft.getMinecraft()
            .getResourceManager()
            .getResource(entry.texture)
            .getInputStream()) {
            BufferedImage raw = ImageIO.read(stream);
            if (raw != null) {
                SkinImage image = new SkinImage(raw);
                return new PlayerSkin(entry.texture, image, entry.slim);
            }
        } catch (IOException | RuntimeException e) {
            SkinsModule.LOG.warn("Could not read default skin {}", entry.texture, e);
        }
        return null;
    }
}
