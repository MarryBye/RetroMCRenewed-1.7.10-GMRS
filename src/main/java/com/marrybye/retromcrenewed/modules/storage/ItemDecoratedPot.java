package com.marrybye.retromcrenewed.modules.storage;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemDecoratedPot extends ItemBlock {

    private static final int[] TOOLTIP_ORDER = { PotDecorations.FRONT, PotDecorations.LEFT, PotDecorations.RIGHT,
        PotDecorations.BACK };

    public ItemDecoratedPot(Block block) {
        super(block);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        int[] sides = PotDecorations.read(stack);
        if (PotDecorations.isPlain(sides)) return;
        lines.add("");
        for (int side : TOOLTIP_ORDER) lines.add(
            EnumChatFormatting.GRAY + PotDecorations.toItem(sides[side])
                .getDisplayName());
    }
}
