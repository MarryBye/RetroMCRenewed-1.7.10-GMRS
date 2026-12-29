package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.modules.accessories.SatchelStations;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A bag with a strap over the shoulder. The damage value is its tier, 0 for plain leather. Starts at full chest
 * capacity (27 slots = 3x9), and each upgrade tier adds one full row (+9 slots) accessed via the vertical scrollbar in
 * the inventory switcher.
 */
public class ItemSatchel extends ItemPouch {

    private static final int COLUMNS = 9;
    private static final int[] SLOTS = { 27, 36, 45, 54, 63, 72 };

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemSatchel() {
        super(SLOTS[0]);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    /** Null for plain leather. */
    public static ChestTier getTier(ItemStack satchel) {
        return ChestTier.fromNumber(satchel.getItemDamage());
    }

    public static int getSlotCount(ChestTier tier) {
        return SLOTS[ChestTier.toNumber(tier)];
    }

    @Override
    protected int getSlots(ItemStack holder) {
        return getSlotCount(getTier(holder));
    }

    @Override
    public int getColumns(ItemStack holder) {
        return COLUMNS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        for (ItemStack block : SatchelStations.getBlocks(stack)) tooltip.add("§9+ " + block.getDisplayName());
    }

    private static String getName(ChestTier tier) {
        return tier == null ? "satchel" : tier.getName() + "_satchel";
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + getName(getTier(stack));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("unchecked")
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int damage = 0; damage < SLOTS.length; damage++) list.add(new ItemStack(item, 1, damage));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[SLOTS.length];
        for (int damage = 0; damage < SLOTS.length; damage++) this.icons[damage] = register
            .registerIcon(RetroMCRenewed.MODID + ":" + getName(ChestTier.fromNumber(damage)));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[ChestTier.toNumber(ChestTier.fromNumber(damage))];
    }
}
