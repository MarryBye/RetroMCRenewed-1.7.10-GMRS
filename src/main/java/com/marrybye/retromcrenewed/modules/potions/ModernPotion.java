package com.marrybye.retromcrenewed.modules.potions;

import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.render.PotionIconRenderer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** An effect of a newer version with its icon. */
public class ModernPotion extends Potion {

    private final ResourceLocation icon;

    ModernPotion(int id, boolean bad, int color, String name) {
        super(id, bad, color);
        this.setPotionName("potion.retromcrenewed." + name);
        this.icon = new ResourceLocation(RetroMCRenewed.MODID, "textures/mob_effect/" + name + ".png");
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return false;
    }

    /** The sheet of 1.7.10 has no picture for it. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasStatusIcon() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft minecraft) {
        PotionIconRenderer.drawIcon(minecraft, this.icon, x + 6, y + 7);
    }
}
