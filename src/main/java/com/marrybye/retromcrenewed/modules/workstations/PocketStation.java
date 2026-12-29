package com.marrybye.retromcrenewed.modules.workstations;

import java.util.Locale;
import java.util.function.BiPredicate;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockStonecutter;

/** Stations that open without a block. Who has one is up to somebody else. */
public enum PocketStation {

    CRAFTING_TABLE,
    SAWMILL,
    STONECUTTER;

    private static BiPredicate<EntityPlayer, PocketStation> access = (player, station) -> false;

    public static void setAccess(BiPredicate<EntityPlayer, PocketStation> hasStation) {
        access = hasStation;
    }

    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ItemStack getBlock() {
        if (this == CRAFTING_TABLE) return new ItemStack(Blocks.crafting_table);
        return WorkstationBlocks.stonecutter == null ? null
            : new ItemStack(WorkstationBlocks.stonecutter, 1, this == SAWMILL ? BlockStonecutter.SAWMILL : 0);
    }

    public boolean isHadBy(EntityPlayer player) {
        return access.test(player, this);
    }

    public void open(EntityPlayer player) {
        player.openGui(
            RetroMCRenewed.instance,
            WorkstationGuis.GUI_POCKET + ordinal(),
            player.worldObj,
            (int) Math.floor(player.posX),
            (int) Math.floor(player.posY),
            (int) Math.floor(player.posZ));
    }

    static PocketStation ofGui(int id) {
        return values()[id - WorkstationGuis.GUI_POCKET];
    }
}
