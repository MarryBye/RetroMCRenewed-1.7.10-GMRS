package com.marrybye.retromcrenewed.modules.potions.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.potions.PotionNames;
import com.marrybye.retromcrenewed.modules.potions.PotionType;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityLingeringPotion;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The damage says what is inside, as with the potion of 1.7.10. */
public class ItemLingeringPotion extends ItemPotion {

    public static final float DURATION = 0.25F;
    private static final int SPLASH = 16384;

    @SideOnly(Side.CLIENT)
    private IIcon liquid;

    public ItemLingeringPotion() {
        this.setUnlocalizedName("retromcrenewed.lingering_potion");
        this.setTextureName("retromcrenewed:lingering_potion");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        world.playSoundAtEntity(
            player,
            "retromcrenewed:entity.lingering_potion.throw",
            0.5F,
            0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) world.spawnEntityInWorld(new EntityLingeringPotion(world, player, stack.copy()));
        if (!player.capabilities.isCreativeMode) --stack.stackSize;
        return stack;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return PotionNames.getName("lingering_potion", stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        PotionNames.addLines(stack, DURATION, player, lines, advanced);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> items) {
        for (ItemStack stack : PotionType.all(item)) {
            stack.setItemDamage(stack.getItemDamage() & ~8192 | SPLASH);
            items.add(stack);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon("retromcrenewed:lingering_potion");
        this.liquid = register.registerIcon("minecraft:potion_overlay");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return pass == 0 ? this.liquid : this.itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass > 0 ? 0xFFFFFF : PotionNames.getColor(PotionType.getEffects(stack));
    }
}
