package com.marrybye.retromcrenewed.modules.ores.ore;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.ores.Ores;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class CTabChunks extends CreativeTabs {

    private ItemStack tabLabel;

    public CTabChunks(int id, String name) {
        super(id, name);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ItemStack getIconItemStack() {
        if (tabLabel == null) {
            for (Ore ore : Ores.oreStorage) {
                if (ore.generates()) {
                    tabLabel = ore.blockStack(0);
                    break;
                }
                if (tabLabel == null && ore.hasChunk()) tabLabel = new ItemStack(Ores.itemChunk, 1, ore.meta);
            }
            if (tabLabel == null) tabLabel = new ItemStack(Ores.itemChunk);
        }
        return tabLabel;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getTabIconItem() {
        return Ores.itemChunk;
    }
}
