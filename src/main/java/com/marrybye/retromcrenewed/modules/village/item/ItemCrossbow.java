package com.marrybye.retromcrenewed.modules.village.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.item.ILoadedWeapon;
import com.marrybye.retromcrenewed.modules.potions.Arrows;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Crossbow of 1.14: hold use to draw it, use it again to shoot. */
public class ItemCrossbow extends Item implements ILoadedWeapon {

    private static final float ARROW_POWER = 3.15F;
    private static final float ROCKET_POWER = 1.6F;
    /** Share of the charge time after which 26.4 shows the second pulling texture. */
    private static final float SECOND_PULL = 0.58F;

    @SideOnly(Side.CLIENT)
    private IIcon[] pullingIcons;
    @SideOnly(Side.CLIENT)
    private IIcon chargedIcon;
    @SideOnly(Side.CLIENT)
    private IIcon rocketIcon;

    public ItemCrossbow() {
        this.setUnlocalizedName("retromcrenewed.crossbow");
        this.setTextureName("retromcrenewed:crossbow_standby");
        this.setMaxStackSize(1);
        this.setMaxDamage(465);
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (CrossbowShooting.isCharged(stack)) {
            if (world.isRemote) {
                CrossbowShooting.setCharged(stack, false);
            } else {
                CrossbowShooting.shootForward(
                    player,
                    stack,
                    CrossbowShooting.isRocket(CrossbowShooting.getProjectile(stack)) ? ROCKET_POWER : ARROW_POWER);
            }
        } else if (hasAmmo(player)) {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public boolean isLoaded(ItemStack stack) {
        return CrossbowShooting.isCharged(stack);
    }

    /** Rockets are only taken from the other hand. */
    private static ItemStack findAmmo(EntityPlayer player) {
        ItemStack offhand = Offhand.getItem(player);
        if (CrossbowShooting.isRocket(offhand)) return offhand;
        ItemStack held = Offhand.getMainItem(player);
        return CrossbowShooting.isRocket(held) ? held : Arrows.find(player);
    }

    private static void removeFromHands(EntityPlayer player, ItemStack rocket) {
        Offhand.run(player, false, () -> {
            if (Offhand.getItem(player) == rocket) Offhand.setItem(player, null);
            else player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        });
    }

    private static boolean hasAmmo(EntityPlayer player) {
        return player.capabilities.isCreativeMode || findAmmo(player) != null;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        if (!player.worldObj.isRemote) {
            CrossbowShooting.playDrawSounds(
                player,
                stack,
                this.getMaxItemUseDuration(stack) - remaining,
                CrossbowShooting.getChargeDuration(stack));
        }
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
        int used = this.getMaxItemUseDuration(stack) - remaining;
        if (used < CrossbowShooting.getChargeDuration(stack) || CrossbowShooting.isCharged(stack) || !hasAmmo(player)) {
            return;
        }
        ItemStack arrow = findAmmo(player);
        CrossbowShooting.setCharged(stack, true);
        CrossbowShooting.setProjectile(stack, arrow);
        if (!player.capabilities.isCreativeMode) {
            if (!CrossbowShooting.isRocket(arrow)) Arrows.consume(player, arrow);
            else if (--arrow.stackSize == 0) removeFromHands(player, arrow);
        }
        if (!world.isRemote) {
            CrossbowShooting.playLoadedSound(player);
        }
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.none;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        ItemStack projectile = CrossbowShooting.isCharged(stack) ? CrossbowShooting.getProjectile(stack) : null;
        if (projectile == null) return;
        lines.add(
            StatCollector.translateToLocalFormatted(
                "item.retromcrenewed.crossbow.projectile",
                "[" + projectile.getDisplayName() + "]"));
        List<String> details = new ArrayList<>();
        projectile.getItem()
            .addInformation(projectile, player, details, advanced);
        for (String detail : details) lines.add("  " + EnumChatFormatting.GRAY + detail);
    }

    @Override
    public int getItemEnchantability() {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        this.pullingIcons = new IIcon[3];
        for (int i = 0; i < this.pullingIcons.length; ++i) {
            this.pullingIcons[i] = register.registerIcon("retromcrenewed:crossbow_pulling_" + i);
        }
        this.rocketIcon = register.registerIcon("retromcrenewed:crossbow_firework");
        this.chargedIcon = register.registerIcon("retromcrenewed:crossbow_arrow");
    }

    /** Icon of a crossbow that has been drawn for the given number of ticks, 0 when it is not in use. */
    @SideOnly(Side.CLIENT)
    public IIcon getDrawIcon(ItemStack stack, int drawTicks) {
        if (CrossbowShooting.isCharged(stack)) {
            return CrossbowShooting.isRocket(CrossbowShooting.getProjectile(stack)) ? this.rocketIcon
                : this.chargedIcon;
        }
        if (drawTicks <= 0) {
            return this.itemIcon;
        }
        float pull = (float) drawTicks / CrossbowShooting.getChargeDuration(stack);
        return this.pullingIcons[pull >= 1.0F ? 2 : pull >= SECOND_PULL ? 1 : 0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return this.getDrawIcon(stack, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return this.getDrawIcon(stack, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        return this.getDrawIcon(stack, usingItem == stack ? this.getMaxItemUseDuration(stack) - useRemaining : 0);
    }
}
