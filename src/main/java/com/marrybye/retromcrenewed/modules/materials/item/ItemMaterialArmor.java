package com.marrybye.retromcrenewed.modules.materials.item;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

import com.google.common.collect.Multimap;
import com.marrybye.retromcrenewed.common.item.OreNames;

/** Armour of a new metal. The toughness of netherite is known to the combat module by the name of the material. */
public class ItemMaterialArmor extends ItemArmor {

    /** One for each piece, or they would replace each other. */
    private static final UUID[] MODIFIERS = { UUID.fromString("2AD3F246-FEE1-4E67-B886-69FD380BB150"),
        UUID.fromString("9F3D476D-C118-4544-8365-64846904B48E"),
        UUID.fromString("D8499B04-0E66-4726-AB29-64469D734E0D"),
        UUID.fromString("845DB27C-C624-495F-8C9F-6020A9A58B6B") };

    private final String metal;
    private final String ingot;
    private final float knockbackResistance;

    public ItemMaterialArmor(ArmorMaterial material, int type, String metal, String ingot, float knockbackResistance) {
        super(material, 0, type);
        this.metal = metal;
        this.ingot = ingot;
        this.knockbackResistance = knockbackResistance;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return "retromcrenewed:textures/models/armor/" + this.metal + "_layer_" + (slot == 2 ? 2 : 1) + ".png";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Multimap getItemAttributeModifiers() {
        Multimap modifiers = super.getItemAttributeModifiers();
        if (this.knockbackResistance > 0) {
            modifiers.put(
                SharedMonsterAttributes.knockbackResistance.getAttributeUnlocalizedName(),
                new AttributeModifier(MODIFIERS[this.armorType], "Armor modifier", this.knockbackResistance, 0));
        }
        return modifiers;
    }

    @Override
    public boolean getIsRepairable(ItemStack armor, ItemStack material) {
        return OreNames.is(material, this.ingot);
    }
}
