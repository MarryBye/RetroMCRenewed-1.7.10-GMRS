package com.marrybye.retromcrenewed.modules.potions.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.modules.potions.PotionNames;
import com.marrybye.retromcrenewed.modules.potions.PotionType;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Carries the damage and the list of effects of the potion it was dipped into. */
public class ItemTippedArrow extends ItemSimple {

    public static final float DURATION = 0.125F;

    @SideOnly(Side.CLIENT)
    private IIcon base;

    public ItemTippedArrow() {
        super("tipped_arrow", CreativeTabs.tabCombat);
        this.setHasSubtypes(true);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return PotionNames.getName("tipped_arrow", stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        PotionNames.addLines(stack, DURATION, player, lines, advanced);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> items) {
        items.addAll(PotionType.all(item));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon("retromcrenewed:tipped_arrow_head");
        this.base = register.registerIcon("retromcrenewed:tipped_arrow_base");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return pass == 0 ? this.itemIcon : this.base;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass > 0 ? 0xFFFFFF : PotionNames.getColor(PotionType.getEffects(stack));
    }
}
