package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public interface IHighlightHandler {

    ItemStack identifyHighlight(World world, EntityPlayer player, MovingObjectPosition mop);

    List<String> handleTextData(ItemStack stack, World world, EntityPlayer player, MovingObjectPosition mop,
        List<String> text, ItemInfo.Layout layout);
}
