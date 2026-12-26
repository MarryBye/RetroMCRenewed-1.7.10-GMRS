package com.marrybye.retromcrenewed.modules.textures.client;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityList;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.item.SpawnEggIcons;
import com.marrybye.retromcrenewed.common.item.SpawnEggs;

/** Pictures of the vanilla spawn egg, whose damage is the id of the mob. */
public final class VanillaEggIcons {

    private static final SpawnEggIcons ICONS = new SpawnEggIcons();

    private VanillaEggIcons() {}

    public static void register(IIconRegister register) {
        for (Object id : EntityList.entityEggs.keySet()) {
            String mob = SpawnEggs.getVanillaMob((Integer) id);
            if (mob != null) ICONS.register(register, mob);
        }
    }

    /** Null when the egg looks as in 1.7.10. */
    public static IIcon get(int damage) {
        return TexturesConfig.modernTextures ? ICONS.get(SpawnEggs.getVanillaMob(damage)) : null;
    }
}
