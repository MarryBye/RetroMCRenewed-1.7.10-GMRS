package com.marrybye.retromcrenewed.modules.nether.item;

import java.util.List;

import net.minecraft.block.BlockDispenser;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The harness of a happy ghast; the damage value is the colour of the wool. */
public class ItemHarness extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemHarness() {
        this.setHasSubtypes(true);
        this.setMaxStackSize(1);
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".harness");
        this.setCreativeTab(CreativeTabs.tabTransport);
        BlockDispenser.dispenseBehaviorRegistry.putObject(this, new BehaviorDefaultDispenseItem() {

            @Override
            protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
                int x = source.getXInt() + facing.getFrontOffsetX();
                int y = source.getYInt() + facing.getFrontOffsetY();
                int z = source.getZInt() + facing.getFrontOffsetZ();
                AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
                for (Object ghast : source.getWorld()
                    .getEntitiesWithinAABB(EntityHappyGhast.class, box)) {
                    if (((EntityHappyGhast) ghast).equip(stack)) return stack;
                }
                return super.dispenseStack(source, stack);
            }
        });
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + DyeColors.getName(stack.getItemDamage()) + "_harness";
    }

    @SideOnly(Side.CLIENT)
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int color = 0; color < DyeColors.COUNT; ++color) list.add(new ItemStack(item, 1, color));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[DyeColors.COUNT];
        for (int color = 0; color < DyeColors.COUNT; ++color) this.icons[color] = register
            .registerIcon(RetroMCRenewed.MODID + ":" + DyeColors.getName(color) + "_harness");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIconFromDamage(int damage) {
        return this.icons[damage & 15];
    }
}
