package com.marrybye.retromcrenewed.modules.village.client.render.villager;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.village.VillagerBiomeType;
import com.marrybye.retromcrenewed.api.village.VillagerProfession;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class VillagerTextureResolver {

    private static final ResourceLocation BASE = new ResourceLocation(
        "retromcrenewed",
        "textures/entity/villager/villager.png");
    private static final String[] LEVEL_NAMES = new String[] { "stone", "iron", "gold", "emerald", "diamond" };

    private VillagerTextureResolver() {}

    public static ResourceLocation getBaseTexture() {
        return BASE;
    }

    /**
     * Whether the biome outfit shows its own hat under the profession outfit. Mirrors the "hat" values of the 26.4
     * villager texture metadata and the rule of VillagerProfessionLayer.
     */
    public static boolean isBiomeHatVisible(VillagerBiomeType type, VillagerProfession profession) {
        if (profession == null) {
            return true;
        }
        if (profession == VillagerProfession.BUTCHER) {
            return type != VillagerBiomeType.DESERT && type != VillagerBiomeType.SNOW;
        }
        return !profession.hidesBiomeHat();
    }

    public static ResourceLocation getBiomeTexture(VillagerBiomeType type) {
        VillagerBiomeType resolved = type != null ? type : VillagerBiomeType.PLAINS;
        return new ResourceLocation(
            "retromcrenewed",
            "textures/entity/villager/type/" + resolved.getTextureName() + ".png");
    }

    /** The clothes of children. */
    static ResourceLocation getBabyTexture(VillagerBiomeType type) {
        VillagerBiomeType resolved = type != null ? type : VillagerBiomeType.PLAINS;
        return new ResourceLocation(
            "retromcrenewed",
            "textures/entity/villager/baby/" + resolved.getTextureName() + ".png");
    }

    public static ResourceLocation getProfessionTexture(VillagerProfession profession) {
        return profession == null ? null : profession.getTexture();
    }

    /** The same clothes, but torn; those of other mods stay as they are. */
    static ResourceLocation ofZombie(ResourceLocation texture) {
        if (texture == null || !texture.getResourceDomain()
            .equals("retromcrenewed")) return texture;
        return new ResourceLocation(
            "retromcrenewed",
            texture.getResourcePath()
                .replace("entity/villager/", "entity/zombie_villager/"));
    }

    public static ResourceLocation getLevelTexture(int level) {
        int index = Math.max(0, Math.min(4, level - 1));
        return new ResourceLocation(
            "retromcrenewed",
            "textures/entity/villager/profession_level/" + LEVEL_NAMES[index] + ".png");
    }
}
