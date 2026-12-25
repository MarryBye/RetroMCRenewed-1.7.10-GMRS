package com.marrybye.retromcrenewed.modules.hud.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** Order, names and icons of effects as in 26.4. */
final class Effects {

    private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
    /** Longer ones are only sorted by their colour, so that they do not change their places. */
    private static final int LONG = 32147;

    /** MobEffectInstance.compareTo */
    private static final Comparator<PotionEffect> ORDER = (first, second) -> {
        boolean stable = first.getDuration() > LONG && second.getDuration() > LONG
            || first.getIsAmbient() && second.getIsAmbient();
        int result = Boolean.compare(first.getIsAmbient(), second.getIsAmbient());
        if (result == 0 && !stable) result = Integer.compare(first.getDuration(), second.getDuration());
        return result != 0 ? result : Integer.compare(potion(first).getLiquidColor(), potion(second).getLiquidColor());
    };

    private Effects() {}

    static Potion potion(PotionEffect effect) {
        return Potion.potionTypes[effect.getPotionID()];
    }

    @SuppressWarnings("unchecked")
    static List<PotionEffect> sorted() {
        List<PotionEffect> effects = new ArrayList<>(Minecraft.getMinecraft().thePlayer.getActivePotionEffects());
        effects.removeIf(effect -> potion(effect) == null);
        effects.sort(ORDER);
        return effects;
    }

    static String name(PotionEffect effect) {
        String name = I18n.format(potion(effect).getName());
        int amplifier = effect.getAmplifier();
        return amplifier >= 1 && amplifier <= 9 ? name + " " + I18n.format("enchantment.level." + (amplifier + 1))
            : name;
    }

    /** Potions of mods draw their icon themselves, at a place that depends on the tile in the inventory. */
    static void drawIcon(Gui gui, PotionEffect effect, int x, int y, float alpha) {
        Minecraft minecraft = Minecraft.getMinecraft();
        Potion potion = potion(effect);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
        minecraft.getTextureManager()
            .bindTexture(INVENTORY);
        if (potion.hasStatusIcon()) {
            int icon = potion.getStatusIconIndex();
            gui.drawTexturedModalRect(x, y, icon % 8 * 18, 198 + icon / 8 * 18, 18, 18);
        }
        potion.renderInventoryEffect(x - 6, y - 7, effect, minecraft);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
