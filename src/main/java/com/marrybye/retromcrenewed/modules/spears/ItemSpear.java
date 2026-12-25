package com.marrybye.retromcrenewed.modules.spears;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.google.common.collect.Multimap;
import com.marrybye.retromcrenewed.common.item.IFreeUse;
import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.combat.IPiercingWeapon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Spears of 26.4: the left click stabs everything in a line, holding the right one charges with the speed of the user.
 */
public class ItemSpear extends Item implements IPiercingWeapon, IFreeUse {

    private static final int USE_DURATION = 72000;

    public final SpearStats stats;
    private final ToolMaterial material;
    private final String repairedWith;

    @SideOnly(Side.CLIENT)
    private IIcon handIcon;

    ItemSpear(ToolMaterial material, String repairedWith, SpearStats stats) {
        this.material = material;
        this.repairedWith = repairedWith;
        this.stats = stats;
        this.setMaxStackSize(1);
        this.setMaxDamage(material.getMaxUses());
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    public static ItemSpear of(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemSpear spear ? spear : null;
    }

    /** Name of its sounds: those of the wooden one differ. */
    public String getSound(String event) {
        return "retromcrenewed:item.spear" + (this.material == ToolMaterial.WOOD ? "_wood." : ".") + event;
    }

    @Override
    public float getAttackSpeed() {
        return 1 / this.stats.attackDuration;
    }

    @Override
    public void onLeftClick(EntityPlayer player) {
        SpearsModule.get()
            .onLeftClick(player);
    }

    // Charging

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.setItemInUse(stack, USE_DURATION);
        if (!world.isRemote) world.playSoundAtEntity(player, this.getSound("use"), 1, 1);
        return stack;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int ticksLeft) {
        if (!player.worldObj.isRemote) SpearsModule.get()
            .getCharges()
            .tick(player, stack, USE_DURATION - ticksLeft);
    }

    // What a tool has

    @Override
    public int getItemEnchantability() {
        return this.material.getEnchantability();
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack with) {
        return OreNames.is(with, this.repairedWith);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        return true;
    }

    /** The left click never reaches a block, but other mods may let machines break some with it. */
    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z,
        EntityLivingBase entity) {
        return false;
    }

    @Override
    @SuppressWarnings({ "unchecked", "deprecation" })
    public Multimap getItemAttributeModifiers() {
        Multimap modifiers = super.getItemAttributeModifiers();
        modifiers.put(
            SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
            new AttributeModifier(field_111210_e, "Weapon modifier", this.material.getDamageVsEntity(), 0));
        return modifiers;
    }

    // Looks

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        this.handIcon = register.registerIcon(this.getIconString() + "_in_hand");
    }

    /** The long one that is seen in the hand. */
    @SideOnly(Side.CLIENT)
    public IIcon getHandIcon() {
        return this.handIcon;
    }
}
