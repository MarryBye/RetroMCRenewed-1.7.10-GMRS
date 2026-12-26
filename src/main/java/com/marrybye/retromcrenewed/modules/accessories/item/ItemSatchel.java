package com.marrybye.retromcrenewed.modules.accessories.item;

import net.minecraft.creativetab.CreativeTabs;

/** A bag with a strap over the shoulder, with one row of a chest. */
public class ItemSatchel extends ItemPouch {

    public ItemSatchel() {
        super(9);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    public int getColumns() {
        return 3;
    }
}
