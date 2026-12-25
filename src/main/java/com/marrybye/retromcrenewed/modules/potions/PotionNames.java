package com.marrybye.retromcrenewed.modules.potions;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Names, descriptions and colours of lingering potions and arrows, and of all potions with a list of effects. */
public final class PotionNames {

    private static final int WATER = 0x385DC6;

    private PotionNames() {}

    /** What 26.4 calls the potion, for {@code item.minecraft.tipped_arrow.effect.*} and the like. */
    private static String getKey(ItemStack stack) {
        PotionType type = PotionType.of(stack);
        if (type != null) return type.base;
        List<PotionEffect> effects = PotionType.getEffects(stack);
        if (effects.isEmpty()) return stack.getItemDamage() == 0 ? "water" : "awkward";
        int id = effects.get(0)
            .getPotionID();
        if (id == Potion.moveSpeed.id) return "swiftness";
        if (id == Potion.moveSlowdown.id) return "slowness";
        if (id == Potion.damageBoost.id) return "strength";
        if (id == Potion.heal.id) return "healing";
        if (id == Potion.harm.id) return "harming";
        if (id == Potion.jump.id) return "leaping";
        if (id == Potion.regeneration.id) return "regeneration";
        if (id == Potion.fireResistance.id) return "fire_resistance";
        if (id == Potion.waterBreathing.id) return "water_breathing";
        if (id == Potion.invisibility.id) return "invisibility";
        if (id == Potion.nightVision.id) return "night_vision";
        if (id == Potion.weakness.id) return "weakness";
        if (id == Potion.poison.id) return "poison";
        return "empty";
    }

    public static String getName(String item, ItemStack stack) {
        return StatCollector.translateToLocal("item.retromcrenewed." + item + ".effect." + getKey(stack))
            .trim();
    }

    public static int getColor(List<PotionEffect> effects) {
        return effects.isEmpty() ? WATER : PotionHelper.calcPotionLiquidColor(effects);
    }

    /** The lines of the vanilla potion, with the durations that the item really has. */
    @SideOnly(Side.CLIENT)
    public static void addLines(ItemStack stack, float durationScale, EntityPlayer player, List<String> lines,
        boolean advanced) {
        ItemStack potion = new ItemStack(Items.potionitem, 1, 8192);
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList effects = new NBTTagList();
        for (PotionEffect effect : PotionType.getEffects(stack, durationScale)) {
            effects.appendTag(effect.writeCustomPotionEffectToNBT(new NBTTagCompound()));
        }
        tag.setTag("CustomPotionEffects", effects);
        potion.setTagCompound(tag);
        Items.potionitem.addInformation(potion, player, lines, advanced);
    }
}
