package com.marrybye.retromcrenewed.common.client.particle;

import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Particle textures of 26.4, kept in the block texture map. */
public final class ParticleSprites {

    public static final IIcon[] GEYSER_BASE = new IIcon[8];
    public static final IIcon[] GEYSER_POOF = new IIcon[8];
    public static final IIcon[] GEYSER_PLUME = new IIcon[8];
    public static final IIcon[] NOXIOUS_GAS = new IIcon[8];
    public static final IIcon[] BUBBLE = new IIcon[1];
    public static final IIcon[] FLAME = new IIcon[1];
    public static final IIcon[] SOUL_FLAME = new IIcon[1];
    public static final IIcon[] COPPER_FLAME = new IIcon[1];
    public static final IIcon[] GLOW = new IIcon[1];
    public static final IIcon[] DRIP_HANG = new IIcon[1];
    public static final IIcon[] DRIP_FALL = new IIcon[1];
    public static final IIcon[] DRIP_LAND = new IIcon[1];
    /** From the last to the first, as the particles use them. */
    public static final IIcon[] GLITTER = new IIcon[8];
    public static final IIcon[] DRAGON_BREATH = new IIcon[3];
    public static final IIcon[] FIREFLY = new IIcon[1];
    /** Single pictures of leaves. */
    public static final IIcon[][] LEAF = new IIcon[12][1];
    public static final IIcon[][] CHERRY_LEAF = new IIcon[12][1];
    public static final IIcon[][] PALE_OAK_LEAF = new IIcon[12][1];
    /** By the colour of the leaves. */
    public static final IIcon[][][] POPLAR_LEAF = new IIcon[3][4][1];
    private static final String[] POPLAR_COLORS = { "red", "orange", "yellow" };
    /** Single pictures, of which one is taken by chance. */
    public static final IIcon[][] GENERIC = new IIcon[8][1];

    @SubscribeEvent
    public void onTextures(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        for (int i = 0; i < 8; i++) {
            String frame = "_0" + (i + 1);
            GEYSER_BASE[i] = register(event, "geyser_base" + frame);
            GEYSER_POOF[i] = register(event, "geyser_poof" + frame);
            GEYSER_PLUME[i] = register(event, "geyser_plume" + frame);
            GLITTER[i] = register(event, "glitter_" + (7 - i));
            NOXIOUS_GAS[i] = register(event, "noxious_gas" + frame);
        }
        BUBBLE[0] = register(event, "bubble_white");
        FLAME[0] = register(event, "flame");
        SOUL_FLAME[0] = register(event, "soul_fire_flame");
        COPPER_FLAME[0] = register(event, "copper_fire_flame");
        GLOW[0] = register(event, "glow");
        DRIP_HANG[0] = register(event, "drip_hang");
        DRIP_FALL[0] = register(event, "drip_fall");
        DRIP_LAND[0] = register(event, "drip_land");
        FIREFLY[0] = register(event, "firefly");
        for (int i = 0; i < LEAF.length; i++) {
            LEAF[i][0] = register(event, "leaf_" + i);
            CHERRY_LEAF[i][0] = register(event, "cherry_" + i);
            PALE_OAK_LEAF[i][0] = register(event, "pale_oak_" + i);
        }
        for (int color = 0; color < POPLAR_COLORS.length; color++) for (int i = 0; i < 4; i++)
            POPLAR_LEAF[color][i][0] = register(event, POPLAR_COLORS[color] + "_poplar_" + (i + 1));
        for (int i = 0; i < GENERIC.length; i++) GENERIC[i][0] = register(event, "generic_" + i);
        for (int i = 0; i < DRAGON_BREATH.length; i++) DRAGON_BREATH[i] = GENERIC[5 + i][0];
    }

    private static IIcon register(TextureStitchEvent.Pre event, String name) {
        return event.map.registerIcon(RetroMCRenewed.MODID + ":particle/" + name);
    }
}
