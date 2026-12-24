package com.marrybye.retromcrenewed.modules.textures.client;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityList;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.item.SpawnEggIcons;

/** Pictures of the vanilla spawn egg, whose damage is the id of the mob. */
public final class VanillaEggIcons {

    /** Names of 26.4 for the entity names of 1.7.10; the others only differ in upper case letters. */
    private static final Map<String, String> NAMES = new HashMap<>();
    private static final SpawnEggIcons ICONS = new SpawnEggIcons();

    static {
        NAMES.put("CaveSpider", "cave_spider");
        NAMES.put("EntityHorse", "horse");
        NAMES.put("LavaSlime", "magma_cube");
        NAMES.put("MushroomCow", "mooshroom");
        NAMES.put("Ozelot", "ocelot");
        NAMES.put("PigZombie", "zombified_piglin");
    }

    private VanillaEggIcons() {}

    public static void register(IIconRegister register) {
        for (Object id : EntityList.entityEggs.keySet()) {
            String mob = getName((Integer) id);
            if (mob != null) ICONS.register(register, mob);
        }
    }

    /** Null when the egg looks as in 1.7.10. */
    public static IIcon get(int damage) {
        return TexturesConfig.modernTextures ? ICONS.get(getName(damage)) : null;
    }

    private static String getName(int id) {
        String name = EntityList.getStringFromID(id);
        return name == null ? null : NAMES.getOrDefault(name, name.toLowerCase(Locale.ROOT));
    }
}
