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

    /** Mobs of 26.4 that the game or this mod has. */
    private static final Set<String> MOBS = new HashSet<>(
        Arrays.asList(
            ("bat blaze cave_spider chicken cow creeper enderman ghast horse magma_cube mooshroom ocelot pig sheep "
                + "silverfish skeleton slime spider squid villager witch wolf zombie zombified_piglin endermite shulker rabbit bee piglin piglin_brute hoglin zoglin strider happy_ghast "
                + "axolotl bogged cod drowned elder_guardian frog frostbite guardian husk parched pufferfish salmon stray "
                + "sulfur_cube tadpole tropical_fish turtle evoker pillager ravager vex vindicator camel wandering_trader")
                    .split(" ")));

    private final Map<String, IIcon> icons = new HashMap<>();

    /** Loads the picture of a mob if there is one. */
    public void register(IIconRegister register, String mob) {
        if (MOBS.contains(mob)) {
            this.icons.put(mob, register.registerIcon(RetroMCRenewed.MODID + ":" + mob + "_spawn_egg"));
        }
    }

    /** Null for a mob that 26.4 does not have. */
    public IIcon get(String mob) {
        return this.icons.get(mob);
    }
}
