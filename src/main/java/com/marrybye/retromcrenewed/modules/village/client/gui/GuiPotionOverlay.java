package com.marrybye.retromcrenewed.modules.village.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import com.marrybye.retromcrenewed.common.client.render.PotionIconRenderer;
import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.modules.village.potion.VillagePotions;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Small HUD indicator for the mod's own potion effects (Bad Omen and Hero of the Village) with the 26.4 icons and
 * localized names. Vanilla 1.7.10 normally only shows status icons inside the inventory screen.
 */
@SideOnly(Side.CLIENT)
public class GuiPotionOverlay {

    private static final ResourceLocation BAD_OMEN_ICON = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/potion_bad_omen.png");
    private static final ResourceLocation HERO_ICON = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/potion_hero_of_the_village.png");

    private final UiText label = new UiText("").setColor(0xFFFFFFFF)
        .setShadow(true);

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return;
        }
        List<PotionEffect> effects = new ArrayList<PotionEffect>();
        if (VillagePotions.badOmen != null && mc.thePlayer.isPotionActive(VillagePotions.badOmen)) {
            PotionEffect effect = mc.thePlayer.getActivePotionEffect(VillagePotions.badOmen);
            if (effect != null) {
                effects.add(effect);
            }
        }
        if (VillagePotions.heroOfVillage != null && mc.thePlayer.isPotionActive(VillagePotions.heroOfVillage)) {
            PotionEffect effect = mc.thePlayer.getActivePotionEffect(VillagePotions.heroOfVillage);
            if (effect != null) {
                effects.add(effect);
            }
        }
        if (effects.isEmpty()) {
            return;
        }
        int screenWidth = event.resolution.getScaledWidth();
        int y = 4;
        for (PotionEffect effect : effects) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion == null) {
                continue;
            }
            String name = StatCollector.canTranslate(potion.getName())
                ? StatCollector.translateToLocal(potion.getName())
                : potion.getName();
            String duration = Potion.getDurationString(effect);
            String[] roman = new String[] { "I", "II", "III", "IV", "V" };
            String level = roman[Math.max(0, Math.min(4, effect.getAmplifier()))];
            String text = name + " " + level + " " + duration;
            int width = mc.fontRenderer.getStringWidth(text);
            int iconX = screenWidth - 24;
            this.label.setText(text);
            this.label.x = Math.max(4, iconX - width - 6);
            this.label.y = y + 5;
            this.label.render(event.mouseX, event.mouseY);
            ResourceLocation icon = potion == VillagePotions.badOmen ? BAD_OMEN_ICON : HERO_ICON;
            PotionIconRenderer.drawIcon(mc, icon, iconX, y);
            y += 22;
        }
    }
}
