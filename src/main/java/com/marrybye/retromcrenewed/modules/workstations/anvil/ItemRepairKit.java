package com.marrybye.retromcrenewed.modules.workstations.anvil;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.api.repair.RepairLevel;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.item.ItemVariants;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Repairs things of its material and all lesser ones on the anvil, until its points are used up. */
public class ItemRepairKit extends ItemVariants {

    private static final String POINTS = "RepairPoints";

    @SideOnly(Side.CLIENT)
    private IIcon[] sheets;

    public ItemRepairKit() {
        super(
            "repair_kit",
            CreativeTabs.tabTools,
            Arrays.stream(RepairKit.values())
                .map(RepairKit::getItemName)
                .toArray(String[]::new));
        this.setMaxStackSize(1);
        for (RepairKit kit : RepairKit.values()) add(kit.getItemName(), kit.getItemName());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        BlockModels.load(register, "repair_kit");
        this.sheets = new IIcon[RepairKit.values().length];
        for (RepairKit kit : RepairKit.values()) this.sheets[kit.ordinal()] = register
            .registerIcon(RetroMCRenewed.MODID + ":" + kit.getItemName() + "_model");
    }

    /** The texture of the model in the hand. */
    @SideOnly(Side.CLIENT)
    public IIcon getSheet(ItemStack stack) {
        return this.sheets[getKit(stack).ordinal()];
    }

    /** Null if the stack is no kit. */
    public static RepairKit getKit(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemRepairKit ? RepairKit.byDamage(stack.getItemDamage())
            : null;
    }

    public static int getPoints(ItemStack stack) {
        int full = RepairKit.byDamage(stack.getItemDamage()).points;
        NBTTagCompound data = stack.getTagCompound();
        return data != null && data.hasKey(POINTS) ? Math.max(0, Math.min(full, data.getInteger(POINTS))) : full;
    }

    /** What is left of the kit, null if that is nothing. */
    public static ItemStack use(ItemStack stack, int points) {
        int left = getPoints(stack) - points;
        if (left <= 0) return null;
        ItemStack used = stack.copy();
        if (!used.hasTagCompound()) used.setTagCompound(new NBTTagCompound());
        used.getTagCompound()
            .setInteger(POINTS, left);
        return used;
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return getDurabilityForDisplay(stack) > 0.0D;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return 1.0D - (double) getPoints(stack) / RepairKit.byDamage(stack.getItemDamage()).points;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        RepairKit kit = RepairKit.byDamage(stack.getItemDamage());
        lines.add(
            EnumChatFormatting.GRAY + StatCollector
                .translateToLocalFormatted("item.retromcrenewed.repair_kit.points", getPoints(stack), kit.points));
        lines.add(
            EnumChatFormatting.DARK_GRAY + StatCollector.translateToLocal(
                "item.retromcrenewed.repair_kit.use." + RepairLevel.values()[kit.ordinal()].name()
                    .toLowerCase(Locale.ROOT)));
    }
}
