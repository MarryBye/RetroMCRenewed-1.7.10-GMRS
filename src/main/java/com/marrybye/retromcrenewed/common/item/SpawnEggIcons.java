package com.marrybye.retromcrenewed.common.item;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The spawn eggs of 26.4, where every mob has its own picture instead of two colours. */
@SideOnly(Side.CLIENT)
public final class SpawnEggIcons {

    /** Mobs with a picture: those of 26.4 that the game or this mod has, and ours. */
    private static final Set<String> MOBS = new HashSet<>(
        Arrays.asList(
            ("bat blaze cave_spider chicken cow creeper enderman ghast horse magma_cube mooshroom ocelot pig sheep "
                + "silverfish skeleton slime spider squid villager witch wolf zombie zombified_piglin endermite shulker rabbit bee piglin piglin_brute hoglin zoglin strider happy_ghast "
                + "axolotl bogged cod drowned elder_guardian frog frostbite guardian husk parched pufferfish salmon stray "
                + "sulfur_cube tadpole tropical_fish turtle evoker pillager ravager vex vindicator camel wandering_trader armadillo creaking "
                // Painted by tools/SpawnEggs.java.
                + "mired overgrown scorched corroded entangled claybound petrified sprouted charred caustic vinebound "
                + "drifter calcified").split(" ")));

    static {
        addKinds("spider", "dune marsh frost moss ember acid vine canyon dripstone");
        addKinds("creeper", "sand bog frozen blooming magma sulfur vine canyon dripstone");
        addKinds("enderman", "sand bog frozen blooming magma sulfur vine canyon dripstone");
        addKinds("slime", "sand mud ice moss ember vine clay dripstone");
        for (String raider : new String[] { "pillager", "vindicator", "evoker", "ravager" })
            addKinds(raider, "desert jungle savanna snow swamp taiga");
    }

    private static void addKinds(String mob, String kinds) {
        for (String kind : kinds.split(" ")) MOBS.add(kind + "_" + mob);
    }

    private final Map<String, IIcon> icons = new HashMap<>();

    /** Loads the picture of a mob if there is one. */
    public void register(IIconRegister register, String mob) {
        if (MOBS.contains(mob)) {
            this.icons.put(mob, register.registerIcon(RetroMCRenewed.MODID + ":" + mob + "_spawn_egg"));
        }
    }

    /** Null for the mobs of other mods. */
    public IIcon get(String mob) {
        return this.icons.get(mob);
    }
}
